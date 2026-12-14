package com.example.dogapp.viewmodel

import android.app.Application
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
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`

// HU-2: cuatro escenarios de cargarCitas; Repository simulado, sin Firestore ni Android real.
@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelHomeTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    private lateinit var application: Application
    private lateinit var citaRepository: CitaRepository
    private lateinit var razaRepository: RazaRepository
    private lateinit var viewModel: CitaViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)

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
        Dispatchers.resetMain()
    }

    @Test
    fun cargarCitasPublicaListaYFinalizaLaCarga() = runTest {
        // Given: el Repository devuelve una cita conocida.
        val citasEsperadas = listOf(
            Cita(
                id = "cita-prueba",
                turno = 1L,
                nombreMascota = "Firulais",
                sintoma = "No come"
            )
        )

        `when`(citaRepository.obtenerCitas())
            .thenReturn(citasEsperadas)

        // When: Home solicita cargar las citas.
        viewModel.cargarCitas()

        assertEquals(true, viewModel.cargandoCitas.value)
        assertNull(viewModel.citas.value)

        runCurrent()

        // Then: publica los datos y termina la carga sin error.
        assertEquals(citasEsperadas, viewModel.citas.value)
        assertEquals(false, viewModel.cargandoCitas.value)
        assertNull(viewModel.errorCitas.value)

        verify(citaRepository).obtenerCitas()
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitasSinRegistrosPublicaListaVacia() = runTest {
        // Given: la consulta termina correctamente, pero no tiene registros.
        `when`(citaRepository.obtenerCitas())
            .thenReturn(emptyList())

        // When
        viewModel.cargarCitas()
        runCurrent()

        // Then: vacío no equivale a error.
        assertEquals(emptyList<Cita>(), viewModel.citas.value)
        assertEquals(false, viewModel.cargandoCitas.value)
        assertNull(viewModel.errorCitas.value)

        verify(citaRepository).obtenerCitas()
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitasConErrorPublicaMensajeYFinalizaLaCarga() = runTest {
        // Given: simulamos el recurso de texto y un fallo del Repository.
        val mensajeEsperado = "No se pudieron cargar las citas. Intenta nuevamente."

        `when`(application.getString(R.string.error_cargar_citas))
            .thenReturn(mensajeEsperado)

        `when`(citaRepository.obtenerCitas())
            .thenThrow(IllegalStateException("Fallo simulado de consulta"))

        // When
        viewModel.cargarCitas()
        assertEquals(true, viewModel.cargandoCitas.value)

        runCurrent()

        // Then: informa el fallo, sin inventar una lista vacía.
        assertEquals(mensajeEsperado, viewModel.errorCitas.value)
        assertEquals(false, viewModel.cargandoCitas.value)
        assertNull(viewModel.citas.value)

        verify(citaRepository).obtenerCitas()
        verifyNoMoreInteractions(citaRepository)
        verifyNoInteractions(razaRepository)
    }

    @Test
    fun cargarCitasEnCursoNoDuplicaLaConsulta() = runTest {
        // Given
        `when`(citaRepository.obtenerCitas())
            .thenReturn(emptyList())

        // When: solicitamos dos cargas antes de ejecutar la primera corrutina.
        viewModel.cargarCitas()
        assertEquals(true, viewModel.cargandoCitas.value)

        viewModel.cargarCitas()

        runCurrent()

        // Then: solo se consulta una vez.
        verify(citaRepository).obtenerCitas()
        verifyNoMoreInteractions(citaRepository)

        assertEquals(false, viewModel.cargandoCitas.value)
        assertNull(viewModel.errorCitas.value)
    }
}
