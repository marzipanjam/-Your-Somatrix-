package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class Colorway(val label: String, val tagline: String, val swatchHex: Color) {
    RED_MATRIX("Red Matrix", "Nothing OS mono + signal red", Color(0xFFD71921)),
    AMBER_CRT("Amber CRT", "Retro phosphor amber terminal", Color(0xFFFFB000)),
    PHOSPHOR_GREEN("Phosphor Green", "Classic telemetry green CRT", Color(0xFF2EE87A)),
    BLUEPRINT_BLUE("Blueprint Blue", "Technical drafting cyan/navy", Color(0xFF4CC9F0)),
    DYNAMIC("System Dynamic", "System wallpaper colors", Color(0xFF7B8FA6))
}

// 1. RED MATRIX (Nothing OS Inspired)
val RedMatrixDark: ColorScheme = darkColorScheme(
    primary = Color(0xFFD71921),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3E0A0D),
    onPrimaryContainer = Color(0xFFFFB4B1),
    secondary = Color(0xFFE8E6E1),
    onSecondary = Color(0xFF141416),
    secondaryContainer = Color(0xFF262629),
    onSecondaryContainer = Color(0xFFF2F1ED),
    tertiary = Color(0xFF9EA0A6),
    onTertiary = Color(0xFF121214),
    background = Color(0xFF0D0D0F),
    onBackground = Color(0xFFF3F2EE),
    surface = Color(0xFF151518),
    onSurface = Color(0xFFF3F2EE),
    surfaceVariant = Color(0xFF1F1F23),
    onSurfaceVariant = Color(0xFFA9ABB2),
    outline = Color(0xFF34353B),
    outlineVariant = Color(0xFF232428),
    error = Color(0xFFFF5A5F),
    onError = Color(0xFF2B0002)
)

val RedMatrixLight: ColorScheme = lightColorScheme(
    primary = Color(0xFFD71921),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE4E5),
    onPrimaryContainer = Color(0xFF5D0005),
    secondary = Color(0xFF1C1C1F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8E6E1),
    onSecondaryContainer = Color(0xFF18181A),
    tertiary = Color(0xFF5D5F66),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F3EE),
    onBackground = Color(0xFF141416),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141416),
    surfaceVariant = Color(0xFFEAE8E1),
    onSurfaceVariant = Color(0xFF4F5158),
    outline = Color(0xFFCBC9C1),
    outlineVariant = Color(0xFFDFDDD5),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

// 2. AMBER CRT
val AmberCrtDark: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB000),
    onPrimary = Color(0xFF1D1300),
    primaryContainer = Color(0xFF3D2900),
    onPrimaryContainer = Color(0xFFFFDE95),
    secondary = Color(0xFFE8C87A),
    onSecondary = Color(0xFF1C1606),
    secondaryContainer = Color(0xFF2A2112),
    onSecondaryContainer = Color(0xFFFFE8B5),
    tertiary = Color(0xFFFF7A3D),
    onTertiary = Color(0xFF260A00),
    background = Color(0xFF110D08),
    onBackground = Color(0xFFF7E7C4),
    surface = Color(0xFF19130C),
    onSurface = Color(0xFFF7E7C4),
    surfaceVariant = Color(0xFF241B11),
    onSurfaceVariant = Color(0xFFC4AF87),
    outline = Color(0xFF443520),
    outlineVariant = Color(0xFF2E2416),
    error = Color(0xFFFF6B4A),
    onError = Color(0xFF2A0800)
)

val AmberCrtLight: ColorScheme = lightColorScheme(
    primary = Color(0xFFA66800),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE7B3),
    onPrimaryContainer = Color(0xFF3B2200),
    secondary = Color(0xFF5C4620),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0E1C6),
    onSecondaryContainer = Color(0xFF2A1D06),
    tertiary = Color(0xFFB5471A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFBF5E8),
    onBackground = Color(0xFF23190B),
    surface = Color(0xFFFFFCF4),
    onSurface = Color(0xFF23190B),
    surfaceVariant = Color(0xFFF0E6D2),
    onSurfaceVariant = Color(0xFF66563D),
    outline = Color(0xFFD6C5A7),
    outlineVariant = Color(0xFFE7DAC2),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

// 3. PHOSPHOR GREEN
val PhosphorDark: ColorScheme = darkColorScheme(
    primary = Color(0xFF39E886),
    onPrimary = Color(0xFF002411),
    primaryContainer = Color(0xFF0B3A21),
    onPrimaryContainer = Color(0xFFA8FFCC),
    secondary = Color(0xFF9EDBB8),
    onSecondary = Color(0xFF052012),
    secondaryContainer = Color(0xFF15291E),
    onSecondaryContainer = Color(0xFFD4F5E2),
    tertiary = Color(0xFFFFB84D),
    onTertiary = Color(0xFF291800),
    background = Color(0xFF07110C),
    onBackground = Color(0xFFDDF7E8),
    surface = Color(0xFF0E1A14),
    onSurface = Color(0xFFDDF7E8),
    surfaceVariant = Color(0xFF15261D),
    onSurfaceVariant = Color(0xFF8AB59D),
    outline = Color(0xFF274534),
    outlineVariant = Color(0xFF1A3024),
    error = Color(0xFFFF6868),
    onError = Color(0xFF2A0000)
)

val PhosphorLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF147A43),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFF7DF),
    onPrimaryContainer = Color(0xFF002A12),
    secondary = Color(0xFF2F5E45),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFEFE5),
    onSecondaryContainer = Color(0xFF0F261A),
    tertiary = Color(0xFFA66300),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF1F7F3),
    onBackground = Color(0xFF0F2117),
    surface = Color(0xFFFBFEFC),
    onSurface = Color(0xFF0F2117),
    surfaceVariant = Color(0xFFE0ECE4),
    onSurfaceVariant = Color(0xFF456352),
    outline = Color(0xFFB5CDBE),
    outlineVariant = Color(0xFFD2E2D8),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

// 4. BLUEPRINT BLUE
val BlueprintDark: ColorScheme = darkColorScheme(
    primary = Color(0xFF4CC9F0),
    onPrimary = Color(0xFF002330),
    primaryContainer = Color(0xFF0B3A52),
    onPrimaryContainer = Color(0xFFC4F1FF),
    secondary = Color(0xFF9AC5E0),
    onSecondary = Color(0xFF061E2C),
    secondaryContainer = Color(0xFF122C3E),
    onSecondaryContainer = Color(0xFFD7EEFC),
    tertiary = Color(0xFFFF9F68),
    onTertiary = Color(0xFF2B1000),
    background = Color(0xFF081420),
    onBackground = Color(0xFFE6F2FA),
    surface = Color(0xFF0E1E2E),
    onSurface = Color(0xFFE6F2FA),
    surfaceVariant = Color(0xFF162B40),
    onSurfaceVariant = Color(0xFF8FB0C9),
    outline = Color(0xFF284A69),
    outlineVariant = Color(0xFF1B344B),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0000)
)

val BlueprintLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF0B5CAD),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD4E8FF),
    onPrimaryContainer = Color(0xFF001E42),
    secondary = Color(0xFF335C7A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCEAF5),
    onSecondaryContainer = Color(0xFF0E2638),
    tertiary = Color(0xFFB5511E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF0F5FA),
    onBackground = Color(0xFF0D1D2B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D1D2B),
    surfaceVariant = Color(0xFFE0EAF3),
    onSurfaceVariant = Color(0xFF476278),
    outline = Color(0xFFB4C9DA),
    outlineVariant = Color(0xFFD0DFEB),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)
