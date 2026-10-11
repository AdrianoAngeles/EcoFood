package com.example.ecofood.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class EstadoProducto {
    VENCIDO,
    POR_VENCER,
    VIGENTE,
    CONSUMIDO
}
data class ErroresProducto(
    val nombre: String? = null,
    val categoria: String? = null,
    val cantidad: String? = null,
    val fecha: String? = null,
    val nota: String? = null
) {
    val tieneErrores: Boolean
        get() = listOf(nombre, categoria, cantidad, fecha, nota).any { it != null }
}

private const val MILLIS_POR_DIA = 86_400_000L

private fun formatoUtc(patron: String) = SimpleDateFormat(patron, Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
    isLenient = false
}

fun fechaActualLima(ahora: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("America/Lima")
    }.format(Date(ahora))

fun fechaIsoAMillis(fecha: String): Long? {
    if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(fecha)) return null
    if (fecha.take(4).toInt() !in 1000..9999) return null
    return try {
        formatoUtc("yyyy-MM-dd").parse(fecha)?.time
    } catch (_: java.text.ParseException) {
        null
    }
}

// DatePicker entrega la fecha seleccionada a medianoche UTC.
// Se usa UTC al convertirla para que en Perú no retroceda un día.
fun fechaMillisAIso(millis: Long): String = formatoUtc("yyyy-MM-dd").format(Date(millis))

fun formatearFecha(millis: Long): String = formatoUtc("dd/MM/yyyy").format(Date(millis))

fun diasParaVencer(fecha: String, hoy: String = fechaActualLima()): Int {
    val vencimiento = requireNotNull(fechaIsoAMillis(fecha)) { "Fecha de vencimiento inválida" }
    val fechaHoy = requireNotNull(fechaIsoAMillis(hoy)) { "Fecha actual inválida" }
    return ((vencimiento - fechaHoy) / MILLIS_POR_DIA).toInt()
}

fun calcularEstado(diasRestantes: Int): EstadoProducto = when {
    diasRestantes < 0 -> EstadoProducto.VENCIDO
    diasRestantes <= 30 -> EstadoProducto.POR_VENCER
    else -> EstadoProducto.VIGENTE
}

fun mensajeVencimiento(diasRestantes: Int): String = when {
    diasRestantes < 0 -> "Producto vencido"
    diasRestantes == 0 -> "Vence hoy"
    diasRestantes == 1 -> "Vence mañana"
    else -> "Vence en $diasRestantes días"
}

fun validarProducto(
    nombre: String,
    categoria: String,
    cantidad: String,
    fecha: String?,
    nota: String
): ErroresProducto = ErroresProducto(
    nombre = when {
        nombre.isBlank() -> "Escribe el nombre del producto."
        nombre.trim().length > 100 -> "Usa como máximo 100 caracteres."
        else -> null
    },
    categoria = when {
        categoria.isBlank() -> "Selecciona una categoría."
        categoria.trim().length > 50 -> "Usa como máximo 50 caracteres."
        else -> null
    },
    cantidad = when {
        cantidad.isBlank() -> "Escribe la cantidad."
        cantidad.toIntOrNull()?.let { it > 0 } != true -> "La cantidad debe ser un entero mayor que cero."
        else -> null
    },
    fecha = if (fecha == null || fechaIsoAMillis(fecha) == null) "Selecciona una fecha válida." else null,
    nota = if (nota.trim().length > 255) "Usa como máximo 255 caracteres." else null
)
