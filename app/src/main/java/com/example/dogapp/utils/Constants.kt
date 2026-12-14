package com.example.dogapp.utils

// Compartido HU-3/HU-5: URL base y endpoints de la API de perros.
object Constants {

    const val BASE_URL = "https://dog.ceo/"

    const val END_POINT_RAZAS = "api/breeds/list/all"
    const val END_POINT_IMAGEN_RAZA = "api/breed/{raza}/images/random"
    const val END_POINT_IMAGEN_SUBRAZA = "api/breed/{raza}/{subraza}/images/random"
}