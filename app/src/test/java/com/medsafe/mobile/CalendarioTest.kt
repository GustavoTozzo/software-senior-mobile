package com.medsafe.mobile

import com.medsafe.mobile.model.Calendario
import com.medsafe.mobile.model.DiaDoCalendario
import com.medsafe.mobile.model.SituacaoDoDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalendarioTest {

    private fun dia(d: Int, previstas: Int, tomadas: Int, situacao: SituacaoDoDia) =
        DiaDoCalendario(LocalDate.of(2026, 12, d), previstas, tomadas, situacao)

    @Test
    fun dezembroDe2026ComecaNaTercaEOcupaCincoSemanas() {
        val celulas = Calendario.celulas(YearMonth.of(2026, 12)) // 1/12/2026 e terca-feira
        assertEquals(35, celulas.size)
        assertNull(celulas[0])
        assertNull(celulas[1])
        assertEquals(LocalDate.of(2026, 12, 1), celulas[2])
        assertEquals(LocalDate.of(2026, 12, 31), celulas[32])
        assertNull(celulas[33])
        assertNull(celulas[34])
    }

    @Test
    fun mesQueComecaNoDomingoNaoTemCelulasVaziasNoInicio() {
        val celulas = Calendario.celulas(YearMonth.of(2026, 11)) // 1/11/2026 e domingo
        assertEquals(LocalDate.of(2026, 11, 1), celulas[0])
        assertEquals(35, celulas.size)
    }

    @Test
    fun fevereiroComecandoNaSegundaTemUmaCelulaVaziaNoInicio() {
        val celulas = Calendario.celulas(YearMonth.of(2027, 2)) // 1/2/2027 e segunda
        assertNull(celulas[0])
        assertEquals(LocalDate.of(2027, 2, 1), celulas[1])
        assertEquals(0, celulas.size % 7)
    }

    @Test
    fun todaSemanaTemSeteCelulas() {
        for (mes in 1..12) assertEquals(0, Calendario.celulas(YearMonth.of(2026, mes)).size % 7)
    }

    @Test
    fun nomeDoMesVemEmPortuguesComAInicialMaiuscula() {
        assertEquals("Dezembro de 2026", Calendario.nomeDoMes(YearMonth.of(2026, 12)))
        assertEquals("Março de 2027", Calendario.nomeDoMes(YearMonth.of(2027, 3)))
    }

    @Test
    fun resumoContaOsDiasDeCadaSituacao() {
        val dias = listOf(
            dia(1, 2, 2, SituacaoDoDia.COMPLETO), dia(2, 2, 2, SituacaoDoDia.COMPLETO), dia(3, 2, 1, SituacaoDoDia.PARCIAL),
            dia(4, 2, 0, SituacaoDoDia.NAO_TOMADO), dia(5, 2, 0, SituacaoDoDia.NAO_TOMADO),
        )
        assertEquals("Neste mês: 2 dias completos, 1 dia parcial e 2 dias sem tomar.", Calendario.resumo(dias))
    }

    @Test
    fun resumoSemDiasAvisa() {
        assertEquals("Ainda não há dias para mostrar neste mês.", Calendario.resumo(emptyList()))
    }

    @Test
    fun descricaoDoDiaExplicaCadaSituacao() {
        val d8 = LocalDate.of(2026, 12, 8)
        assertEquals("Dia 8/12: tomou todas as doses (2 de 2).", Calendario.descricaoDoDia(d8, dia(8, 2, 2, SituacaoDoDia.COMPLETO)))
        assertEquals("Dia 8/12: tomou 1 de 2 doses.", Calendario.descricaoDoDia(d8, dia(8, 2, 1, SituacaoDoDia.PARCIAL)))
        assertEquals("Dia 8/12: não tomou nenhuma das 2 doses.", Calendario.descricaoDoDia(d8, dia(8, 2, 0, SituacaoDoDia.NAO_TOMADO)))
        assertEquals("Dia 8/12: não tomou a dose.", Calendario.descricaoDoDia(d8, dia(8, 1, 0, SituacaoDoDia.NAO_TOMADO)))
        assertEquals("Dia 8/12: sem registro.", Calendario.descricaoDoDia(d8, null))
    }
}
