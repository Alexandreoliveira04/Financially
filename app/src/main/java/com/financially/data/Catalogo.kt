package com.financially.data

data class Categoria(val id: String, val nome: String)

data class Conta(val id: String, val nome: String, val tipo: String)

object Catalogo {

    val categorias: List<Categoria> = listOf(
        Categoria("cat_salario", "Salário"),
        Categoria("cat_mercado", "Mercado"),
        Categoria("cat_moradia", "Moradia"),
        Categoria("cat_alimentacao", "Alimentação"),
        Categoria("cat_transporte", "Transporte"),
        Categoria("cat_assinaturas", "Assinaturas"),
        Categoria("cat_eletronicos", "Eletrônicos"),
        Categoria("cat_lazer", "Lazer")
    )

    val contas: List<Conta> = listOf(
        Conta("conta_itau", "Itaú", "conta corrente"),
        Conta("conta_nubank", "Nubank", "conta corrente"),
        Conta("conta_carteira", "Carteira", "dinheiro"),
        Conta("conta_inter", "Cartão Inter", "cartão de crédito")
    )

    val categoriaDesconhecida = Categoria("cat_outros", "Outros")

    fun categoria(id: String?): Categoria? = categorias.find { it.id == id }

    fun conta(id: String?): Conta? = contas.find { it.id == id }
}
