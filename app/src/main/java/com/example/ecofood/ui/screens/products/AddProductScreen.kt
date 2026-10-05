package com.example.ecofood.ui.screens.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.ErroresProducto
import com.example.ecofood.data.model.fechaIsoAMillis
import com.example.ecofood.data.model.fechaMillisAIso
import com.example.ecofood.data.model.formatearFecha
import com.example.ecofood.data.model.validarProducto
import com.example.ecofood.ui.components.FormField
import com.example.ecofood.ui.theme.EcoVerde

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    modifier: Modifier = Modifier,
    productoInicial: Producto? = null,
    errores: ErroresProducto = ErroresProducto(),
    errorGeneral: String? = null,
    guardando: Boolean = false,
    alGuardar: (String, String, String, Long?, String) -> Unit,
    alVolver: () -> Unit = {}
) {
    var nombreProducto by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.nombre ?: "") }
    var categoriaSeleccionada by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.categoria ?: "") }
    var cantidad by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.cantidad?.toString() ?: "") }
    var notas by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.nota ?: "") }
    var fechaVencimiento by rememberSaveable(productoInicial?.id) {
        mutableStateOf(productoInicial?.fechaVencimiento?.let { fechaIsoAMillis(it) })
    }
    var mostrarCategorias by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var validacionActivada by rememberSaveable(productoInicial?.id) { mutableStateOf(false) }
    val editando = productoInicial != null
    // Después del primer intento, los mensajes reflejan los datos actuales del formulario.
    val erroresActuales = if (validacionActivada || errores.tieneErrores) {
        validarProducto(
            nombre = nombreProducto,
            categoria = categoriaSeleccionada,
            cantidad = cantidad,
            fecha = fechaVencimiento?.let { fechaMillisAIso(it) },
            nota = notas
        )
    } else {
        ErroresProducto()
    }

    Column(
        modifier = modifier.fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (editando) "Editar Producto" else "Agregar Producto",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (editando) "Actualiza los datos de tu alimento" else "Registra un alimento para no olvidarlo",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FormField(icono = Icons.Default.Inventory2, titulo = "Nombre del producto") {
            OutlinedTextField(
                value = nombreProducto,
                onValueChange = { nombreProducto = it },
                placeholder = { Text("Ej. Leche Gloria, Yogurt...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                enabled = !guardando,
                isError = erroresActuales.nombre != null
            )
            ErrorCampo(erroresActuales.nombre)
        }

        FormField(icono = Icons.Default.LocalOffer, titulo = "Categoría") {
            OutlinedButton(
                onClick = { mostrarCategorias = true },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (erroresActuales.categoria != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                ),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = categoriaSeleccionada.ifBlank { "Selecciona una categoría" },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (categoriaSeleccionada.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            ErrorCampo(erroresActuales.categoria)
        }

        FormField(icono = Icons.Default.Numbers, titulo = "Cantidad") {
            OutlinedTextField(
                value = cantidad,
                onValueChange = { texto -> if (texto.all { it in '0'..'9' }) cantidad = texto },
                placeholder = { Text("Ej. 1, 2, 3...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = !guardando,
                isError = erroresActuales.cantidad != null
            )
            ErrorCampo(erroresActuales.cantidad)
        }

        FormField(icono = Icons.Default.Notes, titulo = "Notas (opcional)") {
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                placeholder = { Text("Ej. En la refri, abierto...") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4,
                enabled = !guardando,
                isError = erroresActuales.nota != null
            )
            ErrorCampo(erroresActuales.nota)
        }

        FormField(icono = Icons.Default.CalendarMonth, titulo = "Fecha de vencimiento") {
            OutlinedButton(
                onClick = { mostrarDatePicker = true },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (erroresActuales.fecha != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                ),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = fechaVencimiento?.let { formatearFecha(it) } ?: "Selecciona la fecha...",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (fechaVencimiento == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            ErrorCampo(erroresActuales.fecha)
            if (fechaVencimiento != null) {
                TextButton(onClick = { fechaVencimiento = null }, enabled = !guardando) { Text("Limpiar fecha") }
            }
        }

        if (errorGeneral != null) {
            Text(errorGeneral, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                validacionActivada = true
                alGuardar(nombreProducto, categoriaSeleccionada, cantidad, fechaVencimiento, notas)
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EcoVerde, contentColor = Color.White)
        ) {
            if (guardando) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text(
                    text = if (editando) "Guardar cambios" else "Guardar producto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        TextButton(onClick = alVolver, enabled = !guardando) { Text("← Volver a Mis Productos") }
    }

    if (mostrarCategorias) {
        val categorias = (listOf("Lácteos", "Carnes", "Frutas", "Verduras", "Panadería", "Bebidas", "Proteínas", "Otros") +
            listOfNotNull(productoInicial?.categoria)).distinct()
        AlertDialog(
            onDismissRequest = { mostrarCategorias = false },
            title = { Text("Seleccionar categoría") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()).selectableGroup()
                ) {
                    categorias.forEach { categoria ->
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(
                                    selected = categoriaSeleccionada == categoria,
                                    role = Role.RadioButton,
                                    onClick = {
                                        categoriaSeleccionada = categoria
                                        mostrarCategorias = false
                                    }
                                ).padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = categoriaSeleccionada == categoria, onClick = null)
                            Text(categoria, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { mostrarCategorias = false }) { Text("Cancelar") }
            }
        )
    }

    if (mostrarDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = fechaVencimiento)
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        fechaVencimiento = datePickerState.selectedDateMillis
                        mostrarDatePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun ErrorCampo(mensaje: String?) {
    if (mensaje != null) {
        Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}
