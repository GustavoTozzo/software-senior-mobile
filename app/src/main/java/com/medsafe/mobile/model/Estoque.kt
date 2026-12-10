package com.medsafe.mobile.model

import java.time.LocalTime

/** Textos e links do aviso de estoque baixo, sem dependencia do Android (para poder ser testada na JVM). */
object Estoque {

    const val MAXIMO_POR_REPOSICAO = 9999

    /** Quanto resta de estoque, em linguagem simples: dias estimados pelo ritmo das doses, ou unidades. */
    fun descricao(quantidade: Int, diasRestantes: Int?): String {
        val unidades = "$quantidade ${if (quantidade == 1) "unidade" else "unidades"}"
        return when {
            quantidade <= 0 -> "O estoque acabou"
            diasRestantes == null -> "Restam $unidades"
            diasRestantes == 0 -> "Dura menos de 1 dia (restam $unidades)"
            diasRestantes == 1 -> "Dá para 1 dia (restam $unidades)"
            else -> "Dá para $diasRestantes dias (restam $unidades)"
        }
    }

    /** Saudacao pela hora do dia: bom dia ate as 11h59, boa tarde ate as 17h59 e boa noite no resto. */
    fun saudacao(hora: Int): String = when (hora) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }

    /** Uma linha do pedido: o nome e, quando o codigo de barras da caixa esta cadastrado, o codigo. */
    fun linhaDoPedido(medicamento: Medicamento): String {
        val codigo = medicamento.codigoBarras?.trim().orEmpty()
        return if (codigo.isEmpty()) "* ${medicamento.nome}" else "* ${medicamento.nome} - CÓDIGO: $codigo"
    }

    /** Mensagem pronta para a farmacia, com um item por medicamento. */
    fun mensagemDePedido(medicamentos: List<Medicamento>, hora: Int): String {
        require(medicamentos.isNotEmpty()) { "O pedido precisa de pelo menos um medicamento" }
        val assunto = if (medicamentos.size == 1) "o medicamento" else "os medicamentos"
        val itens = medicamentos.joinToString("\n") { linhaDoPedido(it) }
        return "${saudacao(hora)}, tudo bem?\n\nGostaria de pedir $assunto:\n\n$itens\n\nMuito obrigado!"
    }

    /** Link do WhatsApp da farmacia (o proprio, se ela tiver um) ja com o pedido digitado. */
    fun linkDoPedido(farmacia: Farmacia, medicamentos: List<Medicamento>, hora: Int = LocalTime.now().hour): String {
        val base = farmacia.whatsappLink?.takeIf { it.isNotBlank() } ?: Telefones.linkWhatsApp(farmacia.telefone)
        return Telefones.comMensagem(base, mensagemDePedido(medicamentos, hora))
    }

    /** Quantidade informada na reposicao: um numero inteiro de 1 ate [MAXIMO_POR_REPOSICAO]; senao null. */
    fun unidadesDaReposicao(texto: String): Int? =
        texto.trim().toIntOrNull()?.takeIf { it in 1..MAXIMO_POR_REPOSICAO }
}
