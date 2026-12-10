package com.medsafe.mobile.data

/** Textos de erro de rede e de servidor, em linguagem simples (sem depender do Android, para poderem ser testados). */
object MensagensDeErro {

    const val SEM_CONEXAO = "Sem conexão com o servidor. Verifique a internet e tente novamente."

    /** Servidores gratuitos "dormem" quando ficam sem uso e levam alguns minutos para acordar na primeira chamada. */
    const val DEMORA = "O servidor demorou para responder. Ele pode estar acordando: espere cerca de 1 minuto e tente de novo."

    const val ALGO_DEU_ERRADO = "Algo deu errado. Tente novamente."

    fun doCodigoHttp(codigo: Int): String = when {
        codigo == 401 -> "Sessão expirada. Entre novamente."
        codigo == 403 -> "Você não tem permissão para fazer isso."
        codigo == 404 -> "Não encontramos o que você procurou."
        codigo == 502 || codigo == 503 || codigo == 504 ->
            "O servidor está acordando ou indisponível por um instante. Espere cerca de 1 minuto e tente de novo."
        codigo >= 500 -> "O servidor está com problemas. Tente novamente em instantes."
        else -> "Não foi possível concluir. Verifique os dados e tente novamente."
    }
}
