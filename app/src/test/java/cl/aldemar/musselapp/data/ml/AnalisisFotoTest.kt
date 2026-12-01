package cl.aldemar.musselapp.data.ml

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Partes de [AnalisisFoto] que no necesitan Android: luminancia y recorte de cada detección. */
class AnalisisFotoTest {

    @Test
    fun luminancia_blancoNegroYColores() {
        val argb = intArrayOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFFFF0000.toInt(), 0xFF00FF00.toInt(), 0xFF0000FF.toInt())
        assertArrayEquals(intArrayOf(255, 0, 76, 150, 29), AnalisisFoto.luminancia(argb))
    }

    @Test
    fun recorte_tomaLosPixelesDelRecuadro() {
        // Imagen de 10 × 10 donde cada píxel vale su índice
        val lum = IntArray(100) { it }
        val (recorte, w, h) = AnalisisFoto.recorte(lum, 10, 10, Deteccion(Especie.CHORITO, 1f, 0.2f, 0.3f, 0.4f, 0.3f))!!
        assertEquals(4, w)
        assertEquals(3, h)
        assertArrayEquals(intArrayOf(32, 33, 34, 35, 42, 43, 44, 45, 52, 53, 54, 55), recorte)
    }

    @Test
    fun recorte_queSeSaleDeLaFoto_seAjustaAlBorde() {
        val (_, w, h) = AnalisisFoto.recorte(IntArray(100), 10, 10, Deteccion(Especie.CHORITO, 1f, 0.7f, 0.7f, 0.5f, 0.5f))!!
        assertEquals(3, w)
        assertEquals(3, h)
    }

    @Test
    fun recorteDemasiadoChico_noSeMide() {
        assertNull(AnalisisFoto.recorte(IntArray(100), 10, 10, Deteccion(Especie.CHORITO, 1f, 0.5f, 0.5f, 0.1f, 0.1f)))
    }
}
