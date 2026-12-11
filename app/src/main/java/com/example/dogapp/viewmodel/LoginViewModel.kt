package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.R
import com.example.dogapp.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log

// HU-1: coordina login y registro; publica progreso, éxito y errores sin retener vistas.
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    // Solo el ViewModel modifica los estados; la vista observa LiveData de solo lectura.
    private val _autenticando = MutableLiveData(false)
    val autenticando: LiveData<Boolean> = _autenticando

    private val _autenticado = MutableLiveData(false)
    val autenticado: LiveData<Boolean> = _autenticado

    // Identificador del mensaje que el Fragment mostrará.
    private val _error = MutableLiveData<Int?>(null)
    val error: LiveData<Int?> = _error

    fun iniciarSesion(email: String, password: String) {
        // Protege la operación aunque se invoque sin pasar por el botón del formulario.
        if (_autenticando.value == true) return
        if (email.isBlank() || password.isBlank()) return

        _autenticando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                loginRepository.iniciarSesion(email, password)
                _autenticado.value = true
            } catch (e: CancellationException) {
                // Cancelar la corrutina no equivale a credenciales incorrectas.
                throw e
            } catch (e: Exception) {
                Log.e("DogAppAuth", "Fallo al iniciar sesion", e)
                _error.value = R.string.login_incorrecto
            } finally {
                _autenticando.value = false
            }
        }
    }

    fun registrarUsuario(email: String, password: String) {
        if (_autenticando.value == true) return
        if (email.isBlank() || password.isBlank()) return

        _autenticando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                loginRepository.registrarUsuario(email, password)
                _autenticado.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DogAppAuth", "Fallo al registrar usuario", e)
                _error.value = R.string.registro_error
            } finally {
                _autenticando.value = false
            }
        }
    }

    fun consumirError() {
        _error.value = null
    }

    // Limpia la señal atendida para no repetir la navegación al recrear la vista.
    fun consumirIngreso() {
        _autenticado.value = false
    }
}
