package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.R
import com.example.dogapp.repository.LoginRepository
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

// HU-1: prueba el ViewModel real con Repository simulado; no verifica Firebase ni navegación.
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    private lateinit var repository: LoginRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun preparar() {
        // Controla viewModelScope y crea colaboradores nuevos para cada caso.
        Dispatchers.setMain(dispatcher)

        repository = mock(LoginRepository::class.java)
        viewModel = LoginViewModel(repository)
    }

    @After
    fun limpiar() {
        // Evita que la sustitución de Main afecte otras clases de pruebas.
        Dispatchers.resetMain()
    }

    @Test
    fun loginExitosoPublicaIngresoYFinalizaLaOperacion() = runTest {
        // Given: datos de prueba y un Repository simulado que no lanza errores.
        val email = "prueba@example.com"
        val password = "123456"

        assertEquals(false, viewModel.autenticado.value)

        // When: solicitamos iniciar sesión.
        viewModel.iniciarSesion(email, password)

        // La petición quedó iniciada, pero la corrutina aún no se ejecuta.
        assertEquals(true, viewModel.autenticando.value)
        assertEquals(false, viewModel.autenticado.value)

        runCurrent()

        // Then: publica éxito, termina la operación y no publica error.
        assertEquals(true, viewModel.autenticado.value)
        assertEquals(false, viewModel.autenticando.value)
        assertNull(viewModel.error.value)

        // Comprueba que delegó exactamente estos datos al Repository.
        verify(repository).iniciarSesion(email, password)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun loginFallidoPublicaErrorYNoPermiteIngreso() = runTest {
        // Given: el Repository simulado falla al intentar autenticar.
        val email = "prueba@example.com"
        val password = "123456"

        `when`(repository.iniciarSesion(email, password))
            .thenThrow(IllegalStateException("Fallo simulado de autenticación"))

        // When: el ViewModel intenta iniciar sesión.
        viewModel.iniciarSesion(email, password)

        assertEquals(true, viewModel.autenticando.value)

        runCurrent()

        // Then: publica el mensaje correcto, sin publicar éxito.
        assertEquals(R.string.login_incorrecto, viewModel.error.value)
        assertEquals(false, viewModel.autenticado.value)
        assertEquals(false, viewModel.autenticando.value)

        verify(repository).iniciarSesion(email, password)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun registroExitosoPublicaIngresoYFinalizaLaOperacion() = runTest {
        // Given: datos de prueba y un Repository simulado que termina sin errores.
        val email = "nuevo@example.com"
        val password = "123456"

        // When: solicitamos registrar al usuario.
        viewModel.registrarUsuario(email, password)

        assertEquals(true, viewModel.autenticando.value)
        assertEquals(false, viewModel.autenticado.value)

        runCurrent()

        // Then: publica éxito únicamente después de ejecutar la operación.
        assertEquals(true, viewModel.autenticado.value)
        assertEquals(false, viewModel.autenticando.value)
        assertNull(viewModel.error.value)

        verify(repository).registrarUsuario(email, password)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun registroFallidoPublicaErrorYNoPermiteIngreso() = runTest {
        // Given: el Repository simulado falla al registrar.
        val email = "existente@example.com"
        val password = "123456"

        `when`(repository.registrarUsuario(email, password))
            .thenThrow(IllegalStateException("Fallo simulado de registro"))

        // When: solicitamos registrar al usuario.
        viewModel.registrarUsuario(email, password)

        assertEquals(true, viewModel.autenticando.value)

        runCurrent()

        // Then: informa el error, sin publicar éxito, y permite otro intento.
        assertEquals(R.string.registro_error, viewModel.error.value)
        assertEquals(false, viewModel.autenticado.value)
        assertEquals(false, viewModel.autenticando.value)

        verify(repository).registrarUsuario(email, password)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun loginConCamposVaciosNoLlamaAlRepository() = runTest {
        val casos = listOf(
            "" to "123456",
            "prueba@example.com" to "",
            "" to "",
            "   " to "123456"
        )

        for ((email, password) in casos) {
            viewModel.iniciarSesion(email, password)
            runCurrent()

            assertEquals(false, viewModel.autenticando.value)
            assertEquals(false, viewModel.autenticado.value)
            assertNull(viewModel.error.value)
        }

        verifyNoInteractions(repository)
    }

    @Test
    fun registroConCamposVaciosNoLlamaAlRepository() = runTest {
        val casos = listOf(
            "" to "123456",
            "prueba@example.com" to "",
            "" to "",
            "prueba@example.com" to "   "
        )

        for ((email, password) in casos) {
            viewModel.registrarUsuario(email, password)
            runCurrent()

            assertEquals(false, viewModel.autenticando.value)
            assertEquals(false, viewModel.autenticado.value)
            assertNull(viewModel.error.value)
        }

        verifyNoInteractions(repository)
    }

    @Test
    fun loginEnCursoBloqueaNuevasSolicitudes() = runTest {
        val email = "prueba@example.com"
        val password = "123456"

        // La primera solicitud activa autenticando inmediatamente.
        viewModel.iniciarSesion(email, password)
        assertEquals(true, viewModel.autenticando.value)

        // Intentamos repetir login y registrar antes de que termine.
        viewModel.iniciarSesion(email, password)
        viewModel.registrarUsuario(email, password)

        runCurrent()

        // Solo debe haberse ejecutado el primer login.
        verify(repository).iniciarSesion(email, password)
        verifyNoMoreInteractions(repository)

        assertEquals(false, viewModel.autenticando.value)
    }

    @Test
    fun registroEnCursoBloqueaNuevasSolicitudes() = runTest {
        val email = "nuevo@example.com"
        val password = "123456"

        viewModel.registrarUsuario(email, password)
        assertEquals(true, viewModel.autenticando.value)

        viewModel.registrarUsuario(email, password)
        viewModel.iniciarSesion(email, password)

        runCurrent()

        // Solo debe haberse ejecutado el primer registro.
        verify(repository).registrarUsuario(email, password)
        verifyNoMoreInteractions(repository)

        assertEquals(false, viewModel.autenticando.value)
    }
}
