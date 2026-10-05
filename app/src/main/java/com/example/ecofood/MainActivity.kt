package com.example.ecofood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ecofood.data.local.AppDatabase
import com.example.ecofood.data.repository.ProductoRepository
import com.example.ecofood.ui.components.BottomNavBar
import com.example.ecofood.ui.screens.home.HomeScreen
import com.example.ecofood.ui.screens.notifications.NotificationsScreen
import com.example.ecofood.ui.screens.products.AddProductScreen
import com.example.ecofood.ui.screens.products.ProductoViewModel
import com.example.ecofood.ui.screens.products.ProductsScreen
import com.example.ecofood.ui.screens.profile.ProfileScreen
import com.example.ecofood.ui.theme.EcoFoodTheme
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase.obtenerInstancia(applicationContext)
        val factory = viewModelFactory {
            initializer {
                ProductoViewModel(ProductoRepository(db.productoDao()))
            }
        }
        setContent {
            EcoFoodTheme {
                val productoViewModel: ProductoViewModel = viewModel(factory = factory)
                EcoFoodApp(productoViewModel, lifecycle)
            }
        }
    }
}

@Composable
fun EcoFoodApp(viewModel: ProductoViewModel, lifecycle: Lifecycle) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var rutaActual by rememberSaveable { mutableStateOf("home") }
    var editarId by rememberSaveable { mutableStateOf<Long?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val ocupado = estado.guardando || estado.eliminandoId != null

    DisposableEffect(lifecycle, viewModel) {
        val observer = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                viewModel.actualizarFecha()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(estado.guardadoId) {
        if (estado.guardadoId != null) {
            viewModel.consumirGuardado()
            editarId = null
            rutaActual = "products"
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.uiState.map { it.mensaje }.filterNotNull().collect { mensaje ->
            viewModel.consumirMensaje()
            snackbar.showSnackbar(mensaje)
        }
    }
    BackHandler(enabled = rutaActual != "home") {
        if (!ocupado) {
            rutaActual = if (rutaActual == "add_product") "products" else "home"
            editarId = null
        }
    }

    val abrirFormulario: () -> Unit = {
        editarId = null
        viewModel.prepararFormulario()
        rutaActual = "add_product"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            BottomNavBar(
                rutaActual = if (rutaActual == "add_product") "products" else rutaActual,
                habilitado = !ocupado,
                onItemClick = { nuevaRuta ->
                    editarId = null
                    viewModel.actualizarFecha()
                    rutaActual = nuevaRuta
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (rutaActual) {
            "home" -> HomeScreen(
                estado = estado,
                modifier = modifier,
                onVerTodos = { viewModel.actualizarFecha(); rutaActual = "products" },
                onAgregarProducto = abrirFormulario,
                onReintentar = viewModel::cargarProductos
            )
            "products" -> ProductsScreen(
                estado = estado,
                modifier = modifier,
                onAgregar = abrirFormulario,
                onEditar = { producto ->
                    editarId = producto.id
                    viewModel.prepararFormulario()
                    rutaActual = "add_product"
                },
                onEliminar = viewModel::eliminarProducto,
                onReintentar = viewModel::cargarProductos
            )
            "notifications" -> NotificationsScreen(estado = estado, modifier = modifier, onReintentar = viewModel::cargarProductos)
            "profile" -> ProfileScreen(modifier = modifier)
            "add_product" -> {
                val productoEditar = estado.productos.firstOrNull { it.id == editarId }
                if (editarId != null && estado.cargando) {
                    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else if (editarId != null && productoEditar == null) {
                    Column(modifier = modifier) {
                        Text("No se encontró el producto que querías editar.")
                        TextButton(onClick = { editarId = null; rutaActual = "products" }) { Text("Volver a Mis Productos") }
                    }
                } else {
                    AddProductScreen(
                        modifier = modifier,
                        productoInicial = productoEditar,
                        errores = estado.errores,
                        errorGeneral = estado.errorFormulario,
                        guardando = estado.guardando,
                        alGuardar = { nombre, categoria, cantidad, fecha, nota ->
                            viewModel.guardarProducto(productoEditar, nombre, categoria, cantidad, fecha, nota)
                        },
                        alVolver = { editarId = null; rutaActual = "products" }
                    )
                }
            }
        }
    }
}
