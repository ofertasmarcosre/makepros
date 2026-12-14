package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MakeAgendaLightColorScheme = lightColorScheme(
    primary = DustyRose,
    onPrimary = CardSurface,
    primaryContainer = DustyRoseSoft,
    onPrimaryContainer = DustyRoseDark,
    secondary = ChampagneGold,
    onSecondary = EditorialBlack,
    secondaryContainer = ChampagneGoldSoft,
    onSecondaryContainer = ChampagneGoldDark,
    tertiary = EditorialBlack,
    onTertiary = OffWhiteBg,
    tertiaryContainer = SurfaceTinted,
    onTertiaryContainer = EditorialBlack,
    background = OffWhiteBg,
    onBackground = EditorialBlack,
    surface = CardSurface,
    onSurface = EditorialBlack,
    surfaceVariant = SurfaceTinted,
    onSurfaceVariant = WarmMutedText,
    outline = SubtleBorder,
    outlineVariant = SurfaceTinted,
    error = CrimsonAlert,
    onError = CardSurface,
    errorContainer = CrimsonAlertSoft,
    onErrorContainer = CrimsonAlert
)

val MakeAgendaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MakeAgendaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MakeAgendaLightColorScheme,
        typography = Typography,
        shapes = MakeAgendaShapes,
        content = content
    )
}
