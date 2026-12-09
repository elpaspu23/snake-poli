# 🐍 SNAKE-POLI

Videojuego de **la serpiente** en **Android (Kotlin + Jetpack Compose)** (Desarrollo de Aplicaciones Móviles · Politécnico Internacional).

Una serpiente con ojos y colores RGB recorre un tablero de **20 × 20** celdas, se come la comida roja, crece, gana puntos y se vuelve más rápida. La partida termina si choca con un muro o con su propio cuerpo.

> Juego inspirado en el clásico *Snake*. Código, diseño y pantallas son propios.

## Capturas

| Inicio | Juego | Fin del juego |
| --- | --- | --- |
| ![Inicio](docs/capturas/captura1.png) | ![Juego](docs/capturas/captura2.png) | ![Fin](docs/capturas/captura3.png) |

**Video demo:** [Ver video](PON_AQUI_EL_LINK_DEL_VIDEO)

## Cómo ejecutarlo

```
git clone https://github.com/TU_USUARIO/snake-poli.git   # <- pon tu URL
cd snake-poli
# Abrir la carpeta en Android Studio y esperar el Gradle Sync
./gradlew installDebug     # instala en el emulador o teléfono conectado
./gradlew test             # corre las pruebas de la lógica
```

O desde Android Studio: elegir el dispositivo y pulsar **Run ▶**.

**Requisitos:** Android Studio reciente, Android 7.0 (API 24) o superior.

### Instalar el APK

1. Copia `SNAKE-POLI.apk` al teléfono.
2. Ábrelo y, si el sistema lo pide, permite la instalación desde esa fuente.

### Generar el APK firmado

`Build > Generate Signed App Bundle / APK > APK` → crear el keystore → variante **release**.
El keystore y sus contraseñas se guardan **fuera** del proyecto.

## Controles

| Acción | Cómo |
| --- | --- |
| Cambiar de dirección | Deslizar el dedo sobre el tablero |
| Cambiar de dirección | Botones ▲ ◀ ▶ ▼ |
| Activar o apagar colores RGB | Botón **RGB** en la pantalla de juego |

## Mecánicas

- **Movimiento por turnos**: la serpiente avanza una celda cada cierto tiempo (corrutina con `LaunchedEffect` y `delay`).
- **Comida**: cada comida suma **10 puntos** (`PUNTOS_POR_COMIDA`), hace crecer a la serpiente y aparece siempre en una celda libre.
- **Dificultad creciente**: el turno empieza en **220 ms** y baja hasta un mínimo de **95 ms** con cada comida.
- **Choques**: contra el muro o contra el cuerpo terminan la partida. Entrar en la celda de la cola es válido si la serpiente no crece en ese turno.
- **Sin giros de 180°** y **un solo giro por turno**, para que la serpiente no choque contra sí misma por doble toque.
- **Récord** de la sesión, que se conserva entre partidas.
- **Ojos** que miran hacia la dirección del movimiento y **modo RGB** que anima los colores del cuerpo.
- **3 pantallas**: Inicio → Juego → Fin del juego (con puntaje final y récord).

## Arquitectura

```
app/src/main/java/com/poli/snakepoli/
├─ MainActivity.kt   // punto de entrada, tema y AppSnake()
├─ Modelo.kt         // Punto, Direccion y Punto.mover
├─ JuegoSnake.kt     // lógica: movimiento, comida, puntaje, choques, reinicio
├─ Tablero.kt        // tablero 20x20, celdas, ojos, gesto de deslizar y botones
├─ Pantallas.kt      // Pantalla (INICIO, JUEGO, FIN), AppSnake y cada pantalla
└─ ui/theme/         // tema de la app

app/src/test/java/com/poli/snakepoli/
└─ JuegoSnakeTest.kt // pruebas unitarias de la lógica
```

`JuegoSnake` no dibuja nada: guarda el estado con `mutableStateOf` y las pantallas lo leen y envían acciones del usuario. La navegación usa un enum `Pantalla` y un `when` en `AppSnake`.

## Pruebas

`./gradlew test` ejecuta **11 pruebas** en `JuegoSnakeTest.kt`:

- estado inicial y avance sin comida
- comer: suma puntos, crece y genera comida libre
- choque con el muro y con el propio cuerpo
- entrar en la celda de la cola sin crecer
- sin giros de 180°
- reinicio que conserva el récord
- `Punto.mover` e igualdad por valor

También se hizo la lista de verificación manual en el **emulador** y en un **teléfono real** con depuración USB.

## Requisitos de la entrega

| Requisito | Dónde |
| --- | --- |
| Modelo de datos (`data class`, `enum`, función de extensión) | `Modelo.kt` |
| Lógica: movimiento, comida, puntaje, choques, reinicio | `JuegoSnake.kt` |
| Tablero en Compose (Column, Row, Box) | `Tablero.kt` |
| Controles: botones y gestos | `Tablero.kt` |
| Pantallas y navegación con estado | `Pantallas.kt` |
| Ritmo del juego con `LaunchedEffect` | `Pantallas.kt` |
| Pruebas de la lógica | `JuegoSnakeTest.kt` |
| APK firmado, instalado y probado | `SNAKE-POLI.apk` |

## Versión

`versionCode 1` · `versionName 1.0` · paquete `com.poli.snakepoli` · `minSdk 24`

## Créditos

- **Autor:** Miguel · Tecnología en Desarrollo de Software · Politécnico Internacional.
- **Serpiente, ojos y tablero:** diseño propio dibujado en código con Compose y `Canvas`.
- **Sonido y música:** el juego no usa archivos externos.
