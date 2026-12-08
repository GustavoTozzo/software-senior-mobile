package com.medsafe.mobile.ui

import android.content.Context
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.medsafe.mobile.FakeMedSafeApi
import com.medsafe.mobile.alarmes.AlarmScheduler
import com.medsafe.mobile.data.MedSafeRepository
import com.medsafe.mobile.data.PreferenciasStore
import com.medsafe.mobile.data.SessionStore
import com.medsafe.mobile.ui.screens.ConfiguracoesScreen
import com.medsafe.mobile.ui.theme.MedSafeSeniorTheme
import com.medsafe.mobile.ui.viewmodel.ConfiguracoesViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes de UI (Compose) da tela de Ajustes: escolha de tema, tamanho do texto e os interruptores
 * de lembrete. As preferencias valem na hora (sem precisar salvar), entao o teste confere o estado
 * visual apos cada clique.
 */
@RunWith(AndroidJUnit4::class)
class ConfiguracoesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: ConfiguracoesViewModel

    @Before
    fun prepararPreferenciasLimpas() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        contexto.getSharedPreferences("medsafe_preferencias", Context.MODE_PRIVATE).edit().clear().commit()
        val api = FakeMedSafeApi()
        viewModel = ConfiguracoesViewModel(
            PreferenciasStore(contexto),
            MedSafeRepository(api, SessionStore(contexto)),
            AlarmScheduler(contexto),
        )
        composeTestRule.setContent {
            MedSafeSeniorTheme {
                ConfiguracoesScreen(aoVoltar = {}, viewModel = viewModel)
            }
        }
    }

    @Test
    fun temaComecaComoIgualAoCelularESelecionaAltoContrasteAoClicar() {
        composeTestRule.onNodeWithText("Igual ao celular").assertIsSelected()

        composeTestRule.onNodeWithText("Alto contraste").performClick()

        composeTestRule.onNodeWithText("Alto contraste").assertIsSelected()
        composeTestRule.onNodeWithText("Igual ao celular").assertIsNotSelected()
    }

    @Test
    fun trocarDeTemaDesmarcaOTemaAnterior() {
        composeTestRule.onNodeWithText("Escuro").performClick()
        composeTestRule.onNodeWithText("Escuro").assertIsSelected()

        composeTestRule.onNodeWithText("Claro").performClick()

        composeTestRule.onNodeWithText("Claro").assertIsSelected()
        composeTestRule.onNodeWithText("Escuro").assertIsNotSelected()
    }

    @Test
    fun tamanhoDoTextoComecaNormalEMudaAoClicar() {
        composeTestRule.onNodeWithText("Normal").assertIsSelected()

        composeTestRule.onNodeWithText("Muito grande").performClick()

        composeTestRule.onNodeWithText("Muito grande").assertIsSelected()
        composeTestRule.onNodeWithText("Normal").assertIsNotSelected()
    }

    @Test
    fun lembreteDeRemedioComecaLigadoEDesligaAoClicar() {
        composeTestRule.onNodeWithText("Lembrete na hora de cada remédio").assertIsOn()

        composeTestRule.onNodeWithText("Lembrete na hora de cada remédio").performClick()

        composeTestRule.onNodeWithText("Lembrete na hora de cada remédio").assertIsOff()
    }

    @Test
    fun lembreteDeFarmaciaPopularComecaLigadoEDesligaAoClicar() {
        composeTestRule.onNodeWithText("Lembrete da Farmácia Popular").assertIsOn()

        composeTestRule.onNodeWithText("Lembrete da Farmácia Popular").performClick()

        composeTestRule.onNodeWithText("Lembrete da Farmácia Popular").assertIsOff()
    }
}
