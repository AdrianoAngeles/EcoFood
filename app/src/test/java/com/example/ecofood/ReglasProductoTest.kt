package com.example.ecofood

import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.calcularEstado
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.data.model.fechaActualLima
import com.example.ecofood.data.model.fechaIsoAMillis
import com.example.ecofood.data.model.fechaMillisAIso
import com.example.ecofood.data.model.formatearFecha
import com.example.ecofood.data.model.mensajeVencimiento
import com.example.ecofood.data.model.validarProducto
import org.junit.Assert.*
import org.junit.Test
import java.util.TimeZone

class ReglasProductoTest {
    @Test
    fun respetaElLimiteDeTreintaDiasYNoMarcaHoyComoVencido() {
        val hoy = "2026-10-04"

        assertEquals(EstadoProducto.VENCIDO, calcularEstado(diasParaVencer("2026-10-03", hoy)))
        assertEquals(EstadoProducto.POR_VENCER, calcularEstado(diasParaVencer(hoy, hoy)))
        assertEquals("Vence hoy", mensajeVencimiento(diasParaVencer(hoy, hoy)))

        // A los 30 días todavía está próximo a vencer.
        assertEquals(EstadoProducto.POR_VENCER, calcularEstado(diasParaVencer("2026-11-03", hoy)))

        // A los 31 días está vigente.
        assertEquals(EstadoProducto.VIGENTE, calcularEstado(diasParaVencer("2026-11-04", hoy)))
    }

    @Test
    fun usaLaFechaDeLimaAlCambiarElDiaEnUtc() {
        val medianocheUtc = requireNotNull(fechaIsoAMillis("2026-10-04"))
        assertEquals("2026-10-03", fechaActualLima(medianocheUtc))
        assertEquals("2026-10-03", fechaActualLima(medianocheUtc + 5 * 3_600_000L - 1))
        assertEquals("2026-10-04", fechaActualLima(medianocheUtc + 5 * 3_600_000L))
    }

    @Test
    fun laFechaDelSelectorNoRetrocedeUnDiaEnPeru() {
        val anterior = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"))
            val seleccion = requireNotNull(fechaIsoAMillis("2026-10-08"))
            assertEquals("08/10/2026", formatearFecha(seleccion))
            assertEquals("2026-10-08", fechaMillisAIso(seleccion))
        } finally {
            TimeZone.setDefault(anterior)
        }
    }

    @Test
    fun rechazaFechasInexistentesYRespetaElAnioBisiesto() {
        assertNull(fechaIsoAMillis("2026-02-29"))
        assertNull(fechaIsoAMillis("2026-04-31"))
        assertNull(fechaIsoAMillis("2026-10-08extra"))
        assertNull(fechaIsoAMillis("08/10/2026"))
        assertNotNull(fechaIsoAMillis("2028-02-29"))
        assertEquals(2, diasParaVencer("2028-03-01", "2028-02-28"))
    }

    @Test
    fun indicaCadaDatoObligatorioQueFalta() {
        val errores = validarProducto(" ", "", "", null, "")
        assertNotNull(errores.nombre)
        assertNotNull(errores.categoria)
        assertNotNull(errores.cantidad)
        assertNotNull(errores.fecha)
        assertNull(errores.nota)
    }

    @Test
    fun rechazaCeroNegativosDecimalesYDesbordamiento() {
        listOf("0", "-2", "1.5", "2147483648").forEach { cantidad ->
            assertNotNull(validarProducto("Yogur", "Lácteos", cantidad, "2026-10-08", "").cantidad)
        }
        assertFalse(validarProducto("Yogur", "Lácteos", "8", "2026-10-08", "").tieneErrores)
    }
}
