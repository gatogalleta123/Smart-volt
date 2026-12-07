package com.example.smartvolt.ui.components.botones

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsEnabled
import com.example.smartvolt.ui.theme.SmartVoltTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Prueba visible e interactiva de un componente reutilizable de la interfaz. */
class BotonContornoTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun muestraElTextoYEjecutaLaAccionCuandoEstaHabilitado() {
        var clicks = 0

        composeRule.setContent {
            SmartVoltTheme(dynamicColor = false) {
                BotonContorno(texto = "Ver historial", onClick = { clicks++ })
            }
        }

        composeRule.onNodeWithText("Ver historial")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun noEjecutaLaAccionCuandoEstaDeshabilitado() {
        var clicks = 0

        composeRule.setContent {
            SmartVoltTheme(dynamicColor = false) {
                BotonContorno(
                    texto = "Acción no disponible",
                    onClick = { clicks++ },
                    enabled = false
                )
            }
        }

        composeRule.onNodeWithText("Acción no disponible").assertIsNotEnabled()
        assertEquals(0, clicks)
    }
}
