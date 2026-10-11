package com.example.ecofood.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ecofood.ui.screens.products.ProductosUiState

@Composable
fun ProfileScreen(
    estado: ProductosUiState = ProductosUiState(),
    onConectar: (String, String) -> Unit = { _, _ -> },
    onUsarLocal: () -> Unit = {},
    modifier: Modifier = Modifier,
    onVerProductos: () -> Unit = {},
    onVerNotificaciones: () -> Unit = {}
) {
    var mostrarConexion by rememberSaveable { mutableStateOf(false) }
    var informacion by rememberSaveable { mutableStateOf<String?>(null) }
    var estabaConectando by rememberSaveable { mutableStateOf(false) }
    var direccion by rememberSaveable {
        mutableStateOf(estado.conexion?.url ?: "http://10.0.2.2:8080")
    }
    var usuario by rememberSaveable {
        mutableStateOf(estado.conexion?.idUsuario?.toString() ?: "1")
    }

    val habilitado = !estado.guardando &&
            estado.eliminandoId == null && !estado.conectando
    val conexion = estado.conexion
    val nombre = if (conexion == null) {
        "Mi perfil local"
    } else {
        estado.nombreUsuario.ifBlank { "Usuario " + conexion.idUsuario }
    }
    val detalle = if (conexion == null) {
        "Inventario en este dispositivo"
    } else {
        estado.correoUsuario.ifBlank { "ID de usuario: " + conexion.idUsuario }
    }

    LaunchedEffect(estado.conectando, estado.errorConexion) {
        if (estado.conectando) {
            estabaConectando = true
        } else if (estabaConectando) {
            estabaConectando = false
            if (estado.errorConexion == null) {
                mostrarConexion = false
            }
        }
        if (estado.errorConexion != null) mostrarConexion = true
    }

    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Perfil",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { mostrarConexion = true },
                enabled = habilitado
            ) {
                Icon(Icons.Outlined.Settings, contentDescription = "Configurar servidor")
            }
        }
        Text(
            text = "Tu información y tu inventario, en un solo lugar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(58.dp).background(
                        MaterialTheme.colorScheme.primary, CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        detalle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (conexion == null) "Modo local" else "Inventario del servidor",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Mi información",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        OpcionPerfil(
            Icons.Outlined.PersonOutline, "Datos personales", "Revisa tu nombre y correo",
            habilitado, onClick = { informacion = "datos" }
        )
        OpcionPerfil(
            Icons.Outlined.Notifications, "Notificaciones", "Revisa tus alertas de vencimiento",
            habilitado, onClick = onVerNotificaciones
        )
        OpcionPerfil(
            Icons.Outlined.Inventory2, "Lista de productos", "Consulta tus alimentos registrados",
            habilitado, onClick = onVerProductos
        )
        OpcionPerfil(
            Icons.Outlined.Shield, "Privacidad", "Conoce dónde se guardan tus datos",
            habilitado, onClick = { informacion = "privacidad" }
        )
        OpcionPerfil(
            Icons.Outlined.HelpOutline, "Ayuda", "Conexión y uso de EcoFood",
            habilitado, onClick = { informacion = "ayuda" }
        )
        if (conexion != null) {
            Button(
                onClick = { informacion = "desconectar" },
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text("Desconectar", modifier = Modifier.padding(8.dp))
            }
        } else {
            Button(
                onClick = { mostrarConexion = true },
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Conectar al servidor", modifier = Modifier.padding(8.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (mostrarConexion) {
        AlertDialog(
            onDismissRequest = { if (habilitado) mostrarConexion = false },
            icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
            title = { Text("Conexión al servidor") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Conecta tu inventario con un usuario del servidor.")
                    conexion?.let {
                        Text("Servidor actual: " + it.url)
                        Text("Usuario actual: " + it.idUsuario)
                    }
                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        label = { Text("Dirección del servidor") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        singleLine = true,
                        enabled = habilitado,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = usuario,
                        onValueChange = { usuario = it },
                        label = { Text("ID del usuario") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = habilitado,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "En el emulador usa http://10.0.2.2:8080. " +
                            "En un celular, usa la IP de tu laptop en la misma red.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    estado.errorConexion?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    if (estado.conectando) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text("Consultando el inventario…")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onConectar(direccion, usuario) },
                    enabled = habilitado
                ) {
                    Text(if (conexion == null) "Conectar y consultar" else "Conectar de nuevo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarConexion = false },
                    enabled = habilitado
                ) { Text("Cerrar") }
            }
        )
    }

    if (informacion != null) {
        val titulo = when (informacion) {
            "datos" -> "Datos personales"
            "privacidad" -> "Tus datos en EcoFood"
            "desconectar" -> "Desconectar"
            else -> "Ayuda"
        }
        AlertDialog(
            onDismissRequest = { informacion = null },
            title = { Text(titulo) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (informacion) {
                        "datos" -> {
                            if (conexion == null) {
                                Text("Estás usando el inventario de este dispositivo.")
                                Text("Conecta al servidor para consultar tu nombre y correo.")
                            } else {
                                Text("Nombre: " + nombre)
                                Text("Correo: " + estado.correoUsuario.ifBlank { "Sin información" })
                                Text("ID del usuario: " + conexion.idUsuario)
                            }
                        }
                        "privacidad" -> {
                            Text("El inventario local se guarda en este dispositivo.")
                            Text("Al conectar al servidor, los alimentos se consultan y guardan " +
                                "en la base de datos del grupo para el usuario seleccionado.")
                            Text("Los productos locales y los del servidor se guardan por separado.")
                        }
                        "desconectar" -> Text(
                            "Volverás al inventario guardado en este dispositivo. " +
                                "Los alimentos del servidor se conservarán."
                        )
                        else -> {
                            Text("Conexión: abre ajustes y escribe la dirección del servidor " +
                                "y el ID de un usuario existente. El backend debe estar encendido.")
                            Text("Productos: agrega, edita y consulta alimentos desde Mis Productos. " +
                                "Usa Actualizar desde el servidor para recibir los últimos cambios.")
                            Text("Notificaciones: revisa los alimentos próximos a vencer y los vencidos.")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (informacion == "desconectar") onUsarLocal()
                        informacion = null
                    },
                    enabled = habilitado
                ) {
                    Text(if (informacion == "desconectar") "Desconectar" else "Entendido")
                }
            },
            dismissButton = {
                if (informacion == "desconectar") {
                    TextButton(onClick = { informacion = null }) { Text("Cancelar") }
                }
            }
        )
    }
}

@Composable
private fun OpcionPerfil(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(30.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    titulo, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    descripcion, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
