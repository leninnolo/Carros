package com.example.carros

data class Carro(
    val id: Int,
    val marca: String,
    val modelo: String,
    val anio: String,
    val descripcion: String,
    val visible: Int = 1
)
