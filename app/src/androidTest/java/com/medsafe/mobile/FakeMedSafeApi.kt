package com.medsafe.mobile

import com.medsafe.mobile.data.api.AuthResponse
import com.medsafe.mobile.data.api.CalendarioResponse
import com.medsafe.mobile.data.api.CatalogoResponse
import com.medsafe.mobile.data.api.ContatoEmergenciaRequest
import com.medsafe.mobile.data.api.ContatoEmergenciaResponse
import com.medsafe.mobile.data.api.FarmaciaRequest
import com.medsafe.mobile.data.api.FarmaciaResponse
import com.medsafe.mobile.data.api.HistoricoResponse
import com.medsafe.mobile.data.api.LoginRequest
import com.medsafe.mobile.data.api.MedSafeApi
import com.medsafe.mobile.data.api.MedicamentoRequest
import com.medsafe.mobile.data.api.MedicamentoResponse
import com.medsafe.mobile.data.api.RegistroRequest
import com.medsafe.mobile.data.api.RetiradaRequest
import com.medsafe.mobile.data.api.StatusRequest
import com.medsafe.mobile.data.api.UsuarioResponse
import retrofit2.Response

/**
 * Dublê de [MedSafeApi] para os testes de UI: sem rede de verdade, com respostas programáveis.
 * Métodos não usados em nenhum teste de UI lançam para deixar claro se algum teste passar a precisar deles.
 */
class FakeMedSafeApi : MedSafeApi {

    var respostaEntrar: Response<AuthResponse> = Response.success(
        AuthResponse(
            token = "token-fake",
            expiraEmSegundos = 604800,
            usuario = UsuarioResponse(id = 1L, nome = "Maria", telefone = "44999009783", idade = 70, tipoPerfil = "IDOSO"),
        ),
    )
    var respostaMedicamentos: Response<List<MedicamentoResponse>> = Response.success(emptyList())
    var chamadasEntrar = 0
    var ultimaRequisicaoEntrar: LoginRequest? = null

    override suspend fun registrar(corpo: RegistroRequest): Response<AuthResponse> = respostaEntrar

    override suspend fun entrar(corpo: LoginRequest): Response<AuthResponse> {
        chamadasEntrar++
        ultimaRequisicaoEntrar = corpo
        return respostaEntrar
    }

    override suspend fun medicamentos(): Response<List<MedicamentoResponse>> = respostaMedicamentos
    override suspend fun criarMedicamento(corpo: MedicamentoRequest): Response<MedicamentoResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun atualizarMedicamento(id: Long, corpo: MedicamentoRequest): Response<MedicamentoResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun calendario(id: Long, mes: String, agora: String): Response<CalendarioResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun excluirMedicamento(id: Long): Response<Unit> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun catalogo(codigoBarras: String): Response<CatalogoResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun registrarRetirada(id: Long, corpo: RetiradaRequest): Response<MedicamentoResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun farmacias(): Response<List<FarmaciaResponse>> = Response.success(emptyList())
    override suspend fun criarFarmacia(corpo: FarmaciaRequest): Response<FarmaciaResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun atualizarFarmacia(id: Long, corpo: FarmaciaRequest): Response<FarmaciaResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun excluirFarmacia(id: Long): Response<Unit> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun contatos(): Response<List<ContatoEmergenciaResponse>> = Response.success(emptyList())
    override suspend fun criarContato(corpo: ContatoEmergenciaRequest): Response<ContatoEmergenciaResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun excluirContato(id: Long): Response<Unit> =
        throw UnsupportedOperationException("nao usado neste teste")
    override suspend fun agenda(data: String?): Response<List<HistoricoResponse>> = Response.success(emptyList())
    override suspend fun historico(de: String?, ate: String?): Response<List<HistoricoResponse>> =
        Response.success(emptyList())
    override suspend fun atualizarStatus(id: Long, corpo: StatusRequest): Response<HistoricoResponse> =
        throw UnsupportedOperationException("nao usado neste teste")
}
