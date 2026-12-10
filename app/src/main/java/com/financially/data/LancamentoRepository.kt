package com.financially.data

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

class LancamentoRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val arquivo: File get() = File(context.filesDir, NOME_ARQUIVO)

    private val mutex = Mutex()

    private val _lancamentos = MutableStateFlow<List<Lancamento>?>(null)
    val lancamentos: StateFlow<List<Lancamento>?> = _lancamentos.asStateFlow()

    suspend fun carregar() {
        withContext(ioDispatcher) {
            mutex.withLock {
                delay(LATENCIA_LEITURA_MS)
                val texto = if (arquivo.exists()) arquivo.readText() else lerExemplo()
                _lancamentos.value = json.decodeFromString(ArquivoLancamentos.serializer(), texto).lancamentos
            }
        }
    }

    suspend fun adicionar(lancamento: Lancamento) = atualizar { lista -> lista + lancamento }

    suspend fun alternarPago(id: String) = atualizar { lista ->
        lista.map { if (it.id == id) it.copy(pago = !it.pago) else it }
    }

    suspend fun excluir(id: String) = atualizar { lista -> lista.filterNot { it.id == id } }

    suspend fun restaurarExemplo() {
        withContext(ioDispatcher) {
            mutex.withLock {
                _lancamentos.value = null
                if (arquivo.exists() && !arquivo.delete()) {
                    throw IOException("Não foi possível apagar o arquivo de dados")
                }
            }
        }
        carregar()
    }

    private suspend fun atualizar(transformacao: (List<Lancamento>) -> List<Lancamento>) {
        withContext(ioDispatcher) {
            mutex.withLock {
                val atual = _lancamentos.value
                    ?: throw IllegalStateException("Os lançamentos ainda não foram carregados")
                delay(LATENCIA_ESCRITA_MS)
                val nova = transformacao(atual)
                gravar(nova)
                _lancamentos.value = nova
            }
        }
    }

    private fun gravar(lista: List<Lancamento>) {
        val conteudo = json.encodeToString(
            ArquivoLancamentos.serializer(),
            ArquivoLancamentos(lancamentos = lista)
        )
        val temporario = File(context.filesDir, "$NOME_ARQUIVO.tmp")
        temporario.writeText(conteudo)
        if (!temporario.renameTo(arquivo)) {
            temporario.delete()
            throw IOException("Não foi possível salvar o arquivo de dados")
        }
    }

    private fun lerExemplo(): String =
        context.assets.open(ARQUIVO_EXEMPLO).bufferedReader().use { it.readText() }

    private companion object {
        const val NOME_ARQUIVO = "lancamentos.json"
        const val ARQUIVO_EXEMPLO = "lancamentos_exemplo.json"
        const val LATENCIA_LEITURA_MS = 800L
        const val LATENCIA_ESCRITA_MS = 300L
    }
}
