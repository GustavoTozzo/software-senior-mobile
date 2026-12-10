package com.medsafe.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medsafe.mobile.model.Estoque
import com.medsafe.mobile.model.Medicamento
import com.medsafe.mobile.ui.components.BottomNavBar
import com.medsafe.mobile.ui.components.Carregando
import com.medsafe.mobile.ui.components.DestinoPrincipal
import com.medsafe.mobile.ui.components.MensagemDeErro
import com.medsafe.mobile.ui.theme.MedSafeOnWarningContainer
import com.medsafe.mobile.ui.theme.MedSafeWarningContainer
import com.medsafe.mobile.ui.viewmodel.RemediosViewModel
import com.medsafe.mobile.ui.viewmodel.rememberViewModelFactory

/** Todos os remedios cadastrados: estoque, horarios e codigo de barras, com opcao de remover. */
@Composable
fun RemediosScreen(
    aoAdicionarMedicamento: () -> Unit,
    aoEditarMedicamento: (Long) -> Unit,
    aoNavegar: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RemediosViewModel = viewModel(factory = rememberViewModelFactory()),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var paraRemover by remember { mutableStateOf<Medicamento?>(null) }

    LaunchedEffect(Unit) { viewModel.carregar() }

    Scaffold(
        modifier = modifier,
        bottomBar = { BottomNavBar(destinoAtual = DestinoPrincipal.REMEDIOS, aoNavegar = aoNavegar) },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Surface(color = MaterialTheme.colorScheme.primary) {
                Text(
                    text = "Remédios",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(20.dp).semantics { heading() },
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Button(
                        onClick = aoAdicionarMedicamento,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    ) {
                        Text("+ Novo remédio", style = MaterialTheme.typography.labelLarge)
                    }
                }

                estado.erro?.let { erro ->
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MensagemDeErro(erro)
                            OutlinedButton(onClick = { viewModel.carregar() }) { Text("Tentar de novo") }
                        }
                    }
                }

                if (estado.carregando) {
                    item { Carregando() }
                } else if (estado.medicamentos.isEmpty() && estado.erro == null) {
                    item {
                        Text(
                            text = "Você ainda não cadastrou remédios. Toque em \"+ Novo remédio\" para cadastrar o primeiro.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(estado.medicamentos, key = { it.id }) { medicamento ->
                    CartaoDeRemedio(
                        medicamento = medicamento,
                        removendo = estado.removendoId == medicamento.id,
                        aoEditar = { aoEditarMedicamento(medicamento.id) },
                        aoRemover = { paraRemover = medicamento },
                    )
                }
            }
        }
    }

    paraRemover?.let { medicamento ->
        AlertDialog(
            onDismissRequest = { paraRemover = null },
            title = { Text("Remover ${medicamento.nome}?") },
            text = { Text("O remédio e o histórico de doses dele serão apagados, e os avisos dele serão desligados.") },
            confirmButton = {
                TextButton(onClick = { paraRemover = null; viewModel.remover(medicamento) }) {
                    Text("Remover", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { paraRemover = null }) {
                    Text("Manter", style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun CartaoDeRemedio(medicamento: Medicamento, removendo: Boolean, aoEditar: () -> Unit, aoRemover: () -> Unit) {
    val emFalta = medicamento.estoqueBaixo
    val corDoTexto = if (emFalta) MedSafeOnWarningContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        color = if (emFalta) MedSafeWarningContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.semantics(mergeDescendants = true) {},
            ) {
                Text(
                    text = medicamento.nome,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (emFalta) MedSafeOnWarningContainer else MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = Estoque.descricao(medicamento.quantidade, medicamento.diasRestantes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = corDoTexto,
                )
                if (medicamento.horarios.isNotEmpty()) {
                    Text(
                        text = "Horários: ${medicamento.horarios.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = corDoTexto,
                    )
                }
                medicamento.codigoBarras?.takeIf { it.isNotBlank() }?.let {
                    Text(text = "Código de barras: $it", style = MaterialTheme.typography.bodyLarge, color = corDoTexto)
                }
                if (medicamento.farmaciaPopular) {
                    Text(
                        text = "Retirado na Farmácia Popular",
                        style = MaterialTheme.typography.bodyLarge,
                        color = corDoTexto,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (removendo) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
                } else {
                    TextButton(
                        onClick = aoEditar,
                        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Editar ${medicamento.nome}" },
                    ) {
                        Text("Editar", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = aoRemover,
                        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Remover ${medicamento.nome}" },
                    ) {
                        Text("Remover", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
