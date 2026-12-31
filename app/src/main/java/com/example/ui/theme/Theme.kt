package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class SomatrixStyle(
    val colorway: Colorway = Colorway.RED_MATRIX,
    val darkMode: Boolean = true,
    val oledTrueBlack: Boolean = false,
    val dyslexiaFriendly: Boolean = false,
    val reducedMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val oneHandedMode: Boolean = false,
    val dotMatrixColor: Color = Color(0xFF28282E),
    val severityMild: Color = Color(0xFF4CAF50),
    val severityMod: Color = Color(0xFFFFB000),
    val severityHigh: Color = Color(0xFFD71921)
)

val LocalSomatrixStyle = staticCompositionLocalOf { SomatrixStyle() }

private val SomatrixShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SomatrixTheme(
    colorway: Colorway = Colorway.RED_MATRIX,
    darkMode: Boolean = true,
    oledTrueBlack: Boolean = false,
    dyslexiaFriendly: Boolean = false,
    reducedMotion: Boolean = false,
    hapticsEnabled: Boolean = true,
    oneHandedMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = when (colorway) {
        Colorway.RED_MATRIX -> if (darkMode) RedMatrixDark else RedMatrixLight
        Colorway.AMBER_CRT -> if (darkMode) AmberCrtDark else AmberCrtLight
        Colorway.PHOSPHOR_GREEN -> if (darkMode) PhosphorDark else PhosphorLight
        Colorway.BLUEPRINT_BLUE -> if (darkMode) BlueprintDark else BlueprintLight
        Colorway.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkMode) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkMode) RedMatrixDark else RedMatrixLight
            }
        }
    }

    val colorScheme = if (darkMode && oledTrueBlack) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color(0xFF070708),
            surfaceVariant = Color(0xFF101012),
            outlineVariant = Color(0xFF1C1C20)
        )
    } else baseScheme

    val dotColor = if (darkMode) {
        colorScheme.onBackground.copy(alpha = if (oledTrueBlack) 0.06f else 0.09f)
    } else {
        colorScheme.onBackground.copy(alpha = 0.08f)
    }

    val severityMild = when (colorway) {
        Colorway.AMBER_CRT -> Color(0xFFC9B063)
        Colorway.PHOSPHOR_GREEN -> Color(0xFF28B86A)
        Colorway.BLUEPRINT_BLUE -> Color(0xFF4CC9F0)
        else -> Color(0xFF3FA36C)
    }
    val severityMod = when (colorway) {
        Colorway.BLUEPRINT_BLUE -> Color(0xFF6B8DD6)
        else -> Color(0xFFE09F1F)
    }
    val severityHigh = if (colorway == Colorway.PHOSPHOR_GREEN) Color(0xFFFF6B4A) else colorScheme.primary

    val style = SomatrixStyle(
        colorway = colorway,
        darkMode = darkMode,
        oledTrueBlack = oledTrueBlack,
        dyslexiaFriendly = dyslexiaFriendly,
        reducedMotion = reducedMotion,
        hapticsEnabled = hapticsEnabled,
        oneHandedMode = oneHandedMode,
        dotMatrixColor = dotColor,
        severityMild = severityMild,
        severityMod = severityMod,
        severityHigh = severityHigh
    )

    CompositionLocalProvider(LocalSomatrixStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = createSomatrixTypography(dyslexiaFriendly),
            shapes = SomatrixShapes,
            content = content
        )
    }
}
