package com.example.ecofood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ecofood.ui.components.BottomNavBar
import com.example.ecofood.ui.screens.home.HomeScreen
import com.example.ecofood.ui.screens.notifications.NotificationsScreen
import com.example.ecofood.ui.screens.products.AddProductScreen
import com.example.ecofood.ui.screens.products.ProductsScreen
import com.example.ecofood.ui.screens.profile.ProfileScreen
import com.example.ecofood.ui.theme.EcoFoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoFoodTheme {
                EcoFoodApp()
            }
        }
    }
}

@Composable
fun EcoFoodApp() {
    var rutaActual by remember { mutableStateOf("home") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavBar(
                rutaActual = rutaActual,
                onItemClick = { nuevaRuta ->
                    rutaActual = nuevaRuta
                }
            )
        }
    ) { innerPadding ->
        when (rutaActual) {
            "home" -> HomeScreen(
                modifier = Modifier.padding(innerPadding),
                onVerTodos = { rutaActual = "products" },
                onAgregarProducto = { rutaActual = "add_product"}
            )
            "products" -> ProductsScreen(
                modifier = Modifier.padding(innerPadding)
            )
            "notifications" -> NotificationsScreen(
                modifier = Modifier.padding(innerPadding)
            )
            "profile" -> ProfileScreen(
                modifier = Modifier.padding(innerPadding)
            )
            "add_product" -> AddProductScreen(
                modifier = Modifier.padding(innerPadding),
                alVolver = { rutaActual = "products" }
            )
        }
    }
}


