package com.example.ecofood.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.ui.components.ProductCard
import com.example.ecofood.ui.screens.products.ProductosUiState
import com.example.ecofood.ui.theme.EcoVerde

@Composable
fun HomeScreen(
    estado: ProductosUiState,
    modifier: Modifier = Modifier,
    onAgregarProducto: () -> Unit = {},
    onVerTodos: () -> Unit = {},
    onReintentar: () -> Unit = {}
) {
    val estados = estado.productos.map {
        estado.estadoDe(it)
    }

    val proximos = estado.productos.filter {
        estado.estadoDe(it) == EstadoProducto.POR_VENCER
    }.take(3)

    val habilitado = !estado.cargando &&
            !estado.guardando &&
            estado.eliminandoId == null &&
            !estado.conectando

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "EcoFood",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text("Organiza tus alimentos y evita el desperdicio")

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
                onClick = onAgregarProducto,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EcoVerde,
                    contentColor = Color.White
                )
            ) {
                Text("+ Agregar producto")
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
        }

        if (!estado.cargando && estado.errorLista == null) {
            item {
                Text(
                    text = "Resumen de tus productos",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Vigentes: ${estados.count { it == EstadoProducto.VIGENTE }}"
                )
                Text(
                    "Próximos a vencer: ${estados.count { it == EstadoProducto.POR_VENCER }}"
                )
                Text(
                    "Vencidos: ${estados.count { it == EstadoProducto.VENCIDO }}"
                )

                if (estado.conexion != null) {
                    Text(
                        "Consumidos: ${estados.count { it == EstadoProducto.CONSUMIDO }}"
                    )
                }
            }
        }

        item {
            Text(
                text = "Productos próximos a vencer",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (
            !estado.cargando &&
            estado.errorLista == null &&
            proximos.isEmpty()
        ) {
            item {
                Text(
                    if (estado.productos.isEmpty()) {
                        "Agrega tu primer producto para verlo aquí."
                    } else {
                        "No tienes productos próximos a vencer."
                    }
                )
            }
        }

        items(proximos, key = { it.id }) { producto ->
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

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onVerTodos() }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ver todos Mis Productos",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Ir a Mis Productos",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}