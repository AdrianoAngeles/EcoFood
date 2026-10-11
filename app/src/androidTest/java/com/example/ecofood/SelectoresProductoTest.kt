package com.example.ecofood

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ecofood.data.model.ErroresProducto
import com.example.ecofood.ui.screens.products.AddProductScreen
import com.example.ecofood.ui.theme.EcoFoodTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SelectoresProductoTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun categoriaYFechaSePuedenAbrirConErroresVisibles() {
        compose.setContent {
            EcoFoodTheme {
                AddProductScreen(
                    errores = ErroresProducto(
                        categoria = "Selecciona una categoría.",
                        fecha = "Selecciona una fecha válida."
                    ),
                    alGuardar = { _, _, _, _, _ -> }
                )
            }
        }

        compose.onNodeWithText("Selecciona una categoría").performScrollTo().performClick()
        compose.onNodeWithText("Seleccionar categoría").assertIsDisplayed()
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Selecciona una categoría").assertIsDisplayed().performClick()
        compose.onNodeWithText("Lácteos").performClick()
        compose.onNodeWithText("Lácteos").assertIsDisplayed()

        compose.onNodeWithText("Selecciona la fecha...").performScrollTo().performClick()
        compose.onNodeWithText("Aceptar").assertIsDisplayed()
        compose.onNodeWithText("Cancelar").performClick()

        compose.onNodeWithText("Lácteos").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun losErroresSeActualizanSinVolverAPulsarGuardar() {
        compose.setContent {
            EcoFoodTheme {
                AddProductScreen(alGuardar = { _, _, _, _, _ -> })
            }
        }

        compose.onNodeWithText("Escribe el nombre del producto.").assertDoesNotExist()
        compose.onNodeWithText("Guardar producto").performScrollTo().performClick()
        compose.onNodeWithText("Escribe el nombre del producto.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ej. Leche Gloria, Yogurt...").performScrollTo().performTextInput("Carne")
        compose.onNodeWithText("Escribe el nombre del producto.").assertDoesNotExist()

        compose.onNodeWithText("Selecciona una categoría.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Selecciona una categoría").performScrollTo().performClick()
        compose.onNodeWithText("Carnes").performClick()
        compose.onNodeWithText("Selecciona una categoría.").assertDoesNotExist()

        compose.onNodeWithText("Ej. 1, 2, 3...").performScrollTo().performTextInput("0")
        compose.onNodeWithText("La cantidad debe ser un entero mayor que cero.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("0").performScrollTo().performTextClearance()
        compose.onNodeWithText("Ej. 1, 2, 3...").performTextInput("7")
        compose.onNodeWithText("La cantidad debe ser un entero mayor que cero.").assertDoesNotExist()
        compose.onNodeWithText("Escribe la cantidad.").assertDoesNotExist()

        compose.onNodeWithText("Selecciona una fecha válida.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Selecciona la fecha...").performScrollTo().performClick()
        compose.onNodeWithText("1").performClick()
        compose.onNodeWithText("Aceptar").performClick()
        compose.onNodeWithText("Selecciona una fecha válida.").assertDoesNotExist()

        compose.onNodeWithText("Limpiar fecha").performScrollTo().performClick()
        compose.onNodeWithText("Selecciona una fecha válida.").assertIsDisplayed()
        compose.onNodeWithText("Guardar producto").performScrollTo().assertIsDisplayed()
    }
}
