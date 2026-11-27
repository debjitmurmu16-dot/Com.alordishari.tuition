package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val AlorDarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyElevated,
    onPrimaryContainer = GoldSoft,
    secondary = RoyalBlueLight,
    onSecondary = NavyDeep,
    secondaryContainer = NavySurface,
    onSecondaryContainer = PureWhite,
    tertiary = GoldRoyal,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = PureWhite,
    surface = NavyPrimary,
    onSurface = PureWhite,
    surfaceVariant = NavySurface,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF2B4373),
    error = Color(0xFFF87171),
    onError = NavyDeep
)

private val AlorLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = RoyalBlueTint,
    onPrimaryContainer = NavyPrimary,
    secondary = RoyalBlue,
    onSecondary = PureWhite,
    secondaryContainer = SoftSlate,
    onSecondaryContainer = NavyPrimary,
    tertiary = GoldDeep,
    onTertiary = PureWhite,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = NavyDeep,
    background = MistWhite,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = SoftSlate,
    onSurfaceVariant = SlateText,
    outline = Color(0xFFCBD5E1),
    error = StatusErrorRed,
    onError = PureWhite
)

val AlorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlorDishariTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AlorDarkColorScheme else AlorLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AlorTypography,
        shapes = AlorShapes,
        content = content
    )
}

/**
 * Apple Liquid Glass inspired frosted container with luminous specular rim.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    goldAccent: Boolean = false,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val bgBrush = when {
        darkSurface && goldAccent -> Brush.linearGradient(
            colors = listOf(
                NavyPrimary.copy(alpha = 0.94f),
                Color(0xFF142B5E).copy(alpha = 0.92f),
                Color(0xFF282012).copy(alpha = 0.90f)
            )
        )
        darkSurface -> Brush.linearGradient(
            colors = listOf(
                NavyPrimary.copy(alpha = 0.92f),
                NavySurface.copy(alpha = 0.88f)
            )
        )
        goldAccent -> Brush.linearGradient(
            colors = listOf(
                PureWhite.copy(alpha = 0.95f),
                GoldSoft.copy(alpha = 0.45f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            )
        )
    }

    val borderBrush = if (goldAccent) {
        Brush.linearGradient(
            colors = listOf(
                GoldBright.copy(alpha = 0.85f),
                GoldRoyal.copy(alpha = 0.35f),
                GoldBright.copy(alpha = 0.65f)
            )
        )
    } else if (darkSurface) {
        Brush.linearGradient(
            colors = listOf(
                PureWhite.copy(alpha = 0.28f),
                RoyalBlueLight.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PureWhite.copy(alpha = 0.90f),
                RoyalBlue.copy(alpha = 0.14f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content
    )
}
