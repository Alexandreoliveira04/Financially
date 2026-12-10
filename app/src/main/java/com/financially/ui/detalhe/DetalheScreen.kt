package com.financially.ui.detalhe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.financially.R
import com.financially.data.Catalogo
import com.financially.data.Lancamento
import com.financially.data.LancamentoRepository
import com.financially.data.TipoLancamento
import com.financially.ui.componentes.CardFinanceiro
import com.financially.ui.componentes.Cabecalho
import com.financially.ui.componentes.EstadoCarregando
import com.financially.ui.componentes.EstadoErro
import com.financially.ui.componentes.IconeCategoria
import com.financially.ui.componentes.Pilula
import com.financially.ui.componentes.categoriaOuPadrao
import com.financially.ui.theme.Cores
import com.financially.ui.theme.Textos
import com.financially.util.formatarData
import com.financially.util.formatarMoedaComSinal

@Composable
fun DetalheScreen(
    lancamentoId: String,
    repositorio: LancamentoRepository,
    onVoltar: () -> Unit
) {
    val viewModel: DetalheViewModel = viewModel { DetalheViewModel(lancamentoId, repositorio) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var confirmarExclusao by rememberSaveable { mutableStateOf(false) }
    val onVoltarAtual by rememberUpdatedState(onVoltar)

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                DetalheEvento.Excluido -> onVoltarAtual()
                is DetalheEvento.Falha -> snackbarHostState.showSnackbar(context.getString(evento.mensagem))
            }
        }
    }

    Scaffold(
        containerColor = Cores.Fundo,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Cabecalho(titulo = stringResource(R.string.titulo_detalhes), onVoltar = onVoltar) {
                val atual = estado
                if (atual is DetalheUiState.Sucesso) {
                    IconButton(onClick = { confirmarExclusao = true }, enabled = !atual.processando) {
                        Icon(
                            painter = painterResource(R.drawable.ic_excluir),
                            contentDescription = stringResource(R.string.desc_excluir),
                            tint = Cores.Coral
                        )
                    }
                }
            }
        }
    ) { padding ->
        val modificador = Modifier
            .fillMaxSize()
            .padding(padding)

        when (val atual = estado) {
            DetalheUiState.Carregando -> EstadoCarregando(
                mensagem = stringResource(R.string.carregando),
                modifier = modificador
            )

            DetalheUiState.Excluindo -> EstadoCarregando(
                mensagem = stringResource(R.string.excluindo),
                modifier = modificador
            )

            is DetalheUiState.Erro -> EstadoErro(
                mensagem = stringResource(atual.mensagem),
                onTentarNovamente = viewModel::carregar,
                modifier = modificador
            )

            DetalheUiState.NaoEncontrado -> NaoEncontrado(onVoltar = onVoltar, modifier = modificador)

            is DetalheUiState.Sucesso -> ConteudoDetalhe(
                lancamento = atual.lancamento,
                processando = atual.processando,
                onAlternarPago = viewModel::alternarPago,
                modifier = modificador
            )
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text(stringResource(R.string.dialogo_excluir_titulo)) },
            text = { Text(stringResource(R.string.dialogo_excluir_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmarExclusao = false
                    viewModel.excluir()
                }) { Text(stringResource(R.string.acao_excluir), color = Cores.Coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) {
                    Text(stringResource(R.string.acao_cancelar))
                }
            },
            containerColor = Cores.Superficie
        )
    }
}

@Composable
private fun NaoEncontrado(onVoltar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.nao_encontrado),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onVoltar) { Text(stringResource(R.string.acao_voltar_lista)) }
    }
}

@Composable
private fun ConteudoDetalhe(
    lancamento: Lancamento,
    processando: Boolean,
    onAlternarPago: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoria = categoriaOuPadrao(lancamento.categoriaId)
    val parcelamento = lancamento.parcelamento

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconeCategoria(categoriaId = lancamento.categoriaId, tamanho = 48.dp, raio = 16.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(lancamento.descricao, style = MaterialTheme.typography.titleLarge)
                Text(
                    formatarMoedaComSinal(lancamento.valor, lancamento.tipo),
                    style = Textos.Saldo.copy(fontSize = Textos.Saldo.fontSize * 0.8f),
                    color = if (lancamento.tipo == TipoLancamento.RECEITA) Cores.Menta else Cores.Coral
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pilula(
                stringResource(
                    if (lancamento.tipo == TipoLancamento.RECEITA) R.string.receita_label else R.string.despesa_label
                )
            )
            Pilula(categoria.nome)
            if (parcelamento != null) {
                Pilula(
                    stringResource(R.string.pilula_parcela_formato, parcelamento.atual, parcelamento.total),
                    destaque = true
                )
            }
        }

        CardFinanceiro {
            Column {
                LinhaChaveValor(
                    chave = stringResource(R.string.chave_conta),
                    valor = Catalogo.conta(lancamento.contaId)?.nome ?: stringResource(R.string.conta_desconhecida)
                )
                Divisor()
                LinhaChaveValor(stringResource(R.string.chave_data), formatarData(lancamento.data))
                Divisor()
                LinhaChaveValor(
                    chave = stringResource(R.string.chave_situacao),
                    valor = stringResource(if (lancamento.pago) R.string.situacao_paga else R.string.situacao_a_pagar),
                    corValor = if (lancamento.pago) Cores.Menta else Cores.TextoSecundario
                )
                val observacao = lancamento.observacao
                if (!observacao.isNullOrBlank()) {
                    Divisor()
                    LinhaChaveValor(stringResource(R.string.chave_observacao), observacao)
                }
            }
        }

        if (parcelamento != null) {
            CardFinanceiro {
                Column {
                    Text(stringResource(R.string.titulo_parcelamento), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { parcelamento.atual.toFloat() / parcelamento.total.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Cores.Lavanda,
                        trackColor = Cores.SuperficieInterna
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.parcelas_pagas_formato, parcelamento.atual, parcelamento.total),
                        style = Textos.Metadado
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onAlternarPago,
            enabled = !processando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cores.Lavanda,
                contentColor = Cores.SobreLavanda
            )
        ) {
            if (processando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Cores.SobreLavanda
                )
            } else {
                Text(
                    stringResource(if (lancamento.pago) R.string.acao_marcar_a_pagar else R.string.acao_marcar_paga)
                )
            }
        }
    }
}

@Composable
private fun LinhaChaveValor(chave: String, valor: String, corValor: Color = Cores.TextoPrincipal) {
    Row(modifier = Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
        Text(chave.uppercase(), style = Textos.RotuloMono, modifier = Modifier.width(96.dp).padding(top = 2.dp))
        Box(Modifier.weight(1f)) {
            Text(valor, style = MaterialTheme.typography.bodyMedium, color = corValor)
        }
    }
}

@Composable
private fun Divisor() {
    HorizontalDivider(color = Cores.Linha, thickness = 1.dp)
}
