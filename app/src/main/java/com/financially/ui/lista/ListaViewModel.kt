package com.financially.ui.lista

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financially.R
import com.financially.data.Lancamento
import com.financially.data.LancamentoRepository
import com.financially.data.TipoLancamento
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

enum class Filtro { TODOS, RECEITAS, DESPESAS }

data class Resumo(val saldo: Double, val entradas: Double, val saidas: Double)

sealed interface ListaUiState {
    data object Carregando : ListaUiState
    data class Erro(@StringRes val mensagem: Int) : ListaUiState

    data class Sucesso(
        val itens: List<Lancamento>,
        val resumo: Resumo,
        val filtro: Filtro,
        val totalGeral: Int
    ) : ListaUiState
}

class ListaViewModel(
    private val repositorio: LancamentoRepository
) : ViewModel() {

    private val filtro = MutableStateFlow(Filtro.TODOS)
    private val erroCarregamento = MutableStateFlow<Int?>(null)

    private val _mensagens = Channel<Int>(Channel.BUFFERED)
    val mensagens: Flow<Int> = _mensagens.receiveAsFlow()

    val uiState: StateFlow<ListaUiState> = combine(
        repositorio.lancamentos,
        filtro,
        erroCarregamento
    ) { lancamentos, filtroAtual, erro ->
        when {
            erro != null -> ListaUiState.Erro(erro)
            lancamentos == null -> ListaUiState.Carregando
            else -> ListaUiState.Sucesso(
                itens = filtrar(lancamentos, filtroAtual)
                    .sortedWith(compareByDescending<Lancamento> { it.data }.thenByDescending { it.id }),
                resumo = calcularResumo(lancamentos),
                filtro = filtroAtual,
                totalGeral = lancamentos.size
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListaUiState.Carregando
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
                Log.w(TAG, "Falha ao carregar lançamentos: ${e::class.simpleName}")
                erroCarregamento.value = mensagemDeErro(e)
            }
        }
    }

    fun selecionarFiltro(novo: Filtro) {
        filtro.value = novo
    }

    fun alternarPago(id: String) {
        viewModelScope.launch {
            try {
                repositorio.alternarPago(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao alterar situação: ${e::class.simpleName}")
                _mensagens.send(R.string.erro_salvar_alteracao)
            }
        }
    }

    fun restaurarExemplo() {
        erroCarregamento.value = null
        viewModelScope.launch {
            try {
                repositorio.restaurarExemplo()
                _mensagens.send(R.string.msg_dados_restaurados)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao restaurar dados: ${e::class.simpleName}")
                erroCarregamento.value = mensagemDeErro(e)
            }
        }
    }

    private fun filtrar(lista: List<Lancamento>, filtro: Filtro): List<Lancamento> = when (filtro) {
        Filtro.TODOS -> lista
        Filtro.RECEITAS -> lista.filter { it.tipo == TipoLancamento.RECEITA }
        Filtro.DESPESAS -> lista.filter { it.tipo == TipoLancamento.DESPESA }
    }

    private fun calcularResumo(lista: List<Lancamento>): Resumo {
        val pagos = lista.filter { it.pago }
        val entradas = pagos.filter { it.tipo == TipoLancamento.RECEITA }.sumOf { it.valor }
        val saidas = pagos.filter { it.tipo == TipoLancamento.DESPESA }.sumOf { it.valor }
        return Resumo(saldo = entradas - saidas, entradas = entradas, saidas = saidas)
    }

    private companion object {
        const val TAG = "ListaViewModel"
    }
}
