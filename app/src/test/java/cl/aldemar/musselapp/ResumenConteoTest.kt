package cl.aldemar.musselapp.ui.muestra

import org.junit.Assert.assertEquals
import org.junit.Test

/** Resumen de la revisión del conteo automático: singular y plural de cada especie. */
class ResumenConteoTest {

    @Test
    fun usaSingularConUnoYPluralConLosDemas() {
        assertEquals("52 choritos · 1 cholga", resumenConteo(52, 1))
        assertEquals("1 chorito · 0 cholgas", resumenConteo(1, 0))
        assertEquals("2 choritos · 3 cholgas", resumenConteo(2, 3))
    }
}
