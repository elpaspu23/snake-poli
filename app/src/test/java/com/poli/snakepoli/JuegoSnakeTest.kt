package com.poli.snakepoli

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JuegoSnakeTest {

    @Test
    fun inicia_con_tres_celdas_y_partida_activa() {
        val juego = JuegoSnake()
        assertEquals(3, juego.cuerpo.size)
        assertEquals(Punto(10, 10), juego.cuerpo.first())
        assertEquals(Direccion.DERECHA, juego.direccion)
        assertEquals(0, juego.puntaje)
        assertFalse(juego.terminado)
    }

    @Test
    fun avanzar_sin_comida_mueve_la_cabeza_y_conserva_el_largo() {
        val juego = JuegoSnake()
        juego.comida = Punto(0, 0)
        juego.avanzarTurno()
        assertEquals(Punto(11, 10), juego.cuerpo.first())
        assertEquals(3, juego.cuerpo.size)
    }

    @Test
    fun comer_suma_puntos_crece_y_genera_nueva_comida_libre() {
        val juego = JuegoSnake()
        juego.comida = Punto(11, 10)
        juego.avanzarTurno()
        assertEquals(PUNTOS_POR_COMIDA, juego.puntaje)
        assertEquals(4, juego.cuerpo.size)
        val nueva = juego.comida
        assertNotNull(nueva)
        assertFalse(nueva in juego.cuerpo)
    }

    @Test
    fun la_comida_nunca_aparece_sobre_la_serpiente() {
        val juego = JuegoSnake()
        repeat(100) {
            juego.reiniciar()
            assertFalse(juego.comida in juego.cuerpo)
        }
    }

    @Test
    fun subir_20_veces_choca_con_el_muro_superior() {
        val juego = JuegoSnake()
        juego.comida = Punto(0, 19)
        juego.cambiarDireccion(Direccion.ARRIBA)
        repeat(20) { juego.avanzarTurno() }
        assertTrue(juego.terminado)
        assertEquals(Punto(10, 0), juego.cuerpo.first())
    }

    @Test
    fun choque_con_muro_izquierdo() {
        val juego = JuegoSnake()
        juego.cuerpo = listOf(Punto(0, 5), Punto(1, 5), Punto(2, 5))
        juego.direccion = Direccion.IZQUIERDA
        juego.avanzarTurno()
        assertTrue(juego.terminado)
    }

    @Test
    fun choque_con_el_propio_cuerpo() {
        val juego = JuegoSnake()
        juego.cuerpo = listOf(Punto(5, 5), Punto(5, 6), Punto(4, 6), Punto(4, 5), Punto(4, 4))
        juego.direccion = Direccion.IZQUIERDA // la cabeza va a (4,5), que es cuerpo
        juego.comida = Punto(0, 0)
        juego.avanzarTurno()
        assertTrue(juego.terminado)
    }

    @Test
    fun entrar_en_la_celda_de_la_cola_es_valido_si_no_crece() {
        val juego = JuegoSnake()
        juego.cuerpo = listOf(Punto(5, 5), Punto(6, 5), Punto(6, 6), Punto(5, 6))
        juego.direccion = Direccion.ABAJO // la cabeza va a (5,6), donde esta la cola
        juego.comida = Punto(0, 0)
        juego.avanzarTurno()
        assertFalse(juego.terminado)
    }

    @Test
    fun no_permite_giros_de_180_grados() {
        val juego = JuegoSnake()
        juego.cambiarDireccion(Direccion.IZQUIERDA)
        assertEquals(Direccion.DERECHA, juego.direccion)
        juego.cambiarDireccion(Direccion.ARRIBA)
        assertEquals(Direccion.ARRIBA, juego.direccion)
    }

    @Test
    fun reiniciar_restaura_el_estado_pero_conserva_el_record() {
        val juego = JuegoSnake()
        juego.comida = Punto(11, 10)
        juego.avanzarTurno()
        juego.reiniciar()
        assertEquals(0, juego.puntaje)
        assertEquals(PUNTOS_POR_COMIDA, juego.record)
        assertEquals(3, juego.cuerpo.size)
        assertEquals(Direccion.DERECHA, juego.direccion)
        assertFalse(juego.terminado)
    }

    @Test
    fun punto_mover_y_igualdad_por_valor() {
        assertEquals(Punto(11, 10), Punto(10, 10).mover(Direccion.DERECHA))
        assertEquals(Punto(10, 9), Punto(10, 10).mover(Direccion.ARRIBA))
        assertEquals(Punto(3, 4), Punto(3, 4))
    }
}