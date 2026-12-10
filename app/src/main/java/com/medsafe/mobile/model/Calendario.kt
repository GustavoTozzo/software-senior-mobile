package com.medsafe.mobile.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Como foi o dia de um remedio: tomou tudo (verde), tomou parte (amarelo) ou nao tomou (vermelho). */
enum class SituacaoDoDia {
    COMPLETO,
    PARCIAL,
    NAO_TOMADO,
}

data class DiaDoCalendario(
    val data: LocalDate,
    val previstas: Int,
    val tomadas: Int,
    val situacao: SituacaoDoDia,
)

/** Montagem e textos do calendario do historico, sem dependencia do Android (testaveis na JVM). */
object Calendario {

    /** Letras da primeira linha do calendario, de domingo a sabado. */
    val DIAS_DA_SEMANA = listOf("D", "S", "T", "Q", "Q", "S", "S")

    /** Celulas do mes em semanas completas, de domingo a sabado; null nos dias que sao de outro mes. */
    fun celulas(mes: YearMonth): List<LocalDate?> {
        val antes = mes.atDay(1).dayOfWeek.value % 7 // domingo = 0, segunda = 1 ... sabado = 6
        val dias = (1..mes.lengthOfMonth()).map { mes.atDay(it) }
        val total = antes + dias.size
        val depois = (7 - total % 7) % 7
        return List<LocalDate?>(antes) { null } + dias + List<LocalDate?>(depois) { null }
    }

    /** "Dezembro de 2026". */
    fun nomeDoMes(mes: YearMonth): String {
        val nome = mes.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"))
        return "${nome.replaceFirstChar { it.uppercase() }} de ${mes.year}"
    }

    fun resumo(dias: Collection<DiaDoCalendario>): String {
        if (dias.isEmpty()) return "Ainda não há dias para mostrar neste mês."
        val completos = dias.count { it.situacao == SituacaoDoDia.COMPLETO }
        val parciais = dias.count { it.situacao == SituacaoDoDia.PARCIAL }
        val sem = dias.count { it.situacao == SituacaoDoDia.NAO_TOMADO }
        return "Neste mês: ${dia(completos, "completo", "completos")}, ${dia(parciais, "parcial", "parciais")} " +
            "e ${dia(sem, "sem tomar", "sem tomar")}."
    }

    private fun dia(quantidade: Int, singular: String, plural: String) =
        "$quantidade ${if (quantidade == 1) "dia" else "dias"} ${if (quantidade == 1) singular else plural}"

    /** Frase sobre um dia, para mostrar ao tocar nele e para o leitor de tela. */
    fun descricaoDoDia(data: LocalDate, dia: DiaDoCalendario?): String {
        val quando = "Dia ${data.dayOfMonth}/${data.monthValue}"
        return when (dia?.situacao) {
            null -> "$quando: sem registro."
            SituacaoDoDia.COMPLETO -> "$quando: tomou todas as doses (${dia.tomadas} de ${dia.previstas})."
            SituacaoDoDia.PARCIAL -> "$quando: tomou ${dia.tomadas} de ${dia.previstas} doses."
            SituacaoDoDia.NAO_TOMADO ->
                if (dia.previstas == 1) "$quando: não tomou a dose." else "$quando: não tomou nenhuma das ${dia.previstas} doses."
        }
    }
}
