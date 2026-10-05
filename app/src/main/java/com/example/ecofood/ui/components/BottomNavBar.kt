package com.example.ecofood.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val ruta: String,
    val label: String,
    val iconoSeleccionado: ImageVector,
    val iconoNoSeleccionado: ImageVector
)
val itemsBottomNav = listOf(
    BottomNavItem(
        ruta = "home",
        label = "Inicio",
        iconoSeleccionado = Icons.Filled.Home,
        iconoNoSeleccionado = Icons.Outlined.Home
    ),
    BottomNavItem(
        ruta = "products",
        label = "Mis Productos",
        iconoSeleccionado = Icons.Filled.ShoppingCart,
        iconoNoSeleccionado = Icons.Outlined.ShoppingCart
    ),
    BottomNavItem(
        ruta = "notifications",
        label = "Notificaciones",
        iconoSeleccionado = Icons.Filled.Notifications,
        iconoNoSeleccionado = Icons.Outlined.Notifications
    ),
    BottomNavItem(
        ruta = "profile",
        label = "Perfil",
        iconoSeleccionado = Icons.Filled.Person,
        iconoNoSeleccionado = Icons.Outlined.Person
    )
)

@Composable
fun BottomNavBar(
    rutaActual: String,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        itemsBottomNav.forEach { item ->
            val seleccionado = rutaActual == item.ruta

            NavigationBarItem(
                selected = seleccionado,
                enabled = habilitado,
                onClick = { onItemClick(item.ruta) },
                icon = {
                    Icon(
                        imageVector = if (seleccionado) item.iconoSeleccionado
                        else item.iconoNoSeleccionado,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(text = item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}