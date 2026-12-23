package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.PreferenciasLeitura
import com.example.domain.model.TemaLeitura
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.leituraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias_leitura"
)

class PreferenciasRepository(private val context: Context) {

    private object Keys {
        val TEMA = stringPreferencesKey("tema_leitura")
        val TAMANHO_FONTE = floatPreferencesKey("tamanho_fonte_sp")
        val ENTRELINHA = floatPreferencesKey("multiplicador_entrelinha")
        val MODO_MISSA = booleanPreferencesKey("modo_missa")
        val MODO_LEITURA = booleanPreferencesKey("modo_leitura")
        val ROLAGEM_CONTINUA = booleanPreferencesKey("rolagem_continua")
        val PREFETCH_DIARIO = booleanPreferencesKey("prefetch_diario")
    }

    val preferencias: Flow<PreferenciasLeitura> = context.leituraDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PreferenciasLeitura(
                tema = TemaLeitura.fromKey(prefs[Keys.TEMA]),
                tamanhoFonteSp = (prefs[Keys.TAMANHO_FONTE] ?: 18f).coerceIn(14f, 26f),
                multiplicadorEntrelinha = (prefs[Keys.ENTRELINHA] ?: 1.55f).coerceIn(1.25f, 2.0f),
                modoMissa = prefs[Keys.MODO_MISSA] ?: true,
                modoLeitura = prefs[Keys.MODO_LEITURA] ?: false,
                rolagemContinua = prefs[Keys.ROLAGEM_CONTINUA] ?: false,
                prefetchDiarioAtivo = prefs[Keys.PREFETCH_DIARIO] ?: true
            )
        }

    suspend fun atualizarTema(tema: TemaLeitura) {
        context.leituraDataStore.edit { it[Keys.TEMA] = tema.chave }
    }

    suspend fun atualizarTamanhoFonte(sp: Float) {
        context.leituraDataStore.edit { it[Keys.TAMANHO_FONTE] = sp.coerceIn(14f, 26f) }
    }

    suspend fun atualizarEntrelinha(mult: Float) {
        context.leituraDataStore.edit { it[Keys.ENTRELINHA] = mult.coerceIn(1.25f, 2.0f) }
    }

    suspend fun atualizarModoMissa(ativo: Boolean) {
        context.leituraDataStore.edit { it[Keys.MODO_MISSA] = ativo }
    }

    suspend fun atualizarModoLeitura(ativo: Boolean) {
        context.leituraDataStore.edit { it[Keys.MODO_LEITURA] = ativo }
    }

    suspend fun atualizarRolagemContinua(ativo: Boolean) {
        context.leituraDataStore.edit { it[Keys.ROLAGEM_CONTINUA] = ativo }
    }

    suspend fun atualizarPrefetchDiario(ativo: Boolean) {
        context.leituraDataStore.edit { it[Keys.PREFETCH_DIARIO] = ativo }
    }
}
