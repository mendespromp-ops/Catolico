package com.example.domain.model

import java.util.Calendar
import java.util.Locale

/**
 * Pure date representation compatible with API 24+ without requiring core library desugaring.
 */
data class DataCivil(
    val ano: Int,
    val mes: Int, // 1..12
    val dia: Int  // 1..31
) : Comparable<DataCivil> {

    fun toIso(): String = String.format(Locale.US, "%04d-%02d-%02d", ano, mes, dia)

    fun toDisplayShort(): String {
        val meses = arrayOf(
            "jan", "fev", "mar", "abr", "mai", "jun",
            "jul", "ago", "set", "out", "nov", "dez"
        )
        return "$dia de ${meses[mes - 1]}."
    }

    fun toDisplayFull(): String {
        val diasSemana = arrayOf(
            "Domingo", "Segunda-feira", "Terça-feira",
            "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado"
        )
        val meses = arrayOf(
            "janeiro", "fevereiro", "março", "abril", "maio", "junho",
            "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"
        )
        val cal = toCalendar()
        val dow = cal.get(Calendar.DAY_OF_WEEK) - 1
        return "${diasSemana[dow]}, $dia de ${meses[mes - 1]} de $ano"
    }

    fun toMonthYearLabel(): String {
        val meses = arrayOf(
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        )
        return "${meses[mes - 1]} de $ano"
    }

    fun dayOfWeekSundayZero(): Int = toCalendar().get(Calendar.DAY_OF_WEEK) - 1

    fun plusDays(days: Int): DataCivil {
        val cal = toCalendar()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return fromCalendar(cal)
    }

    fun plusMonths(months: Int): DataCivil {
        val cal = Calendar.getInstance().apply {
            set(ano, mes - 1, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, months)
        }
        return fromCalendar(cal)
    }

    fun daysInMonth(): Int = toCalendar().getActualMaximum(Calendar.DAY_OF_MONTH)

    fun toEpochDayApprox(): Long = toCalendar().timeInMillis / 86_400_000L

    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        set(ano, mes - 1, dia, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    override fun compareTo(other: DataCivil): Int {
        return compareValuesBy(this, other, { it.ano }, { it.mes }, { it.dia })
    }

    companion object {
        fun hoje(): DataCivil = fromCalendar(Calendar.getInstance())

        fun fromCalendar(cal: Calendar): DataCivil = DataCivil(
            ano = cal.get(Calendar.YEAR),
            mes = cal.get(Calendar.MONTH) + 1,
            dia = cal.get(Calendar.DAY_OF_MONTH)
        )

        fun fromIso(iso: String): DataCivil {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return hoje()
            return DataCivil(
                ano = parts[0].toIntOrNull() ?: return hoje(),
                mes = (parts[1].toIntOrNull() ?: return hoje()).coerceIn(1, 12),
                dia = (parts[2].toIntOrNull() ?: return hoje()).coerceIn(1, 31)
            )
        }
    }
}
