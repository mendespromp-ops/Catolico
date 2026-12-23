package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.CorLiturgica
import com.example.ui.theme.swatchColor

@Composable
fun LiturgicalColorBadge(
    cor: CorLiturgica,
    tempoLiturgico: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(cor.swatchColor())
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
            )
            Text(
                text = "${stringResource(cor.labelRes)} · $tempoLiturgico",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/**
 * Formats biblical reading text with refined superscript verse numbers (e.g., "12 ")
 * and subtle emphasis when Mass Mode is enabled.
 */
@Composable
fun formatarTextoBiblico(
    texto: String,
    modoMissa: Boolean,
    corDestaque: androidx.compose.ui.graphics.Color
): AnnotatedString {
    val verseRegex = Regex("(^|[\\s\\n])(\\d{1,3}[a-z]?)(?=\\s)")
    return buildAnnotatedString {
        var lastIndex = 0
        for (match in verseRegex.findAll(texto)) {
            val prefixGroup = match.groups[1]!!
            val numberGroup = match.groups[2]!!
            if (match.range.first > lastIndex) {
                append(texto.substring(lastIndex, match.range.first))
            }
            append(prefixGroup.value)
            withStyle(
                SpanStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = corDestaque.copy(alpha = if (modoMissa) 0.9f else 0.65f)
                )
            ) {
                append(numberGroup.value)
            }
            lastIndex = numberGroup.range.last + 1
        }
        if (lastIndex < texto.length) {
            append(texto.substring(lastIndex))
        }
    }
}

@Composable
fun formatarTextoSalmo(
    texto: String,
    refrao: String?,
    modoMissa: Boolean,
    corDestaque: androidx.compose.ui.graphics.Color
): AnnotatedString {
    val estrofes = texto.split(Regex("\n{2,}")).map { it.trim() }.filter { it.isNotEmpty() }
    return buildAnnotatedString {
        estrofes.forEachIndexed { index, estrofe ->
            append(estrofe)
            if (refrao != null && modoMissa) {
                append("\n")
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = corDestaque
                    )
                ) {
                    append("R. $refrao")
                }
            }
            if (index < estrofes.lastIndex) {
                append("\n\n")
            }
        }
    }
}

@Composable
fun LiturgiaShimmerPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val highlight = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translate - 400f, 0f),
        end = Offset(translate, 200f)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(brush)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(brush)
        )
        repeat(6) { idx ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (idx == 5) 0.65f else 0.96f)
                    .height(15.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(brush)
            )
        }
    }
}
