package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.DataCivil
import com.example.domain.model.LeituraItem
import com.example.domain.model.LiturgiaDia
import com.example.domain.model.LiturgiaUiState
import com.example.domain.model.OracoesLiturgicas
import com.example.domain.model.PreferenciasLeitura
import com.example.domain.model.TipoLeitura
import com.example.ui.components.LiturgiaShimmerPlaceholder
import com.example.ui.components.LiturgicalColorBadge
import com.example.ui.components.formatarTextoBiblico
import com.example.ui.components.formatarTextoSalmo
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.swatchColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiturgiaScreen(
    dataSelecionada: DataCivil,
    uiState: LiturgiaUiState,
    preferencias: PreferenciasLeitura,
    parteSelecionada: Int,
    onDiaAnterior: () -> Unit,
    onProximoDia: () -> Unit,
    onIrParaHoje: () -> Unit,
    onSelecionarParte: (Int) -> Unit,
    onAbrirAjustesLeitura: () -> Unit,
    onAlternarSalva: (LiturgiaDia) -> Unit,
    onTentarNovamente: () -> Unit,
    onSairModoLeitura: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isHoje = dataSelecionada == DataCivil.hoje()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top bar ocultada no Modo Leitura para imersão total
            AnimatedVisibility(visible = !preferencias.modoLeitura) {
                LiturgiaTopBar(
                    dataSelecionada = dataSelecionada,
                    isHoje = isHoje,
                    liturgia = (uiState as? LiturgiaUiState.Success)?.liturgia,
                    onDiaAnterior = onDiaAnterior,
                    onProximoDia = onProximoDia,
                    onIrParaHoje = onIrParaHoje,
                    onAbrirAjustesLeitura = onAbrirAjustesLeitura,
                    onAlternarSalva = onAlternarSalva,
                    onCompartilhar = { liturgia ->
                        val textoCompartilhar = buildString {
                            appendLine(liturgia.tituloCelebracao)
                            appendLine(dataSelecionada.toDisplayFull())
                            appendLine()
                            liturgia.leituras.forEach { l ->
                                appendLine("${l.rotulo} (${l.referencia})")
                                if (!l.refrao.isNullOrBlank()) appendLine("R. ${l.refrao}")
                                appendLine(l.texto)
                                appendLine()
                            }
                            appendLine("Fonte: ${liturgia.fonte}")
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, textoCompartilhar)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    }
                )
            }

            when (uiState) {
                is LiturgiaUiState.Loading -> {
                    LiturgiaShimmerPlaceholder()
                }

                is LiturgiaUiState.Error -> {
                    ErroLiturgiaContent(
                        mensagem = uiState.mensagem,
                        onTentarNovamente = onTentarNovamente
                    )
                }

                is LiturgiaUiState.Success -> {
                    val liturgia = uiState.liturgia
                    val temOracoes = with(liturgia.oracoes) {
                        listOf(antifonaEntrada, coleta, oferendas, antifonaComunhao, comunhao)
                            .any { !it.isNullOrBlank() }
                    }
                    val abas = buildList {
                        liturgia.leituras.forEach { l ->
                            val label = when (l.tipo) {
                                TipoLeitura.PRIMEIRA_LEITURA -> stringResource(R.string.parte_primeira)
                                TipoLeitura.SALMO_RESPONSORIAL -> stringResource(R.string.parte_salmo)
                                TipoLeitura.SEGUNDA_LEITURA -> stringResource(R.string.parte_segunda)
                                TipoLeitura.EVANGELHO -> stringResource(R.string.parte_evangelho)
                            }
                            add(label)
                        }
                        if (temOracoes) add(stringResource(R.string.parte_oracoes))
                    }

                    val indiceValido = parteSelecionada.coerceIn(0, (abas.size - 1).coerceAtLeast(0))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("liturgia_scroll_list"),
                        contentPadding = PaddingValues(
                            top = if (preferencias.modoLeitura) 20.dp else 8.dp,
                            bottom = 48.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Banner offline ou acervo local
                        if (uiState.isOfflineCache || liturgia.isFallbackLocal) {
                            item {
                                OfflineStatusBanner(
                                    isFallbackLocal = liturgia.isFallbackLocal,
                                    atualizadoEmMillis = liturgia.atualizadoEmMillis,
                                    onSincronizar = onTentarNovamente,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }

                        // Hero editorial da celebração
                        item {
                            CelebracaoHeroCard(
                                dataSelecionada = dataSelecionada,
                                liturgia = liturgia,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }

                        // Chips de navegação entre as partes (quando não em rolagem contínua)
                        if (!preferencias.rolagemContinua && abas.isNotEmpty()) {
                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(abas) { index, label ->
                                        val selected = index == indiceValido
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelecionarParte(index) },
                                            label = {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("chip_parte_$index")
                                        )
                                    }
                                }
                            }
                        }

                        // Corpo da leitura
                        if (preferencias.rolagemContinua) {
                            itemsIndexed(liturgia.leituras) { _, leitura ->
                                LeituraCard(
                                    leitura = leitura,
                                    preferencias = preferencias,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                            if (temOracoes) {
                                item {
                                    OracoesDiaCard(
                                        oracoes = liturgia.oracoes,
                                        preferencias = preferencias,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        } else {
                            item {
                                AnimatedContent(
                                    targetState = indiceValido,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "parteTransition"
                                ) { idx ->
                                    if (idx < liturgia.leituras.size) {
                                        LeituraCard(
                                            leitura = liturgia.leituras[idx],
                                            preferencias = preferencias,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    } else if (temOracoes) {
                                        OracoesDiaCard(
                                            oracoes = liturgia.oracoes,
                                            preferencias = preferencias,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Rodapé com fonte e crédito eclesiástico
                        item {
                            LiturgiaRodapeCredito(
                                fonte = liturgia.fonte,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Botão flutuante discreto para sair do Modo Leitura
        if (preferencias.modoLeitura) {
            Surface(
                onClick = onSairModoLeitura,
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .testTag("sair_modo_leitura_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FullscreenExit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.acao_sair_modo_leitura),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun LiturgiaTopBar(
    dataSelecionada: DataCivil,
    isHoje: Boolean,
    liturgia: LiturgiaDia?,
    onDiaAnterior: () -> Unit,
    onProximoDia: () -> Unit,
    onIrParaHoje: () -> Unit,
    onAbrirAjustesLeitura: () -> Unit,
    onAlternarSalva: (LiturgiaDia) -> Unit,
    onCompartilhar: (LiturgiaDia) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDiaAnterior,
            modifier = Modifier.testTag("dia_anterior_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.acao_dia_anterior),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onIrParaHoje),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isHoje) stringResource(R.string.acao_voltar_hoje) else dataSelecionada.toDisplayShort(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = dataSelecionada.toDisplayShort(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        IconButton(
            onClick = onProximoDia,
            modifier = Modifier.testTag("proximo_dia_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = stringResource(R.string.acao_proximo_dia),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        if (liturgia != null) {
            IconButton(
                onClick = { onAlternarSalva(liturgia) },
                modifier = Modifier.testTag("salvar_liturgia_button")
            ) {
                Icon(
                    imageVector = if (liturgia.isSalva) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (liturgia.isSalva) {
                        stringResource(R.string.acao_remover_salvo)
                    } else {
                        stringResource(R.string.acao_salvar_liturgia)
                    },
                    tint = if (liturgia.isSalva) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onCompartilhar(liturgia) },
                modifier = Modifier.testTag("compartilhar_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.acao_compartilhar),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = onAbrirAjustesLeitura,
            modifier = Modifier.testTag("ajustes_leitura_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.TextFields,
                contentDescription = stringResource(R.string.acao_ajustes_leitura),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CelebracaoHeroCard(
    dataSelecionada: DataCivil,
    liturgia: LiturgiaDia,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Imagem sutil de luz em catedral no topo
            Image(
                painter = painterResource(id = R.drawable.img_liturgy_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                alpha = 0.24f
            )
            // Degradê suave preservando contraste WCAG AA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            // Faixa vertical sutil da cor litúrgica na borda esquerda
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(164.dp)
                    .align(Alignment.CenterStart)
                    .background(liturgia.cor.swatchColor())
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 20.dp, top = 18.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiturgicalColorBadge(
                    cor = liturgia.cor,
                    tempoLiturgico = liturgia.tempoLiturgico
                )
                Text(
                    text = liturgia.tituloCelebracao,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = dataSelecionada.toDisplayFull(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OfflineStatusBanner(
    isFallbackLocal: Boolean,
    atualizadoEmMillis: Long,
    onSincronizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horaFormatada = SimpleDateFormat("dd/MM HH:mm", Locale.forLanguageTag("pt-BR"))
        .format(Date(atualizadoEmMillis))

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isFallbackLocal) {
                    stringResource(R.string.aviso_demo_fallback)
                } else {
                    stringResource(R.string.banner_offline_cache, horaFormatada)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onSincronizar,
                modifier = Modifier.testTag("banner_sync_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.acao_atualizar),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun LeituraCard(
    leitura: LeituraItem,
    preferencias: PreferenciasLeitura,
    modifier: Modifier = Modifier
) {
    val corLiturgica = MaterialTheme.colorScheme.primary
    val fontSize = preferencias.tamanhoFonteSp.sp
    val lineHeight = (preferencias.tamanhoFonteSp * preferencias.multiplicadorEntrelinha).sp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cabeçalho editorial da leitura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = leitura.rotulo.uppercase(Locale.forLanguageTag("pt-BR")),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = corLiturgica
                )
                if (leitura.referencia.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = leitura.referencia,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (leitura.titulo.isNotBlank() && leitura.titulo != leitura.rotulo) {
                Text(
                    text = leitura.titulo,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
            }

            // Aclamação no Evangelho (Modo Missa)
            if (leitura.tipo == TipoLeitura.EVANGELHO && preferencias.modoMissa) {
                Text(
                    text = stringResource(R.string.resp_evangelho_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = corLiturgica
                )
            }

            // Refrão do Salmo em destaque
            if (leitura.tipo == TipoLeitura.SALMO_RESPONSORIAL && !leitura.refrao.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(38.dp)
                            .background(corLiturgica, RoundedCornerShape(2.dp))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.label_refrao),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = corLiturgica
                        )
                        Text(
                            text = leitura.refrao,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Corpo do texto bíblico em serifada Lora
            val formattedBody = if (leitura.tipo == TipoLeitura.SALMO_RESPONSORIAL) {
                formatarTextoSalmo(
                    texto = leitura.texto,
                    refrao = leitura.refrao,
                    modoMissa = preferencias.modoMissa,
                    corDestaque = corLiturgica
                )
            } else {
                formatarTextoBiblico(
                    texto = leitura.texto,
                    modoMissa = preferencias.modoMissa,
                    corDestaque = corLiturgica
                )
            }

            Text(
                text = formattedBody,
                fontFamily = LoraFontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Respostas litúrgicas da assembleia no Modo Missa
            if (preferencias.modoMissa && leitura.tipo != TipoLeitura.SALMO_RESPONSORIAL) {
                Spacer(modifier = Modifier.height(4.dp))
                val isEvangelho = leitura.tipo == TipoLeitura.EVANGELHO
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (isEvangelho) R.string.resp_palavra_salvacao else R.string.resp_palavra_senhor
                        ),
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = (preferencias.tamanhoFonteSp - 1f).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = stringResource(
                        if (isEvangelho) R.string.resp_gloria_senhor else R.string.resp_gracas_deus
                    ),
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (preferencias.tamanhoFonteSp - 1f).sp,
                    color = corLiturgica
                )
            }
        }
    }
}

@Composable
private fun OracoesDiaCard(
    oracoes: OracoesLiturgicas,
    preferencias: PreferenciasLeitura,
    modifier: Modifier = Modifier
) {
    val fontSize = preferencias.tamanhoFonteSp.sp
    val lineHeight = (preferencias.tamanhoFonteSp * preferencias.multiplicadorEntrelinha).sp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.parte_oracoes).uppercase(Locale.forLanguageTag("pt-BR")),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            listOfNotNull(
                oracoes.antifonaEntrada?.let { stringResource(R.string.label_antifona_entrada) to it },
                oracoes.coleta?.let { stringResource(R.string.label_oracao_coleta) to it },
                oracoes.oferendas?.let { stringResource(R.string.label_oracao_oferendas) to it },
                oracoes.antifonaComunhao?.let { stringResource(R.string.label_antifona_comunhao) to it },
                oracoes.comunhao?.let { stringResource(R.string.label_oracao_comunhao) to it }
            ).forEachIndexed { index, (titulo, corpo) ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = corpo,
                        fontFamily = LoraFontFamily,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ErroLiturgiaContent(
    mensagem: String,
    onTentarNovamente: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.estado_erro_titulo),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensagem.ifBlank { stringResource(R.string.estado_erro_detalhe) },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onTentarNovamente,
            modifier = Modifier.testTag("retry_button")
        ) {
            Text(text = stringResource(R.string.acao_tentar_novamente))
        }
    }
}

@Composable
private fun LiturgiaRodapeCredito(
    fonte: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = fonte,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.banner_edicao_referencia),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
        )
    }
}
