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
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`

// HU-3: pruebas unitarias de creación de citas.
@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelNuevaCitaTest {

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

        // HU-3: simula los registros de Android en la JVM local.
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

    // Datos reutilizables para las pruebas de Nueva Cita.
    private fun citaValida(): Cita {
        return Cita(
            nombreMascota = "Kaisser",
            raza = "labrador",
            nombrePropietario = "Cristian",
            telefono = "3001234567",
            sintoma = "No come",
            imagenUrl = ""
        )
    }

    @Test
    fun cargarRazasPublicaCatalogo() = runTest {
        // Given
        val razasEsperadas = listOf(
            "bulldog french",
            "frise bichon",
            "labrador"
        )

        `when`(razaRepository.obtenerRazas())
            .thenReturn(razasEsperadas)

        // When
        viewModel.cargarRazas()
        runCurrent()

        // Then
        assertEquals(razasEsperadas, viewModel.razas.value)
        assertNull(viewModel.errorNuevaCita.value)

        verify(razaRepository).obtenerRazas()
        verifyNoInteractions(citaRepository)
    }

    @Test
    fun guardarCitaSinNombreMascotaEsRechazado() = runTest {
        // Given
        val mensaje = "Revisa los campos"

        `when`(
            application.getString(R.string.error_campos_nueva_cita)
        ).thenReturn(mensaje)

        val cita = citaValida().copy(nombreMascota = "")

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun guardarCitaConTelefonoInvalidoEsRechazado() = runTest {
        // Given
        val mensaje = "Revisa los campos"

        `when`(
            application.getString(R.string.error_campos_nueva_cita)
        ).thenReturn(mensaje)

        val cita = citaValida().copy(telefono = "ABC123")

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun guardarCitaSinSintomaEsRechazado() = runTest {
        // Given
        val mensaje = "Selecciona un síntoma"

        `when`(
            application.getString(R.string.selecciona_sintoma)
        ).thenReturn(mensaje)

        val cita = citaValida().copy(sintoma = "")

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun guardarCitaValidaObtieneImagenYAlmacena() = runTest {
        // Given
        val cita = citaValida()
        val imagen = "https://example.com/labrador.jpg"

        val citaConImagen = cita.copy(imagenUrl = imagen)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenReturn(imagen)

        `when`(citaRepository.insertarCita(citaConImagen))
            .thenReturn(
                citaConImagen.copy(
                    id = "cita-prueba",
                    turno = 1L
                )
            )

        viewModel.cargarRazas()
        runCurrent()

        // When
        viewModel.guardarCita(cita)

        assertEquals(true, viewModel.guardando.value)

        runCurrent()

        // Then
        assertEquals(true, viewModel.citaGuardada.value)
        assertEquals(false, viewModel.guardando.value)
        assertNull(viewModel.errorNuevaCita.value)

        verify(razaRepository).obtenerImagenRaza("labrador")
        verify(citaRepository).insertarCita(citaConImagen)
    }
    @Test
    fun cargarRazasConErrorPublicaMensaje() = runTest {
        // Given
        val mensaje = "No se pudieron cargar las razas"

        `when`(
            application.getString(R.string.error_cargar_razas)
        ).thenReturn(mensaje)

        `when`(razaRepository.obtenerRazas())
            .thenThrow(IllegalStateException("Fallo de API"))

        // When
        viewModel.cargarRazas()
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)

        verifyNoInteractions(citaRepository)
    }

    @Test
    fun guardarCitaSinCatalogoEsRechazado() = runTest {
        // Given
        val mensaje = "Catálogo no disponible"

        `when`(
            application.getString(R.string.error_catalogo_no_disponible)
        ).thenReturn(mensaje)

        // When
        viewModel.guardarCita(citaValida())
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun guardarCitaConRazaInvalidaEsRechazado() = runTest {
        // Given
        val mensaje = "Selecciona una raza válida"

        `when`(
            application.getString(R.string.error_raza_invalida)
        ).thenReturn(mensaje)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        viewModel.cargarRazas()
        runCurrent()

        val cita = citaValida().copy(raza = "raza inventada")

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
    }

    @Test
    fun guardarCitaConErrorDeImagenNoAlmacena() = runTest {
        // Given
        val mensaje = "No se pudo obtener la imagen"

        `when`(
            application.getString(R.string.error_obtener_imagen)
        ).thenReturn(mensaje)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenThrow(IllegalStateException("Fallo de imagen"))

        viewModel.cargarRazas()
        runCurrent()

        // When
        viewModel.guardarCita(citaValida())
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
    }

    @Test
    fun guardarCitaConImagenVaciaNoAlmacena() = runTest {
        // Given
        val mensaje = "No se pudo obtener la imagen"

        `when`(
            application.getString(R.string.error_obtener_imagen)
        ).thenReturn(mensaje)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenReturn("")

        viewModel.cargarRazas()
        runCurrent()

        // When
        viewModel.guardarCita(citaValida())
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
    }

    @Test
    fun guardarCitaConErrorDeRepositorioPublicaMensaje() = runTest {
        // Given
        val mensaje = "No se pudo guardar la cita"
        val imagen = "https://example.com/labrador.jpg"

        val cita = citaValida()
        val citaConImagen = cita.copy(imagenUrl = imagen)

        `when`(
            application.getString(R.string.error_guardar_cita)
        ).thenReturn(mensaje)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenReturn(imagen)

        `when`(citaRepository.insertarCita(citaConImagen))
            .thenThrow(IllegalStateException("Fallo de Firestore"))

        viewModel.cargarRazas()
        runCurrent()

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(false, viewModel.citaGuardada.value)

        verify(citaRepository).insertarCita(citaConImagen)
    }

    @Test
    fun guardarCitaEnCursoNoDuplicaElRegistro() = runTest {
        // Given
        val cita = citaValida()
        val imagen = "https://example.com/labrador.jpg"
        val citaConImagen = cita.copy(imagenUrl = imagen)

        `when`(razaRepository.obtenerRazas())
            .thenReturn(listOf("labrador"))

        `when`(razaRepository.obtenerImagenRaza("labrador"))
            .thenReturn(imagen)

        `when`(citaRepository.insertarCita(citaConImagen))
            .thenReturn(
                citaConImagen.copy(
                    id = "cita-prueba",
                    turno = 1L
                )
            )

        viewModel.cargarRazas()
        runCurrent()

        // When
        viewModel.guardarCita(cita)
        viewModel.guardarCita(cita)

        runCurrent()

        // Then
        verify(citaRepository).insertarCita(citaConImagen)
        verify(razaRepository).obtenerImagenRaza("labrador")

        assertEquals(true, viewModel.citaGuardada.value)
        assertEquals(false, viewModel.guardando.value)
    }

    @Test
    fun guardarCitaConNombreMascotaMayorA15EsRechazado() = runTest {
        // Given
        val mensaje = "Revisa los campos"

        `when`(
            application.getString(R.string.error_campos_nueva_cita)
        ).thenReturn(mensaje)

        val cita = citaValida().copy(
            nombreMascota = "A".repeat(16)
        )

        // When
        viewModel.guardarCita(cita)
        runCurrent()

        // Then
        assertEquals(mensaje, viewModel.errorNuevaCita.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun guardarCitaConPropietarioInvalidoEsRechazado() = runTest {
        // Given
        val mensaje = "Revisa los campos"

        `when`(
            application.getString(R.string.error_campos_nueva_cita)
        ).thenReturn(mensaje)

        val propietariosInvalidos = listOf(
            "",
            "   ",
            "A".repeat(31)
        )

        // When y Then
        propietariosInvalidos.forEach { propietario ->
            val cita = citaValida().copy(
                nombrePropietario = propietario
            )

            viewModel.guardarCita(cita)
            runCurrent()

            assertEquals(mensaje, viewModel.errorNuevaCita.value)
            assertEquals(false, viewModel.guardando.value)

            viewModel.consumirErrorNuevaCita()
        }

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }
}