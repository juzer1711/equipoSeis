package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// HU-0.1: controla la espera; el Fragment se encarga de navegar.
class SplashViewModel : ViewModel() {

    private val _abrirLogin = MutableLiveData(false)
    val abrirLogin: LiveData<Boolean> = _abrirLogin

    init {
        viewModelScope.launch {
            // Suspende la corrutina sin bloquear la animación ni la interfaz.
            delay(5_000L)
            _abrirLogin.value = true
        }
    }

    fun consumirAperturaLogin() {
        _abrirLogin.value = false
    }
}