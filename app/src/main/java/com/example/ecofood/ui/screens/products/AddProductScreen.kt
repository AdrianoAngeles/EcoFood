package com.example.ecofood.ui.screens.products

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ecofood.ui.components.FormField
import com.example.ecofood.ui.theme.EcoVerde
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    modifier: Modifier = Modifier,
    alVolver: () -> Unit = {}
) {
    var nombreProducto by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("") }
    var mostrarMenuCategoria by remember { mutableStateOf(false) }
    var cantidad by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var fechaVencimiento by remember { mutableStateOf<Long?>(null) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Agregar Producto",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Registra un alimento para no olvidarlo",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        FormField(
            icono = Icons.Default.Inventory2,
            titulo = "Nombre del producto"
        ) {
            OutlinedTextField(
                value = nombreProducto,
                onValueChange = { nombreProducto = it },
                placeholder = { Text("Ej. Leche Gloria, Yogurt...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        FormField(
            icono = Icons.Default.LocalOffer,
            titulo = "Categoría"
        ) {
            Box {
                OutlinedTextField(
                    value = categoriaSeleccionada.ifEmpty { "Selecciona una categoría" },
                    onValueChange = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarMenuCategoria = true },
                    enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    }
                )

                DropdownMenu (
                    expanded = mostrarMenuCategoria,
                    onDismissRequest = { mostrarMenuCategoria = false }
                ) {
                    listOf("Lácteos", "Carnes", "Frutas", "Verduras", "Panadería", "Bebidas").forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                categoriaSeleccionada = categoria
                                mostrarMenuCategoria = false
                            }
                        )
                    }
                }
            }
        }

        FormField(
            icono = Icons.Default.Numbers,
            titulo = "Cantidad"
        ) {
            OutlinedTextField(
                value = cantidad,
                onValueChange = { texto ->
                    if (texto.all { it.isDigit() }) {
                        cantidad = texto
                    }
                },
                placeholder = { Text("Ej. 1, 2, 3...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        FormField(
            icono = Icons.Default.Notes,
            titulo = "Notas (opcional)"
        ) {
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                placeholder = { Text("Ej. En la refri, abierto...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )
        }

        FormField(
            icono = Icons.Default.CalendarMonth,
            titulo = "Fecha de vencimiento"
        ) {
            OutlinedTextField(
                value = fechaVencimiento?.let { formatearFecha(it) } ?: "",
                onValueChange = { },
                placeholder = { Text("Selecciona la fecha...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarDatePicker = true },
                enabled = false,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (fechaVencimiento != null) {
                        IconButton (onClick = { fechaVencimiento = null }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar fecha")
                        }
                    } else {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                    }
                }
            )
        }

        Button (
            onClick = {
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EcoVerde,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Guardar producto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = "← Volver a Mis Productos",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 8.dp)
                .clickable { alVolver() }
        )
    }

    if (mostrarDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fechaVencimiento
        )

        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        fechaVencimiento = datePickerState.selectedDateMillis
                        mostrarDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

fun formatearFecha(millis: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formato.format(Date(millis))
}