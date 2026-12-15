
package com.example.dogapp.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.example.dogapp.webservice.DogApiService

// HU-3/HU-5: consulta y transforma respuestas remotas; no conoce vistas ni navegación.
class RazaRepository @Inject constructor(
    private val api: DogApiService
) {

    suspend fun obtenerRazas(): List<String> {
        return withContext(Dispatchers.IO) {
            val respuesta = api.obtenerRazas()

            if (respuesta.status != "success") {
                throw IllegalStateException(
                    "No se pudieron obtener las razas"
                )
            }

            // Convierte el mapa remoto en opciones del autocompletado: raza o raza subraza.
            respuesta.message.flatMap { (raza, subrazas) ->
                if (subrazas.isEmpty()) {
                    listOf(raza)
                } else {
                    subrazas.map { subraza ->
                        "$raza $subraza"
                    }
                }
            }.sorted()
        }
    }

    suspend fun obtenerImagenRaza(
        razaSeleccionada: String
    ): String {
        return withContext(Dispatchers.IO) {
            val partesRaza = razaSeleccionada
                .trim()
                .lowercase()
                .split(" ")
                .filter { it.isNotBlank() }

            // Selecciona el endpoint de raza o subraza según la opción del catálogo.
            val respuesta = when (partesRaza.size) {
                1 -> api.obtenerImagenRaza(
                    partesRaza[0]
                )

                2 -> api.obtenerImagenSubraza(
                    partesRaza[0],
                    partesRaza[1]
                )

                else -> throw IllegalArgumentException(
                    "La raza seleccionada no es válida"
                )
            }

            if (respuesta.status == "success") {
                respuesta.message
            } else {
                throw IllegalStateException(
                    "No se pudo obtener la imagen de la raza"
                )
            }
        }
    }
}
