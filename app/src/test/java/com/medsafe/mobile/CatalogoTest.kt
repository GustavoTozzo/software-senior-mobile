package com.medsafe.mobile

import com.medsafe.mobile.model.Catalogo
import com.medsafe.mobile.model.ItemDoCatalogo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoTest {

    private fun item(marca: String?, quantidade: Int?) = ItemDoCatalogo(
        nome = "LOSARTANA POTÁSSICA 50MG", marca = marca, apresentacao = null, quantidadeNaCaixa = quantidade, indicacao = "HIPERTENSÃO",
    )

    @Test
    fun nomeParaCadastroAcrescentaAMarcaQuandoHa() {
        assertEquals("LOSARTANA POTÁSSICA 50MG EMS", item("EMS", 30).nomeParaCadastro)
        assertEquals("LOSARTANA POTÁSSICA 50MG", item(null, 30).nomeParaCadastro)
        assertEquals("LOSARTANA POTÁSSICA 50MG", item("  ", 30).nomeParaCadastro)
    }

    @Test
    fun avisoInformaAQuantidadeDaCaixaQuandoSeSabe() {
        assertEquals(
            "Achamos esse remédio na lista da Farmácia Popular. Quantidade na caixa: 30. Falta só escolher os horários.",
            Catalogo.avisoDoItem(item(null, 30)),
        )
    }

    @Test
    fun avisoPedeParaConferirAQuantidadeQuandoNaoSeSabe() {
        assertEquals(
            "Achamos esse remédio na lista da Farmácia Popular. Confira a quantidade da caixa. Falta só escolher os horários.",
            Catalogo.avisoDoItem(item(null, null)),
        )
    }

    @Test
    fun soConsultaCodigosComOitoAQuatorzeDigitos() {
        assertTrue(Catalogo.podeConsultar("7896112486787"))
        assertTrue(Catalogo.podeConsultar("12345670"))
        assertTrue(Catalogo.podeConsultar("07896112486787"))
        assertTrue(Catalogo.podeConsultar(" 789 6112 486787 "))
        assertFalse(Catalogo.podeConsultar("1234567"))
        assertFalse(Catalogo.podeConsultar("123456789012345"))
        assertFalse(Catalogo.podeConsultar(""))
        assertFalse(Catalogo.podeConsultar("abc"))
    }
}
