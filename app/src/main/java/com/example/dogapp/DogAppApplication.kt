package com.example.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Infraestructura compartida: inicializa el componente de dependencias de Hilt.
@HiltAndroidApp
class DogAppApplication : Application()
