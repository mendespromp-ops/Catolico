package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.model.CorLiturgica
import com.example.domain.model.TemaLeitura

private val LiturgiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun CorLiturgica.swatchColor(): Color = when (this) {
    CorLiturgica.VERDE -> SwatchVerde
    CorLiturgica.ROXO -> SwatchRoxo
    CorLiturgica.BRANCO -> SwatchBranco
    CorLiturgica.VERMELHO -> SwatchVermelho
    CorLiturgica.ROSA -> SwatchRosa
}

private fun colorSchemePara(
    cor: CorLiturgica,
    tema: TemaLeitura
): ColorScheme {
    val isDark = tema == TemaLeitura.ESCURO
    val accentTriple = if (isDark) {
        when (cor) {
            CorLiturgica.VERDE -> Triple(VerdeEscuroPrimary, VerdeEscuroContainer, VerdeEscuroOnContainer)
            CorLiturgica.ROXO -> Triple(RoxoEscuroPrimary, RoxoEscuroContainer, RoxoEscuroOnContainer)
            CorLiturgica.BRANCO -> Triple(BrancoEscuroPrimary, BrancoEscuroContainer, BrancoEscuroOnContainer)
            CorLiturgica.VERMELHO -> Triple(VermelhoEscuroPrimary, VermelhoEscuroContainer, VermelhoEscuroOnContainer)
            CorLiturgica.ROSA -> Triple(RosaEscuroPrimary, RosaEscuroContainer, RosaEscuroOnContainer)
        }
    } else {
        when (cor) {
            CorLiturgica.VERDE -> Triple(VerdeClaroPrimary, VerdeClaroContainer, VerdeClaroOnContainer)
            CorLiturgica.ROXO -> Triple(RoxoClaroPrimary, RoxoClaroContainer, RoxoClaroOnContainer)
            CorLiturgica.BRANCO -> Triple(BrancoClaroPrimary, BrancoClaroContainer, BrancoClaroOnContainer)
            CorLiturgica.VERMELHO -> Triple(VermelhoClaroPrimary, VermelhoClaroContainer, VermelhoClaroOnContainer)
            CorLiturgica.ROSA -> Triple(RosaClaroPrimary, RosaClaroContainer, RosaClaroOnContainer)
        }
    }

    val (primary, primaryContainer, onPrimaryContainer) = accentTriple

    return when (tema) {
        TemaLeitura.ESCURO -> darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF14110F),
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = primary.copy(alpha = 0.85f),
            onSecondary = Color(0xFF14110F),
            secondaryContainer = EscuroSurfaceVariant,
            onSecondaryContainer = EscuroOnSurface,
            tertiary = BrancoEscuroPrimary,
            background = EscuroBackground,
            onBackground = EscuroOnSurface,
            surface = EscuroSurface,
            onSurface = EscuroOnSurface,
            surfaceVariant = EscuroSurfaceVariant,
            onSurfaceVariant = EscuroOnSurfaceVariant,
            surfaceContainerLowest = EscuroBackground,
            surfaceContainerLow = Color(0xFF11100E),
            surfaceContainer = EscuroSurface,
            surfaceContainerHigh = Color(0xFF1D1A17),
            surfaceContainerHighest = EscuroSurfaceVariant,
            outline = EscuroOutline,
            outlineVariant = EscuroOutlineVariant,
            error = Color(0xFFF2B8B5),
            onError = Color(0xFF601410)
        )

        TemaLeitura.SEPIA -> lightColorScheme(
            primary = primary,
            onPrimary = Color(0xFFFBF6EC),
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = primary.copy(alpha = 0.85f),
            onSecondary = Color(0xFFFBF6EC),
            secondaryContainer = SepiaSurfaceVariant,
            onSecondaryContainer = SepiaOnSurface,
            tertiary = BrancoClaroPrimary,
            background = SepiaBackground,
            onBackground = SepiaOnSurface,
            surface = SepiaSurface,
            onSurface = SepiaOnSurface,
            surfaceVariant = SepiaSurfaceVariant,
            onSurfaceVariant = SepiaOnSurfaceVariant,
            surfaceContainerLowest = Color(0xFFF7F0E0),
            surfaceContainerLow = SepiaBackground,
            surfaceContainer = SepiaSurface,
            surfaceContainerHigh = Color(0xFFE7DAC0),
            surfaceContainerHighest = SepiaSurfaceVariant,
            outline = SepiaOutline,
            outlineVariant = SepiaOutlineVariant
        )

        TemaLeitura.CLARO -> lightColorScheme(
            primary = primary,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = primary.copy(alpha = 0.85f),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = ClaroSurfaceVariant,
            onSecondaryContainer = ClaroOnSurface,
            tertiary = BrancoClaroPrimary,
            background = ClaroBackground,
            onBackground = ClaroOnSurface,
            surface = ClaroSurface,
            onSurface = ClaroOnSurface,
            surfaceVariant = ClaroSurfaceVariant,
            onSurfaceVariant = ClaroOnSurfaceVariant,
            surfaceContainerLowest = ClaroSurface,
            surfaceContainerLow = ClaroBackground,
            surfaceContainer = ClaroSurface,
            surfaceContainerHigh = Color(0xFFF5F0E8),
            surfaceContainerHighest = ClaroSurfaceVariant,
            outline = ClaroOutline,
            outlineVariant = ClaroOutlineVariant
        )
    }
}

@Composable
fun LiturgiaCatolicaTheme(
    corLiturgica: CorLiturgica = CorLiturgica.VERDE,
    temaLeitura: TemaLeitura = TemaLeitura.CLARO,
    content: @Composable () -> Unit
) {
    val targetScheme = colorSchemePara(corLiturgica, temaLeitura)
    val animSpec = tween<Color>(durationMillis = 320)

    val animatedScheme = targetScheme.copy(
        primary = animateColorAsState(targetScheme.primary, animSpec, label = "primary").value,
        primaryContainer = animateColorAsState(targetScheme.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(targetScheme.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        background = animateColorAsState(targetScheme.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(targetScheme.onBackground, animSpec, label = "onBackground").value,
        surface = animateColorAsState(targetScheme.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(targetScheme.onSurface, animSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(targetScheme.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(targetScheme.onSurfaceVariant, animSpec, label = "onSurfaceVariant").value
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        val isLightIcons = temaLeitura != TemaLeitura.ESCURO
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = isLightIcons
            controller.isAppearanceLightNavigationBars = isLightIcons
        }
    }

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = LiturgiaTypography,
        shapes = LiturgiaShapes,
        content = content
    )
}
