package com.financially.ui.detalhe

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financially.R
import com.financially.data.Lancamento
import com.financially.data.LancamentoRepository
import com.financially.util.mensagemDeErro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetalheUiState {
    data object Carregando : DetalheUiState
    data class Erro(@StringRes val mensagem: Int) : DetalheUiState
    data object NaoEncontrado : DetalheUiState

    data class Sucesso(val lancamento: Lancamento, val processando: Boolean) : DetalheUiState

    data object Excluindo : DetalheUiState
}

sealed interface DetalheEvento {
    data object Excluido : DetalheEvento
    data class Falha(@StringRes val mensagem: Int) : DetalheEvento
}

class DetalheViewModel(
    private val lancamentoId: String,
    private val repositorio: LancamentoRepository
) : ViewModel() {

    private val processando = MutableStateFlow(false)
    private val excluindo = MutableStateFlow(false)
    private val erroCarregamento = MutableStateFlow<Int?>(null)

    private val _eventos = Channel<DetalheEvento>(Channel.BUFFERED)
    val eventos: Flow<DetalheEvento> = _eventos.receiveAsFlow()

    val uiState: StateFlow<DetalheUiState> = combine(
        repositorio.lancamentos,
        processando,
        excluindo,
        erroCarregamento
    ) { lancamentos, processandoAgora, excluindoAgora, erro ->
        val lancamento = lancamentos?.find { it.id == lancamentoId }
        when {
            excluindoAgora -> DetalheUiState.Excluindo
            erro != null -> DetalheUiState.Erro(erro)
            lancamentos == null -> DetalheUiState.Carregando
            lancamento == null -> DetalheUiState.NaoEncontrado
            else -> DetalheUiState.Sucesso(lancamento, processandoAgora)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetalheUiState.Carregando
    )

    init {
        if (repositorio.lancamentos.value == null) carregar()
    }

    fun carregar() {
        erroCarregamento.value = null
        viewModelScope.launch {
            try {
                repositorio.carregar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao carregar lançamento: ${e::class.simpleName}")
                erroCarregamento.value = mensagemDeErro(e)
            }
        }
    }

    fun alternarPago() = executar(R.string.erro_salvar_alteracao) {
        repositorio.alternarPago(lancamentoId)
    }

    fun excluir() = executar(R.string.erro_excluir) {
        excluindo.value = true
        try {
            repositorio.excluir(lancamentoId)
        } catch (e: Exception) {
            excluindo.value = false
            throw e
        }
        _eventos.send(DetalheEvento.Excluido)
    }

    private fun executar(@StringRes mensagemFalha: Int, acao: suspend () -> Unit) {
        if (processando.value) return
        viewModelScope.launch {
            processando.value = true
            try {
                acao()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Falha na operação: ${e::class.simpleName}")
                _eventos.send(DetalheEvento.Falha(mensagemFalha))
            } finally {
                processando.value = false
            }
        }
    }

    private companion object {
        const val TAG = "DetalheViewModel"
    }
}
