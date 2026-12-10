package com.financially.util

import com.financially.data.TipoLancamento
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val localePtBr: Locale = Locale.Builder().setLanguage("pt").setRegion("BR").build()
private val formatoData: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun formatoMoeda(): NumberFormat = NumberFormat.getCurrencyInstance(localePtBr)

fun formatarMoeda(valor: Double): String = formatoMoeda().format(valor)

fun formatarMoedaComSinal(valor: Double, tipo: TipoLancamento): String {
    val sinal = if (tipo == TipoLancamento.RECEITA) "+" else "-"
    return sinal + formatoMoeda().format(abs(valor))
}

fun formatarData(data: LocalDate): String = data.format(formatoData)

fun converterValor(texto: String): Double? {
    val limpo = texto.trim().replace(" ", "")
    if (limpo.isEmpty()) return null
    val normalizado = if (limpo.contains(',')) {
        limpo.replace(".", "").replace(',', '.')
    } else {
        limpo
    }
    return normalizado.toDoubleOrNull()
}
