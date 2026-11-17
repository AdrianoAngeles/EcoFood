package com.example.ecofood.ui.screens.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.ui.components.ProductCard
import com.example.ecofood.ui.screens.products.ProductosUiState

@Composable
fun NotificationsScreen(
    estado: ProductosUiState,
    modifier: Modifier = Modifier,
    onReintentar: () -> Unit = {},
    avisosPermitidos: Boolean = true,
    onActivarAvisos: () -> Unit = {}
) {
    val alertas = estado.productos.filter {
        estado.estadoDe(it) in listOf(
            EstadoProducto.POR_VENCER,
            EstadoProducto.VENCIDO
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Alertas de vencimiento",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Revisa los alimentos próximos a vencer y los vencidos.")
            Text(
                if (estado.conexion == null) "Inventario de este dispositivo"
                else "Inventario del servidor · usuario ${estado.conexion.idUsuario}"
            )
            if (!avisosPermitidos) {
                Text("Activa los avisos para recibir recordatorios aunque cierres la app.")
                TextButton(onClick = onActivarAvisos) { Text("Activar avisos") }
            } else {
                Text("Recibirás un aviso si algún alimento vence en los próximos 3 días.")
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
        } else if (!estado.cargando && alertas.isEmpty()) {
            item {
                Text("No tienes alertas de vencimiento.")
            }
        }

        items(alertas, key = { it.id }) { producto ->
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
        }
    }
}
