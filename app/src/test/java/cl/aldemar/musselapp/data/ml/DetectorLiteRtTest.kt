package cl.aldemar.musselapp.data.ml

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.ln

/** Partes de [DetectorLiteRt] que no necesitan el intérprete: entrada normalizada y paso a detecciones. */
class DetectorLiteRtTest {

    private val etiquetas = listOf("chorito", "cholga", "referencia")

    @Test
    fun normalizar_usaRgbIntercaladoConMediaYDesviacionDeImageNet() {
        val salida = DetectorLiteRt.normalizar(intArrayOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFFFF0000.toInt()))
        assertEquals(9, salida.size)
        // Blanco: (1 − media) / desviación
        assertEquals((1f - 0.485f) / 0.229f, salida[0], 1e-5f)
        assertEquals((1f - 0.456f) / 0.224f, salida[1], 1e-5f)
        assertEquals((1f - 0.406f) / 0.225f, salida[2], 1e-5f)
        // Negro: −media / desviación
        assertEquals(-0.485f / 0.229f, salida[3], 1e-5f)
        // Rojo puro: R alto, G y B como el negro
        assertEquals((1f - 0.485f) / 0.229f, salida[6], 1e-5f)
        assertEquals(-0.456f / 0.224f, salida[7], 1e-5f)
        assertEquals(-0.406f / 0.225f, salida[8], 1e-5f)
    }

    @Test
    fun aDetecciones_traduceCadaEtiquetaASuEspecie() {
        val cajas = listOf(
            SalidaRfDetr.CajaDetectada(0, 0.9f, 0.1f, 0.1f, 0.1f, 0.1f),
            SalidaRfDetr.CajaDetectada(1, 0.8f, 0.3f, 0.3f, 0.1f, 0.1f),
            SalidaRfDetr.CajaDetectada(2, 0.7f, 0.5f, 0.5f, 0.1f, 0.1f),
            SalidaRfDetr.CajaDetectada(5, 0.9f, 0.7f, 0.7f, 0.1f, 0.1f), // clase sin etiqueta: se descarta
        )
        val d = DetectorLiteRt.aDetecciones(cajas, etiquetas)
        assertEquals(listOf(Especie.CHORITO, Especie.CHOLGA, Especie.REFERENCIA), d.map { it.especie })
        assertEquals(0.3f, d[1].x, 1e-6f)
        assertEquals(0.8f, d[1].confianza, 1e-6f)
    }

    @Test
    fun salidaDelModelo_conCuatroColumnas_daLasDeteccionesDeLaApp() {
        // Dos consultas: un chorito seguro y una que no pasa el umbral; la 4.ª columna del modelo no se usa
        fun logit(p: Float) = ln(p / (1 - p))
        val logits = floatArrayOf(
            logit(0.9f), logit(0.1f), logit(0.1f), 10f,
            logit(0.2f), logit(0.1f), logit(0.1f), 10f,
        )
        val cajas = floatArrayOf(0.5f, 0.5f, 0.2f, 0.2f, 0.2f, 0.2f, 0.1f, 0.1f)
        val d = DetectorLiteRt.aDetecciones(SalidaRfDetr.decodificar(cajas, logits, columnas = 4, clases = 3), etiquetas)
        assertEquals(1, d.size)
        assertEquals(Especie.CHORITO, d[0].especie)
        assertEquals(0.4f, d[0].x, 1e-5f)
        assertEquals(0.2f, d[0].ancho, 1e-5f)
    }
}
