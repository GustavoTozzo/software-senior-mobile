@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.medsafe.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medsafe.mobile.model.Calendario
import com.medsafe.mobile.model.DiaDoCalendario
import com.medsafe.mobile.model.SituacaoDoDia
import com.medsafe.mobile.ui.components.Carregando
import com.medsafe.mobile.ui.components.MensagemDeErro
import com.medsafe.mobile.ui.theme.IconesDaBarraDeStatusSobreAPrimaria
import com.medsafe.mobile.ui.theme.MedSafeAccent
import com.medsafe.mobile.ui.theme.MedSafeEmergency
import com.medsafe.mobile.ui.theme.MedSafeGreen
import com.medsafe.mobile.ui.theme.MedSafeOnBackground
import com.medsafe.mobile.ui.viewmodel.CalendarioViewModel
import com.medsafe.mobile.ui.viewmodel.rememberViewModelFactory
import java.time.LocalDate

/** Calendario de um remedio: numero do dia em verde (tomou tudo), amarelo (tomou parte) ou vermelho (nao tomou). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioDoRemedioScreen(
    medicamentoId: Long,
    aoVoltar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarioViewModel = viewModel(factory = rememberViewModelFactory()),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(medicamentoId) { viewModel.abrir(medicamentoId) }

    IconesDaBarraDeStatusSobreAPrimaria()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Calendário") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (estado.nome.isNotBlank()) {
                Text(
                    text = estado.nome,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = viewModel::mesAnterior, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Mês anterior", modifier = Modifier.size(36.dp))
                }
                Text(
                    text = Calendario.nomeDoMes(estado.mes),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = viewModel::proximoMes, enabled = estado.podeAvancar, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Próximo mês", modifier = Modifier.size(36.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                Calendario.DIAS_DA_SEMANA.forEach { letra ->
                    Text(
                        text = letra,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (estado.carregando) {
                Carregando()
            } else {
                estado.erro?.let { erro ->
                    MensagemDeErro(erro)
                    OutlinedButton(onClick = viewModel::recarregar) { Text("Tentar de novo") }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Calendario.celulas(estado.mes).chunked(7).forEach { semana ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            semana.forEach { data ->
                                Box(modifier = Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                                    if (data != null) {
                                        CelulaDoDia(
                                            data = data,
                                            dia = estado.dias[data],
                                            selecionado = estado.diaSelecionado == data,
                                            aoTocar = { viewModel.selecionarDia(data) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                estado.diaSelecionado?.let { data ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                        Text(
                            text = Calendario.descricaoDoDia(data, estado.dias[data]),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        )
                    }
                }

                Text(
                    text = Calendario.resumo(estado.dias.values),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Legenda()
            }
        }
    }
}

private fun corDoFundo(situacao: SituacaoDoDia): Color = when (situacao) {
    SituacaoDoDia.COMPLETO -> MedSafeGreen
    SituacaoDoDia.PARCIAL -> MedSafeAccent
    SituacaoDoDia.NAO_TOMADO -> MedSafeEmergency
}

private fun corDoNumero(situacao: SituacaoDoDia): Color = when (situacao) {
    SituacaoDoDia.PARCIAL -> MedSafeOnBackground
    else -> Color.White
}

@Composable
private fun CelulaDoDia(data: LocalDate, dia: DiaDoCalendario?, selecionado: Boolean, aoTocar: () -> Unit) {
    val ehHoje = data == LocalDate.now()
    val borda = when {
        selecionado -> BorderStroke(3.dp, MaterialTheme.colorScheme.onBackground)
        ehHoje -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else -> null
    }
    var modificador = Modifier.fillMaxSize().padding(2.dp)
    if (dia != null) modificador = modificador.background(corDoFundo(dia.situacao), CircleShape)
    if (borda != null) modificador = modificador.border(borda, CircleShape)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modificador
            .clickable(role = Role.Button, onClick = aoTocar)
            .semantics { contentDescription = Calendario.descricaoDoDia(data, dia) },
    ) {
        Text(
            text = data.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (dia != null) FontWeight.Bold else FontWeight.Normal,
            color = if (dia != null) corDoNumero(dia.situacao) else MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun Legenda() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ItemDaLegenda(MedSafeGreen, "Tomou tudo")
        ItemDaLegenda(MedSafeAccent, "Tomou parte")
        ItemDaLegenda(MedSafeEmergency, "Não tomou")
    }
}

@Composable
private fun ItemDaLegenda(cor: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(20.dp).background(cor, CircleShape))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
