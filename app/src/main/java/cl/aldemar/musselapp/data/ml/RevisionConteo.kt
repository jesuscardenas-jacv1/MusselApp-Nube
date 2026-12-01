package cl.aldemar.musselapp.data.ml

import cl.aldemar.musselapp.data.local.entidad.OrigenDeteccion
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Una detección durante la revisión del operario. El recuadro está normalizado 0..1 (como [Deteccion]).
 * Las del modelo que el operario quita no desaparecen: quedan con [eliminada] = true para reentrenar.
 */
data class DeteccionRevisada(
    /** Especie después de la revisión. */
    val especie: Especie,
    /** Lo que dijo el modelo; null si la agregó el operario. */
    val especieModelo: Especie?,
    /** Confianza del modelo (0..1); null si la agregó el operario. */
    val confianza: Float?,
    val x: Float,
    val y: Float,
    val ancho: Float,
    val alto: Float,
    /** Largo de la concha según el calibre; null sin referencia o si no se pudo medir. */
    val largoMm: Double?,
    val origen: OrigenDeteccion,
    val eliminada: Boolean = false,
) {
    val centroX: Float get() = x + ancho / 2
    val centroY: Float get() = y + alto / 2

    /** Cuenta en el conteo: no está eliminada y no es la referencia de 40 mm. */
    val vigente: Boolean get() = !eliminada && especie != Especie.REFERENCIA

    /**
     * true si ([px], [py]) (0..1) cae en la parte central del recuadro (sin el 15 % de cada borde): en una bandeja
     * densa los recuadros se pisan, y así un toque sobre una concha sin detectar no toma la del lado.
     */
    fun contiene(px: Float, py: Float): Boolean =
        px in (x + ancho * MARGEN_TOQUE)..(x + ancho * (1 - MARGEN_TOQUE)) &&
            py in (y + alto * MARGEN_TOQUE)..(y + alto * (1 - MARGEN_TOQUE))

    private companion object {
        const val MARGEN_TOQUE = 0.15f
    }
}

/**
 * Conteo automático en revisión (paso 6): las detecciones del modelo más lo que cambió el operario.
 * Es inmutable, como [cl.aldemar.musselapp.ui.muestra.ConteoMarcas]: cada acción devuelve una revisión nueva
 * y se puede deshacer.
 */
class RevisionConteo private constructor(
    val detecciones: List<DeteccionRevisada>,
    private val historial: List<List<DeteccionRevisada>>,
    val modeloVersion: String,
    /** Milímetros por píxel según la referencia; null si no se encontró o no era cuadrada. */
    val mmPorPx: Double?,
    /** La foto salió movida o desenfocada (el modelo y el calibre se equivocan más). */
    val borrosa: Boolean,
) {

    val vigentes: List<DeteccionRevisada> get() = detecciones.filter { it.vigente }
    val choritos: Int get() = detecciones.count { it.vigente && it.especie == Especie.CHORITO }
    val cholgas: Int get() = detecciones.count { it.vigente && it.especie == Especie.CHOLGA }
    val total: Int get() = choritos + cholgas
    val referencia: DeteccionRevisada? get() = detecciones.firstOrNull { it.especie == Especie.REFERENCIA }
    val puedeDeshacer: Boolean get() = historial.isNotEmpty()

    /** Confianza promedio de lo que encontró el modelo (sin la referencia); null si no encontró nada. */
    val confianzaPromedio: Float?
        get() = detecciones
            .filter { it.origen == OrigenDeteccion.MODELO && it.especieModelo != Especie.REFERENCIA }
            .mapNotNull { it.confianza }
            .takeIf { it.isNotEmpty() }
            ?.average()?.toFloat()

    /** El operario cambió algo de lo que dijo el modelo (especie, quitó o agregó). */
    val editado: Boolean
        get() = detecciones.any { it.origen == OrigenDeteccion.OPERARIO || it.eliminada || it.especie != it.especieModelo }

    /** Por qué conviene revisar con más cuidado; vacío si el conteo se ve confiable. */
    val avisos: List<String>
        get() = buildList {
            val promedio = confianzaPromedio
            if (promedio == null || promedio < CONFIANZA_MINIMA) add("Revisa el conteo: el modelo no está seguro")
            if (referencia == null) add("Revisa el conteo: no se encontró el cuadrado de 40 mm (sin calibre)")
            else if (mmPorPx == null) add("El cuadrado de 40 mm no se ve cuadrado: foto inclinada, sin calibre")
            if (borrosa) add("La foto está borrosa")
        }

    /**
     * Toque en ([px], [py]) (0..1) sobre la concha [cual] encuentra: pasa de chorito a cholga, y de cholga a
     * eliminada. Si el toque no cae sobre ninguna, no cambia nada.
     */
    fun tocar(px: Float, py: Float, radio: Float, proporcion: Float = 1f): RevisionConteo {
        val i = cual(px, py, radio, proporcion) ?: return this
        val d = detecciones[i]
        val nuevas = when {
            d.especie == Especie.CHORITO -> detecciones.reemplazar(i, d.copy(especie = Especie.CHOLGA))
            // Una que agregó el operario y quita él mismo no le sirve al modelo: se borra del todo
            d.origen == OrigenDeteccion.OPERARIO -> detecciones.filterIndexed { j, _ -> j != i }
            else -> detecciones.reemplazar(i, d.copy(eliminada = true))
        }
        return con(nuevas)
    }

    /** Toque del operario: si cae sobre una concha la cambia ([tocar]); si no, agrega una de [especie] ahí. */
    fun tocarOAgregar(px: Float, py: Float, radio: Float, proporcion: Float, especie: Especie): RevisionConteo =
        if (cual(px, py, radio, proporcion) != null) tocar(px, py, radio, proporcion) else agregar(px, py, especie)

    /**
     * Índice de la concha vigente que tocó el operario en ([px], [py]) (0..1), o null si no tocó ninguna.
     * Cuenta tanto el recuadro como un círculo de [radio] (en alto de la imagen) alrededor del centro, para que una
     * concha chica se pueda tocar. Si el toque cae sobre varias (conchas encimadas), gana la de centro más cercano.
     * [proporcion] es ancho / alto de la imagen, para que el radio sea un círculo.
     */
    fun cual(px: Float, py: Float, radio: Float, proporcion: Float = 1f): Int? =
        detecciones.indices
            .filter { detecciones[it].vigente }
            .map { it to hypot((detecciones[it].centroX - px) * proporcion, detecciones[it].centroY - py) }
            .filter { (i, d) -> d <= radio || detecciones[i].contiene(px, py) }
            .minByOrNull { (_, d) -> d }
            ?.first

    /** Largo medio en mm de las conchas vigentes de [especie] que se pudieron medir; null si ninguna. */
    fun tallaMediaMm(especie: Especie): Double? =
        vigentes.filter { it.especie == especie }.mapNotNull { it.largoMm }.takeIf { it.isNotEmpty() }?.average()

    /** Agrega un individuo de [especie] centrado en ([px], [py]), del tamaño típico de los detectados. */
    fun agregar(px: Float, py: Float, especie: Especie): RevisionConteo {
        require(especie != Especie.REFERENCIA) { "La referencia no se agrega a mano" }
        val modelo = vigentes.ifEmpty { detecciones.filter { it.especie != Especie.REFERENCIA } }
        val ancho = modelo.map { it.ancho }.mediana() ?: LADO_POR_DEFECTO
        val alto = modelo.map { it.alto }.mediana() ?: LADO_POR_DEFECTO
        val nueva = DeteccionRevisada(
            especie = especie, especieModelo = null, confianza = null,
            x = (px - ancho / 2).coerceIn(0f, 1f - ancho), y = (py - alto / 2).coerceIn(0f, 1f - alto),
            ancho = ancho, alto = alto, largoMm = null, origen = OrigenDeteccion.OPERARIO,
        )
        return con(detecciones + nueva)
    }

    fun deshacer(): RevisionConteo =
        if (historial.isEmpty()) this
        else RevisionConteo(historial.last(), historial.dropLast(1), modeloVersion, mmPorPx, borrosa)

    /** Choritos por metro en un tramo de [tramoCm]; null sin tramo o sin choritos (el conteo debe ser ≥ 1). */
    fun choritosPorMetro(tramoCm: Int?): Int? = porMetro(choritos, tramoCm)?.takeIf { it > 0 }

    /** Cholgas por metro en un tramo de [tramoCm] (0 si no hay); null sin tramo. */
    fun cholgasPorMetro(tramoCm: Int?): Int? = porMetro(cholgas, tramoCm)

    private fun con(nuevas: List<DeteccionRevisada>) =
        RevisionConteo(nuevas, historial + listOf(detecciones), modeloVersion, mmPorPx, borrosa)

    companion object {
        /** Bajo esta confianza promedio se pide revisar con cuidado. */
        const val CONFIANZA_MINIMA = 0.55f

        /** Tamaño de una marca agregada a mano si no hay detecciones para copiar su tamaño. */
        private const val LADO_POR_DEFECTO = 0.05f

        /**
         * Revisión inicial con lo que encontró el modelo. [largosMm] va en el mismo orden que las detecciones
         * de [resultado] (null donde no se pudo medir o es la referencia).
         */
        fun desde(
            resultado: ResultadoDeteccion,
            largosMm: List<Double?> = emptyList(),
            mmPorPx: Double? = null,
            borrosa: Boolean = false,
        ): RevisionConteo {
            val detecciones = resultado.detecciones.mapIndexed { i, d ->
                DeteccionRevisada(
                    especie = d.especie, especieModelo = d.especie, confianza = d.confianza,
                    x = d.x, y = d.y, ancho = d.ancho, alto = d.alto,
                    largoMm = largosMm.getOrNull(i), origen = OrigenDeteccion.MODELO,
                )
            }
            return RevisionConteo(detecciones, emptyList(), resultado.modeloVersion, mmPorPx, borrosa)
        }

        private fun porMetro(cantidad: Int, tramoCm: Int?): Int? =
            if (tramoCm == null || tramoCm <= 0) null else (cantidad * 100.0 / tramoCm).roundToInt()

        private fun <T> List<T>.reemplazar(i: Int, nuevo: T): List<T> = mapIndexed { j, v -> if (j == i) nuevo else v }

        private fun List<Float>.mediana(): Float? = if (isEmpty()) null else sorted()[size / 2]
    }
}
