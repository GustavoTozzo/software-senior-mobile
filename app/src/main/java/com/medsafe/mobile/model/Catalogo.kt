package com.medsafe.mobile.model

/** Medicamento conhecido do catalogo (por exemplo, a lista da Farmacia Popular), achado pelo codigo de barras da caixa. */
data class ItemDoCatalogo(
    val nome: String,
    val marca: String?,
    val apresentacao: String?,
    val quantidadeNaCaixa: Int?,
    val indicacao: String?,
) {
    /** Nome que vai para o cadastro: o do catalogo e, quando se sabe, a marca logo depois. */
    val nomeParaCadastro: String get() = if (marca.isNullOrBlank()) nome else "$nome ${marca.trim()}"
}

/** Textos e regras do preenchimento automatico pelo catalogo, sem dependencia do Android (testaveis na JVM). */
object Catalogo {

    const val AVISO_NAO_ENCONTRADO = "Não encontramos esse código na lista. Digite o nome do remédio."
    const val AVISO_FALHA = "Não foi possível consultar a lista agora. Digite o nome do remédio."

    /** O catalogo guarda EAN/GTIN de 8 a 14 digitos; com menos que isso a consulta nao faz sentido. */
    fun podeConsultar(codigo: String): Boolean = Telefones.apenasDigitos(codigo).length in 8..14

    fun avisoDoItem(item: ItemDoCatalogo): String {
        val caixa = item.quantidadeNaCaixa
            ?.let { "Quantidade na caixa: $it." }
            ?: "Confira a quantidade da caixa."
        return "Achamos esse remédio na lista da Farmácia Popular. $caixa Falta só escolher os horários."
    }
}
