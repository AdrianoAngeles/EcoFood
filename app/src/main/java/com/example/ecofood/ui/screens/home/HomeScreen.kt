package com.example.ecofood.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecofood.ui.components.ProductCard
import com.example.ecofood.ui.theme.EcoVerde

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onAgregarProducto: () -> Unit = {},
    onVerTodos: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "EcoFood",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = "Organiza tus alimentos y evita el desperdicio")
        Button(
            onClick = onAgregarProducto,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = EcoVerde,
                contentColor = Color.White
            )
        ) {
            Text(text = "+ Agregar producto")
        }
        Text(
            text = "Productos próximos a vencer",
            style = MaterialTheme.typography.titleLarge
        )
        ProductCard(
            nombreProducto = "Yogurt natural",
            categoria = "Lácteos",
            cantidad = 8,
            diasRestantes = 2
        )
        ProductCard(
            nombreProducto = "Leche fresca",
            categoria = "Lácteos",
            cantidad = 12,
            diasRestantes = 3
        )
        ProductCard(
            nombreProducto = "Huevos",
            categoria = "Proteínas",
            cantidad = 6,
            diasRestantes = 0
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row (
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
                fontWeight = FontWeight.SemiBold,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Ir a Mis Productos",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}