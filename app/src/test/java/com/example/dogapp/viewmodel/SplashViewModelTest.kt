package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun noAbreLoginAntesDeCincoSegundos() = runTest {
        // Given: un ViewModel recién creado.
        val viewModel = SplashViewModel()
        assertEquals(false, viewModel.abrirLogin.value)

        // When: comienza la corrutina y transcurren 4.999 segundos virtuales.
        runCurrent()
        advanceTimeBy(4_999)
        runCurrent()

        // Then: todavía no solicita abrir Login.
        assertEquals(false, viewModel.abrirLogin.value)

        // Completa el temporizador para no dejar trabajo pendiente.
        advanceTimeBy(1)
        runCurrent()
    }

    @Test
    fun abreLoginAlCompletarCincoSegundos() = runTest {
        val viewModel = SplashViewModel()

        runCurrent()
        advanceTimeBy(5_000)
        runCurrent()

        assertEquals(true, viewModel.abrirLogin.value)
    }

    @Test
    fun consumirAperturaLimpiaLaSenal() = runTest {
        val viewModel = SplashViewModel()

        runCurrent()
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(true, viewModel.abrirLogin.value)

        viewModel.consumirAperturaLogin()

        assertEquals(false, viewModel.abrirLogin.value)

        // Consumir la señal no inicia otro temporizador.
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(false, viewModel.abrirLogin.value)
    }
}