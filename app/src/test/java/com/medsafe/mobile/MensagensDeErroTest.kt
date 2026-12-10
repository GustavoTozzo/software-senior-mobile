package com.medsafe.mobile

import com.medsafe.mobile.data.MensagensDeErro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MensagensDeErroTest {

    @Test
    fun errosDeAutenticacaoEPermissaoTemTextoProprio() {
        assertEquals("Sessão expirada. Entre novamente.", MensagensDeErro.doCodigoHttp(401))
        assertEquals("Você não tem permissão para fazer isso.", MensagensDeErro.doCodigoHttp(403))
        assertEquals("Não encontramos o que você procurou.", MensagensDeErro.doCodigoHttp(404))
    }

    @Test
    fun servidorAcordandoPedeParaEsperarEmVezDeFalarEmProblema() {
        val acordando = MensagensDeErro.doCodigoHttp(503)
        assertEquals(acordando, MensagensDeErro.doCodigoHttp(502))
        assertEquals(acordando, MensagensDeErro.doCodigoHttp(504))
        assertTrue(acordando.contains("1 minuto"))
        assertNotEquals(acordando, MensagensDeErro.doCodigoHttp(500))
    }

    @Test
    fun outrosErrosDeServidorEDeDadosTemMensagemGenerica() {
        assertEquals("O servidor está com problemas. Tente novamente em instantes.", MensagensDeErro.doCodigoHttp(500))
        assertEquals("Não foi possível concluir. Verifique os dados e tente novamente.", MensagensDeErro.doCodigoHttp(422))
    }

    @Test
    fun demoraSugereEsperarUmMinuto() {
        assertTrue(MensagensDeErro.DEMORA.contains("acordando"))
        assertNotEquals(MensagensDeErro.DEMORA, MensagensDeErro.SEM_CONEXAO)
    }
}
