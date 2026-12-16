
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
import org.mockito.Mockito.clearInvocations
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`

// HU-5: pruebas unitarias de edición de citas.
@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelEditarCitaTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    private lateinit var application: Application
    private lateinit var citaRepository: CitaRepository
    private lateinit var razaRepository: RazaRepository
    private lateinit var viewModel: CitaViewModel
    private lateinit var logMock: MockedStatic<Log>

    private val imagenOriginal =
        "https://example.com/labrador.jpg"

    private val imagenNueva =
        "https://example.com/frise.jpg"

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

        configurarMensajes()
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

    // Mensajes simulados para las validaciones.
    private fun configurarMensajes() {
        `when`(
            application.getString(R.string.error_cita_no_disponible)
        ).thenReturn("Cita no disponible")

        `when`(
            application.getString(R.string.error_campos_edicion)
        ).thenReturn("Revisa los campos")

        `when`(
            application.getString(R.string.error_raza_edicion)
        ).thenReturn("Selecciona una raza válida")

        `when`(
            application.getString(R.string.error_obtener_imagen)
        ).thenReturn("No se pudo obtener la imagen")

        `when`(
            application.getString(R.string.error_actualizar_cita)
        ).thenReturn("No se pudo actualizar la cita")
    }

    // Registro original simulado de Firestore.
    private fun citaOriginal(): Cita {
        return Cita(
            id = "cita-prueba-hu5",
            turno = 7L,
            nombreMascota = "Kaisser",
            raza = "labrador",
            nombrePropietario = "Usuario Prueba",
            telefono = "3001234567",
            sintoma = "No come",
            imagenUrl = imagenOriginal
        )
    }

    // Prepara la consulta sin acceder a Firebase ni a Dog API.
    private suspend fun prepararCita(
        cargarCatalogo: Boolean = true
    ) {
        val cita = citaOriginal()

        `when`(
            citaRepository.obtenerCitaPorId(cita.id)
        ).thenReturn(cita)

        viewModel.cargarCitaPorId(cita.id)

        if (cargarCatalogo) {
            `when`(
                razaRepository.obtenerRazas()
            ).thenReturn(
                listOf(
                    "labrador",
                    "frise bichon",
                    "bulldog french"
                )
            )

            viewModel.cargarRazas()
        }
    }

    // Facilita las pruebas de los cuatro campos editables.
    private fun editar(
        nombre: String = "Max",
        raza: String = "labrador",
        propietario: String = "Usuario Editado",
        telefono: String = "3101234567"
    ) {
        viewModel.actualizarCita(
            nombreMascota = nombre,
            raza = raza,
            nombrePropietario = propietario,
            telefono = telefono
        )
    }

    private fun verificarRechazo(mensaje: String) {
        assertEquals(mensaje, viewModel.errorEditarCita.value)
        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)

        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    // PRUEBA 1
    @Test
    fun cargarCitaPorIdPublicaRegistroOriginal() = runTest {
        val cita = citaOriginal()

        `when`(
            citaRepository.obtenerCitaPorId(cita.id)
        ).thenReturn(cita)

        viewModel.cargarCitaPorId(cita.id)
        runCurrent()

        assertEquals(cita, viewModel.citaSeleccionada.value)

        verify(citaRepository).obtenerCitaPorId(cita.id)
        verifyNoInteractions(razaRepository)
    }

    // PRUEBA 2
    @Test
    fun editarSinCitaSeleccionadaEsRechazado() = runTest {
        editar()
        runCurrent()

        verificarRechazo("Cita no disponible")
    }

    // PRUEBA 3
    @Test
    fun editarConNombreVacioEsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(nombre = "   ")
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 4
    @Test
    fun editarConNombreMayorA15EsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(nombre = "A".repeat(16))
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 5
    @Test
    fun editarConPropietarioVacioEsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(propietario = "")
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 6
    @Test
    fun editarConPropietarioMayorA30EsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(propietario = "A".repeat(31))
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 7
    @Test
    fun editarConTelefonoVacioEsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(telefono = "")
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 8
    @Test
    fun editarConTelefonoMayorA10EsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(telefono = "12345678901")
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 9
    @Test
    fun editarConTelefonoNoNumericoEsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(telefono = "ABC123")
        runCurrent()

        verificarRechazo("Revisa los campos")
    }

    // PRUEBA 10
    @Test
    fun editarConRazaInvalidaEsRechazado() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar(raza = "raza inventada")
        runCurrent()

        verificarRechazo("Selecciona una raza válida")
    }

    // PRUEBA 11
    @Test
    fun editarSinCatalogoEsRechazado() = runTest {
        prepararCita(cargarCatalogo = false)
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        editar()
        runCurrent()

        verificarRechazo("Selecciona una raza válida")
    }

    // PRUEBA 12
    @Test
    fun editarSinCambiarRazaConservaImagen() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            nombrePropietario = "Usuario Editado",
            telefono = "3101234567"
        )

        editar()
        runCurrent()

        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertNull(viewModel.errorEditarCita.value)
        assertEquals(esperada, viewModel.citaSeleccionada.value)

        verify(citaRepository).actualizarCita(esperada)
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    // PRUEBA 13
    @Test
    fun editarCambiandoRazaObtieneNuevaImagen() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        `when`(
            razaRepository.obtenerImagenRaza("frise bichon")
        ).thenReturn(imagenNueva)

        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            raza = "frise bichon",
            nombrePropietario = "Usuario Editado",
            telefono = "3101234567",
            imagenUrl = imagenNueva
        )

        editar(raza = "FRISE BICHON")
        runCurrent()

        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(esperada, viewModel.citaSeleccionada.value)
        assertEquals(false, viewModel.guardando.value)
        assertNull(viewModel.errorEditarCita.value)

        verify(razaRepository).obtenerImagenRaza("frise bichon")
        verify(citaRepository).actualizarCita(esperada)
        verifyNoMoreInteractions(citaRepository, razaRepository)
    }

    // PRUEBA 14
    @Test
    fun editarConErrorDeImagenNoActualiza() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        `when`(
            razaRepository.obtenerImagenRaza("frise bichon")
        ).thenThrow(
            IllegalStateException("Fallo de API")
        )

        editar(raza = "frise bichon")
        runCurrent()

        assertEquals(
            "No se pudo obtener la imagen",
            viewModel.errorEditarCita.value
        )

        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(citaOriginal(), viewModel.citaSeleccionada.value)

        verify(razaRepository).obtenerImagenRaza("frise bichon")
        verifyNoInteractions(citaRepository)
    }

    // PRUEBA 15
    @Test
    fun editarConImagenVaciaNoActualiza() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        `when`(
            razaRepository.obtenerImagenRaza("frise bichon")
        ).thenReturn("   ")

        editar(raza = "frise bichon")
        runCurrent()

        assertEquals(
            "No se pudo obtener la imagen",
            viewModel.errorEditarCita.value
        )

        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(citaOriginal(), viewModel.citaSeleccionada.value)

        verify(razaRepository).obtenerImagenRaza("frise bichon")
        verifyNoInteractions(citaRepository)
    }

    // PRUEBA 16
    @Test
    fun editarConErrorDeRepositorioPublicaMensaje() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            nombrePropietario = "Usuario Editado",
            telefono = "3101234567"
        )

        doThrow(
            IllegalStateException("Fallo de Firestore")
        ).`when`(citaRepository).actualizarCita(esperada)

        editar()
        runCurrent()

        assertEquals(
            "No se pudo actualizar la cita",
            viewModel.errorEditarCita.value
        )

        assertEquals(false, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
        assertEquals(citaOriginal(), viewModel.citaSeleccionada.value)

        verify(citaRepository).actualizarCita(esperada)
        verifyNoInteractions(razaRepository)
    }

    // PRUEBA 17
    @Test
    fun editarEnCursoNoDuplicaActualizacion() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        val esperada = citaOriginal().copy(
            nombreMascota = "Max",
            nombrePropietario = "Usuario Editado",
            telefono = "3101234567"
        )

        editar()

        assertEquals(true, viewModel.guardando.value)

        editar()
        runCurrent()

        verify(citaRepository).actualizarCita(esperada)
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)

        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.guardando.value)
    }

    // PRUEBA 18
    @Test
    fun editarConservaIdTurnoYSintoma() = runTest {
        prepararCita()
        runCurrent()

        clearInvocations(citaRepository, razaRepository)

        val original = citaOriginal()

        val esperada = original.copy(
            nombreMascota = "A".repeat(15),
            nombrePropietario = "B".repeat(30),
            telefono = "3101234567"
        )

        editar(
            nombre = "  " + "A".repeat(15) + "  ",
            propietario = "  " + "B".repeat(30) + "  "
        )

        runCurrent()

        val actualizada = viewModel.citaSeleccionada.value

        assertEquals(original.id, actualizada?.id)
        assertEquals(original.turno, actualizada?.turno)
        assertEquals(original.sintoma, actualizada?.sintoma)
        assertEquals(esperada, actualizada)
        assertEquals(true, viewModel.citaActualizada.value)

        verify(citaRepository).actualizarCita(esperada)
        verifyNoMoreInteractions(citaRepository)
    }

    // PRUEBA 19
    @Test
    fun consumirActualizacionRestableceEstado() = runTest {
        prepararCita()
        runCurrent()

        editar()
        runCurrent()

        assertEquals(true, viewModel.citaActualizada.value)

        viewModel.consumirCitaActualizada()

        assertEquals(false, viewModel.citaActualizada.value)
    }

    // PRUEBA 20
    @Test
    fun consumirErrorEditarCitaLimpiaMensaje() = runTest {
        editar()
        runCurrent()

        assertEquals(
            "Cita no disponible",
            viewModel.errorEditarCita.value
        )

        viewModel.consumirErrorEditarCita()

        assertNull(viewModel.errorEditarCita.value)
    }
}
