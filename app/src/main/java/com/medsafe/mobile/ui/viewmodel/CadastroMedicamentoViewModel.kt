package com.medsafe.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medsafe.mobile.data.MedSafeRepository
import com.medsafe.mobile.data.Resultado
import com.medsafe.mobile.model.Catalogo
import com.medsafe.mobile.model.Medicamento
import com.medsafe.mobile.model.FarmaciaPopular
import com.medsafe.mobile.model.Telefones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Quantas vezes ao dia o remedio e tomado; ja sugere os horarios mais comuns. */
enum class Frequencia(val rotulo: String, val horariosSugeridos: List<String>) {
    UMA_VEZ("1x ao dia", listOf("08:00")),
    DUAS_VEZES("2x ao dia", listOf("08:00", "20:00")),
    TRES_VEZES("3x ao dia", listOf("08:00", "14:00", "20:00")),
}

data class CadastroUiState(
    val nome: String = "",
    val codigoBarras: String = "",
    val quantidade: Int = 30,
    val frequencia: Frequencia = Frequencia.UMA_VEZ,
    val horarios: List<String> = Frequencia.UMA_VEZ.horariosSugeridos,
    val farmaciaPopular: Boolean = false,
    val ultimaRetirada: LocalDate = LocalDate.now(),
    val prazoEmDias: Int = FarmaciaPopular.PRAZOS_EM_DIAS.first(),
    /** Consulta ao catalogo (lista da Farmacia Popular) em andamento, e o aviso do resultado. */
    val consultandoCatalogo: Boolean = false,
    val avisoDoCatalogo: String? = null,
    val catalogoEncontrou: Boolean = false,
    /** Id do remedio que esta sendo editado; null no cadastro de um remedio novo. */
    val editandoId: Long? = null,
    val carregandoEdicao: Boolean = false,
    val salvando: Boolean = false,
    val erro: String? = null,
    val errosPorCampo: Map<String, String> = emptyMap(),
    val salvo: Boolean = false,
)

class CadastroMedicamentoViewModel(private val repositorio: MedSafeRepository) : ViewModel() {

    private val _estado = MutableStateFlow(CadastroUiState())
    val estado: StateFlow<CadastroUiState> = _estado.asStateFlow()

    /** Abre o cadastro ja preenchido com os dados do remedio, para a pessoa corrigir o que estiver errado. */
    fun carregarParaEdicao(id: Long) {
        if (_estado.value.editandoId == id) return
        viewModelScope.launch {
            _estado.update { it.copy(editandoId = id, carregandoEdicao = true, erro = null) }
            when (val resultado = repositorio.medicamentos()) {
                is Resultado.Sucesso -> {
                    val remedio = resultado.dados.firstOrNull { it.id == id }
                    if (remedio == null) {
                        _estado.update { it.copy(carregandoEdicao = false, erro = "Não encontramos esse remédio. Volte e tente de novo.") }
                    } else {
                        _estado.update { preenchido(it, remedio) }
                    }
                }
                is Resultado.Erro -> _estado.update { it.copy(carregandoEdicao = false, erro = resultado.mensagem) }
            }
        }
    }

    private fun preenchido(atual: CadastroUiState, remedio: Medicamento) = atual.copy(
        carregandoEdicao = false,
        nome = remedio.nome,
        codigoBarras = remedio.codigoBarras.orEmpty(),
        quantidade = remedio.quantidade,
        frequencia = Frequencia.entries.firstOrNull { it.rotulo == remedio.frequencia }
            ?: Frequencia.entries.firstOrNull { it.horariosSugeridos.size == remedio.horarios.size }
            ?: Frequencia.UMA_VEZ,
        horarios = remedio.horarios.sorted(),
        farmaciaPopular = remedio.farmaciaPopular,
        ultimaRetirada = remedio.ultimaRetirada ?: LocalDate.now(),
        prazoEmDias = remedio.intervaloRetiradaDias,
    )

    fun alterarNome(nome: String) = _estado.update { it.copy(nome = nome, errosPorCampo = it.errosPorCampo - "nomeComercial") }

    /** Codigo digitado: ao completar os 13 digitos de um EAN-13, ja procura no catalogo. */
    fun alterarCodigoBarras(codigo: String) {
        val limpo = codigo.trim()
        _estado.update { it.copy(codigoBarras = limpo, avisoDoCatalogo = null, catalogoEncontrou = false) }
        if (Telefones.apenasDigitos(limpo).length == 13) consultarCatalogo(limpo)
    }

    /** Codigo lido pela camera: preenche o campo e ja procura no catalogo. */
    fun lerCodigoBarras(codigo: String) {
        val limpo = codigo.trim()
        _estado.update { it.copy(codigoBarras = limpo, avisoDoCatalogo = null, catalogoEncontrou = false) }
        if (Catalogo.podeConsultar(limpo)) consultarCatalogo(limpo)
    }

    /** Se o remedio esta no catalogo, preenche o nome e a quantidade da caixa; o resto continua com a pessoa. */
    private fun consultarCatalogo(codigo: String) {
        viewModelScope.launch {
            _estado.update { it.copy(consultandoCatalogo = true) }
            val resultado = repositorio.consultarCatalogo(codigo)
            _estado.update { atual ->
                when {
                    // A pessoa mudou o codigo enquanto a consulta rodava: o resultado ficou velho.
                    atual.codigoBarras != codigo -> atual.copy(consultandoCatalogo = false)
                    resultado is Resultado.Sucesso && resultado.dados != null -> {
                        val item = resultado.dados
                        atual.copy(
                            consultandoCatalogo = false,
                            nome = item.nomeParaCadastro,
                            quantidade = item.quantidadeNaCaixa ?: atual.quantidade,
                            avisoDoCatalogo = Catalogo.avisoDoItem(item),
                            catalogoEncontrou = true,
                            errosPorCampo = atual.errosPorCampo - "nomeComercial",
                        )
                    }
                    resultado is Resultado.Sucesso ->
                        atual.copy(consultandoCatalogo = false, avisoDoCatalogo = Catalogo.AVISO_NAO_ENCONTRADO, catalogoEncontrou = false)
                    else ->
                        atual.copy(consultandoCatalogo = false, avisoDoCatalogo = Catalogo.AVISO_FALHA, catalogoEncontrou = false)
                }
            }
        }
    }

    fun aumentarQuantidade() = _estado.update { it.copy(quantidade = it.quantidade + 1) }

    fun diminuirQuantidade() = _estado.update { it.copy(quantidade = maxOf(0, it.quantidade - 1)) }

    fun escolherFrequencia(frequencia: Frequencia) = _estado.update {
        it.copy(frequencia = frequencia, horarios = frequencia.horariosSugeridos, errosPorCampo = it.errosPorCampo - "horariosProgramados")
    }

    fun adicionarHorario(horario: String) = _estado.update {
        if (horario in it.horarios) it else it.copy(horarios = (it.horarios + horario).sorted(), errosPorCampo = it.errosPorCampo - "horariosProgramados")
    }

    fun alternarFarmaciaPopular(ativa: Boolean) = _estado.update { it.copy(farmaciaPopular = ativa, errosPorCampo = it.errosPorCampo - "ultimaRetirada") }

    fun escolherUltimaRetirada(data: LocalDate) = _estado.update { it.copy(ultimaRetirada = data, errosPorCampo = it.errosPorCampo - "ultimaRetirada") }

    fun escolherPrazo(dias: Int) = _estado.update { it.copy(prazoEmDias = dias) }

    fun removerHorario(horario: String) = _estado.update { it.copy(horarios = it.horarios - horario) }

    fun salvar() {
        val atual = _estado.value
        val problemas = mutableMapOf<String, String>()
        if (atual.nome.isBlank()) problemas["nomeComercial"] = "Informe o nome do remédio"
        if (atual.horarios.isEmpty()) problemas["horariosProgramados"] = "Adicione pelo menos um horário"
        if (atual.farmaciaPopular && atual.ultimaRetirada.isAfter(LocalDate.now())) {
            problemas["ultimaRetirada"] = "A última retirada não pode ser uma data futura"
        }
        if (problemas.isNotEmpty()) {
            _estado.update { it.copy(erro = null, errosPorCampo = problemas) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(salvando = true, erro = null, errosPorCampo = emptyMap()) }
            val idEditado = atual.editandoId
            val resultado = if (idEditado == null) {
                repositorio.criarMedicamento(
                    nome = atual.nome.trim(),
                    codigoBarras = atual.codigoBarras,
                    quantidade = atual.quantidade,
                    frequencia = atual.frequencia.rotulo,
                    horarios = atual.horarios,
                    farmaciaPopular = atual.farmaciaPopular,
                    ultimaRetirada = if (atual.farmaciaPopular) atual.ultimaRetirada else null,
                    intervaloRetiradaDias = atual.prazoEmDias,
                )
            } else {
                repositorio.atualizarMedicamento(
                    id = idEditado,
                    nome = atual.nome.trim(),
                    codigoBarras = atual.codigoBarras,
                    quantidade = atual.quantidade,
                    frequencia = atual.frequencia.rotulo,
                    horarios = atual.horarios,
                    farmaciaPopular = atual.farmaciaPopular,
                    ultimaRetirada = if (atual.farmaciaPopular) atual.ultimaRetirada else null,
                    intervaloRetiradaDias = atual.prazoEmDias,
                )
            }
            when (resultado) {
                is Resultado.Sucesso -> _estado.update { it.copy(salvando = false, salvo = true) }
                is Resultado.Erro -> _estado.update {
                    it.copy(salvando = false, erro = resultado.mensagem, errosPorCampo = resultado.camposInvalidos)
                }
            }
        }
    }
}
