package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RetroEditorialColorScheme = lightColorScheme(
    primary = MutedTeal,
    onPrimary = PlumBlack,
    primaryContainer = WarmCream,
    onPrimaryContainer = PlumBlack,
    secondary = BurntCoral,
    onSecondary = PlumBlack,
    secondaryContainer = MustardYellow,
    onSecondaryContainer = PlumBlack,
    tertiary = DustyLilac,
    onTertiary = PlumBlack,
    tertiaryContainer = OliveGreen,
    onTertiaryContainer = PlumBlack,
    background = WarmCream,
    onBackground = PlumBlack,
    surface = SoftPaper,
    onSurface = PlumBlack,
    surfaceVariant = CreamCardTint,
    onSurfaceVariant = MochaBrown,
    outline = PlumBlack,
    outlineVariant = MochaBrown,
    error = BurntCoral,
    onError = PlumBlack
)

val StoreShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class StoreBrandColors(
    val warmCream: Color = WarmCream,
    val softPaper: Color = SoftPaper,
    val creamTint: Color = CreamCardTint,
    val burntCoral: Color = BurntCoral,
    val mutedTeal: Color = MutedTeal,
    val mustard: Color = MustardYellow,
    val plumBlack: Color = PlumBlack,
    val plumElevated: Color = PlumElevated,
    val mochaBrown: Color = MochaBrown,
    val mutedMocha: Color = MutedMocha,
    val dustyLilac: Color = DustyLilac,
    val lilacWash: Color = LilacWash,
    val oliveGreen: Color = OliveGreen,
    // Compatibility tokens routed strictly to the balanced 8-color system
    val midnightPlum: Color = PlumBlack,
    val tomatoRed: Color = BurntCoral,
    val peachyCoral: Color = BurntCoral,
    val mintTeal: Color = MutedTeal,
    val lavender: Color = DustyLilac,
    val butterWash: Color = WarmCream,
    val vanillaCream: Color = WarmCream,
    val warmSand: Color = CreamCardTint,
    val peach: Color = BurntCoral,
    val coral: Color = BurntCoral,
    val mint: Color = MutedTeal,
    val butterYellow: Color = MustardYellow,
    val lilac: Color = DustyLilac,
    val skyBlue: Color = MutedTeal,
    val pistachio: Color = OliveGreen,
    val darkBrown: Color = PlumBlack,
    val softBrown: Color = MochaBrown,
    val deepPlumInk: Color = PlumBlack,
    val brickAccent: Color = MochaBrown,
    val lavenderWash: Color = LilacWash,
    val charcoal: Color = PlumBlack,
    val oceanTeal: Color = MutedTeal,
    val softCoral: Color = BurntCoral,
    val brickRed: Color = BurntCoral,
    val espresso: Color = MochaBrown,
    val mutedEspresso: Color = MutedMocha,
    val paper: Color = WarmCream,
    val parchment: Color = CreamCardTint,
    val cream: Color = SoftPaper,
    val deepCharcoal: Color = PlumElevated,
    val mutedInk: Color = MochaBrown,
    val tealWash: Color = WarmCream,
    val coralWash: Color = WarmCream
)

val LocalStoreColors = staticCompositionLocalOf { StoreBrandColors() }

@Composable
fun InconvenienceStoreTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalStoreColors provides StoreBrandColors()) {
        MaterialTheme(
            colorScheme = RetroEditorialColorScheme,
            typography = AppTypography,
            shapes = StoreShapes,
            content = content
        )
    }
}

object StoreTheme {
    val colors: StoreBrandColors
        @Composable get() = LocalStoreColors.current
}
