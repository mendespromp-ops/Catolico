package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "liturgia_cache")
data class LiturgiaDiaEntity(
    @PrimaryKey val dataIso: String,
    val tituloCelebracao: String,
    val tempoLiturgico: String,
    val corLiturgica: String,
    val leiturasJson: String,
    val antifonaEntrada: String?,
    val oracaoColeta: String?,
    val oracaoOferendas: String?,
    val antifonaComunhao: String?,
    val oracaoComunhao: String?,
    val fonte: String,
    val atualizadoEmMillis: Long,
    val isSalva: Boolean = false,
    val isFallbackLocal: Boolean = false
)
