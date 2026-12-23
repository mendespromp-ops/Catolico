package com.example.data.repository

import com.example.data.local.AcervoLocalContingencia
import com.example.data.local.LiturgiaDao
import com.example.data.mapper.LiturgiaMapper
import com.example.data.remote.LiturgiaApiService
import com.example.domain.model.DataCivil
import com.example.domain.model.LiturgiaDia
import com.example.domain.model.LiturgiaUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LiturgiaRepository(
    private val dao: LiturgiaDao,
    private val api: LiturgiaApiService
) {
    private val validadeCacheMs = 24L * 60L * 60L * 1000L

    val liturgiasSalvas: Flow<List<LiturgiaDia>> = dao.observeSalvas()
        .map { list -> list.map { LiturgiaMapper.toDomain(it) } }

    val datasEmCache: Flow<Set<String>> = dao.observeDatasEmCache()
        .map { it.toSet() }

    val datasSalvas: Flow<Set<String>> = dao.observeDatasSalvas()
        .map { it.toSet() }

    val quantidadeDiasSincronizados: Flow<Int> = dao.observeQuantidadeSincronizadas()

    suspend fun carregarLiturgia(
        data: DataCivil,
        forcarAtualizacao: Boolean = false
    ): LiturgiaUiState = withContext(Dispatchers.IO) {
        val dataIso = data.toIso()
        val cachedEntity = dao.getByData(dataIso)
        val cachedDomain = cachedEntity?.let { LiturgiaMapper.toDomain(it) }
        val cacheRecente = cachedEntity != null &&
            !cachedEntity.isFallbackLocal &&
            (System.currentTimeMillis() - cachedEntity.atualizadoEmMillis) < validadeCacheMs

        if (!forcarAtualizacao && cacheRecente && cachedDomain != null) {
            return@withContext LiturgiaUiState.Success(
                liturgia = cachedDomain,
                isOfflineCache = false
            )
        }

        // Tentativa de sincronização remota (feed JSON brasileiro da Liturgia Diária)
        val remoto = buscarRemoto(data)
        if (remoto != null) {
            val preservandoSalva = remoto.copy(isSalva = cachedEntity?.isSalva ?: false)
            dao.upsert(LiturgiaMapper.toEntity(preservandoSalva))
            return@withContext LiturgiaUiState.Success(
                liturgia = preservandoSalva,
                isOfflineCache = false
            )
        }

        // Fallback 1: cache offline previamente baixado para esta data
        if (cachedDomain != null) {
            return@withContext LiturgiaUiState.Success(
                liturgia = cachedDomain,
                isOfflineCache = true
            )
        }

        // Fallback 2: acervo local de contingência coerente com o tempo litúrgico calculado
        val fallback = AcervoLocalContingencia.gerarLiturgiaFallback(data)
        dao.upsert(LiturgiaMapper.toEntity(fallback))
        LiturgiaUiState.Success(
            liturgia = fallback,
            isOfflineCache = true
        )
    }

    suspend fun preCarregarProximosDias(dias: Int = 3): Int = withContext(Dispatchers.IO) {
        val hoje = DataCivil.hoje()
        var atualizados = 0
        for (offset in 0 until dias) {
            val alvo = hoje.plusDays(offset)
            val existente = dao.getByData(alvo.toIso())
            val remoto = buscarRemoto(alvo)
            if (remoto != null) {
                dao.upsert(
                    LiturgiaMapper.toEntity(
                        remoto.copy(isSalva = existente?.isSalva ?: false)
                    )
                )
                atualizados++
            }
        }
        atualizados
    }

    suspend fun alternarSalva(liturgia: LiturgiaDia): Boolean = withContext(Dispatchers.IO) {
        val novoEstado = !liturgia.isSalva
        val atual = dao.getByData(liturgia.dataIso)
        if (atual == null) {
            dao.upsert(LiturgiaMapper.toEntity(liturgia.copy(isSalva = novoEstado)))
        } else {
            dao.atualizarSalva(liturgia.dataIso, novoEstado)
        }
        novoEstado
    }

    suspend fun limparCacheAntigo() = withContext(Dispatchers.IO) {
        val limite = DataCivil.hoje().plusDays(-14).toIso()
        dao.limparCacheAntigo(limite)
    }

    private suspend fun buscarRemoto(data: DataCivil): LiturgiaDia? {
        return runCatching {
            val response = api.buscarLiturgia(dia = data.dia, mes = data.mes, ano = data.ano)
            if (!response.isSuccessful) return@runCatching null
            val body = response.body()?.string() ?: return@runCatching null
            LiturgiaMapper.fromApiJson(body, data)
        }.getOrNull()
    }
}
