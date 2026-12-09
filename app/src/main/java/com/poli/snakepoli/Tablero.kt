package com.poli.snakepoli

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

const val TAMANO_TABLERO = 20

// Controles: minimo 48 dp de area de toque y 8-12 dp de separacion (deck 5, diapositiva 7)
private val AnchoBoton = 96.dp
private val AltoBoton = 52.dp
private val SeparacionBotones = 10.dp

private fun colorSegmentoRgb(indice: Int, fase: Float): Color {
    val hue = (fase + indice * 28f) % 360f
    return Color.hsv(hue = hue, saturation = 0.9f, value = 1f)
}

@Composable
private fun BotonDireccion(simbolo: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF2E7D32),
            contentColor = Color.White
        ),
        modifier = Modifier.size(width = AnchoBoton, height = AltoBoton)
    ) {
        Text(simbolo, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ControlesDireccion(
    onCambiarDireccion: (Direccion) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BotonDireccion("▲") { onCambiarDireccion(Direccion.ARRIBA) }

        Spacer(modifier = Modifier.height(SeparacionBotones))

        Row(verticalAlignment = Alignment.CenterVertically) {
            BotonDireccion("◀") { onCambiarDireccion(Direccion.IZQUIERDA) }
            Spacer(modifier = Modifier.width(SeparacionBotones))
            BotonDireccion("▶") { onCambiarDireccion(Direccion.DERECHA) }
        }

        Spacer(modifier = Modifier.height(SeparacionBotones))

        BotonDireccion("▼") { onCambiarDireccion(Direccion.ABAJO) }
    }
}

@Composable
fun TableroSnake(
    serpiente: List<Punto>,
    comida: Punto?,
    direccion: Direccion = Direccion.DERECHA,
    modoRgb: Boolean = false,
    faseRgb: Float = 0f,
    onDeslizar: (Direccion) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var acumuladoX by remember { mutableStateOf(0f) }
    var acumuladoY by remember { mutableStateOf(0f) }

    Column(
        modifier = modifier
            .border(2.dp, Color(0xFF4CAF50))
            .background(Color(0xFF1E1E1E))
            .pointerInput(Unit) {
                // El umbral se define en dp para que sea igual en todas las pantallas
                val umbralDeslizamiento = 24.dp.toPx()
                detectDragGestures(
                    onDragStart = {
                        acumuladoX = 0f
                        acumuladoY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        acumuladoX += dragAmount.x
                        acumuladoY += dragAmount.y

                        if (abs(acumuladoX) > umbralDeslizamiento || abs(acumuladoY) > umbralDeslizamiento) {
                            val nueva = if (abs(acumuladoX) > abs(acumuladoY)) {
                                if (acumuladoX > 0) Direccion.DERECHA else Direccion.IZQUIERDA
                            } else {
                                if (acumuladoY > 0) Direccion.ABAJO else Direccion.ARRIBA
                            }
                            onDeslizar(nueva)
                            acumuladoX = 0f
                            acumuladoY = 0f
                        }
                    }
                )
            }
    ) {
        repeat(TAMANO_TABLERO) { y ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                repeat(TAMANO_TABLERO) { x ->
                    val puntoActual = Punto(x, y)
                    val indiceSegmento = serpiente.indexOf(puntoActual)

                    val colorCelda = when {
                        indiceSegmento == 0 ->
                            if (modoRgb) colorSegmentoRgb(0, faseRgb) else Color(0xFF81C784)
                        indiceSegmento > 0 ->
                            if (modoRgb) colorSegmentoRgb(indiceSegmento, faseRgb) else Color(0xFF4CAF50)
                        puntoActual == comida -> Color(0xFFE53935)
                        else -> Color(0xFF1E1E1E)
                    }

                    CeldaTablero(
                        color = colorCelda,
                        ojos = if (indiceSegmento == 0) direccion else null,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
            }
        }
    }
}

// Si "ojos" no es null, la celda dibuja dos ojos mirando hacia esa direccion
@Composable
fun CeldaTablero(
    color: Color,
    modifier: Modifier = Modifier,
    ojos: Direccion? = null
) {
    Box(
        modifier = modifier
            .background(color)
            .border(0.5.dp, Color(0xFF2C2C2C))
    ) {
        if (ojos != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val lado = size.width
                val (ojo1, ojo2) = when (ojos) {
                    Direccion.DERECHA -> Offset(0.70f, 0.30f) to Offset(0.70f, 0.70f)
                    Direccion.IZQUIERDA -> Offset(0.30f, 0.30f) to Offset(0.30f, 0.70f)
                    Direccion.ARRIBA -> Offset(0.30f, 0.30f) to Offset(0.70f, 0.30f)
                    Direccion.ABAJO -> Offset(0.30f, 0.70f) to Offset(0.70f, 0.70f)
                }
                for (ojo in listOf(ojo1, ojo2)) {
                    val centro = Offset(ojo.x * lado, ojo.y * size.height)
                    drawCircle(color = Color.White, radius = lado * 0.20f, center = centro)
                    drawCircle(color = Color.Black, radius = lado * 0.10f, center = centro)
                }
            }
        }
    }
}