package cl.aldemar.musselapp.data.ml

import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Corre el detector sobre la foto y prepara la revisión: calibre de cada individuo con la referencia de 40 mm
 * y aviso de foto borrosa. Todo en [Dispatchers.Default] para no trabar la pantalla.
 */
object AnalisisFoto {

    suspend fun contar(foto: Bitmap, detector: DetectorMuestra): RevisionConteo = withContext(Dispatchers.Default) {
        val resultado = detector.detectar(foto)
        val ancho = foto.width
        val alto = foto.height
        val pixeles = IntArray(ancho * alto).also { foto.getPixels(it, 0, ancho, 0, 0, ancho, alto) }
        val luminancia = luminancia(pixeles)

        // mm por píxel con la referencia más segura (en píxeles de esta misma foto, igual que los recortes)
        val referencia = resultado.detecciones.filter { it.especie == Especie.REFERENCIA }.maxByOrNull { it.confianza }
        val mmPorPx = referencia?.let { Calibre.mmPorPixel(it.ancho.toDouble() * ancho, it.alto.toDouble() * alto) }

        val largos = resultado.detecciones.map { d ->
            if (mmPorPx == null || d.especie == Especie.REFERENCIA) null
            else recorte(luminancia, ancho, alto, d)?.let { (lum, w, h) -> Calibre.largoMm(lum, w, h, mmPorPx) }
        }
        RevisionConteo.desde(resultado, largos, mmPorPx, borrosa = Calibre.esBorrosa(luminancia, ancho, alto))
    }

    /** Luminancia 0..255 de cada píxel ARGB: 0,299 R + 0,587 G + 0,114 B. */
    fun luminancia(argb: IntArray): IntArray = IntArray(argb.size) { i ->
        val c = argb[i]
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        (0.299 * r + 0.587 * g + 0.114 * b).roundToInt().coerceIn(0, 255)
    }

    /**
     * Luminancia del recuadro de [d] dentro de una imagen de [ancho] × [alto], con su ancho y alto en píxeles.
     * null si el recuadro queda fuera de la imagen o es demasiado chico para medir.
     */
    fun recorte(luminancia: IntArray, ancho: Int, alto: Int, d: Deteccion): Triple<IntArray, Int, Int>? {
        val x0 = (d.x * ancho).roundToInt().coerceIn(0, ancho)
        val y0 = (d.y * alto).roundToInt().coerceIn(0, alto)
        val x1 = ((d.x + d.ancho) * ancho).roundToInt().coerceIn(0, ancho)
        val y1 = ((d.y + d.alto) * alto).roundToInt().coerceIn(0, alto)
        val w = x1 - x0
        val h = y1 - y0
        if (w < 3 || h < 3) return null
        val salida = IntArray(w * h)
        for (y in 0 until h) System.arraycopy(luminancia, (y0 + y) * ancho + x0, salida, y * w, w)
        return Triple(salida, w, h)
    }
}
