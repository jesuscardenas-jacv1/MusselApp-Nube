package cl.aldemar.musselapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.percentOffset
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.aldemar.musselapp.data.ml.Deteccion
import cl.aldemar.musselapp.data.ml.Especie
import cl.aldemar.musselapp.data.ml.ResultadoDeteccion
import cl.aldemar.musselapp.data.ml.RevisionConteo
import cl.aldemar.musselapp.ui.muestra.ETIQUETA_LIENZO_ML
import cl.aldemar.musselapp.ui.muestra.ETIQUETA_RESUMEN_ML
import cl.aldemar.musselapp.ui.muestra.RevisionSobreImagen
import cl.aldemar.musselapp.ui.theme.MusselAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de interfaz de la revisión del conteo automático (paso 6): cambiar especie, agregar y quitar. */
@RunWith(AndroidJUnit4::class)
class ConteoAutomaticoUiTest {

    @get:Rule
    val compose = createComposeRule()

    private fun det(especie: Especie, cx: Float, cy: Float) = Deteccion(especie, 0.9f, cx - 0.05f, cy - 0.05f, 0.1f, 0.1f)

    // Dos choritos, una cholga y la referencia arriba a la izquierda
    private var revision by mutableStateOf(
        RevisionConteo.desde(
            ResultadoDeteccion(
                listOf(
                    det(Especie.CHORITO, 0.3f, 0.5f),
                    det(Especie.CHORITO, 0.6f, 0.5f),
                    det(Especie.CHOLGA, 0.8f, 0.8f),
                    det(Especie.REFERENCIA, 0.06f, 0.08f),
                ),
                "prueba", 0,
            ),
            mmPorPx = 0.1,
        ),
    )
    private var usado: Pair<Int, Int>? = null

    private fun abrir(tramoCm: Int?) {
        compose.setContent {
            MusselAppTheme {
                RevisionSobreImagen(
                    imagen = ImageBitmap(300, 200),
                    tramoCm = tramoCm,
                    revision = revision,
                    onCambiar = { revision = it },
                    onUsar = { ch, ko, _ -> usado = ch to ko },
                    onCerrar = {},
                )
            }
        }
    }

    private fun resumen(texto: String) = compose.onNodeWithTag(ETIQUETA_RESUMEN_ML).assertTextEquals(texto)

    @Test
    fun alAbrir_muestraElResumenYElTituloExperimental() {
        abrir(tramoCm = 50)
        compose.onNodeWithText("Conteo automático (experimental)").assertExists()
        resumen("2 choritos · 1 cholgas")
    }

    @Test
    fun tocar_cambiaLaEspecieYLuegoQuita() {
        abrir(tramoCm = 50)
        compose.onNodeWithTag(ETIQUETA_LIENZO_ML).performTouchInput { click(percentOffset(0.3f, 0.5f)) }
        resumen("1 choritos · 2 cholgas")
        compose.onNodeWithTag(ETIQUETA_LIENZO_ML).performTouchInput { click(percentOffset(0.3f, 0.5f)) }
        resumen("1 choritos · 1 cholgas")
        compose.onNodeWithText("Deshacer").performClick()
        resumen("1 choritos · 2 cholgas")
    }

    @Test
    fun mantenerPresionado_agregaDeLaEspecieElegida() {
        abrir(tramoCm = 50)
        compose.onNodeWithTag(ETIQUETA_LIENZO_ML).performTouchInput { longClick(percentOffset(0.5f, 0.2f)) }
        resumen("3 choritos · 1 cholgas")
        compose.onNodeWithText("Cholga").performClick()
        compose.onNodeWithTag(ETIQUETA_LIENZO_ML).performTouchInput { longClick(percentOffset(0.2f, 0.85f)) }
        resumen("3 choritos · 2 cholgas")
    }

    @Test
    fun usar_entregaChoritosYCholgasPorMetro() {
        abrir(tramoCm = 50)
        compose.onNodeWithText("Usar el conteo").assertIsEnabled().performClick()
        assertEquals(4 to 2, usado)
    }

    @Test
    fun sinTramo_noSePuedeUsar() {
        abrir(tramoCm = null)
        compose.onNodeWithText("Usar el conteo").assertIsNotEnabled()
    }
}
