package com.financially.util

import androidx.annotation.StringRes
import com.financially.R
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.time.format.DateTimeParseException

@StringRes
fun mensagemDeErro(erro: Throwable): Int = when (erro) {
    is SerializationException,
    is IllegalArgumentException,
    is DateTimeParseException -> R.string.erro_dados_corrompidos
    is IOException -> R.string.erro_leitura
    else -> R.string.erro_desconhecido
}
