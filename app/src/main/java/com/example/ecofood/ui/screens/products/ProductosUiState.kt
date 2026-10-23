package com.example.ecofood.ui.screens.products

import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.ErroresProducto
import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.calcularEstado
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.data.model.fechaActualLima
import com.example.ecofood.data.remote.ConexionServidor

data class ProductosUiState(
    val productos: List<Producto> = emptyList(),
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val eliminandoId: Long? = null,
    val marcandoConsumido: Boolean = false,
    val errores: ErroresProducto = ErroresProducto(),
    val errorLista: String? = null,
    val errorFormulario: String? = null,
    val guardadoId: Long? = null,
    val mensaje: String? = null,
    val fechaHoy: String = fechaActualLima(),
    val conexion: ConexionServidor? = null,
    val estadosServidor: Map<Long, String> = emptyMap(),
    val nombreUsuario: String = "",
    val conectando: Boolean = false,
    val errorConexion: String? = null,
    val correoUsuario: String = ""
) {
    fun estadoDe(producto: Producto): EstadoProducto =
        when (estadosServidor[producto.id]) {
            "vigente" -> EstadoProducto.VIGENTE
            "proximo" -> EstadoProducto.POR_VENCER
            "vencido" -> EstadoProducto.VENCIDO
            "consumido" -> EstadoProducto.CONSUMIDO
            else -> calcularEstado(
                diasParaVencer(producto.fechaVencimiento, fechaHoy)
            )
        }
}
