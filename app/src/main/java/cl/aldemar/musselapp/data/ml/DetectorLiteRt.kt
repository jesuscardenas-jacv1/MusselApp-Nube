package cl.aldemar.musselapp.data.ml

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Conteo con el modelo RF-DETR Nano (paso 10). Corre en el teléfono con LiteRT; no usa internet.
 *
 * Archivos en `assets/ml/` (del release de MusselApp-ML): el `.tflite`, `labels.txt` y `modelo.json`.
 * El `.tflite` no está en git: si falta, [disponible] es false y la app no ofrece el conteo automático.
 *
 * La foto ya llega derecha (Fotos.decodificar la gira según su EXIF), así que las cajas calzan con lo que ve el operario.
 */
class DetectorLiteRt(private val context: Context) : DetectorMuestra {

    private val mutex = Mutex() // el intérprete no se puede usar desde dos hilos a la vez
    private var modelo: ModeloCargado? = null

    private class ModeloCargado(val interprete: Interpreter, val etiquetas: List<String>, val version: String, val umbral: Float)

    override suspend fun detectar(foto: Bitmap): ResultadoDeteccion = withContext(Dispatchers.Default) {
        mutex.withLock {
            val m = modelo ?: cargar().also { modelo = it }
            val inicio = SystemClock.elapsedRealtime()

            val escalada = Bitmap.createScaledBitmap(foto, LADO, LADO, true)
            val pixeles = IntArray(LADO * LADO).also { escalada.getPixels(it, 0, LADO, 0, 0, LADO, LADO) }
            if (escalada !== foto) escalada.recycle()
            val entrada = ByteBuffer.allocateDirect(LADO * LADO * 3 * 4).order(ByteOrder.nativeOrder())
            entrada.asFloatBuffer().put(normalizar(pixeles))

            // Salidas por posición (en INT8 no tienen nombre): 0 = puntajes [1, N, C], 1 = cajas [1, N, 4]
            val formaPuntajes = m.interprete.getOutputTensor(0).shape()
            val formaCajas = m.interprete.getOutputTensor(1).shape()
            val puntajes = ByteBuffer.allocateDirect(formaPuntajes.fold(4) { a, b -> a * b }).order(ByteOrder.nativeOrder())
            val cajas = ByteBuffer.allocateDirect(formaCajas.fold(4) { a, b -> a * b }).order(ByteOrder.nativeOrder())
            m.interprete.runForMultipleInputsOutputs(arrayOf(entrada), mapOf<Int, Any>(0 to puntajes, 1 to cajas))

            val detecciones = aDetecciones(
                SalidaRfDetr.decodificar(
                    cajas = flotantes(cajas),
                    logits = flotantes(puntajes),
                    columnas = formaPuntajes.last(),
                    clases = m.etiquetas.size,
                    umbral = m.umbral,
                ),
                m.etiquetas,
            )
            val ms = SystemClock.elapsedRealtime() - inicio
            Log.i(TAG, "${m.version}: ${detecciones.size} detecciones en $ms ms")
            ResultadoDeteccion(detecciones, m.version, ms)
        }
    }

    private fun cargar(): ModeloCargado {
        val json = JSONObject(leerTexto(CARPETA + "modelo.json"))
        val archivo = json.optString("archivo", ARCHIVO_MODELO)
        val etiquetas = leerTexto(CARPETA + "labels.txt").lines().map { it.trim() }.filter { it.isNotEmpty() }
        val opciones = Interpreter.Options().setNumThreads(HILOS) // XNNPACK viene activo por defecto: no apagarlo
        val interprete = Interpreter(mapear(CARPETA + archivo), opciones)
        return ModeloCargado(
            interprete,
            etiquetas,
            version = json.optString("version", archivo.removeSuffix(".tflite")),
            umbral = json.optDouble("umbral_confianza", UMBRAL_POR_DEFECTO.toDouble()).toFloat(),
        )
    }

    private fun mapear(ruta: String): MappedByteBuffer = context.assets.openFd(ruta).use { fd ->
        FileInputStream(fd.fileDescriptor).channel.use { canal ->
            canal.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        }
    }

    private fun leerTexto(ruta: String): String = context.assets.open(ruta).bufferedReader().use { it.readText() }

    private fun flotantes(buffer: ByteBuffer): FloatArray {
        buffer.rewind()
        return FloatArray(buffer.capacity() / 4).also { buffer.asFloatBuffer().get(it) }
    }

    companion object {
        private const val TAG = "DetectorLiteRt"
        private const val CARPETA = "ml/"
        private const val ARCHIVO_MODELO = "model_v1.tflite"
        private const val HILOS = 4
        private const val UMBRAL_POR_DEFECTO = 0.40f

        /** Lado de la entrada del modelo: [1, 384, 384, 3] float32. */
        const val LADO = 384
        private val MEDIA = floatArrayOf(0.485f, 0.456f, 0.406f)
        private val DESVIACION = floatArrayOf(0.229f, 0.224f, 0.225f)

        /** true si el modelo está en assets (no va en git: hay que bajarlo del release). */
        fun disponible(context: Context): Boolean = runCatching {
            val archivo = JSONObject(context.assets.open(CARPETA + "modelo.json").bufferedReader().use { it.readText() })
                .optString("archivo", ARCHIVO_MODELO)
            context.assets.openFd(CARPETA + archivo).close()
            true
        }.getOrDefault(false)

        /** Píxeles ARGB → RGB float intercalado: cada canal /255 y luego (x − media) / desviación (ImageNet). */
        fun normalizar(argb: IntArray): FloatArray {
            val salida = FloatArray(argb.size * 3)
            for (i in argb.indices) {
                val c = argb[i]
                salida[i * 3] = (((c shr 16) and 0xFF) / 255f - MEDIA[0]) / DESVIACION[0]
                salida[i * 3 + 1] = (((c shr 8) and 0xFF) / 255f - MEDIA[1]) / DESVIACION[1]
                salida[i * 3 + 2] = ((c and 0xFF) / 255f - MEDIA[2]) / DESVIACION[2]
            }
            return salida
        }

        /** Cajas del modelo → detecciones de la app, según la etiqueta de cada clase en labels.txt. */
        fun aDetecciones(cajas: List<SalidaRfDetr.CajaDetectada>, etiquetas: List<String>): List<Deteccion> =
            cajas.mapNotNull { c ->
                val especie = when (SalidaRfDetr.etiqueta(c.clase, etiquetas)) {
                    "chorito" -> Especie.CHORITO
                    "cholga" -> Especie.CHOLGA
                    "referencia" -> Especie.REFERENCIA
                    else -> return@mapNotNull null
                }
                Deteccion(especie, c.confianza, c.x, c.y, c.ancho, c.alto)
            }
    }
}
