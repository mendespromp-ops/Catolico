package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brightness2
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.FormatLineSpacing
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PreferenciasLeitura
import com.example.domain.model.TemaLeitura
import com.example.ui.theme.ClaroBackground
import com.example.ui.theme.ClaroOnSurface
import com.example.ui.theme.EscuroBackground
import com.example.ui.theme.EscuroOnSurface
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaOnSurface
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracoesLeituraBottomSheet(
    preferencias: PreferenciasLeitura,
    onDismiss: () -> Unit,
    onTemaChange: (TemaLeitura) -> Unit,
    onFonteChange: (Float) -> Unit,
    onEntrelinhaChange: (Float) -> Unit,
    onModoMissaChange: (Boolean) -> Unit,
    onModoLeituraChange: (Boolean) -> Unit,
    onRolagemContinuaChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("sheet_configuracoes_leitura")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.sheet_leitura_titulo),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Tema de leitura
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.sheet_tema),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionCard(
                        label = stringResource(R.string.tema_claro),
                        icon = Icons.Outlined.WbSunny,
                        previewBg = ClaroBackground,
                        previewFg = ClaroOnSurface,
                        selected = preferencias.tema == TemaLeitura.CLARO,
                        onClick = { onTemaChange(TemaLeitura.CLARO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tema_claro_button")
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.tema_sepia),
                        icon = Icons.Outlined.MenuBook,
                        previewBg = SepiaBackground,
                        previewFg = SepiaOnSurface,
                        selected = preferencias.tema == TemaLeitura.SEPIA,
                        onClick = { onTemaChange(TemaLeitura.SEPIA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tema_sepia_button")
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.tema_escuro),
                        icon = Icons.Outlined.Brightness2,
                        previewBg = EscuroBackground,
                        previewFg = EscuroOnSurface,
                        selected = preferencias.tema == TemaLeitura.ESCURO,
                        onClick = { onTemaChange(TemaLeitura.ESCURO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tema_escuro_button")
                    )
                }
            }

            // Tamanho da fonte
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatSize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.sheet_tamanho_fonte),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${preferencias.tamanhoFonteSp.roundToInt()} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = preferencias.tamanhoFonteSp,
                    onValueChange = onFonteChange,
                    valueRange = 14f..26f,
                    steps = 5,
                    modifier = Modifier.testTag("slider_tamanho_fonte")
                )
            }

            // Espaçamento entre linhas
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatLineSpacing,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.sheet_espacamento),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = String.format("%.2fx", preferencias.multiplicadorEntrelinha),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = preferencias.multiplicadorEntrelinha,
                    onValueChange = onEntrelinhaChange,
                    valueRange = 1.25f..1.95f,
                    steps = 6,
                    modifier = Modifier.testTag("slider_espacamento")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Switches
            TogglePreferenceRow(
                icon = Icons.Outlined.Church,
                title = stringResource(R.string.sheet_modo_missa),
                subtitle = stringResource(R.string.sheet_modo_missa_desc),
                checked = preferencias.modoMissa,
                onCheckedChange = onModoMissaChange,
                testTag = "switch_modo_missa"
            )
            TogglePreferenceRow(
                icon = Icons.Outlined.AutoStories,
                title = stringResource(R.string.sheet_rolagem_continua),
                subtitle = stringResource(R.string.sheet_rolagem_continua_desc),
                checked = preferencias.rolagemContinua,
                onCheckedChange = onRolagemContinuaChange,
                testTag = "switch_rolagem_continua"
            )
            TogglePreferenceRow(
                icon = Icons.Outlined.MenuBook,
                title = stringResource(R.string.sheet_modo_leitura),
                subtitle = stringResource(R.string.sheet_modo_leitura_desc),
                checked = preferencias.modoLeitura,
                onCheckedChange = {
                    onModoLeituraChange(it)
                    if (it) onDismiss()
                },
                testTag = "switch_modo_leitura"
            )
        }
    }
}

@Composable
private fun ThemeOptionCard(
    label: String,
    icon: ImageVector,
    previewBg: Color,
    previewFg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(14.dp),
        color = previewBg,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = previewFg,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = previewFg
            )
        }
    }
}

@Composable
private fun TogglePreferenceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
