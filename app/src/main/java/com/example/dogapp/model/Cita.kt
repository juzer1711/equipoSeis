package com.example.dogapp.model

// Compartido HU-2 a HU-5: valores predeterminados para deserializar documentos de Firestore.
// id se recupera del documento; turno es el consecutivo visible, no la posición de la tarjeta.
data class Cita(
    val id: String = "",
    val turno: Long = 0L,
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
)
