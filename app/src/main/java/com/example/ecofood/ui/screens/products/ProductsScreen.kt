package com.example.ecofood.ui.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.ui.components.ProductCard

@Composable
fun ProductsScreen(
    estado: ProductosUiState,
    modifier: Modifier = Modifier,
    onAgregar: () -> Unit,
    onEditar: (Producto) -> Unit,
    onEliminar: (Producto) -> Unit,
    onReintentar: () -> Unit
) {
    var eliminarId by rememberSaveable { mutableStateOf<Long?>(null) }
    val productoEliminar = estado.productos.firstOrNull { it.id == eliminarId }
    val habilitado = !estado.guardando && estado.eliminandoId == null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mis Productos", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Text("${estado.productos.size} productos registrados")
        }
        item {
            Button(onClick = onAgregar, enabled = habilitado, modifier = Modifier.fillMaxWidth()) { Text("+ Agregar producto") }
        }
        if (estado.cargando) {
            item { CircularProgressIndicator() }
        }
        if (estado.errorLista != null) {
            item {
                Text(estado.errorLista, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onReintentar) { Text("Reintentar") }
            }
        } else if (!estado.cargando && estado.productos.isEmpty()) {
            item { Text("Todavía no tienes productos. Agrega tu primer alimento.") }
        }
        items(estado.productos, key = { it.id }) { producto ->
            Column {
                ProductCard(
                    nombreProducto = producto.nombre,
                    categoria = producto.categoria,
                    cantidad = producto.cantidad,
                    diasRestantes = diasParaVencer(producto.fechaVencimiento, estado.fechaHoy)
                )
                if (producto.nota.isNotBlank()) {
                    Text("Nota: ${producto.nota}", style = MaterialTheme.typography.bodySmall)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onEditar(producto) }, enabled = habilitado) { Text("Editar") }
                    TextButton(onClick = { eliminarId = producto.id }, enabled = habilitado) {
                        Text(
                            if (estado.eliminandoId == producto.id) "Eliminando…" else "Eliminar",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (productoEliminar != null) {
        AlertDialog(
            onDismissRequest = { eliminarId = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Quieres eliminar ${productoEliminar.nombre} de tus productos?") },
            confirmButton = {
                TextButton(onClick = { eliminarId = null; onEliminar(productoEliminar) }, enabled = habilitado) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { eliminarId = null }) { Text("Cancelar") } }
        )
    }
}
