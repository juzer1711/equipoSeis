package com.example.dogapp.di

import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Infraestructura compartida: proporciona el servicio externo que usa HU-1.
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        // Hilt reutiliza esta instancia durante la vida de su componente de aplicación.
        return FirebaseAuth.getInstance()
    }
}
