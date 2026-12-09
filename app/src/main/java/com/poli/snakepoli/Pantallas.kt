package com.poli.snakepoli

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class Pantalla { INICIO, JUEGO, FIN }

private val ColorFondo = Color(0xFF121212)
private val ColorVerde = Color(0xFF4CAF50)

@Composable
fun AppSnake() {
    // El juego vive aqui para que el puntaje y el record pasen de una pantalla a otra
    val juego = remember { JuegoSnake() }
    var pantalla by remember { mutableStateOf(Pantalla.INICIO) }
    var modoRgb by remember { mutableStateOf(true) }

    when (pantalla) {
        Pantalla.INICIO -> PantallaInicio(
            record = juego.record,
            alJugar = {
                juego.reiniciar()
                pantalla = Pantalla.JUEGO
            }
        )

        Pantalla.JUEGO -> PantallaJuego(
            juego = juego,
            modoRgb = modoRgb,
            alCambiarRgb = { modoRgb = !modoRgb },
            alTerminar = { pantalla = Pantalla.FIN }
        )

        Pantalla.FIN -> PantallaFin(
            puntaje = juego.puntaje,
            record = juego.record,
            alReiniciar = {
                juego.reiniciar()
                pantalla = Pantalla.JUEGO
            },
            alInicio = { pantalla = Pantalla.INICIO }
        )
    }
}

@Composable
fun PantallaInicio(record: Int, alJugar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorFondo)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SNAKE-POLI",
            color = ColorVerde,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Desliza sobre el tablero o usa los botones",
            color = Color.White,
            fontSize = 14.sp
        )
        if (record > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Récord: $record", color = Color(0xFFFFD54F), fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = alJugar, modifier = Modifier.size(width = 200.dp, height = 52.dp)) {
            Text("Jugar", fontSize = 18.sp)
        }
    }
}

@Composable
fun PantallaJuego(
    juego: JuegoSnake,
    modoRgb: Boolean,
    alCambiarRgb: () -> Unit,
    alTerminar: () -> Unit
) {
    var giroBloqueadoEnTurno by remember { mutableStateOf(false) }
    var faseRgb by remember { mutableFloatStateOf(0f) }

    // Ciclo del juego: un turno cada intervaloTurnoMs
    LaunchedEffect(juego.terminado, juego.intervaloTurnoMs) {
        while (!juego.terminado) {
            delay(juego.intervaloTurnoMs)
            juego.avanzarTurno()
            giroBloqueadoEnTurno = false
            faseRgb = (faseRgb + 18f) % 360f
        }
    }

    // Al chocar, se deja ver el tablero un momento y se pasa a la pantalla FIN
    LaunchedEffect(juego.terminado) {
        if (juego.terminado) {
            delay(700L)
            alTerminar()
        }
    }

    // Solo un giro por turno: evita girar dos veces antes de que la serpiente avance
    fun solicitarDireccion(nueva: Direccion) {
        if (giroBloqueadoEnTurno || juego.terminado) return
        val anterior = juego.direccion
        juego.cambiarDireccion(nueva)
        if (juego.direccion != anterior) giroBloqueadoEnTurno = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorFondo)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(0.92f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SNAKE-POLI",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = alCambiarRgb,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (modoRgb) Color(0xFF7B1FA2) else Color(0xFF424242),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (modoRgb) "RGB: ON" else "RGB: OFF",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Puntaje: ${juego.puntaje}",
                color = Color(0xFF81C784),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Récord: ${juego.record}",
                color = Color(0xFFFFD54F),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // El tablero ocupa el espacio que sobra: siempre cuadrado y sin tapar los controles
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val lado = minOf(maxWidth * 0.92f, maxHeight)
            TableroSnake(
                serpiente = juego.cuerpo,
                comida = juego.comida,
                direccion = juego.direccion,   // <- esta línea es la nueva
                modoRgb = modoRgb,
                faseRgb = faseRgb,
                onDeslizar = { solicitarDireccion(it) },
                modifier = Modifier.size(lado)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        ControlesDireccion(onCambiarDireccion = { solicitarDireccion(it) })
    }
}

@Composable
fun PantallaFin(
    puntaje: Int,
    record: Int,
    alReiniciar: () -> Unit,
    alInicio: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorFondo)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "FIN DEL JUEGO",
            color = Color(0xFFEF5350),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Puntaje: $puntaje", color = Color.White, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (puntaje > 0 && puntaje == record) "¡Nuevo récord!" else "Récord: $record",
            color = Color(0xFFFFD54F),
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = alReiniciar, modifier = Modifier.size(width = 200.dp, height = 52.dp)) {
            Text("Jugar otra vez", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = alInicio,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF424242),
                contentColor = Color.White
            ),
            modifier = Modifier.size(width = 200.dp, height = 52.dp)
        ) {
            Text("Inicio", fontSize = 16.sp)
        }
    }
}