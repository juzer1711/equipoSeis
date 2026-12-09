package com.example.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// HU-1: acceso a Firebase; Hilt entrega el servicio sin crearlo en cada pantalla.
class LoginRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    // await() espera el resultado sin bloquear el hilo; los fallos llegan al ViewModel.
    suspend fun iniciarSesion(email: String, password: String) {
        firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()
    }

    // Registrar también autentica al usuario; solo retornamos al completar Firebase.
    suspend fun registrarUsuario(email: String, password: String) {
        firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .await()
    }
}
