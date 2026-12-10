package com.financially.ui.novo

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.financially.R
import com.financially.data.Catalogo
import com.financially.data.LancamentoRepository
import com.financially.data.TipoLancamento
import com.financially.ui.componentes.Cabecalho
import com.financially.ui.componentes.IconeCategoria
import com.financially.ui.theme.Cores
import com.financially.ui.theme.Textos
import com.financially.util.formatarData
import java.time.LocalDate

@Composable
fun NovoLancamentoScreen(
    repositorio: LancamentoRepository,
    onVoltar: () -> Unit
) {
    val viewModel: NovoLancamentoViewModel = viewModel { NovoLancamentoViewModel(repositorio) }
    val form by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val onVoltarAtual by rememberUpdatedState(onVoltar)

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                NovoLancamentoEvento.Salvo -> {
                    Toast.makeText(context, R.string.msg_lancamento_salvo, Toast.LENGTH_SHORT).show()
                    onVoltarAtual()
                }
                is NovoLancamentoEvento.Falha ->
                    snackbarHostState.showSnackbar(context.getString(evento.mensagem))
            }
        }
    }

    Scaffold(
        containerColor = Cores.Fundo,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { Cabecalho(titulo = stringResource(R.string.titulo_novo_lancamento), onVoltar = onVoltar) }
    ) { padding ->
        Formulario(
            form = form,
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        )
    }
}

@Composable
private fun Formulario(
    form: FormularioUiState,
    viewModel: NovoLancamentoViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val margem = Modifier.padding(horizontal = 18.dp)
        val habilitado = !form.salvando

        Row(modifier = margem.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OpcaoSegmentada(
                texto = stringResource(R.string.despesa_label),
                selecionada = form.tipo == TipoLancamento.DESPESA,
                corSelecionada = Cores.Coral,
                onClick = { viewModel.alterarTipo(TipoLancamento.DESPESA) },
                modifier = Modifier.weight(1f)
            )
            OpcaoSegmentada(
                texto = stringResource(R.string.receita_label),
                selecionada = form.tipo == TipoLancamento.RECEITA,
                corSelecionada = Cores.Menta,
                onClick = { viewModel.alterarTipo(TipoLancamento.RECEITA) },
                modifier = Modifier.weight(1f)
            )
        }

        CampoTexto(
            valor = form.descricao,
            onValorAlterado = viewModel::alterarDescricao,
            rotulo = stringResource(R.string.campo_descricao),
            erro = form.erroDescricao,
            habilitado = habilitado,
            teclado = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = margem
        )

        CampoTexto(
            valor = form.valor,
            onValorAlterado = viewModel::alterarValor,
            rotulo = stringResource(R.string.campo_valor),
            erro = form.erroValor,
            habilitado = habilitado,
            prefixo = "R$ ",
            teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            modifier = margem
        )

        RotuloSecao(stringResource(R.string.campo_categoria), modifier = margem)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = Catalogo.categorias, key = { it.id }) { categoria ->
                Chip(
                    selecionado = categoria.id == form.categoriaId,
                    onClick = { viewModel.selecionarCategoria(categoria.id) },
                    habilitado = habilitado
                ) {
                    IconeCategoria(categoriaId = categoria.id, tamanho = 24.dp, raio = 8.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(categoria.nome, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        MensagemErro(form.erroCategoria, modifier = margem)

        RotuloSecao(stringResource(R.string.campo_conta), modifier = margem)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = Catalogo.contas, key = { it.id }) { conta ->
                Chip(
                    selecionado = conta.id == form.contaId,
                    onClick = { viewModel.selecionarConta(conta.id) },
                    habilitado = habilitado
                ) {
                    Column {
                        Text(conta.nome, style = MaterialTheme.typography.labelLarge)
                        Text(conta.tipo, style = Textos.Metadado)
                    }
                }
            }
        }
        MensagemErro(form.erroConta, modifier = margem)

        Text(
            text = stringResource(R.string.data_lancamento, formatarData(LocalDate.now())),
            style = Textos.Metadado,
            modifier = margem
        )

        LinhaInterruptor(
            texto = stringResource(R.string.campo_ja_pago),
            marcado = form.pago,
            onAlterar = viewModel::alterarPago,
            habilitado = habilitado,
            modifier = margem
        )

        LinhaInterruptor(
            texto = stringResource(R.string.campo_parcelado),
            marcado = form.parcelado,
            onAlterar = viewModel::alterarParcelado,
            habilitado = habilitado,
            modifier = margem
        )

        if (form.parcelado) {
            Row(modifier = margem.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoTexto(
                    valor = form.parcelaAtual,
                    onValorAlterado = viewModel::alterarParcelaAtual,
                    rotulo = stringResource(R.string.campo_parcela_atual),
                    erro = null,
                    mostrarErro = form.erroParcelas != null,
                    habilitado = habilitado,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
                CampoTexto(
                    valor = form.totalParcelas,
                    onValorAlterado = viewModel::alterarTotalParcelas,
                    rotulo = stringResource(R.string.campo_total_parcelas),
                    erro = null,
                    mostrarErro = form.erroParcelas != null,
                    habilitado = habilitado,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
            }
            MensagemErro(form.erroParcelas, modifier = margem)
        }

        CampoTexto(
            valor = form.observacao,
            onValorAlterado = viewModel::alterarObservacao,
            rotulo = stringResource(R.string.campo_observacao),
            erro = null,
            habilitado = habilitado,
            umaLinha = false,
            teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = margem
        )

        Button(
            onClick = viewModel::salvar,
            enabled = habilitado,
            modifier = margem
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cores.Lavanda,
                contentColor = Cores.SobreLavanda,
                disabledContainerColor = Cores.Lavanda.copy(alpha = 0.5f),
                disabledContentColor = Cores.SobreLavanda
            )
        ) {
            if (form.salvando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Cores.SobreLavanda
                )
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.salvando))
            } else {
                Text(stringResource(R.string.acao_salvar))
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CampoTexto(
    valor: String,
    onValorAlterado: (String) -> Unit,
    rotulo: String,
    erro: Int?,
    habilitado: Boolean,
    teclado: KeyboardOptions,
    modifier: Modifier = Modifier,
    prefixo: String? = null,
    umaLinha: Boolean = true,
    mostrarErro: Boolean = erro != null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorAlterado,
        label = { Text(rotulo) },
        isError = mostrarErro,
        enabled = habilitado,
        singleLine = umaLinha,
        minLines = if (umaLinha) 1 else 2,
        keyboardOptions = teclado,
        prefix = if (prefixo != null) {
            { Text(prefixo, color = Cores.TextoSecundario) }
        } else {
            null
        },
        supportingText = if (erro != null) {
            { Text(stringResource(erro)) }
        } else {
            null
        },
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Cores.Lavanda,
            unfocusedBorderColor = Cores.Linha,
            focusedLabelColor = Cores.Lavanda,
            cursorColor = Cores.Lavanda,
            focusedContainerColor = Cores.Superficie,
            unfocusedContainerColor = Cores.Superficie,
            disabledContainerColor = Cores.Superficie
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun RotuloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(texto.uppercase(), style = Textos.RotuloMono, modifier = modifier)
}

@Composable
private fun MensagemErro(erro: Int?, modifier: Modifier = Modifier) {
    if (erro != null) {
        Text(
            text = stringResource(erro),
            style = MaterialTheme.typography.bodySmall,
            color = Cores.Coral,
            modifier = modifier
        )
    }
}

@Composable
private fun Chip(
    selecionado: Boolean,
    onClick: () -> Unit,
    habilitado: Boolean,
    content: @Composable () -> Unit
) {
    val formato = RoundedCornerShape(13.dp)
    Row(
        modifier = Modifier
            .clip(formato)
            .background(if (selecionado) Cores.LavandaWash else Cores.Superficie)
            .border(1.dp, if (selecionado) Cores.Lavanda else Cores.Linha, formato)
            .clickable(enabled = habilitado, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

@Composable
private fun OpcaoSegmentada(
    texto: String,
    selecionada: Boolean,
    corSelecionada: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(13.dp)
    Text(
        text = texto,
        style = MaterialTheme.typography.titleSmall,
        color = if (selecionada) corSelecionada else Cores.TextoApoio,
        modifier = modifier
            .clip(formato)
            .background(if (selecionada) corSelecionada.copy(alpha = 0.13f) else Cores.Superficie)
            .border(1.dp, if (selecionada) corSelecionada else Cores.Linha, formato)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 12.dp),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LinhaInterruptor(
    texto: String,
    marcado: Boolean,
    onAlterar: (Boolean) -> Unit,
    habilitado: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Cores.Superficie)
            .clickable(enabled = habilitado, role = Role.Switch) { onAlterar(!marcado) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = marcado,
            onCheckedChange = null,
            enabled = habilitado,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Cores.SobreLavanda,
                checkedTrackColor = Cores.Lavanda,
                uncheckedThumbColor = Cores.TextoApoio,
                uncheckedTrackColor = Cores.SuperficieInterna,
                uncheckedBorderColor = Cores.LinhaDestaque
            )
        )
    }
}
