package com.example.dogapp.repository

import com.example.dogapp.model.Cita
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// Base compartida HU-2 a HU-5: Hilt entrega los servicios; la UI no accede a Firebase.
class CitaRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) {

    // La sesión fija la ruta; el acceso entre usuarios también debe protegerse con reglas remotas.
    private fun usuarioActual(): DocumentReference {
        val uid = firebaseAuth.currentUser?.uid
            ?: error("No hay un usuario autenticado")

        return firestore.collection("usuarios").document(uid)
    }

    private fun citasDelUsuario(): CollectionReference {
        return usuarioActual().collection("citas")
    }

    private fun convertirCita(documento: DocumentSnapshot): Cita {
        val cita = documento.toObject(Cita::class.java)
            ?: error("No se pudo interpretar la cita")

        check(cita.turno > 0L) {
            "La cita no tiene un turno valido"
        }

        // No se duplica el identificador como campo persistido.
        return cita.copy(id = documento.id)
    }

    // HU-2: lectura puntual y ordenada; exige servidor y propaga errores, no los oculta como vacío.
    // await() suspende sin bloquear el hilo mientras termina la Task de Firebase.
    suspend fun obtenerCitas(): List<Cita> {
        val resultado = citasDelUsuario()
            .orderBy("turno")
            .get(Source.SERVER)
            .await()

        return resultado.documents.map { convertirCita(it) }
    }

    suspend fun obtenerCitaPorId(citaId: String): Cita? {
        require(citaId.isNotBlank())

        val documento = citasDelUsuario()
            .document(citaId)
            .get(Source.SERVER)
            .await()

        return if (documento.exists()) {
            convertirCita(documento)
        } else {
            null
        }
    }

    // Base HU-3: contador y cita se escriben juntos; el bloque puede repetirse por concurrencia.
    suspend fun insertarCita(cita: Cita): Cita {
        val usuario = usuarioActual()
        val nuevaReferencia = usuario.collection("citas").document()
        val contador = usuario.collection("contadores").document("citas")

        return firestore.runTransaction { transaccion ->
            val documentoContador = transaccion.get(contador)

            val ultimoTurno = if (documentoContador.exists()) {
                documentoContador.getLong("ultimoTurno")
                    ?: error("El contador no es valido")
            } else {
                0L
            }

            check(ultimoTurno >= 0L && ultimoTurno < Long.MAX_VALUE)

            val creada = cita.copy(
                id = nuevaReferencia.id,
                turno = ultimoTurno + 1L
            )

            val datos = mapOf(
                "turno" to creada.turno,
                "nombreMascota" to creada.nombreMascota,
                "raza" to creada.raza,
                "nombrePropietario" to creada.nombrePropietario,
                "telefono" to creada.telefono,
                "sintoma" to creada.sintoma,
                "imagenUrl" to creada.imagenUrl
            )

            transaccion.set(nuevaReferencia, datos)
            transaccion.set(
                contador,
                mapOf("ultimoTurno" to creada.turno)
            )

            creada
        }.await()
    }

    // Base HU-5: update exige un documento existente y conserva turno y síntoma.
    suspend fun actualizarCita(cita: Cita) {
        require(cita.id.isNotBlank())

        val cambios = mapOf(
            "nombreMascota" to cita.nombreMascota,
            "raza" to cita.raza,
            "nombrePropietario" to cita.nombrePropietario,
            "telefono" to cita.telefono,
            "imagenUrl" to cita.imagenUrl
        )

        citasDelUsuario()
            .document(cita.id)
            .update(cambios)
            .await()
    }

    // Base HU-4: no modifica el contador; eliminar no renumera las citas restantes.
    suspend fun eliminarCita(citaId: String) {
        require(citaId.isNotBlank())

        citasDelUsuario()
            .document(citaId)
            .delete()
            .await()
    }
}
