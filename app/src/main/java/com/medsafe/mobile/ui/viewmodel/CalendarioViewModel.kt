package com.medsafe.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medsafe.mobile.data.MedSafeRepository
import com.medsafe.mobile.data.Resultado
import com.medsafe.mobile.model.DiaDoCalendario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CalendarioUiState(
    val carregando: Boolean = true,
    val nome: String = "",
    val mes: YearMonth = YearMonth.now(),
    val dias: Map<LocalDate, DiaDoCalendario> = emptyMap(),
    val diaSelecionado: LocalDate? = null,
    val erro: String? = null,
) {
    /** Nao ha o que mostrar nos meses que ainda nao chegaram. */
    val podeAvancar: Boolean get() = mes.isBefore(YearMonth.now())
}

/** Calendario de um remedio: um mes por vez, com a situacao de cada dia (tomou tudo, tomou parte ou nao tomou). */
class CalendarioViewModel(private val repositorio: MedSafeRepository) : ViewModel() {

    private val _estado = MutableStateFlow(CalendarioUiState())
    val estado: StateFlow<CalendarioUiState> = _estado.asStateFlow()

    private var medicamentoId: Long? = null

    fun abrir(id: Long) {
        if (medicamentoId == id) return
        medicamentoId = id
        carregar(YearMonth.now())
    }

    fun recarregar() = carregar(_estado.value.mes)

    fun mesAnterior() = carregar(_estado.value.mes.minusMonths(1))

    fun proximoMes() {
        if (_estado.value.podeAvancar) carregar(_estado.value.mes.plusMonths(1))
    }

    /** Tocar no dia mostra a frase dele; tocar de novo esconde. */
    fun selecionarDia(data: LocalDate) =
        _estado.update { it.copy(diaSelecionado = if (it.diaSelecionado == data) null else data) }

    private fun carregar(mes: YearMonth) {
        val id = medicamentoId ?: return
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, mes = mes, erro = null, diaSelecionado = null) }
            if (_estado.value.nome.isBlank()) {
                (repositorio.medicamentos() as? Resultado.Sucesso)?.dados?.firstOrNull { it.id == id }?.let { remedio ->
                    _estado.update { it.copy(nome = remedio.nome) }
                }
            }
            when (val resultado = repositorio.calendario(id, mes)) {
                is Resultado.Sucesso -> _estado.update {
                    it.copy(carregando = false, dias = resultado.dados.associateBy { dia -> dia.data })
                }
                is Resultado.Erro -> _estado.update { it.copy(carregando = false, dias = emptyMap(), erro = resultado.mensagem) }
            }
        }
    }
}
