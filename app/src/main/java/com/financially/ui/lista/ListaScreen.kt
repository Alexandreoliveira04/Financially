package com.financially.ui.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.financially.R
import com.financially.data.Catalogo
import com.financially.data.LancamentoRepository
import com.financially.data.Lancamento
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
import com.financially.util.formatarMoeda
import com.financially.util.formatarMoedaComSinal

@Composable
fun ListaScreen(
    repositorio: LancamentoRepository,
    onAbrirDetalhe: (String) -> Unit,
    onNovoLancamento: () -> Unit
) {
    val viewModel: ListaViewModel = viewModel { ListaViewModel(repositorio) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.mensagens.collect { mensagem ->
            snackbarHostState.showSnackbar(context.getString(mensagem))
        }
    }

    Scaffold(
        containerColor = Cores.Fundo,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Cabecalho(titulo = stringResource(R.string.app_name)) {
                MenuOpcoes(onRestaurar = viewModel::restaurarExemplo)
            }
        },
        floatingActionButton = {
            if (estado is ListaUiState.Sucesso) {
                FloatingActionButton(
                    onClick = onNovoLancamento,
                    containerColor = Cores.Lavanda,
                    contentColor = Cores.SobreLavanda
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_adicionar),
                        contentDescription = stringResource(R.string.desc_novo_lancamento)
                    )
                }
            }
        }
    ) { padding ->
        val modificador = Modifier
            .fillMaxSize()
            .padding(padding)

        when (val atual = estado) {
            ListaUiState.Carregando -> EstadoCarregando(
                mensagem = stringResource(R.string.carregando_lancamentos),
                modifier = modificador
            )

            is ListaUiState.Erro -> EstadoErro(
                mensagem = stringResource(atual.mensagem),
                onTentarNovamente = viewModel::carregar,
                textoAcaoSecundaria = stringResource(R.string.acao_restaurar_exemplo),
                onAcaoSecundaria = viewModel::restaurarExemplo,
                modifier = modificador
            )

            is ListaUiState.Sucesso -> ConteudoLista(
                estado = atual,
                onSelecionarFiltro = viewModel::selecionarFiltro,
                onAlternarPago = viewModel::alternarPago,
                onAbrirDetalhe = onAbrirDetalhe,
                modifier = modificador
            )
        }
    }
}

@Composable
private fun MenuOpcoes(onRestaurar: () -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { aberto = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_mais),
                contentDescription = stringResource(R.string.desc_mais_opcoes),
                tint = Cores.TextoPrincipal
            )
        }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.acao_restaurar_exemplo)) },
                onClick = {
                    aberto = false
                    onRestaurar()
                }
            )
        }
    }
}

@Composable
private fun ConteudoLista(
    estado: ListaUiState.Sucesso,
    onSelecionarFiltro: (Filtro) -> Unit,
    onAlternarPago: (String) -> Unit,
    onAbrirDetalhe: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "resumo") { CardResumo(estado.resumo) }
        item(key = "filtros") {
            AbasFiltro(
                filtroAtivo = estado.filtro,
                onSelecionar = onSelecionarFiltro,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (estado.itens.isEmpty()) {
            item(key = "vazio") {
                ListaVazia(filtro = estado.filtro, semNenhumLancamento = estado.totalGeral == 0)
            }
        } else {
            items(items = estado.itens, key = { it.id }) { lancamento ->
                ItemLancamento(
                    lancamento = lancamento,
                    onAlternarPago = { onAlternarPago(lancamento.id) },
                    onClick = { onAbrirDetalhe(lancamento.id) }
                )
            }
        }
    }
}

@Composable
private fun CardResumo(resumo: Resumo) {
    CardFinanceiro {
        Column {
            Text(stringResource(R.string.rotulo_saldo).uppercase(), style = Textos.RotuloMono)
            Spacer(Modifier.height(6.dp))
            Text(formatarMoeda(resumo.saldo), style = Textos.Saldo)
            Text(
                stringResource(R.string.legenda_saldo),
                style = MaterialTheme.typography.bodySmall,
                color = Cores.TextoApoio
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BlocoTotal(
                    rotulo = stringResource(R.string.entradas),
                    valor = formatarMoeda(resumo.entradas),
                    cor = Cores.Menta,
                    modifier = Modifier.weight(1f)
                )
                BlocoTotal(
                    rotulo = stringResource(R.string.saidas),
                    valor = formatarMoeda(resumo.saidas),
                    cor = Cores.Coral,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BlocoTotal(rotulo: String, valor: String, cor: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Cores.SuperficieInterna)
            .padding(12.dp)
    ) {
        Text(rotulo, style = Textos.RotuloMono)
        Spacer(Modifier.height(4.dp))
        Text(valor, style = Textos.ValorLista, color = cor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AbasFiltro(filtroAtivo: Filtro, onSelecionar: (Filtro) -> Unit, modifier: Modifier = Modifier) {
    val opcoes = listOf(
        Filtro.TODOS to R.string.filtro_todos,
        Filtro.RECEITAS to R.string.filtro_receitas,
        Filtro.DESPESAS to R.string.filtro_despesas
    )
    Row(modifier = modifier.fillMaxWidth()) {
        opcoes.forEach { (filtro, texto) ->
            val ativo = filtro == filtroAtivo
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(role = Role.Tab) { onSelecionar(filtro) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(texto),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (ativo) Cores.Lavanda else Cores.TextoApoio
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .width(28.dp)
                        .height(2.dp)
                        .background(if (ativo) Cores.Lavanda else Color.Transparent)
                )
            }
        }
    }
}

@Composable
private fun ListaVazia(filtro: Filtro, semNenhumLancamento: Boolean) {
    val mensagem = when {
        semNenhumLancamento -> R.string.vazio_sem_lancamentos
        filtro == Filtro.RECEITAS -> R.string.vazio_sem_receitas
        filtro == Filtro.DESPESAS -> R.string.vazio_sem_despesas
        else -> R.string.vazio_sem_lancamentos
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.vazio_titulo),
            style = MaterialTheme.typography.titleMedium,
            color = Cores.TextoPrincipal
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(mensagem),
            style = MaterialTheme.typography.bodyMedium,
            color = Cores.TextoSecundario,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ItemLancamento(
    lancamento: Lancamento,
    onAlternarPago: () -> Unit,
    onClick: () -> Unit
) {
    val categoria = categoriaOuPadrao(lancamento.categoriaId)
    val nomeConta = Catalogo.conta(lancamento.contaId)?.nome.orEmpty()
    val corValor = when {
        !lancamento.pago -> Cores.TextoApoio
        lancamento.tipo == TipoLancamento.RECEITA -> Cores.Menta
        else -> Cores.Coral
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Cores.Superficie)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeCategoria(categoriaId = lancamento.categoriaId)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lancamento.descricao,
                style = MaterialTheme.typography.titleSmall,
                color = if (lancamento.pago) Cores.TextoPrincipal else Cores.TextoApoio,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(categoria.nome, nomeConta)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .lowercase(),
                style = Textos.Metadado,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        lancamento.parcelamento?.let { (atual, total) ->
            Pilula(texto = "$atual/$total", destaque = true, modifier = Modifier.padding(end = 8.dp))
        }
        Text(
            text = formatarMoedaComSinal(lancamento.valor, lancamento.tipo),
            style = Textos.ValorLista,
            color = corValor
        )
        BotaoSituacao(pago = lancamento.pago, onClick = onAlternarPago)
    }
}

@Composable
private fun BotaoSituacao(pago: Boolean, onClick: () -> Unit) {
    val descricao = stringResource(R.string.desc_alternar_situacao)
    val situacao = stringResource(if (pago) R.string.desc_situacao_pago else R.string.desc_situacao_a_pagar)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .semantics {
                contentDescription = descricao
                stateDescription = situacao
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(if (pago) Cores.LavandaWash else Color.Transparent)
                .border(1.5.dp, if (pago) Cores.Lavanda else Cores.LinhaDestaque, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (pago) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Cores.Lavanda,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
