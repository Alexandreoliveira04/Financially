package com.financially.navegacao

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object RotaLista : NavKey

@Serializable
data class RotaDetalhe(val lancamentoId: String) : NavKey

@Serializable
data object RotaNovoLancamento : NavKey
