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

// HU-4: pruebas unitarias de consulta de detalle y eliminación de citas.
@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelDetalleTest {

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

    private fun citaEjemplo(): Cita {
        return Cita(
            id = "cita-123",
            turno = 3L,
            nombreMascota = "Cory",
            raza = "pitbull",
            nombrePropietario = "Walter",
            telefono = "3045675518",
            sintoma = "Tiene garrapatas",
            imagenUrl = "https://example.com/pitbull.jpg"
        )
    }

    @Test
    fun cargarCitaPorIdPublicaCitaSeleccionada() = runTest {
        val cita = citaEjemplo()
        `when`(citaRepository.obtenerCitaPorId("cita-123"))
            .thenReturn(cita)

        viewModel.cargarCitaPorId("cita-123")
        runCurrent()

        assertEquals(cita, viewModel.citaSeleccionada.value)
        assertNull(viewModel.errorDetalle.value)
        verify(citaRepository).obtenerCitaPorId("cita-123")
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitaPorIdInexistentePublicaMensaje() = runTest {
        val mensaje = "Cita no disponible"

        `when`(application.getString(R.string.error_cita_no_disponible))
            .thenReturn(mensaje)

        `when`(citaRepository.obtenerCitaPorId("inexistente"))
            .thenReturn(null)

        viewModel.cargarCitaPorId("inexistente")
        runCurrent()

        assertNull(viewModel.citaSeleccionada.value)
        assertEquals(mensaje, viewModel.errorDetalle.value)
        verify(citaRepository).obtenerCitaPorId("inexistente")
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitaPorIdEnBlancoPublicaMensajeSinConsultar() = runTest {
        val mensaje = "Cita no disponible"

        `when`(application.getString(R.string.error_cita_no_disponible))
            .thenReturn(mensaje)

        viewModel.cargarCitaPorId("  ")
        runCurrent()

        assertNull(viewModel.citaSeleccionada.value)
        assertEquals(mensaje, viewModel.errorDetalle.value)
        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitaPorIdConErrorPublicaMensaje() = runTest {
        val mensaje = "No se pudo cargar el detalle de la cita."
        `when`(application.getString(R.string.error_cargar_detalle))
            .thenReturn(mensaje)
        `when`(citaRepository.obtenerCitaPorId("cita-123"))
            .thenThrow(IllegalStateException("Error simulado de Firestore"))

        viewModel.cargarCitaPorId("cita-123")
        runCurrent()

        assertNull(viewModel.citaSeleccionada.value)
        assertEquals(mensaje, viewModel.errorDetalle.value)
        verify(citaRepository).obtenerCitaPorId("cita-123")
    }

    @Test
    fun eliminarCitaExitosaPublicaConfirmacion() = runTest {
        viewModel.eliminarCita("cita-123")
        runCurrent()

        assertEquals(true, viewModel.citaEliminada.value)
        assertNull(viewModel.errorDetalle.value)
        verify(citaRepository).eliminarCita("cita-123")
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun eliminarCitaConIdEnBlancoNoLlamaAlRepository() = runTest {
        viewModel.eliminarCita("  ")
        runCurrent()

        assertEquals(false, viewModel.citaEliminada.value)
        verifyNoInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun eliminarCitaConErrorPublicaFalloYMensaje() = runTest {
        val mensaje = "No se pudo eliminar la cita. Intenta nuevamente."
        `when`(application.getString(R.string.error_eliminar_cita))
            .thenReturn(mensaje)
        `when`(citaRepository.eliminarCita("cita-123"))
            .thenThrow(IllegalStateException("Fallo al eliminar"))

        viewModel.eliminarCita("cita-123")
        runCurrent()

        assertEquals(false, viewModel.citaEliminada.value)
        assertEquals(mensaje, viewModel.errorDetalle.value)
        verify(citaRepository).eliminarCita("cita-123")
    }

    @Test
    fun consumirEstadosDeDetalleLimpiaLosValores() = runTest {
        val cita = citaEjemplo()
        `when`(citaRepository.obtenerCitaPorId("cita-123"))
            .thenReturn(cita)

        viewModel.cargarCitaPorId("cita-123")
        viewModel.eliminarCita("cita-123")
        runCurrent()

        assertEquals(cita, viewModel.citaSeleccionada.value)
        assertEquals(true, viewModel.citaEliminada.value)

        viewModel.consumirCitaSeleccionada()
        viewModel.consumirCitaEliminada()
        viewModel.consumirErrorDetalle()

        assertNull(viewModel.citaSeleccionada.value)
        assertEquals(false, viewModel.citaEliminada.value)
        assertNull(viewModel.errorDetalle.value)
    }
}