package com.example.ecofood.ui.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.ui.components.ProductCard

@Composable
fun ProductsScreen(
    estado: ProductosUiState,
    modifier: Modifier = Modifier,
    onAgregar: () -> Unit,
    onEditar: (Producto) -> Unit,
    onEliminar: (Producto) -> Unit,
    onReintentar: () -> Unit,
    onConsumido: (Producto) -> Unit = {}
) {
    var eliminarId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }
    var consumirId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    val productosVisibles = estado.productos.filter { producto ->
        val coincideNombre = producto.nombre.contains(busqueda.trim(), ignoreCase = true)
        val coincideEstado = when (filtro) {
            "Por vencer" -> estado.estadoDe(producto) == EstadoProducto.POR_VENCER
            "Vencidos" -> estado.estadoDe(producto) == EstadoProducto.VENCIDO
            "Vigentes" -> estado.estadoDe(producto) == EstadoProducto.VIGENTE
            "Consumidos" -> estado.estadoDe(producto) == EstadoProducto.CONSUMIDO
            else -> true
        }
        coincideNombre && coincideEstado
    }

    val productoConsumir = estado.productos.firstOrNull {
        it.id == consumirId
    }
    val productoEliminar = estado.productos.firstOrNull {
        it.id == eliminarId
    }

    val habilitado = !estado.guardando &&
            estado.eliminandoId == null &&
            !estado.conectando &&
            !estado.cargando

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Mis Productos",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text("${estado.productos.size} productos registrados")

            Text(
                if (estado.conexion == null) {
                    "Inventario de este dispositivo"
                } else {
                    "Inventario del servidor · usuario ${estado.conexion.idUsuario}"
                }
            )

            if (estado.conexion != null) {
                TextButton(
                    onClick = onReintentar,
                    enabled = habilitado
                ) {
                    Text("Actualizar desde el servidor")
                }
            }
        }

        item {
            Button(
                onClick = onAgregar,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Agregar producto")
            }
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar alimento") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Por vencer", "Vencidos", "Vigentes", "Consumidos").forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }
        }

        if (estado.cargando) {
            item {
                CircularProgressIndicator()
            }
        }

        if (estado.errorLista != null) {
            item {
                Text(
                    text = estado.errorLista,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = onReintentar) {
                    Text("Reintentar")
                }
            }
        } else if (!estado.cargando && estado.productos.isEmpty()) {
            item {
                Text("Todavía no tienes productos. Agrega tu primer alimento.")
            }
        } else if (!estado.cargando && productosVisibles.isEmpty()) {
            item { Text("No se encontraron alimentos con esa búsqueda o filtro.") }
        }

        items(productosVisibles, key = { it.id }) { producto ->
            Column {
                ProductCard(
                    nombreProducto = producto.nombre,
                    categoria = producto.categoria,
                    cantidad = producto.cantidad,
                    diasRestantes = diasParaVencer(
                        producto.fechaVencimiento,
                        estado.fechaHoy
                    ),
                    estadoServidor = estado.estadoDe(producto)
                )

                if (estado.conexion != null) {
                    Text(
                        text = "ID del alimento: ${producto.id}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (producto.nota.isNotBlank()) {
                    Text(
                        text = "Nota: ${producto.nota}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (
                        estado.conexion != null &&
                        estado.estadoDe(producto) != EstadoProducto.CONSUMIDO
                    ) {
                        TextButton(
                            onClick = { consumirId = producto.id },
                            enabled = habilitado
                        ) {
                            Text(
                                if (estado.eliminandoId == producto.id && estado.marcandoConsumido) {
                                    "Marcando…"
                                } else {
                                    "Consumido"
                                }
                            )
                        }
                    }

                    TextButton(
                        onClick = { onEditar(producto) },
                        enabled = habilitado
                    ) {
                        Text("Editar")
                    }

                    TextButton(
                        onClick = { eliminarId = producto.id },
                        enabled = habilitado
                    ) {
                        Text(
                            text = if (estado.eliminandoId == producto.id && !estado.marcandoConsumido) {
                                "Eliminando…"
                            } else {
                                "Eliminar"
                            },
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (productoConsumir != null) {
        AlertDialog(
            onDismissRequest = { consumirId = null },
            title = { Text("Marcar como consumido") },
            text = {
                Text(
                    "¿Ya consumiste ${productoConsumir.nombre}? " +
                            "Se quitará de las alertas de vencimiento."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        consumirId = null
                        onConsumido(productoConsumir)
                    },
                    enabled = habilitado
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { consumirId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (productoEliminar != null) {
        AlertDialog(
            onDismissRequest = { eliminarId = null },
            title = { Text("Eliminar producto") },
            text = {
                Text(
                    "¿Quieres eliminar ${productoEliminar.nombre} " +
                            "de tus productos?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        eliminarId = null
                        onEliminar(productoEliminar)
                    },
                    enabled = habilitado
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { eliminarId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
