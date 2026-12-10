package com.medsafe.mobile.data.api

// Corpos de requisicao e resposta da API (Gson). Os nomes dos campos seguem o JSON do backend.

data class LoginRequest(
    val telefone: String,
    val senha: String,
)

data class RegistroRequest(
    val nome: String,
    val telefone: String,
    val idade: Int?,
    val tipoPerfil: String,
    val senha: String,
)

data class UsuarioResponse(
    val id: Long,
    val nome: String,
    val telefone: String?,
    val idade: Int?,
    val tipoPerfil: String?,
)

data class AuthResponse(
    val token: String,
    val expiraEmSegundos: Long,
    val usuario: UsuarioResponse,
)

data class MedicamentoRequest(
    val usuarioId: Long,
    val nomeComercial: String,
    val codigoBarras: String?,
    val quantidadeAtual: Int,
    val doseFrequencia: String,
    val horariosProgramados: String,
    val farmaciaPopular: Boolean? = null,
    val ultimaRetirada: String? = null,
    val intervaloRetiradaDias: Int? = null,
)

data class MedicamentoResponse(
    val id: Long,
    val usuarioId: Long,
    val nomeComercial: String,
    val codigoBarras: String?,
    val quantidadeAtual: Int,
    val estoqueBaixo: Boolean,
    val diasRestantes: Int?,
    val doseFrequencia: String,
    val horariosProgramados: String,
    val farmaciaPopular: Boolean = false,
    val ultimaRetirada: String? = null,
    val intervaloRetiradaDias: Int = 30,
    val proximaRetirada: String? = null,
)

data class CalendarioResponse(
    val mes: String,
    val dias: List<DiaCalendarioResponse>,
)

data class DiaCalendarioResponse(
    val data: String,
    val previstas: Int,
    val tomadas: Int,
    val situacao: String,
)

/** Medicamento do catalogo, achado pelo codigo de barras da caixa. */
data class CatalogoResponse(
    val codigoBarras: String,
    val nome: String,
    val marca: String? = null,
    val apresentacao: String? = null,
    val quantidadeNaCaixa: Int? = null,
    val indicacao: String? = null,
    val farmaciaPopular: Boolean = true,
)

/** Registro de uma retirada na Farmacia Popular: a data (do aparelho) e as unidades recebidas. */
data class RetiradaRequest(
    val data: String,
    val unidades: Int?,
)

data class FarmaciaRequest(
    val nome: String,
    val telefone: String,
    val whatsappLink: String?,
    val preferida: Boolean?,
)

data class FarmaciaResponse(
    val id: Long,
    val nome: String,
    val telefone: String,
    val whatsappLink: String?,
    val preferida: Boolean,
)

data class ContatoEmergenciaRequest(
    val nome: String,
    val parentesco: String?,
    val telefone: String,
)

data class ContatoEmergenciaResponse(
    val id: Long,
    val nome: String,
    val parentesco: String?,
    val telefone: String,
)

data class HistoricoResponse(
    val id: Long,
    val medicamentoId: Long,
    val medicamentoNome: String,
    val dataHoraProgramada: String,
    val dataHoraRealizada: String?,
    val status: String,
)

/** [realizadaEm] e a hora do aparelho (o servidor pode estar em outro fuso). */
data class StatusRequest(
    val status: String,
    val realizadaEm: String? = null,
)

/** Formato de erro devolvido pelo backend (GlobalExceptionHandler). */
data class ErroApiResponse(
    val status: Int?,
    val message: String?,
    val fieldErrors: Map<String, String>?,
)
