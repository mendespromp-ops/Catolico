package com.example.domain.calendar

import com.example.domain.model.CorLiturgica
import com.example.domain.model.DataCivil
import com.example.domain.model.DiaCalendarioInfo

/**
 * Computes Roman Catholic liturgical season, color, and key Brazilian solemnities/feasts
 * for any civil date using the Gregorian Easter Computus.
 */
object CalendarioLiturgicoCalculator {

    fun infoParaData(
        data: DataCivil,
        emCache: Boolean = false,
        salva: Boolean = false
    ): DiaCalendarioInfo {
        val pascoa = calcularPascoa(data.ano)
        val cinzas = pascoa.plusDays(-46)
        val ramos = pascoa.plusDays(-7)
        val quintaSanta = pascoa.plusDays(-3)
        val sextaSanta = pascoa.plusDays(-2)
        val sabadoSanto = pascoa.plusDays(-1)
        val pentecostes = pascoa.plusDays(49)
        val trindade = pascoa.plusDays(56)
        val corpusChristi = pascoa.plusDays(60)
        val sagradoCoracao = pascoa.plusDays(68)
        val advento1 = primeiroDomingoAdvento(data.ano)
        val gaudete = advento1.plusDays(14)
        val laetare = pascoa.plusDays(-21)
        val natal = DataCivil(data.ano, 12, 25)
        val epifania = epifaniaBrasil(data.ano)
        val batismoSenhor = epifania.plusDays(7)
        val cristoRei = advento1.plusDays(-7)

        // Solenidades e festas fixas de destaque no Brasil
        val fixa = celebracaoFixa(data)
        if (fixa != null) {
            return DiaCalendarioInfo(
                data = data,
                cor = fixa.first,
                tempo = tempoLiturgico(data, pascoa, cinzas, pentecostes, advento1, batismoSenhor, natal),
                celebracaoDestaque = fixa.second,
                emCache = emCache,
                salva = salva
            )
        }

        // Datas móveis de destaque
        val movel = when (data) {
            cinzas -> CorLiturgica.ROXO to "Quarta-feira de Cinzas"
            laetare -> CorLiturgica.ROSA to "4º Domingo da Quaresma (Laetare)"
            ramos -> CorLiturgica.VERMELHO to "Domingo de Ramos e da Paixão"
            quintaSanta -> CorLiturgica.BRANCO to "Quinta-feira Santa (Ceia do Senhor)"
            sextaSanta -> CorLiturgica.VERMELHO to "Sexta-feira da Paixão do Senhor"
            sabadoSanto -> CorLiturgica.BRANCO to "Sábado Santo / Vigília Pascal"
            pascoa -> CorLiturgica.BRANCO to "Domingo da Páscoa na Ressurreição"
            pentecostes -> CorLiturgica.VERMELHO to "Solenidade de Pentecostes"
            trindade -> CorLiturgica.BRANCO to "Solenidade da Santíssima Trindade"
            corpusChristi -> CorLiturgica.BRANCO to "Solenidade de Corpus Christi"
            sagradoCoracao -> CorLiturgica.BRANCO to "Sagrado Coração de Jesus"
            cristoRei -> CorLiturgica.BRANCO to "Solenidade de Cristo Rei"
            gaudete -> CorLiturgica.ROSA to "3º Domingo do Advento (Gaudete)"
            else -> null
        }

        val tempo = tempoLiturgico(data, pascoa, cinzas, pentecostes, advento1, batismoSenhor, natal)
        if (movel != null) {
            return DiaCalendarioInfo(
                data = data,
                cor = movel.first,
                tempo = tempo,
                celebracaoDestaque = movel.second,
                emCache = emCache,
                salva = salva
            )
        }

        val cor = when {
            data >= advento1 && data < natal -> CorLiturgica.ROXO
            data >= natal || data <= batismoSenhor -> CorLiturgica.BRANCO
            data >= cinzas && data < quintaSanta -> CorLiturgica.ROXO
            data >= pascoa && data < pentecostes -> CorLiturgica.BRANCO
            else -> CorLiturgica.VERDE
        }

        val destaqueSemana = if (data.dayOfWeekSundayZero() == 0) {
            when (tempo) {
                "Tempo do Advento" -> "Domingo do Advento"
                "Tempo da Quaresma" -> "Domingo da Quaresma"
                "Tempo Pascal" -> "Domingo da Páscoa"
                "Tempo do Natal" -> "Domingo do Natal"
                else -> "Domingo do Tempo Comum"
            }
        } else null

        return DiaCalendarioInfo(
            data = data,
            cor = cor,
            tempo = tempo,
            celebracaoDestaque = destaqueSemana,
            emCache = emCache,
            salva = salva
        )
    }

    private fun tempoLiturgico(
        data: DataCivil,
        pascoa: DataCivil,
        cinzas: DataCivil,
        pentecostes: DataCivil,
        advento1: DataCivil,
        batismoSenhor: DataCivil,
        natal: DataCivil
    ): String {
        val quintaSanta = pascoa.plusDays(-3)
        return when {
            data >= advento1 && data < natal -> "Tempo do Advento"
            data >= natal || data <= batismoSenhor -> "Tempo do Natal"
            data >= cinzas && data < quintaSanta -> "Tempo da Quaresma"
            data >= quintaSanta && data < pascoa -> "Tríduo Pascal"
            data >= pascoa && data <= pentecostes -> "Tempo Pascal"
            else -> "Tempo Comum"
        }
    }

    private fun celebracaoFixa(data: DataCivil): Pair<CorLiturgica, String>? {
        return when (data.mes to data.dia) {
            1 to 1 -> CorLiturgica.BRANCO to "Santa Maria, Mãe de Deus"
            1 to 25 -> CorLiturgica.BRANCO to "Conversão de São Paulo"
            2 to 2 -> CorLiturgica.BRANCO to "Apresentação do Senhor"
            3 to 19 -> CorLiturgica.BRANCO to "São José, Esposo da Virgem Maria"
            3 to 25 -> CorLiturgica.BRANCO to "Anunciação do Senhor"
            4 to 23 -> CorLiturgica.VERMELHO to "São Jorge, Mártir"
            4 to 25 -> CorLiturgica.VERMELHO to "São Marcos, Evangelista"
            5 to 3 -> CorLiturgica.VERMELHO to "São Filipe e São Tiago, Apóstolos"
            5 to 13 -> CorLiturgica.BRANCO to "Nossa Senhora de Fátima"
            6 to 24 -> CorLiturgica.BRANCO to "Natividade de São João Batista"
            6 to 29 -> CorLiturgica.VERMELHO to "São Pedro e São Paulo, Apóstolos"
            7 to 3 -> CorLiturgica.VERMELHO to "São Tomé, Apóstolo"
            7 to 25 -> CorLiturgica.VERMELHO to "São Tiago, Apóstolo"
            8 to 6 -> CorLiturgica.BRANCO to "Transfiguração do Senhor"
            8 to 15 -> CorLiturgica.BRANCO to "Assunção de Nossa Senhora"
            8 to 24 -> CorLiturgica.VERMELHO to "São Bartolomeu, Apóstolo"
            9 to 14 -> CorLiturgica.VERMELHO to "Exaltação da Santa Cruz"
            9 to 21 -> CorLiturgica.VERMELHO to "São Mateus, Apóstolo"
            9 to 29 -> CorLiturgica.BRANCO to "Arcanjos Miguel, Gabriel e Rafael"
            10 to 4 -> CorLiturgica.BRANCO to "São Francisco de Assis"
            10 to 12 -> CorLiturgica.BRANCO to "Nossa Senhora Aparecida, Padroeira do Brasil"
            10 to 18 -> CorLiturgica.VERMELHO to "São Lucas, Evangelista"
            11 to 1 -> CorLiturgica.BRANCO to "Solenidade de Todos os Santos"
            11 to 2 -> CorLiturgica.ROXO to "Comemoração de Todos os Fiéis Defuntos"
            11 to 30 -> CorLiturgica.VERMELHO to "Santo André, Apóstolo"
            12 to 8 -> CorLiturgica.BRANCO to "Imaculada Conceição de Maria"
            12 to 12 -> CorLiturgica.BRANCO to "Nossa Senhora de Guadalupe"
            12 to 25 -> CorLiturgica.BRANCO to "Natal de Nosso Senhor Jesus Cristo"
            12 to 26 -> CorLiturgica.VERMELHO to "Santo Estêvão, Protomártir"
            12 to 27 -> CorLiturgica.BRANCO to "São João, Apóstolo e Evangelista"
            12 to 28 -> CorLiturgica.VERMELHO to "Santos Inocentes, Mártires"
            else -> null
        }
    }

    /**
     * Meeus/Jones/Butcher Gregorian Easter algorithm.
     */
    fun calcularPascoa(ano: Int): DataCivil {
        val a = ano % 19
        val b = ano / 100
        val c = ano % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mes = (h + l - 7 * m + 114) / 31
        val dia = ((h + l - 7 * m + 114) % 31) + 1
        return DataCivil(ano, mes, dia)
    }

    /**
     * First Sunday of Advent: fourth Sunday before Christmas.
     */
    fun primeiroDomingoAdvento(ano: Int): DataCivil {
        val natal = DataCivil(ano, 12, 25)
        val dow = natal.dayOfWeekSundayZero() // 0 = Sun
        val diasAteDomingoAnterior = if (dow == 0) 7 else dow
        val quartoDomingo = natal.plusDays(-diasAteDomingoAnterior)
        return quartoDomingo.plusDays(-21)
    }

    /**
     * In Brazil, Epiphany is celebrated on the Sunday between Jan 2 and Jan 8.
     */
    private fun epifaniaBrasil(ano: Int): DataCivil {
        for (dia in 2..8) {
            val d = DataCivil(ano, 1, dia)
            if (d.dayOfWeekSundayZero() == 0) return d
        }
        return DataCivil(ano, 1, 6)
    }
}
