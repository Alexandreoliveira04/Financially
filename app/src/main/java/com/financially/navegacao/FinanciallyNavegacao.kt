package com.financially.navegacao

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.financially.data.LancamentoRepository
import com.financially.ui.detalhe.DetalheScreen
import com.financially.ui.lista.ListaScreen
import com.financially.ui.novo.NovoLancamentoScreen

@Composable
fun FinanciallyNavegacao(repositorio: LancamentoRepository) {
    val pilha = rememberNavBackStack(RotaLista)

    NavDisplay(
        backStack = pilha,
        onBack = { pilha.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<RotaLista> {
                ListaScreen(
                    repositorio = repositorio,
                    onAbrirDetalhe = { id -> pilha.add(RotaDetalhe(id)) },
                    onNovoLancamento = { pilha.add(RotaNovoLancamento) }
                )
            }
            entry<RotaDetalhe> { rota ->
                DetalheScreen(
                    lancamentoId = rota.lancamentoId,
                    repositorio = repositorio,
                    onVoltar = { pilha.removeLastOrNull() }
                )
            }
            entry<RotaNovoLancamento> {
                NovoLancamentoScreen(
                    repositorio = repositorio,
                    onVoltar = { pilha.removeLastOrNull() }
                )
            }
        }
    )
}
