package com.example.data.mapper

import com.example.data.local.LiturgiaDiaEntity
import com.example.domain.calendar.CalendarioLiturgicoCalculator
import com.example.domain.model.CorLiturgica
import com.example.domain.model.DataCivil
import com.example.domain.model.LeituraItem
import com.example.domain.model.LiturgiaDia
import com.example.domain.model.OracoesLiturgicas
import com.example.domain.model.TipoLeitura
import org.json.JSONArray
import org.json.JSONObject

object LiturgiaMapper {

    fun fromApiJson(jsonString: String, data: DataCivil): LiturgiaDia? {
        return runCatching {
            val root = JSONObject(jsonString)
            val calendarFallback = CalendarioLiturgicoCalculator.infoParaData(data)

            val titulo = root.optString("liturgia")
                .ifBlank { root.optString("liturgical_day") }
                .ifBlank { calendarFallback.celebracaoDestaque ?: calendarFallback.tempo }

            val corRaw = root.optString("cor").ifBlank { root.optString("color") }
            val cor = if (corRaw.isNotBlank()) CorLiturgica.fromApi(corRaw) else calendarFallback.cor

            val leituras = mutableListOf<LeituraItem>()
            val leiturasObj = root.optJSONObject("leituras") ?: root.optJSONObject("readings")

            if (leiturasObj != null) {
                parseReadingItems(leiturasObj, listOf("primeiraLeitura", "first_reading"), TipoLeitura.PRIMEIRA_LEITURA, "1ª Leitura")
                    .forEach { leituras.add(it) }
                parseReadingItems(leiturasObj, listOf("salmo", "psalm"), TipoLeitura.SALMO_RESPONSORIAL, "Salmo Responsorial")
                    .forEach { leituras.add(it) }
                parseReadingItems(leiturasObj, listOf("segundaLeitura", "second_reading"), TipoLeitura.SEGUNDA_LEITURA, "2ª Leitura")
                    .forEach { leituras.add(it) }
                parseReadingItems(leiturasObj, listOf("evangelho", "gospel"), TipoLeitura.EVANGELHO, "Evangelho")
                    .forEach { leituras.add(it) }
            }

            if (leituras.isEmpty()) return null

            val oracoesObj = root.optJSONObject("oracoes")
            val antifonasObj = root.optJSONObject("antifonas")

            val oracoes = OracoesLiturgicas(
                antifonaEntrada = antifonasObj?.optString("entrada")?.takeIf { it.isNotBlank() && it != "null" },
                coleta = oracoesObj?.optString("coleta")?.takeIf { it.isNotBlank() && it != "null" },
                oferendas = oracoesObj?.optString("oferendas")?.takeIf { it.isNotBlank() && it != "null" },
                antifonaComunhao = antifonasObj?.optString("comunhao")?.takeIf { it.isNotBlank() && it != "null" },
                comunhao = oracoesObj?.optString("comunhao")?.takeIf { it.isNotBlank() && it != "null" }
            )

            LiturgiaDia(
                dataIso = data.toIso(),
                tituloCelebracao = titulo.trim(),
                tempoLiturgico = root.optString("season").ifBlank { calendarFallback.tempo },
                cor = cor,
                leituras = leituras,
                oracoes = oracoes,
                fonte = "Liturgia Diária · Calendário Romano / CNBB",
                atualizadoEmMillis = System.currentTimeMillis(),
                isFallbackLocal = false
            )
        }.getOrNull()
    }

    private fun parseReadingItems(
        parent: JSONObject,
        keys: List<String>,
        tipo: TipoLeitura,
        defaultLabel: String
    ): List<LeituraItem> {
        val result = mutableListOf<LeituraItem>()
        for (key in keys) {
            if (!parent.has(key) || parent.isNull(key)) continue
            val value = parent.opt(key) ?: continue
            when (value) {
                is JSONArray -> {
                    for (i in 0 until value.length()) {
                        val obj = value.optJSONObject(i) ?: continue
                        mapReadingObject(obj, tipo, defaultLabel)?.let { result.add(it) }
                    }
                }
                is JSONObject -> {
                    mapReadingObject(value, tipo, defaultLabel)?.let { result.add(it) }
                }
            }
            if (result.isNotEmpty()) break
        }
        return result
    }

    private fun mapReadingObject(
        obj: JSONObject,
        tipo: TipoLeitura,
        defaultLabel: String
    ): LeituraItem? {
        val texto = obj.optString("texto").ifBlank { obj.optString("text") }.trim()
        if (texto.isEmpty() || texto == "null") return null
        val referencia = obj.optString("referencia").ifBlank { obj.optString("reference") }.trim()
        val titulo = obj.optString("titulo").ifBlank { obj.optString("title") }.trim()
        val refrao = obj.optString("refrao").ifBlank { obj.optString("response") }
            .trim()
            .takeIf { it.isNotEmpty() && it != "null" }

        return LeituraItem(
            tipo = tipo,
            rotulo = defaultLabel,
            referencia = referencia,
            titulo = titulo.ifBlank { defaultLabel },
            refrao = refrao,
            texto = normalizarTextoLiturgico(texto)
        )
    }

    private fun normalizarTextoLiturgico(raw: String): String {
        return raw
            .replace("\\n", "\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    fun toEntity(domain: LiturgiaDia): LiturgiaDiaEntity {
        val array = JSONArray()
        domain.leituras.forEach { item ->
            val obj = JSONObject().apply {
                put("tipo", item.tipo.name)
                put("rotulo", item.rotulo)
                put("referencia", item.referencia)
                put("titulo", item.titulo)
                if (item.refrao != null) put("refrao", item.refrao)
                put("texto", item.texto)
            }
            array.put(obj)
        }
        return LiturgiaDiaEntity(
            dataIso = domain.dataIso,
            tituloCelebracao = domain.tituloCelebracao,
            tempoLiturgico = domain.tempoLiturgico,
            corLiturgica = domain.cor.chave,
            leiturasJson = array.toString(),
            antifonaEntrada = domain.oracoes.antifonaEntrada,
            oracaoColeta = domain.oracoes.coleta,
            oracaoOferendas = domain.oracoes.oferendas,
            antifonaComunhao = domain.oracoes.antifonaComunhao,
            oracaoComunhao = domain.oracoes.comunhao,
            fonte = domain.fonte,
            atualizadoEmMillis = domain.atualizadoEmMillis,
            isSalva = domain.isSalva,
            isFallbackLocal = domain.isFallbackLocal
        )
    }

    fun toDomain(entity: LiturgiaDiaEntity): LiturgiaDia {
        val leituras = mutableListOf<LeituraItem>()
        runCatching {
            val array = JSONArray(entity.leiturasJson)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val tipo = runCatching {
                    TipoLeitura.valueOf(obj.optString("tipo"))
                }.getOrDefault(TipoLeitura.PRIMEIRA_LEITURA)
                leituras.add(
                    LeituraItem(
                        tipo = tipo,
                        rotulo = obj.optString("rotulo"),
                        referencia = obj.optString("referencia"),
                        titulo = obj.optString("titulo"),
                        refrao = obj.optString("refrao").takeIf { it.isNotBlank() && it != "null" },
                        texto = obj.optString("texto")
                    )
                )
            }
        }
        return LiturgiaDia(
            dataIso = entity.dataIso,
            tituloCelebracao = entity.tituloCelebracao,
            tempoLiturgico = entity.tempoLiturgico,
            cor = CorLiturgica.fromApi(entity.corLiturgica),
            leituras = leituras,
            oracoes = OracoesLiturgicas(
                antifonaEntrada = entity.antifonaEntrada,
                coleta = entity.oracaoColeta,
                oferendas = entity.oracaoOferendas,
                antifonaComunhao = entity.antifonaComunhao,
                comunhao = entity.oracaoComunhao
            ),
            fonte = entity.fonte,
            atualizadoEmMillis = entity.atualizadoEmMillis,
            isSalva = entity.isSalva,
            isFallbackLocal = entity.isFallbackLocal
        )
    }
}
