package com.poli.snakepoli

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val PUNTOS_POR_COMIDA = 10

private fun Direccion.opuesta(): Direccion = when (this) {
    Direccion.ARRIBA -> Direccion.ABAJO
    Direccion.ABAJO -> Direccion.ARRIBA
    Direccion.IZQUIERDA -> Direccion.DERECHA
    Direccion.DERECHA -> Direccion.IZQUIERDA
}

class JuegoSnake(
    private val tamanoTablero: Int = TAMANO_TABLERO
) {
    // internal set: las pruebas unitarias pueden armar escenarios (cuerpo, direccion, comida)
    var cuerpo by mutableStateOf(cuerpoInicial())
        internal set

    var direccion by mutableStateOf(Direccion.DERECHA)
        internal set

    // null solo si la serpiente ocupa todo el tablero
    var comida by mutableStateOf<Punto?>(generarComida(cuerpo))
        internal set

    var puntaje by mutableIntStateOf(0)
        private set

    var record by mutableIntStateOf(0)
        private set

    var terminado by mutableStateOf(false)
        private set

    // Baja de 220 ms hasta un minimo de 95 ms conforme aumenta el puntaje
    val intervaloTurnoMs: Long
        get() = (220L - (puntaje / PUNTOS_POR_COMIDA) * 10L).coerceAtLeast(95L)

    fun cambiarDireccion(nuevaDireccion: Direccion) {
        if (terminado) return
        if (nuevaDireccion != direccion.opuesta()) {
            direccion = nuevaDireccion
        }
    }

    fun avanzarTurno() {
        if (terminado) return

        val siguienteCabeza = cuerpo.first().mover(direccion)

        if (fueraDelTablero(siguienteCabeza)) {
            terminado = true
            return
        }

        val comeComida = siguienteCabeza == comida
        // Si no come, la cola se mueve y esa celda queda libre (version precisa de la diapositiva 25)
        val cuerpoSinCabeza = if (comeComida) cuerpo else cuerpo.dropLast(1)

        if (siguienteCabeza in cuerpoSinCabeza) {
            terminado = true
            return
        }

        val nuevoCuerpo = listOf(siguienteCabeza) + cuerpoSinCabeza
        cuerpo = nuevoCuerpo

        if (comeComida) {
            puntaje += PUNTOS_POR_COMIDA
            record = maxOf(record, puntaje)
            comida = generarComida(nuevoCuerpo)
            if (comida == null) terminado = true // tablero lleno: partida ganada
        }
    }

    fun reiniciar() {
        val inicial = cuerpoInicial()
        cuerpo = inicial
        direccion = Direccion.DERECHA
        comida = generarComida(inicial)
        puntaje = 0
        terminado = false
    }

    private fun cuerpoInicial(): List<Punto> {
        val centro = tamanoTablero / 2
        return listOf(
            Punto(centro, centro),
            Punto(centro - 1, centro),
            Punto(centro - 2, centro)
        )
    }

    private fun fueraDelTablero(p: Punto): Boolean =
        p.x !in 0 until tamanoTablero || p.y !in 0 until tamanoTablero

    private fun generarComida(ocupadas: List<Punto>): Punto? =
        (0 until tamanoTablero)
            .flatMap { y -> (0 until tamanoTablero).map { x -> Punto(x, y) } }
            .filter { it !in ocupadas }
            .randomOrNull()
}