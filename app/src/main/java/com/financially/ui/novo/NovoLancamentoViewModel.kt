package com.financially.ui.novo

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financially.R
import com.financially.data.Lancamento
import com.financially.data.LancamentoRepository
import com.financially.data.TipoLancamento
import com.financially.util.converterValor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class FormularioUiState(
    val tipo: TipoLancamento = TipoLancamento.DESPESA,
    val descricao: String = "",
    val valor: String = "",
    val categoriaId: String? = null,
    val contaId: String? = null,
    val pago: Boolean = false,
    val parcelado: Boolean = false,
    val parcelaAtual: String = "",
    val totalParcelas: String = "",
    val observacao: String = "",
    @StringRes val erroDescricao: Int? = null,
    @StringRes val erroValor: Int? = null,
    @StringRes val erroCategoria: Int? = null,
    @StringRes val erroConta: Int? = null,
    @StringRes val erroParcelas: Int? = null,
    val salvando: Boolean = false
)

sealed interface NovoLancamentoEvento {
    data object Salvo : NovoLancamentoEvento
    data class Falha(@StringRes val mensagem: Int) : NovoLancamentoEvento
}

class NovoLancamentoViewModel(
    private val repositorio: LancamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormularioUiState())
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    private val _eventos = Channel<NovoLancamentoEvento>(Channel.BUFFERED)
    val eventos: Flow<NovoLancamentoEvento> = _eventos.receiveAsFlow()

    fun alterarTipo(tipo: TipoLancamento) = _uiState.update { it.copy(tipo = tipo) }

    fun alterarDescricao(texto: String) =
        _uiState.update { it.copy(descricao = texto.take(LIMITE_DESCRICAO), erroDescricao = null) }

    fun alterarValor(texto: String) {
        val filtrado = texto.filter { it.isDigit() || it == ',' || it == '.' }
        _uiState.update { it.copy(valor = filtrado, erroValor = null) }
    }

    fun selecionarCategoria(id: String) = _uiState.update { it.copy(categoriaId = id, erroCategoria = null) }

    fun selecionarConta(id: String) = _uiState.update { it.copy(contaId = id, erroConta = null) }

    fun alterarPago(pago: Boolean) = _uiState.update { it.copy(pago = pago) }

    fun alterarParcelado(parcelado: Boolean) = _uiState.update { it.copy(parcelado = parcelado, erroParcelas = null) }

    fun alterarParcelaAtual(texto: String) =
        _uiState.update { it.copy(parcelaAtual = texto.filter(Char::isDigit).take(3), erroParcelas = null) }

    fun alterarTotalParcelas(texto: String) =
        _uiState.update { it.copy(totalParcelas = texto.filter(Char::isDigit).take(3), erroParcelas = null) }

    fun alterarObservacao(texto: String) = _uiState.update { it.copy(observacao = texto.take(LIMITE_OBSERVACAO)) }

    fun salvar() {
        val form = _uiState.value
        if (form.salvando) return

        val lancamento = validar(form) ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(salvando = true) }
            try {
                repositorio.adicionar(lancamento)
                _eventos.send(NovoLancamentoEvento.Salvo)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao salvar lançamento: ${e::class.simpleName}")
                _eventos.send(NovoLancamentoEvento.Falha(R.string.erro_salvar_lancamento))
            } finally {
                _uiState.update { it.copy(salvando = false) }
            }
        }
    }

    private fun validar(form: FormularioUiState): Lancamento? {
        val descricao = form.descricao.trim()
        val valor: Double? = converterValor(form.valor)
        val categoriaId: String? = form.categoriaId
        val contaId: String? = form.contaId

        val erroDescricao = if (descricao.isEmpty()) R.string.erro_campo_obrigatorio else null
        val erroValor = when {
            valor == null -> R.string.erro_valor_invalido
            valor <= 0.0 -> R.string.erro_valor_positivo
            else -> null
        }
        val erroCategoria = if (categoriaId == null) R.string.erro_escolha_categoria else null
        val erroConta = if (contaId == null) R.string.erro_escolha_conta else null

        val parcelaAtual: Int? = if (form.parcelado) form.parcelaAtual.toIntOrNull() else null
        val totalParcelas: Int? = if (form.parcelado) form.totalParcelas.toIntOrNull() else null
        val erroParcelas: Int? = when {
            !form.parcelado -> null
            parcelaAtual == null || totalParcelas == null -> R.string.erro_parcelas_obrigatorias
            totalParcelas < 2 -> R.string.erro_parcelas_total
            parcelaAtual < 1 || parcelaAtual > totalParcelas -> R.string.erro_parcelas_intervalo
            else -> null
        }

        _uiState.update {
            it.copy(
                erroDescricao = erroDescricao,
                erroValor = erroValor,
                erroCategoria = erroCategoria,
                erroConta = erroConta,
                erroParcelas = erroParcelas
            )
        }

        val temErro = listOf(erroDescricao, erroValor, erroCategoria, erroConta, erroParcelas).any { it != null }
        if (temErro || valor == null || categoriaId == null || contaId == null) return null

        return Lancamento(
            id = UUID.randomUUID().toString(),
            descricao = descricao,
            valor = valor,
            tipo = form.tipo,
            data = LocalDate.now(),
            categoriaId = categoriaId,
            contaId = contaId,
            pago = form.pago,
            observacao = form.observacao.trim().ifBlank { null },
            parcelaAtual = parcelaAtual,
            totalParcelas = totalParcelas
        )
    }

    private companion object {
        const val TAG = "NovoLancamentoVM"
        const val LIMITE_DESCRICAO = 60
        const val LIMITE_OBSERVACAO = 200
    }
}
