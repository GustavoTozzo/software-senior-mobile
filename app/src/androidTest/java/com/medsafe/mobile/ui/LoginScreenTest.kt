package com.medsafe.mobile.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.medsafe.mobile.FakeMedSafeApi
import com.medsafe.mobile.data.MedSafeRepository
import com.medsafe.mobile.data.SessionStore
import com.medsafe.mobile.ui.screens.LoginScreen
import com.medsafe.mobile.ui.theme.MedSafeSeniorTheme
import com.medsafe.mobile.ui.viewmodel.AuthViewModel
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

/**
 * Testes de UI (Compose) da tela de Login: validacao dos campos, alternancia Entrar/Criar conta
 * e as respostas de sucesso/erro do servidor. Usa um [MedSafeApi] falso (sem rede de verdade),
 * entao roda rapido e de forma repetivel no emulador.
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var api: FakeMedSafeApi
    private lateinit var viewModel: AuthViewModel

    @Before
    fun prepararSessaoLimpa() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        contexto.getSharedPreferences("medsafe_sessao", Context.MODE_PRIVATE).edit().clear().commit()
        api = FakeMedSafeApi()
        viewModel = AuthViewModel(MedSafeRepository(api, SessionStore(contexto)))
    }

    private fun montarTela(aoAutenticar: () -> Unit = {}) {
        composeTestRule.setContent {
            MedSafeSeniorTheme {
                LoginScreen(aoAutenticar = aoAutenticar, viewModel = viewModel)
            }
        }
    }

    @Test
    fun aoTentarEntrarComCamposVazios_mostraErrosDeValidacaoENaoChamaAApi() {
        montarTela()

        composeTestRule.onNodeWithTag("botao_entrar").performClick()

        composeTestRule.onNodeWithText("Informe o telefone com DDD").assertIsDisplayed()
        composeTestRule.onNodeWithText("Informe sua senha").assertIsDisplayed()
        assertEquals(0, api.chamadasEntrar)
    }

    @Test
    fun aoClicarEmCriarConta_mostraCamposExtrasDeCadastro() {
        montarTela()
        composeTestRule.onNodeWithTag("campo_nome").assertDoesNotExist()

        composeTestRule.onNodeWithText("Criar conta").performClick()

        composeTestRule.onNodeWithTag("campo_nome").assertIsDisplayed()
        composeTestRule.onNodeWithTag("campo_idade").assertIsDisplayed()

        composeTestRule.onNodeWithText("Entrar").performClick()
        composeTestRule.onNodeWithTag("campo_nome").assertDoesNotExist()
    }

    @Test
    fun loginComCredenciaisValidas_chamaAoAutenticarUmaUnicaVez() {
        var vezesAutenticou = 0
        montarTela(aoAutenticar = { vezesAutenticou++ })

        composeTestRule.onNodeWithTag("campo_telefone").performTextInput("44999009783")
        composeTestRule.onNodeWithTag("campo_senha").performTextInput("minhaSenha123")
        composeTestRule.onNodeWithTag("botao_entrar").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) { vezesAutenticou == 1 }
        assertEquals(1, api.chamadasEntrar)
        assertEquals("44999009783", api.ultimaRequisicaoEntrar?.telefone)
    }

    @Test
    fun loginComSenhaIncorreta_mostraAMensagemDoServidorSemChamarAoAutenticar() {
        api.respostaEntrar = Response.error(
            401,
            """{"status":401,"message":"Telefone ou senha incorretos","fieldErrors":{}}"""
                .toResponseBody("application/json".toMediaType()),
        )
        var autenticou = false
        montarTela(aoAutenticar = { autenticou = true })

        composeTestRule.onNodeWithTag("campo_telefone").performTextInput("44999009783")
        composeTestRule.onNodeWithTag("campo_senha").performTextInput("senhaErrada")
        composeTestRule.onNodeWithTag("botao_entrar").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Telefone ou senha incorretos").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(!autenticou)
    }
}
