package com.financially.data

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
enum class TipoLancamento { RECEITA, DESPESA }

@Serializable
data class Lancamento(
    val id: String,
    val descricao: String,
    val valor: Double,
    val tipo: TipoLancamento,
    @Serializable(with = LocalDateSerializer::class)
    val data: LocalDate,
    val categoriaId: String,
    val contaId: String,
    val pago: Boolean = false,
    val observacao: String? = null,
    val parcelaAtual: Int? = null,
    val totalParcelas: Int? = null
) {
    val parcelamento: Parcelamento?
        get() {
            val atual = parcelaAtual ?: return null
            val total = totalParcelas ?: return null
            return Parcelamento(atual, total)
        }
}

data class Parcelamento(val atual: Int, val total: Int)

@Serializable
data class ArquivoLancamentos(
    val versao: Int = 1,
    val lancamentos: List<Lancamento>
)
