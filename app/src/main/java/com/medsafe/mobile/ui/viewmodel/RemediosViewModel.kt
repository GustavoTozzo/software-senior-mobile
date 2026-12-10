package com.medsafe.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medsafe.mobile.alarmes.AlarmScheduler
import com.medsafe.mobile.data.MedSafeRepository
import com.medsafe.mobile.data.PreferenciasStore
import com.medsafe.mobile.data.Resultado
import com.medsafe.mobile.model.Medicamento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RemediosUiState(
    val carregando: Boolean = true,
    val medicamentos: List<Medicamento> = emptyList(),
    val removendoId: Long? = null,
    val erro: String? = null,
)

/** Lista todos os remedios cadastrados (em ordem alfabetica) e permite remover. */
class RemediosViewModel(
    private val repositorio: MedSafeRepository,
    private val alarmes: AlarmScheduler,
    private val preferencias: PreferenciasStore,
) : ViewModel() {

    private val _estado = MutableStateFlow(RemediosUiState())
    val estado: StateFlow<RemediosUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = it.medicamentos.isEmpty(), erro = null) }
            when (val resultado = repositorio.medicamentos()) {
                is Resultado.Sucesso -> {
                    // Depois de editar horarios (em outra tela), os avisos do celular precisam acompanhar.
                    reagendarAvisos(resultado.dados)
                    _estado.update { it.copy(carregando = false, medicamentos = ordenados(resultado.dados)) }
                }
                is Resultado.Erro -> _estado.update { it.copy(carregando = false, erro = resultado.mensagem) }
            }
        }
    }

    /** Remove o remedio e refaz os avisos do celular, para o remedio removido nao continuar tocando. */
    fun remover(medicamento: Medicamento) {
        viewModelScope.launch {
            _estado.update { it.copy(removendoId = medicamento.id, erro = null) }
            when (val resultado = repositorio.excluirMedicamento(medicamento.id)) {
                is Resultado.Sucesso -> {
                    when (val lista = repositorio.medicamentos()) {
                        is Resultado.Sucesso -> {
                            reagendarAvisos(lista.dados)
                            _estado.update { it.copy(removendoId = null, medicamentos = ordenados(lista.dados)) }
                        }
                        is Resultado.Erro -> _estado.update {
                            it.copy(removendoId = null, medicamentos = it.medicamentos - medicamento, erro = lista.mensagem)
                        }
                    }
                }
                is Resultado.Erro -> _estado.update { it.copy(removendoId = null, erro = resultado.mensagem) }
            }
        }
    }

    private fun reagendarAvisos(medicamentos: List<Medicamento>) {
        val ajustes = preferencias.preferencias.value
        if (ajustes.lembretesDeRemedio) alarmes.reagendar(medicamentos) else alarmes.cancelarLembretes()
        if (ajustes.lembretesDeRetirada) alarmes.reagendarRetiradas(medicamentos) else alarmes.cancelarRetiradas()
    }

    private fun ordenados(lista: List<Medicamento>) = lista.sortedBy { it.nome.lowercase() }
}
