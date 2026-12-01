package cl.aldemar.musselapp.data.ml

import cl.aldemar.musselapp.data.local.entidad.OrigenDeteccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Revisión del conteo automático (paso 6): cambiar especie, agregar, quitar, deshacer, totales y avisos. */
class RevisionConteoTest {

    private fun det(especie: Especie, cx: Float, cy: Float, confianza: Float = 0.9f, lado: Float = 0.1f) =
        Deteccion(especie, confianza, cx - lado / 2, cy - lado / 2, lado, lado)

    private val referencia = det(Especie.REFERENCIA, 0.05f, 0.05f)

    /** Dos choritos, una cholga y la referencia. */
    private fun revision(confianza: Float = 0.9f, conReferencia: Boolean = true, mmPorPx: Double? = 0.1) =
        RevisionConteo.desde(
            ResultadoDeteccion(
                listOfNotNull(
                    det(Especie.CHORITO, 0.3f, 0.3f, confianza),
                    det(Especie.CHORITO, 0.6f, 0.3f, confianza),
                    det(Especie.CHOLGA, 0.5f, 0.7f, confianza),
                    referencia.takeIf { conReferencia },
                ),
                modeloVersion = "prueba",
                milisegundos = 5,
            ),
            mmPorPx = mmPorPx,
        )

    @Test
    fun alEmpezar_cuentaPorEspecieSinLaReferencia() {
        val r = revision()
        assertEquals(2, r.choritos)
        assertEquals(1, r.cholgas)
        assertEquals(3, r.total)
        assertNotNull(r.referencia)
        assertFalse(r.editado)
        assertFalse(r.puedeDeshacer)
        assertTrue(r.avisos.isEmpty())
    }

    @Test
    fun tocar_cambiaChoritoACholga_yCholgaAQuitada() {
        val r1 = revision().tocar(0.3f, 0.3f, radio = 0.05f)
        assertEquals(1, r1.choritos)
        assertEquals(2, r1.cholgas)
        assertTrue(r1.editado)

        val r2 = r1.tocar(0.3f, 0.3f, radio = 0.05f)
        assertEquals(1, r2.choritos)
        assertEquals(1, r2.cholgas)
        // La quitada se conserva marcada para reentrenar, con lo que había dicho el modelo
        val quitada = r2.detecciones.single { it.eliminada }
        assertEquals(Especie.CHORITO, quitada.especieModelo)
        assertEquals(4, r2.detecciones.size)
    }

    @Test
    fun tocarFueraDeLasMarcas_noCambiaNada() {
        val r = revision()
        val igual = r.tocar(0.9f, 0.9f, radio = 0.05f)
        assertEquals(r.total, igual.total)
        assertFalse(igual.puedeDeshacer)
    }

    @Test
    fun tocarLaReferencia_noLaCambia() {
        val r = revision().tocar(0.05f, 0.05f, radio = 0.05f)
        assertNotNull(r.referencia)
        assertEquals(3, r.total)
    }

    @Test
    fun agregar_sumaDeLaEspecieElegida_conElTamanoTipico() {
        val r = revision().agregar(0.8f, 0.8f, Especie.CHOLGA)
        assertEquals(2, r.cholgas)
        val nueva = r.detecciones.last()
        assertEquals(OrigenDeteccion.OPERARIO, nueva.origen)
        assertNull(nueva.especieModelo)
        assertNull(nueva.confianza)
        assertEquals(0.1f, nueva.ancho, 1e-6f)
        assertEquals(0.8f, nueva.centroX, 1e-6f)
        assertTrue(r.editado)
    }

    @Test
    fun agregarEnElBorde_quedaDentroDeLaFoto() {
        val nueva = revision().agregar(0.99f, 0.0f, Especie.CHORITO).detecciones.last()
        assertTrue(nueva.x >= 0f && nueva.x + nueva.ancho <= 1f + 1e-6f)
        assertTrue(nueva.y >= 0f && nueva.y + nueva.alto <= 1f + 1e-6f)
    }

    @Test
    fun quitarUnaAgregadaPorElOperario_laBorraDelTodo() {
        val r = revision().agregar(0.8f, 0.8f, Especie.CHOLGA)
        val sinElla = r.tocar(0.8f, 0.8f, radio = 0.05f)
        assertEquals(1, sinElla.cholgas)
        assertEquals(4, sinElla.detecciones.size)
        assertTrue(sinElla.detecciones.none { it.eliminada })
    }

    @Test
    fun deshacer_vuelveAlEstadoAnterior() {
        val r = revision().tocar(0.3f, 0.3f, radio = 0.05f).agregar(0.8f, 0.8f, Especie.CHORITO)
        val atras = r.deshacer().deshacer()
        assertEquals(2, atras.choritos)
        assertEquals(1, atras.cholgas)
        assertFalse(atras.puedeDeshacer)
        assertFalse(atras.editado)
    }

    @Test
    fun porMetro_usaElTramo_yLasCholgasPuedenSerCero() {
        val r = revision()
        assertEquals(4, r.choritosPorMetro(50))
        assertEquals(2, r.cholgasPorMetro(50))
        assertNull(r.choritosPorMetro(null))
        assertNull(r.cholgasPorMetro(0))
        val sinCholgas = r.tocar(0.5f, 0.7f, radio = 0.05f)
        assertEquals(0, sinCholgas.cholgasPorMetro(50))
    }

    @Test
    fun sinChoritos_noHayConteoPorMetro() {
        val r = revision().tocar(0.3f, 0.3f, 0.05f).tocar(0.6f, 0.3f, 0.05f)
        assertEquals(0, r.choritos)
        assertNull(r.choritosPorMetro(100))
    }

    @Test
    fun confianzaBaja_pideRevisar() {
        val r = revision(confianza = 0.4f)
        assertEquals(0.4f, r.confianzaPromedio!!, 1e-6f)
        assertTrue(r.avisos.any { it.startsWith("Revisa el conteo") })
    }

    @Test
    fun sinReferencia_avisaQueNoHayCalibre() {
        val r = revision(conReferencia = false, mmPorPx = null)
        assertNull(r.referencia)
        assertTrue(r.avisos.any { "40 mm" in it })
    }

    @Test
    fun referenciaNoCuadrada_avisaFotoInclinada() {
        assertTrue(revision(mmPorPx = null).avisos.any { "inclinada" in it })
    }

    @Test
    fun conElDetectorSimulado_cuenta36Choritos4Cholgas() {
        val r = RevisionConteo.desde(ResultadoDeteccion(DetectorSimulado.generar(1000, 800), DetectorSimulado.VERSION, 0))
        assertEquals(DetectorSimulado.CHORITOS, r.choritos)
        assertEquals(DetectorSimulado.CHOLGAS, r.cholgas)
        assertNotNull(r.referencia)
    }

    @Test
    fun tocarDentroDelRecuadro_lejosDelCentro_tambienCambiaLaEspecie() {
        // Chorito grande (0,2 × 0,2) centrado en 0,5; el toque cae dentro del recuadro, fuera del radio del centro
        val r = RevisionConteo.desde(ResultadoDeteccion(listOf(det(Especie.CHORITO, 0.5f, 0.5f, lado = 0.2f)), "prueba", 0))
            .tocar(0.56f, 0.44f, radio = 0.02f)
        assertEquals(1, r.cholgas)
    }

    @Test
    fun tocarElBordeDelRecuadro_noLoToma() {
        val r = RevisionConteo.desde(ResultadoDeteccion(listOf(det(Especie.CHORITO, 0.5f, 0.5f, lado = 0.2f)), "prueba", 0))
        assertNull(r.cual(0.405f, 0.5f, radio = 0.02f))
    }

    @Test
    fun recuadrosEncimados_ganaElDeCentroMasCercano() {
        val r = RevisionConteo.desde(
            ResultadoDeteccion(
                listOf(det(Especie.CHORITO, 0.4f, 0.5f, lado = 0.3f), det(Especie.CHORITO, 0.6f, 0.5f, lado = 0.3f)),
                "prueba", 0,
            ),
        )
        assertEquals(1, r.cual(0.53f, 0.5f, radio = 0.01f))
    }

    @Test
    fun tocarOAgregar_sobreUnaConchaLaCambia_yEnUnHuecoAgrega() {
        val r = revision()
        val cambiada = r.tocarOAgregar(0.3f, 0.3f, 0.05f, 1f, Especie.CHORITO)
        assertEquals(1, cambiada.choritos)
        assertEquals(2, cambiada.cholgas)
        val agregada = r.tocarOAgregar(0.85f, 0.85f, 0.05f, 1f, Especie.CHORITO)
        assertEquals(3, agregada.choritos)
        assertEquals(OrigenDeteccion.OPERARIO, agregada.detecciones.last().origen)
    }

    @Test
    fun tallaMedia_porEspecie_soloDeLasVigentesMedidas() {
        val r = RevisionConteo.desde(
            ResultadoDeteccion(
                listOf(
                    det(Especie.CHORITO, 0.2f, 0.2f), det(Especie.CHORITO, 0.5f, 0.2f),
                    det(Especie.CHORITO, 0.8f, 0.2f), det(Especie.CHOLGA, 0.5f, 0.7f),
                ),
                "prueba", 0,
            ),
            largosMm = listOf(50.0, 60.0, null, 70.0),
        )
        assertEquals(55.0, r.tallaMediaMm(Especie.CHORITO)!!, 1e-9)
        assertEquals(70.0, r.tallaMediaMm(Especie.CHOLGA)!!, 1e-9)
        // Al pasar el de 60 mm a cholga cambian los dos promedios
        val corregida = r.tocar(0.5f, 0.2f, 0.05f)
        assertEquals(50.0, corregida.tallaMediaMm(Especie.CHORITO)!!, 1e-9)
        assertEquals(65.0, corregida.tallaMediaMm(Especie.CHOLGA)!!, 1e-9)
    }

    @Test
    fun sinCalibre_noHayTalla() {
        assertNull(revision().tallaMediaMm(Especie.CHORITO))
    }
}
