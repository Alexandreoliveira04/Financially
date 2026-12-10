package com.financially

import android.app.Application
import com.financially.data.LancamentoRepository

class FinanciallyApp : Application() {

    val repositorio: LancamentoRepository by lazy { LancamentoRepository(this) }
}
