package com.example.dogapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.R
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import com.example.dogapp.repository.RazaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.MockedStatic
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import kotlinx.coroutines.test.TestScope

// HU-5: pruebas unitarias de edición de citas.
@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelEditarTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    private lateinit var application: Application
    private lateinit var citaRepository: CitaRepository
    private lateinit var razaRepository: RazaRepository
    private lateinit var viewModel: CitaViewModel
    private lateinit var logMock: MockedStatic<Log>

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        logMock = mockStatic(Log::class.java)

        application = mock(Application::class.java)
        citaRepository = mock(CitaRepository::class.java)
        razaRepository = mock(RazaRepository::class.java)

        viewModel = CitaViewModel(
            application,
            citaRepository,
            razaRepository
        )
    }

    @After
    fun limpiar() {
        try {
            if (::logMock.isInitialized) {
                logMock.close()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun citaOriginal(): Cita {
        return Cita(
            id = "cita-123",
            turno = 4L,
            nombreMascota = "Cory",
            raza = "pitbull",
            nombrePropietario = "Walter",
            telefono = "3045675518",
            sintoma = "Tiene garrapatas",
            imagenUrl = "https://example.com/pitbull.jpg"
        )
    }

    private suspend fun TestScope.precargarCitaYRazas() {
        val original = citaOriginal()
        `when`(citaRepository.obtenerCitaPorId(original.id))
            .thenReturn(original)
        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador", "pitbull"))

        viewModel.cargarCitaPorId(original.id)
        viewModel.cargarRazas()
        runCurrent()
    }

    @Test
    fun actualizarCitaSinCambiarRazaConservaImagenEIdentidad() = runTest {
        precargarCitaYRazas()
        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            nombrePropietario = "Laura",
            telefono = "0123456789"
        )

        viewModel.actualizarCita(
            nombreMascota = " Max ",
            raza = "Pitbull",
            nombrePropietario = " Laura ",
            telefono = "0123456789"
        )
        assertEquals(true, viewModel.guardando.value)
        runCurrent()

        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(esperada, viewModel.citaSeleccionada.value)
        assertNull(viewModel.errorEditarCita.value)

        verify(razaRepository, never()).obtenerImagenRaza("pitbull")
        verify(citaRepository).actualizarCita(esperada)
    }

    @Test
    fun actualizarCitaCambiandoRazaObtieneNuevaImagenYActualiza() = runTest {
        precargarCitaYRazas()
        val nuevaImagen = "https://example.com/labrador.jpg"
        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenReturn(nuevaImagen)

        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Laura",
            telefono = "3001112233",
            imagenUrl = nuevaImagen
        )

        viewModel.actualizarCita(
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Laura",
            telefono = "3001112233"
        )
        runCurrent()

        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(esperada, viewModel.citaSeleccionada.value)
        assertNull(viewModel.errorEditarCita.value)

        verify(razaRepository).obtenerImagenRaza("labrador")
        verify(citaRepository).actualizarCita(esperada)
    }

    @Test
    fun actualizarCitaSinCitaSeleccionadaPublicaError() = runTest {
        val mensaje = "Cita no disponible"
        `when`(application.getString(R.string.error_cita_no_disponible))
            .thenReturn(mensaje)

        viewModel.actualizarCita("Max", "labrador", "Laura", "3001112233")
        runCurrent()

        assertEquals(mensaje, viewModel.errorEditarCita.value)
        assertEquals(false, viewModel.citaActualizada.value)
        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun actualizarCitaConCamposInvalidosPublicaError() = runTest {
        val original = citaOriginal()
        `when`(citaRepository.obtenerCitaPorId(original.id)).thenReturn(original)
        viewModel.cargarCitaPorId(original.id)
        runCurrent()

        val mensaje = "Campos inválidos"
        `when`(application.getString(R.string.error_campos_edicion))
            .thenReturn(mensaje)

        val casosInvalidos = listOf(
            listOf("", "pitbull", "Laura", "3001112233"),
            listOf("A".repeat(16), "pitbull", "Laura", "3001112233"),
            listOf("Max", "pitbull", "", "3001112233"),
            listOf("Max", "pitbull", "A".repeat(31), "3001112233"),
            listOf("Max", "pitbull", "Laura", ""),
            listOf("Max", "pitbull", "Laura", "12345678901"),
            listOf("Max", "pitbull", "Laura", "300ABC")
        )

        casosInvalidos.forEach { (nombre, raza, propietario, telefono) ->
            viewModel.actualizarCita(nombre, raza, propietario, telefono)
            runCurrent()

            assertEquals(mensaje, viewModel.errorEditarCita.value)
            assertEquals(false, viewModel.citaActualizada.value)
            viewModel.consumirErrorEditarCita()
        }

        verify(citaRepository, never()).actualizarCita(original)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun actualizarCitaConRazaInvalidaPublicaError() = runTest {
        precargarCitaYRazas()
        val mensaje = "Raza inválida"
        `when`(application.getString(R.string.error_raza_edicion))
            .thenReturn(mensaje)

        viewModel.actualizarCita("Max", "no existe", "Laura", "3001112233")
        runCurrent()

        assertEquals(mensaje, viewModel.errorEditarCita.value)
        assertEquals(false, viewModel.citaActualizada.value)
        verify(citaRepository, never()).actualizarCita(citaOriginal())
    }

    @Test
    fun actualizarCitaConErrorAlObtenerImagenNoGuarda() = runTest {
        precargarCitaYRazas()
        val mensaje = "Error de imagen"
        `when`(application.getString(R.string.error_obtener_imagen))
            .thenReturn(mensaje)
        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenThrow(IllegalStateException("Fallo de red"))

        viewModel.actualizarCita("Max", "labrador", "Laura", "3001112233")
        runCurrent()

        assertEquals(mensaje, viewModel.errorEditarCita.value)
        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        verify(citaRepository, never()).actualizarCita(citaOriginal())
    }

    @Test
    fun actualizarCitaConErrorDeAlmacenamientoNoMarcaExito() = runTest {
        precargarCitaYRazas()
        val mensaje = "Error al actualizar"
        `when`(application.getString(R.string.error_actualizar_cita))
            .thenReturn(mensaje)

        val modificada = citaOriginal().copy(nombreMascota = "Max")
        `when`(citaRepository.actualizarCita(modificada))
            .thenThrow(IllegalStateException("Fallo de Firestore"))

        viewModel.actualizarCita("Max", "pitbull", "Walter", "3045675518")
        runCurrent()

        assertEquals(mensaje, viewModel.errorEditarCita.value)
        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
    }

    @Test
    fun actualizarCitaEnCursoBloqueaSolicitudesSimultaneas() = runTest {
        precargarCitaYRazas()
        val modificada = citaOriginal().copy(nombreMascota = "Max")

        viewModel.actualizarCita("Max", "pitbull", "Walter", "3045675518")
        viewModel.actualizarCita("Otro", "pitbull", "Walter", "3045675518")
        runCurrent()

        verify(citaRepository).actualizarCita(modificada)
        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
    }

    @Test
    fun consumirEstadosDeEdicionLimpiaLosValores() = runTest {
        precargarCitaYRazas()

        viewModel.actualizarCita("Max", "pitbull", "Walter", "3045675518")
        runCurrent()
        assertEquals(true, viewModel.citaActualizada.value)

        viewModel.consumirCitaActualizada()
        assertEquals(false, viewModel.citaActualizada.value)

        val mensaje = "Raza inválida"
        `when`(application.getString(R.string.error_raza_edicion)).thenReturn(mensaje)
        viewModel.actualizarCita("Max", "invalida", "Walter", "3045675518")
        runCurrent()
        assertEquals(mensaje, viewModel.errorEditarCita.value)

        viewModel.consumirErrorEditarCita()
        assertNull(viewModel.errorEditarCita.value)
    }
}