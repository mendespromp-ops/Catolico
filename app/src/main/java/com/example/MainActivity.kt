package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AjustesScreen
import com.example.ui.screens.CalendarioScreen
import com.example.ui.screens.ConfiguracoesLeituraBottomSheet
import com.example.ui.screens.LiturgiaScreen
import com.example.ui.screens.OracoesSalvosScreen
import com.example.ui.theme.LiturgiaCatolicaTheme
import com.example.ui.viewmodel.LiturgiaViewModel

private enum class DestinoPrincipal(
    val route: String,
    val labelRes: Int,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
    val testTag: String
) {
    HOJE(
        route = "hoje",
        labelRes = R.string.nav_hoje,
        iconSelected = Icons.Filled.MenuBook,
        iconUnselected = Icons.Outlined.MenuBook,
        testTag = "nav_hoje"
    ),
    CALENDARIO(
        route = "calendario",
        labelRes = R.string.nav_calendario,
        iconSelected = Icons.Filled.CalendarMonth,
        iconUnselected = Icons.Outlined.CalendarMonth,
        testTag = "nav_calendario"
    ),
    SALVOS(
        route = "salvos",
        labelRes = R.string.nav_salvos,
        iconSelected = Icons.Filled.Bookmark,
        iconUnselected = Icons.Outlined.BookmarkBorder,
        testTag = "nav_salvos"
    ),
    AJUSTES(
        route = "ajustes",
        labelRes = R.string.nav_ajustes,
        iconSelected = Icons.Filled.Settings,
        iconUnselected = Icons.Outlined.Settings,
        testTag = "nav_ajustes"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LiturgiaApplication
        setContent {
            val viewModel: LiturgiaViewModel = viewModel(
                factory = LiturgiaViewModel.Factory(
                    liturgiaRepository = app.liturgiaRepository,
                    preferenciasRepository = app.preferenciasRepository,
                    appContext = app.applicationContext
                )
            )
            LiturgiaCatolicaApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun LiturgiaCatolicaApp(viewModel: LiturgiaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dataSelecionada by viewModel.dataSelecionada.collectAsStateWithLifecycle()
    val mesCalendario by viewModel.mesCalendario.collectAsStateWithLifecycle()
    val diasDoMes by viewModel.diasDoMes.collectAsStateWithLifecycle()
    val parteSelecionada by viewModel.parteSelecionada.collectAsStateWithLifecycle()
    val preferencias by viewModel.preferencias.collectAsStateWithLifecycle()
    val liturgiasSalvas by viewModel.liturgiasSalvas.collectAsStateWithLifecycle()
    val diasSincronizados by viewModel.diasSincronizadosCount.collectAsStateWithLifecycle()
    val sincronizandoLote by viewModel.sincronizandoLote.collectAsStateWithLifecycle()
    val corLiturgica by viewModel.corLiturgicaAtual.collectAsStateWithLifecycle()
    val mensagemFeedback by viewModel.mensagemFeedback.collectAsStateWithLifecycle()

    var destinoAtualName by rememberSaveable { mutableStateOf(DestinoPrincipal.HOJE.name) }
    val destinoAtual = DestinoPrincipal.entries.firstOrNull { it.name == destinoAtualName }
        ?: DestinoPrincipal.HOJE

    var mostrarSheetLeitura by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensagemFeedback) {
        val msg = mensagemFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumirFeedback()
    }

    // Back handling para modo leitura e abas secundárias
    BackHandler(enabled = preferencias.modoLeitura && destinoAtual == DestinoPrincipal.HOJE) {
        viewModel.atualizarModoLeitura(false)
    }
    BackHandler(enabled = destinoAtual != DestinoPrincipal.HOJE) {
        destinoAtualName = DestinoPrincipal.HOJE.name
    }

    LiturgiaCatolicaTheme(
        corLiturgica = corLiturgica,
        temaLeitura = preferencias.tema
    ) {
        val ocultarBarras = preferencias.modoLeitura && destinoAtual == DestinoPrincipal.HOJE

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val usarRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    AnimatedVisibility(
                        visible = !usarRail && !ocultarBarras,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            DestinoPrincipal.entries.forEach { destino ->
                                val selected = destino == destinoAtual
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { destinoAtualName = destino.name },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) destino.iconSelected else destino.iconUnselected,
                                            contentDescription = stringResource(destino.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destino.labelRes)) },
                                    modifier = Modifier.testTag(destino.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (usarRail && !ocultarBarras) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            DestinoPrincipal.entries.forEach { destino ->
                                val selected = destino == destinoAtual
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { destinoAtualName = destino.name },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) destino.iconSelected else destino.iconUnselected,
                                            contentDescription = stringResource(destino.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destino.labelRes)) },
                                    modifier = Modifier.testTag(destino.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Crossfade(
                            targetState = destinoAtual,
                            label = "destinoCrossfade"
                        ) { destino ->
                            when (destino) {
                                DestinoPrincipal.HOJE -> {
                                    LiturgiaScreen(
                                        dataSelecionada = dataSelecionada,
                                        uiState = uiState,
                                        preferencias = preferencias,
                                        parteSelecionada = parteSelecionada,
                                        onDiaAnterior = viewModel::irParaDiaAnterior,
                                        onProximoDia = viewModel::irParaProximoDia,
                                        onIrParaHoje = viewModel::irParaHoje,
                                        onSelecionarParte = viewModel::selecionarParte,
                                        onAbrirAjustesLeitura = { mostrarSheetLeitura = true },
                                        onAlternarSalva = viewModel::alternarSalva,
                                        onTentarNovamente = viewModel::recarregarAtual,
                                        onSairModoLeitura = { viewModel.atualizarModoLeitura(false) }
                                    )
                                }

                                DestinoPrincipal.CALENDARIO -> {
                                    CalendarioScreen(
                                        mesReferencia = mesCalendario,
                                        diasDoMes = diasDoMes,
                                        dataSelecionada = dataSelecionada,
                                        onMesAnterior = { viewModel.mudarMesCalendario(-1) },
                                        onProximoMes = { viewModel.mudarMesCalendario(1) },
                                        onAbrirLiturgia = { data ->
                                            viewModel.selecionarData(data)
                                            destinoAtualName = DestinoPrincipal.HOJE.name
                                        }
                                    )
                                }

                                DestinoPrincipal.SALVOS -> {
                                    OracoesSalvosScreen(
                                        liturgiasSalvas = liturgiasSalvas,
                                        preferencias = preferencias,
                                        onAbrirLiturgia = { data ->
                                            viewModel.selecionarData(data)
                                            destinoAtualName = DestinoPrincipal.HOJE.name
                                        },
                                        onRemoverSalva = viewModel::alternarSalva
                                    )
                                }

                                DestinoPrincipal.AJUSTES -> {
                                    AjustesScreen(
                                        preferencias = preferencias,
                                        diasSincronizados = diasSincronizados,
                                        sincronizando = sincronizandoLote,
                                        onAbrirAjustesLeitura = { mostrarSheetLeitura = true },
                                        onPrefetchChange = viewModel::atualizarPrefetchDiario,
                                        onSincronizarProximos = viewModel::sincronizarProximosDias,
                                        onLimparCache = viewModel::limparCacheAntigo
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (mostrarSheetLeitura) {
                ConfiguracoesLeituraBottomSheet(
                    preferencias = preferencias,
                    onDismiss = { mostrarSheetLeitura = false },
                    onTemaChange = viewModel::atualizarTema,
                    onFonteChange = viewModel::atualizarTamanhoFonte,
                    onEntrelinhaChange = viewModel::atualizarEntrelinha,
                    onModoMissaChange = viewModel::atualizarModoMissa,
                    onModoLeituraChange = viewModel::atualizarModoLeitura,
                    onRolagemContinuaChange = viewModel::atualizarRolagemContinua
                )
            }
        }
    }
}
