package com.example.ecofood.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecofood.data.model.EstadoProducto
import com.example.ecofood.data.model.calcularEstado
import com.example.ecofood.data.model.mensajeVencimiento
import com.example.ecofood.ui.theme.FondoPorVencer
import com.example.ecofood.ui.theme.FondoVencido
import com.example.ecofood.ui.theme.FondoVigente
import com.example.ecofood.ui.theme.IconoPorVencer
import com.example.ecofood.ui.theme.IconoVencido
import com.example.ecofood.ui.theme.IconoVigente
import com.example.ecofood.ui.theme.TextoPorVencer
import com.example.ecofood.ui.theme.TextoVencido
import com.example.ecofood.ui.theme.TextoVigente

fun iconoSegunEstado(estado: EstadoProducto): ImageVector = when (estado) {
    EstadoProducto.VENCIDO -> Icons.Default.Error
    EstadoProducto.POR_VENCER -> Icons.Default.Schedule
    EstadoProducto.VIGENTE, EstadoProducto.CONSUMIDO -> Icons.Default.CheckCircle
}

fun colorIconoSegunEstado(estado: EstadoProducto): Color = when (estado) {
    EstadoProducto.VENCIDO -> IconoVencido
    EstadoProducto.POR_VENCER -> IconoPorVencer
    EstadoProducto.VIGENTE -> IconoVigente
    EstadoProducto.CONSUMIDO -> Color.Gray
}

@Composable
fun ProductCard(
    nombreProducto: String,
    categoria: String,
    cantidad: Int,
    diasRestantes: Int,
    modifier: Modifier = Modifier,
    estadoServidor: EstadoProducto? = null
) {
    val estado = estadoServidor ?: calcularEstado(diasRestantes)

    val colorFondo = when (estado) {
        EstadoProducto.VENCIDO -> FondoVencido
        EstadoProducto.POR_VENCER -> FondoPorVencer
        EstadoProducto.VIGENTE -> FondoVigente
        EstadoProducto.CONSUMIDO -> MaterialTheme.colorScheme.surfaceVariant
    }

    val colorTexto = when (estado) {
        EstadoProducto.VENCIDO -> TextoVencido
        EstadoProducto.POR_VENCER -> TextoPorVencer
        EstadoProducto.VIGENTE -> TextoVigente
        EstadoProducto.CONSUMIDO -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val textoVencimiento = if (estado == EstadoProducto.CONSUMIDO) {
        "Consumido"
    } else {
        mensajeVencimiento(diasRestantes)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = colorIconoSegunEstado(estado).copy(alpha = 0.15f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoSegunEstado(estado),
                    contentDescription = null,
                    tint = colorIconoSegunEstado(estado),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = nombreProducto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = textoVencimiento,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorTexto
                )
                Text(
                    text = "$categoria • $cantidad unidades",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}