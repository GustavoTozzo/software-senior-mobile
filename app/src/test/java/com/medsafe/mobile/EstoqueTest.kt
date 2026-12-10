package com.medsafe.mobile

import com.medsafe.mobile.model.Estoque
import com.medsafe.mobile.model.Farmacia
import com.medsafe.mobile.model.Medicamento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class EstoqueTest {

    @Test
    fun descricaoFalaEmDiasQuandoHaPrevisao() {
        assertEquals("Dá para 4 dias (restam 12 unidades)", Estoque.descricao(12, 4))
        assertEquals("Dá para 1 dia (restam 3 unidades)", Estoque.descricao(3, 1))
        assertEquals("Dura menos de 1 dia (restam 2 unidades)", Estoque.descricao(2, 0))
    }

    @Test
    fun descricaoSemPrevisaoMostraSoAsUnidades() {
        assertEquals("Restam 1 unidade", Estoque.descricao(1, null))
        assertEquals("Restam 5 unidades", Estoque.descricao(5, null))
    }

    @Test
    fun estoqueZeradoDizQueAcabou() {
        assertEquals("O estoque acabou", Estoque.descricao(0, 0))
    }

    private fun farmacia(link: String?) = Farmacia(1, "Drogaria do Bairro", "11912345678", link, preferida = true)

    private fun remedio(nome: String, codigo: String?) = Medicamento(
        id = 1, nome = nome, codigoBarras = codigo, quantidade = 3, estoqueBaixo = true, diasRestantes = 1,
        frequencia = "1x ao dia", horarios = listOf("08:00"),
    )

    @Test
    fun saudacaoMudaComAHoraDoDia() {
        assertEquals("Boa noite", Estoque.saudacao(4))
        assertEquals("Bom dia", Estoque.saudacao(5))
        assertEquals("Bom dia", Estoque.saudacao(11))
        assertEquals("Boa tarde", Estoque.saudacao(12))
        assertEquals("Boa tarde", Estoque.saudacao(17))
        assertEquals("Boa noite", Estoque.saudacao(18))
        assertEquals("Boa noite", Estoque.saudacao(0))
    }

    @Test
    fun pedidoListaCadaRemedioComOCodigoDeBarras() {
        val esperado = "Boa tarde, tudo bem?\n\n" +
            "Gostaria de pedir os medicamentos:\n\n" +
            "* LOSARTANA POTÁSSICA 50MG EMS - CÓDIGO: 7896112486787\n" +
            "* METFORMINA 850MG - CÓDIGO: 7891234567895\n\n" +
            "Muito obrigado!"
        val medicamentos = listOf(
            remedio("LOSARTANA POTÁSSICA 50MG EMS", "7896112486787"),
            remedio("METFORMINA 850MG", " 7891234567895 "),
        )
        assertEquals(esperado, Estoque.mensagemDePedido(medicamentos, hora = 15))
    }

    @Test
    fun remedioSemCodigoDeBarrasFicaSoComONome() {
        assertEquals("* Dipirona", Estoque.linhaDoPedido(remedio("Dipirona", null)))
        assertEquals("* Dipirona", Estoque.linhaDoPedido(remedio("Dipirona", "  ")))
    }

    @Test
    fun pedidoDeUmSoRemedioFalaNoSingular() {
        val mensagem = Estoque.mensagemDePedido(listOf(remedio("Losartana", "7896112486787")), hora = 9)
        assertEquals(
            "Bom dia, tudo bem?\n\nGostaria de pedir o medicamento:\n\n* Losartana - CÓDIGO: 7896112486787\n\nMuito obrigado!",
            mensagem,
        )
    }

    @Test
    fun pedidoVazioNaoEPermitido() {
        assertThrows(IllegalArgumentException::class.java) { Estoque.mensagemDePedido(emptyList(), hora = 10) }
    }

    @Test
    fun linkDoPedidoUsaOLinkProprioDaFarmaciaEAMensagemFicaCodificada() {
        val medicamentos = listOf(remedio("Losartana", "7896112486787"))
        val link = Estoque.linkDoPedido(farmacia("https://wa.me/5511900000000"), medicamentos, hora = 15)
        assertTrue(link.startsWith("https://wa.me/5511900000000?text="))
        assertEquals(Estoque.mensagemDePedido(medicamentos, 15), URLDecoder.decode(link.substringAfter("?text="), "UTF-8"))
    }

    @Test
    fun linkDoPedidoMontaOEnderecoPeloTelefoneQuandoNaoHaLinkProprio() {
        val medicamentos = listOf(remedio("Losartana", null))
        val esperado = "https://wa.me/5511912345678?text="
        assertTrue(Estoque.linkDoPedido(farmacia(null), medicamentos, hora = 8).startsWith(esperado))
        assertTrue(Estoque.linkDoPedido(farmacia("  "), medicamentos, hora = 8).startsWith(esperado))
    }

    @Test
    fun reposicaoAceitaSoInteirosDeUmAteOMaximo() {
        assertEquals(30, Estoque.unidadesDaReposicao(" 30 "))
        assertEquals(9999, Estoque.unidadesDaReposicao("9999"))
        assertNull(Estoque.unidadesDaReposicao("0"))
        assertNull(Estoque.unidadesDaReposicao("10000"))
        assertNull(Estoque.unidadesDaReposicao(""))
        assertNull(Estoque.unidadesDaReposicao("abc"))
    }
}
