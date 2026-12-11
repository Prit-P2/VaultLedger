package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = SlateTeal,
    onSecondary = Color.White,
    secondaryContainer = SlateTealContainer,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = GoldAccent,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldOnContainer,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = IvorySurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = IvorySurface,
    surfaceContainer = Color(0xFFF0F4EE),
    surfaceContainerHigh = IvorySurfaceVariant,
    outline = OutlineLight,
    outlineVariant = Color(0xFFDEE6E0),
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = ExpenseContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = MintSoft,
    secondary = Color(0xFF84B8A8),
    onSecondary = EmeraldDeep,
    secondaryContainer = Color(0xFF1F3B32),
    onSecondaryContainer = MintSoft,
    tertiary = GoldBright,
    onTertiary = Color(0xFF2D1600),
    tertiaryContainer = Color(0xFF4D3208),
    onTertiaryContainer = GoldContainer,
    background = ObsidianBackground,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = Color(0xFF15241E),
    surfaceContainerHigh = ObsidianSurfaceVariant,
    outline = OutlineDark,
    outlineVariant = Color(0xFF21352D),
    error = ExpenseCoralDark,
    onError = Color(0xFF450A0A),
    errorContainer = ExpenseContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val VaultShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VaultLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VaultTypography,
        shapes = VaultShapes,
        content = content
    )
}
