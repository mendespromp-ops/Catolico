package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.calendar.CalendarioLiturgicoCalculator
import com.example.domain.model.CorLiturgica
import com.example.domain.model.DataCivil
import com.example.domain.model.DiaCalendarioInfo
import com.example.ui.components.LiturgicalColorBadge
import com.example.ui.theme.swatchColor

@Composable
fun CalendarioScreen(
    mesReferencia: DataCivil,
    diasDoMes: List<DiaCalendarioInfo>,
    dataSelecionada: DataCivil,
    onMesAnterior: () -> Unit,
    onProximoMes: () -> Unit,
    onAbrirLiturgia: (DataCivil) -> Unit,
    modifier: Modifier = Modifier
) {
    val hoje = remember { DataCivil.hoje() }
    var focoCalendario by remember(dataSelecionada) { mutableStateOf(dataSelecionada) }
    val infoFoco = remember(focoCalendario, diasDoMes) {
        diasDoMes.firstOrNull { it.data == focoCalendario }
            ?: CalendarioLiturgicoCalculator.infoParaData(focoCalendario)
    }

    val primeiroDiaSemana = mesReferencia.dayOfWeekSundayZero() // 0 = Domingo
    val diasSemanaNomes = listOf("D", "S", "T", "Q", "Q", "S", "S")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("calendario_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.calendario_titulo),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
            }

            // Card da grade mensal
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onMesAnterior,
                                modifier = Modifier.testTag("calendario_mes_anterior_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.calendario_mes_anterior)
                                )
                            }
                            Text(
                                text = mesReferencia.toMonthYearLabel(),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = onProximoMes,
                                modifier = Modifier.testTag("calendario_proximo_mes_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.calendario_proximo_mes)
                                )
                            }
                        }

                        // Cabeçalho dos dias da semana
                        Row(modifier = Modifier.fillMaxWidth()) {
                            diasSemanaNomes.forEach { sigla ->
                                Text(
                                    text = sigla,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Grade de semanas
                        val celulas: List<DiaCalendarioInfo?> = buildList {
                            repeat(primeiroDiaSemana) { add(null) }
                            addAll(diasDoMes)
                            while (size % 7 != 0) add(null)
                        }

                        celulas.chunked(7).forEach { semana ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                semana.forEach { diaInfo ->
                                    if (diaInfo == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(50.dp))
                                    } else {
                                        val isHoje = diaInfo.data == hoje
                                        val isSelected = diaInfo.data == focoCalendario
                                        CalendarioDiaCelula(
                                            info = diaInfo,
                                            isHoje = isHoje,
                                            isSelected = isSelected,
                                            onClick = { focoCalendario = diaInfo.data },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Resumo do dia focado
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiturgicalColorBadge(
                                cor = infoFoco.cor,
                                tempoLiturgico = infoFoco.tempo
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (infoFoco.emCache) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudDone,
                                        contentDescription = stringResource(R.string.calendario_cache_disponivel),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (infoFoco.salva) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = stringResource(R.string.acao_salvar_liturgia),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = infoFoco.celebracaoDestaque ?: infoFoco.tempo,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = focoCalendario.toDisplayFull(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onAbrirLiturgia(focoCalendario) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("abrir_liturgia_data_button")
                        ) {
                            Text(text = stringResource(R.string.acao_ler_liturgia))
                        }
                    }
                }
            }

            // Legenda das cores litúrgicas
            item {
                LegendaCoresLiturgicasCard()
            }
        }
    }
}

@Composable
private fun CalendarioDiaCelula(
    info: DiaCalendarioInfo,
    isHoje: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isHoje -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        else -> bgColor
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isHoje || isSelected) 1.5.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag("calendario_dia_${info.data.dia}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = info.data.dia.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isHoje || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(info.cor.swatchColor())
            )
        }
    }
}

@Composable
private fun LegendaCoresLiturgicasCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.calendario_legenda_titulo),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            listOf(
                CorLiturgica.VERDE to R.string.calendario_verde_desc,
                CorLiturgica.ROXO to R.string.calendario_roxo_desc,
                CorLiturgica.BRANCO to R.string.calendario_branco_desc,
                CorLiturgica.VERMELHO to R.string.calendario_vermelho_desc,
                CorLiturgica.ROSA to R.string.calendario_rosa_desc
            ).forEach { (cor, descRes) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(cor.swatchColor())
                    )
                    Text(
                        text = stringResource(cor.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(0.35f)
                    )
                    Text(
                        text = stringResource(descRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.65f)
                    )
                }
            }
        }
    }
}
