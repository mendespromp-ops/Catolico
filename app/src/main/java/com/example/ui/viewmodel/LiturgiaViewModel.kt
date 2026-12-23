package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.PreferenciasRepository
import com.example.data.repository.LiturgiaRepository
import com.example.domain.calendar.CalendarioLiturgicoCalculator
import com.example.domain.model.CorLiturgica
import com.example.domain.model.DataCivil
import com.example.domain.model.DiaCalendarioInfo
import com.example.domain.model.LiturgiaDia
import com.example.domain.model.LiturgiaUiState
import com.example.domain.model.PreferenciasLeitura
import com.example.domain.model.TemaLeitura
import com.example.worker.PrefetchLiturgiaWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LiturgiaViewModel(
    private val liturgiaRepository: LiturgiaRepository,
    private val preferenciasRepository: PreferenciasRepository,
    private val appContext: Context
) : ViewModel() {

    private val _dataSelecionada = MutableStateFlow(DataCivil.hoje())
    val dataSelecionada: StateFlow<DataCivil> = _dataSelecionada.asStateFlow()

    private val _mesCalendario = MutableStateFlow(
        DataCivil.hoje().let { DataCivil(it.ano, it.mes, 1) }
    )
    val mesCalendario: StateFlow<DataCivil> = _mesCalendario.asStateFlow()

    private val _uiState = MutableStateFlow<LiturgiaUiState>(LiturgiaUiState.Loading)
    val uiState: StateFlow<LiturgiaUiState> = _uiState.asStateFlow()

    private val _parteSelecionada = MutableStateFlow(0)
    val parteSelecionada: StateFlow<Int> = _parteSelecionada.asStateFlow()

    private val _sincronizandoLote = MutableStateFlow(false)
    val sincronizandoLote: StateFlow<Boolean> = _sincronizandoLote.asStateFlow()

    private val _mensagemFeedback = MutableStateFlow<String?>(null)
    val mensagemFeedback: StateFlow<String?> = _mensagemFeedback.asStateFlow()

    val preferencias: StateFlow<PreferenciasLeitura> = preferenciasRepository.preferencias
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PreferenciasLeitura()
        )

    val liturgiasSalvas: StateFlow<List<LiturgiaDia>> = liturgiaRepository.liturgiasSalvas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val diasSincronizadosCount: StateFlow<Int> = liturgiaRepository.quantidadeDiasSincronizados
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    val diasDoMes: StateFlow<List<DiaCalendarioInfo>> = combine(
        _mesCalendario,
        liturgiaRepository.datasEmCache,
        liturgiaRepository.datasSalvas
    ) { mesRef, emCache, salvas ->
        val totalDias = mesRef.daysInMonth()
        (1..totalDias).map { dia ->
            val data = DataCivil(mesRef.ano, mesRef.mes, dia)
            val iso = data.toIso()
            CalendarioLiturgicoCalculator.infoParaData(
                data = data,
                emCache = emCache.contains(iso),
                salva = salvas.contains(iso)
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val corLiturgicaAtual: StateFlow<CorLiturgica> = combine(
        _uiState,
        _dataSelecionada
    ) { state, data ->
        when (state) {
            is LiturgiaUiState.Success -> state.liturgia.cor
            else -> CalendarioLiturgicoCalculator.infoParaData(data).cor
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarioLiturgicoCalculator.infoParaData(DataCivil.hoje()).cor
    )

    init {
        carregarData(DataCivil.hoje(), forcar = false)
    }

    fun selecionarData(data: DataCivil) {
        _dataSelecionada.value = data
        _mesCalendario.value = DataCivil(data.ano, data.mes, 1)
        _parteSelecionada.value = 0
        carregarData(data, forcar = false)
    }

    fun irParaDiaAnterior() {
        selecionarData(_dataSelecionada.value.plusDays(-1))
    }

    fun irParaProximoDia() {
        selecionarData(_dataSelecionada.value.plusDays(1))
    }

    fun irParaHoje() {
        selecionarData(DataCivil.hoje())
    }

    fun recarregarAtual() {
        carregarData(_dataSelecionada.value, forcar = true)
    }

    fun selecionarParte(index: Int) {
        _parteSelecionada.value = index
    }

    fun mudarMesCalendario(delta: Int) {
        _mesCalendario.value = _mesCalendario.value.plusMonths(delta)
    }

    fun alternarSalva(liturgia: LiturgiaDia) {
        viewModelScope.launch {
            val salvo = liturgiaRepository.alternarSalva(liturgia)
            val current = _uiState.value
            if (current is LiturgiaUiState.Success && current.liturgia.dataIso == liturgia.dataIso) {
                _uiState.value = current.copy(
                    liturgia = current.liturgia.copy(isSalva = salvo)
                )
            }
            _mensagemFeedback.value = if (salvo) {
                "Liturgia salva para leitura offline."
            } else {
                "Liturgia removida dos salvos."
            }
        }
    }

    fun atualizarTema(tema: TemaLeitura) {
        viewModelScope.launch { preferenciasRepository.atualizarTema(tema) }
    }

    fun atualizarTamanhoFonte(sp: Float) {
        viewModelScope.launch { preferenciasRepository.atualizarTamanhoFonte(sp) }
    }

    fun atualizarEntrelinha(mult: Float) {
        viewModelScope.launch { preferenciasRepository.atualizarEntrelinha(mult) }
    }

    fun atualizarModoMissa(ativo: Boolean) {
        viewModelScope.launch { preferenciasRepository.atualizarModoMissa(ativo) }
    }

    fun atualizarModoLeitura(ativo: Boolean) {
        viewModelScope.launch { preferenciasRepository.atualizarModoLeitura(ativo) }
    }

    fun atualizarRolagemContinua(ativo: Boolean) {
        viewModelScope.launch { preferenciasRepository.atualizarRolagemContinua(ativo) }
    }

    fun atualizarPrefetchDiario(ativo: Boolean) {
        viewModelScope.launch {
            preferenciasRepository.atualizarPrefetchDiario(ativo)
            PrefetchLiturgiaWorker.agendar(appContext, ativo)
        }
    }

    fun sincronizarProximosDias() {
        viewModelScope.launch {
            _sincronizandoLote.value = true
            val count = liturgiaRepository.preCarregarProximosDias(dias = 3)
            _sincronizandoLote.value = false
            _mensagemFeedback.value = if (count > 0) {
                "$count dia(s) sincronizados para leitura offline."
            } else {
                "Sem conexão com o servidor no momento. O acervo local continua disponível."
            }
            if (count > 0) {
                carregarData(_dataSelecionada.value, forcar = false)
            }
        }
    }

    fun limparCacheAntigo() {
        viewModelScope.launch {
            liturgiaRepository.limparCacheAntigo()
            _mensagemFeedback.value = "Cache antigo removido (liturgias salvas preservadas)."
        }
    }

    fun consumirFeedback() {
        _mensagemFeedback.value = null
    }

    private fun carregarData(data: DataCivil, forcar: Boolean) {
        viewModelScope.launch {
            _uiState.value = LiturgiaUiState.Loading
            val resultado = runCatching {
                liturgiaRepository.carregarLiturgia(data, forcarAtualizacao = forcar)
            }.getOrElse { erro ->
                LiturgiaUiState.Error(
                    dataIso = data.toIso(),
                    mensagem = erro.localizedMessage ?: "Falha inesperada ao carregar a liturgia."
                )
            }
            if (_dataSelecionada.value == data) {
                _uiState.value = resultado
            }
        }
    }

    class Factory(
        private val liturgiaRepository: LiturgiaRepository,
        private val preferenciasRepository: PreferenciasRepository,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LiturgiaViewModel(liturgiaRepository, preferenciasRepository, appContext) as T
        }
    }
}
