package com.poli.snakepoli

data class Punto(val x: Int, val y: Int)

enum class Direccion {
    ARRIBA, ABAJO, IZQUIERDA, DERECHA
}

fun Punto.mover(d: Direccion): Punto = when (d) {
    Direccion.ARRIBA -> Punto(x, y - 1)
    Direccion.ABAJO -> Punto(x, y + 1)
    Direccion.IZQUIERDA -> Punto(x - 1, y)
    Direccion.DERECHA -> Punto(x + 1, y)
}