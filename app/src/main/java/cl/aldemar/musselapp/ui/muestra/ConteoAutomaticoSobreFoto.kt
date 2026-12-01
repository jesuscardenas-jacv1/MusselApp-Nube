package cl.aldemar.musselapp.ui.muestra

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cl.aldemar.musselapp.data.ml.Especie
import cl.aldemar.musselapp.data.ml.RevisionConteo
import kotlin.math.abs
import kotlin.math.roundToInt

/** Colores por especie (los mismos del portal): chorito verde azulado, cholga ámbar; la referencia, azul. */
internal val ColorChorito = Color(0xFF0F766E)
internal val ColorCholga = Color(0xFFC76C05)
private val ColorReferencia = Color(0xFF2563EB)

/**
 * Revisión del conteo automático a pantalla completa (paso 6). El modelo ya puso las marcas; el operario
 * las corrige: tocar una concha cambia chorito → cholga → quitar; tocar donde no hay ninguna (o mantener
 * presionado, aunque haya otra encima) agrega una de la especie elegida. "Usar" entrega también la talla media.
 * Es experimental (regla del caso ALDEMAR): el operario siempre revisa antes de usarlo.
 */
@Composable
fun ConteoAutomaticoSobreFoto(
    imagen: ImageBitmap,
    tramoCm: Int?,
    revision: RevisionConteo,
    onCambiar: (RevisionConteo) -> Unit,
    onUsar: (choritosIndM: Int, cholgasIndM: Int, tallaMm: Int?) -> Unit,
    onCerrar: () -> Unit,
) {
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        RevisionSobreImagen(imagen, tramoCm, revision, onCambiar, onUsar, onCerrar)
    }
}

/** Contenido de la revisión, separado del diálogo para poder probarlo con una imagen cualquiera. */
@Composable
internal fun RevisionSobreImagen(
    imagen: ImageBitmap,
    tramoCm: Int?,
    revision: RevisionConteo,
    onCambiar: (RevisionConteo) -> Unit,
    onUsar: (choritosIndM: Int, cholgasIndM: Int, tallaMm: Int?) -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }
    var especieNueva by remember { mutableStateOf(Especie.CHORITO) }
    var verRecuadros by remember { mutableStateOf(false) }
    // Centro de la última concha tocada o agregada: se dibuja su recuadro para ver qué cambió
    var seleccion by remember { mutableStateOf<Offset?>(null) }
    // Los gestos se registran una vez: leen siempre la revisión, la especie y la acción más recientes
    val revisionActual by rememberUpdatedState(revision)
    val especieActual by rememberUpdatedState(especieNueva)
    val onCambiarActual by rememberUpdatedState(onCambiar)
    val densidad = LocalDensity.current
    val proporcion = imagen.width.toFloat() / imagen.height

    val tramoValido = tramoCm != null && tramoCm in 1..TRAMO_MAXIMO_CM
    val choritosIndM = if (tramoValido) revision.choritosPorMetro(tramoCm) else null
    val cholgasIndM = if (tramoValido) revision.cholgasPorMetro(tramoCm) else null
    val tallaChoritos = revision.tallaMediaMm(Especie.CHORITO)
    val tallaCholgas = revision.tallaMediaMm(Especie.CHOLGA)
    val tallaMm = tallaChoritos?.roundToInt()?.takeIf { it in 1..TALLA_MAXIMA_MM }
    val valido = choritosIndM != null && choritosIndM in 1..CONTEO_MAXIMO_IND_M &&
        cholgasIndM != null && cholgasIndM in 0..CONTEO_MAXIMO_IND_M

    Column(modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onCerrar) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar el conteo automático", tint = Color.White)
            }
            Text(
                "Conteo automático (experimental)",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { verRecuadros = !verRecuadros }) {
                Icon(
                    Icons.Filled.CropFree,
                    contentDescription = if (verRecuadros) "Ocultar recuadros" else "Ver recuadros",
                    tint = if (verRecuadros) Color.White else Paleta.TextoSobreOscuro.copy(alpha = 0.6f),
                )
            }
        }
        Text(
            text = "Toca una concha marcada para cambiarla: chorito → cholga → quitar. Toca donde falta una para agregarla " +
                "(o mantén presionado si hay otra encima). Pellizca para acercar.",
            color = Paleta.TextoSobreOscuro,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        escala = (escala * zoom).coerceIn(1f, 6f)
                        desplazamiento = if (escala == 1f) Offset.Zero else desplazamiento + pan
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(proporcion)
                    .graphicsLayer {
                        scaleX = escala
                        scaleY = escala
                        translationX = desplazamiento.x
                        translationY = desplazamiento.y
                    }
                    .testTag(ETIQUETA_LIENZO_ML)
                    // Después de graphicsLayer: el toque llega en coordenadas de la imagen sin zoom
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { p ->
                                val radio = with(densidad) { RADIO_TOQUE_ML.toPx() } / escala / size.height
                                val px = p.x / size.width
                                val py = p.y / size.height
                                val actual = revisionActual
                                val tocada = actual.cual(px, py, radio, proporcion)?.let { actual.detecciones[it] }
                                val nueva = actual.tocarOAgregar(px, py, radio, proporcion, especieActual)
                                val marcada = tocada ?: nueva.detecciones.last()
                                seleccion = Offset(marcada.centroX, marcada.centroY)
                                onCambiarActual(nueva)
                            },
                            onLongPress = { p ->
                                val nueva = revisionActual.agregar(p.x / size.width, p.y / size.height, especieActual)
                                seleccion = nueva.detecciones.last().let { Offset(it.centroX, it.centroY) }
                                onCambiarActual(nueva)
                            },
                        )
                    },
            ) {
                Image(
                    bitmap = imagen,
                    contentDescription = "Fotografía de la muestra con el conteo automático",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )
                Canvas(Modifier.fillMaxSize()) {
                    val radio = RADIO_MARCA_ML.toPx() / escala
                    val borde = Stroke(width = 2.dp.toPx() / escala)
                    val recuadro = Stroke(width = 1.dp.toPx() / escala)
                    revision.referencia?.let { r ->
                        drawRect(
                            ColorReferencia,
                            Offset(r.x * size.width, r.y * size.height),
                            Size(r.ancho * size.width, r.alto * size.height),
                            style = Stroke(width = 3.dp.toPx() / escala),
                        )
                    }
                    val elegida = seleccion
                    revision.vigentes.forEach { d ->
                        val color = if (d.especie == Especie.CHOLGA) ColorCholga else ColorChorito
                        val esLaElegida = elegida != null && abs(d.centroX - elegida.x) < 1e-4f && abs(d.centroY - elegida.y) < 1e-4f
                        if (verRecuadros || esLaElegida) {
                            drawRect(
                                if (esLaElegida) Color.White else color.copy(alpha = 0.8f),
                                Offset(d.x * size.width, d.y * size.height),
                                Size(d.ancho * size.width, d.alto * size.height),
                                style = if (esLaElegida) borde else recuadro,
                            )
                        }
                        val centro = Offset(d.centroX * size.width, d.centroY * size.height)
                        drawCircle(color, radio, centro)
                        drawCircle(Color.White, radio, centro, style = borde)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paleta.Superficie)
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                resumenConteo(revision.choritos, revision.cholgas),
                color = Paleta.Texto,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag(ETIQUETA_RESUMEN_ML),
            )
            Text(
                text = when {
                    tallaChoritos == null && tallaCholgas == null -> "Talla: sin calibre (falta el cuadrado de 40 mm)"
                    else -> "Talla media: " + listOfNotNull(
                        tallaChoritos?.let { "choritos ${it.roundToInt()} mm" },
                        tallaCholgas?.let { "cholgas ${it.roundToInt()} mm" },
                    ).joinToString(" · ")
                },
                color = Paleta.TextoSuave,
                style = MaterialTheme.typography.bodyMedium,
            )
            // El modelo todavía reconoce poco la cholga (model_v2: recall 15 %): la especie la corrige el operario
            Text(
                "El modelo aún no distingue bien las cholgas: tócalas para marcarlas.",
                color = Paleta.Error,
                style = MaterialTheme.typography.bodySmall,
            )
            revision.avisos.forEach { aviso ->
                Text(aviso, color = Paleta.Error, style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Agregar:", color = Paleta.TextoSuave, style = MaterialTheme.typography.bodyMedium)
                PildoraAccion("Chorito", Icons.Filled.Add, activa = especieNueva == Especie.CHORITO) {
                    especieNueva = Especie.CHORITO
                }
                PildoraAccion("Cholga", Icons.Filled.Add, activa = especieNueva == Especie.CHOLGA) {
                    especieNueva = Especie.CHOLGA
                }
            }
            Text(
                text = when {
                    !tramoValido -> "Ingresa el tramo en la Vista previa para pasar el conteo a ind/m"
                    choritosIndM == null -> "No quedan choritos marcados"
                    else -> "Tramo de $tramoCm cm → $choritosIndM choritos/m · $cholgasIndM cholgas/m"
                },
                color = if (!tramoValido || choritosIndM == null) Paleta.Error else Paleta.TextoSuave,
                style = MaterialTheme.typography.bodyMedium,
            )
            BotonSecundario("Deshacer", Icons.AutoMirrored.Filled.Undo) {
                if (revision.puedeDeshacer) {
                    seleccion = null
                    onCambiar(revision.deshacer())
                }
            }
            BotonPrincipal(
                texto = "Usar el conteo",
                habilitado = valido,
                onClick = { if (choritosIndM != null && cholgasIndM != null) onUsar(choritosIndM, cholgasIndM, tallaMm) },
            )
        }
    }
}

/** "52 choritos · 1 cholga": cada especie en singular o plural según la cantidad. */
internal fun resumenConteo(choritos: Int, cholgas: Int): String =
    "$choritos ${if (choritos == 1) "chorito" else "choritos"} · $cholgas ${if (cholgas == 1) "cholga" else "cholgas"}"

/** Etiquetas para las pruebas de interfaz. */
internal const val ETIQUETA_LIENZO_ML = "lienzo-conteo-ml"
internal const val ETIQUETA_RESUMEN_ML = "resumen-conteo-ml"
private val RADIO_MARCA_ML = 7.dp
private val RADIO_TOQUE_ML = 18.dp
