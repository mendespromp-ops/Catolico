package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LiturgiaDao {

    @Query("SELECT * FROM liturgia_cache WHERE dataIso = :dataIso LIMIT 1")
    suspend fun getByData(dataIso: String): LiturgiaDiaEntity?

    @Query("SELECT * FROM liturgia_cache WHERE dataIso = :dataIso LIMIT 1")
    fun observeByData(dataIso: String): Flow<LiturgiaDiaEntity?>

    @Query("SELECT * FROM liturgia_cache WHERE isSalva = 1 ORDER BY dataIso DESC")
    fun observeSalvas(): Flow<List<LiturgiaDiaEntity>>

    @Query("SELECT dataIso FROM liturgia_cache")
    fun observeDatasEmCache(): Flow<List<String>>

    @Query("SELECT dataIso FROM liturgia_cache WHERE isSalva = 1")
    fun observeDatasSalvas(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM liturgia_cache WHERE isFallbackLocal = 0")
    fun observeQuantidadeSincronizadas(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LiturgiaDiaEntity)

    @Query("UPDATE liturgia_cache SET isSalva = :salva WHERE dataIso = :dataIso")
    suspend fun atualizarSalva(dataIso: String, salva: Boolean)

    @Query("DELETE FROM liturgia_cache WHERE isSalva = 0 AND dataIso < :dataLimiteIso")
    suspend fun limparCacheAntigo(dataLimiteIso: String)

    @Query("DELETE FROM liturgia_cache WHERE isSalva = 0")
    suspend fun limparTodoCacheNaoSalvo()
}
