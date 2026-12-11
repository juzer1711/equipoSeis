package com.example.dogapp.model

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