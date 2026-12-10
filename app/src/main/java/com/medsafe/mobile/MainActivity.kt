package com.medsafe.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.medsafe.mobile.ui.components.DestinoPrincipal
import com.medsafe.mobile.ui.screens.CadastroMedicamentoScreen
import com.medsafe.mobile.ui.screens.CalendarioDoRemedioScreen
import com.medsafe.mobile.ui.screens.ConfiguracoesScreen
import com.medsafe.mobile.ui.screens.ContatosScreen
import com.medsafe.mobile.ui.screens.DashboardScreen
import com.medsafe.mobile.ui.screens.HistoricoScreen
import com.medsafe.mobile.ui.screens.LoginScreen
import com.medsafe.mobile.ui.screens.RemediosScreen
import com.medsafe.mobile.ui.theme.MedSafeSeniorTheme

private object Rotas {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val CADASTRO_MEDICAMENTO = "cadastro_medicamento"
    const val REMEDIOS = "remedios"
    const val EDITAR_MEDICAMENTO = "editar_medicamento/{id}"
    const val HISTORICO = "historico"
    const val CONTATOS = "contatos"
    const val CALENDARIO = "calendario/{id}"
    const val CONFIGURACOES = "configuracoes"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferencias by (application as MedSafeApp).container.preferencias.preferencias.collectAsStateWithLifecycle()
            MedSafeSeniorTheme(preferencias) {
                MedSafeSeniorApp()
            }
        }
    }
}

/**
 * Navegacao do app: Login -> Dashboard <-> Remedios <-> Historico (-> Calendario do remedio) <-> Contatos, e Dashboard/Remedios -> Cadastro de
 * Medicamento, e Dashboard -> Ajustes.
 * Quem esta logado entra direto no Dashboard; ao sair (ou quando o servidor recusa o token
 * expirado) a pilha e limpa e o app volta para o Login.
 */
@Composable
fun MedSafeSeniorApp(navController: NavHostController = rememberNavController()) {
    val contexto = LocalContext.current
    val sessionStore = remember { (contexto.applicationContext as MedSafeApp).container.sessionStore }
    val sessao by sessionStore.sessao.collectAsStateWithLifecycle()
    val destinoInicial = remember { if (sessionStore.sessao.value != null) Rotas.DASHBOARD else Rotas.LOGIN }

    LaunchedEffect(sessao) {
        if (sessao == null && navController.currentDestination?.route != Rotas.LOGIN) {
            navController.navigate(Rotas.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val aoNavegar: (DestinoPrincipal) -> Unit = { destino ->
        when (destino) {
            DestinoPrincipal.INICIO -> navController.navigate(Rotas.DASHBOARD) {
                popUpTo(Rotas.DASHBOARD)
                launchSingleTop = true
            }
            DestinoPrincipal.HISTORICO -> navController.navigate(Rotas.HISTORICO) {
                popUpTo(Rotas.DASHBOARD)
                launchSingleTop = true
            }
            DestinoPrincipal.CONTATOS -> navController.navigate(Rotas.CONTATOS) {
                popUpTo(Rotas.DASHBOARD)
                launchSingleTop = true
            }
            DestinoPrincipal.REMEDIOS -> navController.navigate(Rotas.REMEDIOS) {
                popUpTo(Rotas.DASHBOARD)
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = destinoInicial) {
        composable(Rotas.LOGIN) {
            LoginScreen(
                aoAutenticar = {
                    navController.navigate(Rotas.DASHBOARD) {
                        popUpTo(Rotas.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Rotas.DASHBOARD) {
            DashboardScreen(
                aoAdicionarMedicamento = { navController.navigate(Rotas.CADASTRO_MEDICAMENTO) },
                aoAbrirConfiguracoes = { navController.navigate(Rotas.CONFIGURACOES) },
                aoNavegar = aoNavegar,
            )
        }
        composable(Rotas.CADASTRO_MEDICAMENTO) {
            CadastroMedicamentoScreen(
                aoVoltar = { navController.popBackStack() },
                aoSalvar = { navController.popBackStack() },
            )
        }
        composable(Rotas.EDITAR_MEDICAMENTO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entrada ->
            CadastroMedicamentoScreen(
                medicamentoId = entrada.arguments?.getLong("id"),
                aoVoltar = { navController.popBackStack() },
                aoSalvar = { navController.popBackStack() },
            )
        }
        composable(Rotas.REMEDIOS) {
            RemediosScreen(
                aoAdicionarMedicamento = { navController.navigate(Rotas.CADASTRO_MEDICAMENTO) },
                aoEditarMedicamento = { id -> navController.navigate("editar_medicamento/$id") },
                aoNavegar = aoNavegar,
            )
        }
        composable(Rotas.HISTORICO) {
            HistoricoScreen(
                aoNavegar = aoNavegar,
                aoAbrirCalendario = { id -> navController.navigate("calendario/$id") },
            )
        }
        composable(Rotas.CALENDARIO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entrada ->
            CalendarioDoRemedioScreen(
                medicamentoId = entrada.arguments?.getLong("id") ?: 0L,
                aoVoltar = { navController.popBackStack() },
            )
        }
        composable(Rotas.CONTATOS) {
            ContatosScreen(aoNavegar = aoNavegar)
        }
        composable(Rotas.CONFIGURACOES) {
            ConfiguracoesScreen(aoVoltar = { navController.popBackStack() })
        }
    }
}
