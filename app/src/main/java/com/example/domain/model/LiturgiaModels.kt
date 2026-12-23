package com.example.domain.model

import androidx.annotation.StringRes
import com.example.R

enum class CorLiturgica(
    val chave: String,
    @StringRes val labelRes: Int
) {
    VERDE("verde", R.string.cor_verde),
    ROXO("roxo", R.string.cor_roxo),
    BRANCO("branco", R.string.cor_branco),
    VERMELHO("vermelho", R.string.cor_vermelho),
    ROSA("rosa", R.string.cor_rosa);

    companion object {
        fun fromApi(raw: String?): CorLiturgica {
            val normalized = raw.orEmpty().trim().lowercase()
            return when {
                normalized.contains("roxo") || normalized.contains("violeta") -> ROXO
                normalized.contains("branc") || normalized.contains("dourad") || normalized.contains("ouro") -> BRANCO
                normalized.contains("vermelh") || normalized.contains("encarnad") -> VERMELHO
                normalized.contains("rosa") -> ROSA
                else -> VERDE
            }
        }
    }
}

enum class TipoLeitura {
    PRIMEIRA_LEITURA,
    SALMO_RESPONSORIAL,
    SEGUNDA_LEITURA,
    EVANGELHO
}

enum class TemaLeitura(val chave: String) {
    CLARO("claro"),
    SEPIA("sepia"),
    ESCURO("escuro");

    companion object {
        fun fromKey(key: String?): TemaLeitura =
            entries.firstOrNull { it.chave == key } ?: CLARO
    }
}

data class LeituraItem(
    val tipo: TipoLeitura,
    val rotulo: String,
    val referencia: String,
    val titulo: String,
    val refrao: String? = null,
    val texto: String
)

data class OracoesLiturgicas(
    val antifonaEntrada: String? = null,
    val coleta: String? = null,
    val oferendas: String? = null,
    val antifonaComunhao: String? = null,
    val comunhao: String? = null
)

data class LiturgiaDia(
    val dataIso: String,
    val tituloCelebracao: String,
    val tempoLiturgico: String,
    val cor: CorLiturgica,
    val leituras: List<LeituraItem>,
    val oracoes: OracoesLiturgicas = OracoesLiturgicas(),
    val fonte: String = "CNBB / Liturgia Diária",
    val atualizadoEmMillis: Long = System.currentTimeMillis(),
    val isSalva: Boolean = false,
    val isFallbackLocal: Boolean = false
)

data class PreferenciasLeitura(
    val tema: TemaLeitura = TemaLeitura.CLARO,
    val tamanhoFonteSp: Float = 18f,
    val multiplicadorEntrelinha: Float = 1.55f,
    val modoMissa: Boolean = true,
    val modoLeitura: Boolean = false,
    val rolagemContinua: Boolean = false,
    val prefetchDiarioAtivo: Boolean = true
)

data class OracaoTradicional(
    val id: String,
    val titulo: String,
    val subtitulo: String,
    val texto: String
)

data class DiaCalendarioInfo(
    val data: DataCivil,
    val cor: CorLiturgica,
    val tempo: String,
    val celebracaoDestaque: String? = null,
    val emCache: Boolean = false,
    val salva: Boolean = false
)

sealed interface LiturgiaUiState {
    data object Loading : LiturgiaUiState
    data class Success(
        val liturgia: LiturgiaDia,
        val isOfflineCache: Boolean = false
    ) : LiturgiaUiState
    data class Error(
        val dataIso: String,
        val mensagem: String
    ) : LiturgiaUiState
}
