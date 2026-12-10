package com.financially.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.financially.R
import com.financially.data.Catalogo
import com.financially.data.Categoria
import com.financially.ui.theme.Cores
import com.financially.ui.theme.Textos

data class VisualCategoria(@DrawableRes val icone: Int, val cor: Color)

fun visualDaCategoria(categoriaId: String?): VisualCategoria = when (categoriaId) {
    "cat_salario" -> VisualCategoria(R.drawable.ic_cat_briefcase, Cores.CatMenta)
    "cat_mercado" -> VisualCategoria(R.drawable.ic_cat_shopping_cart, Cores.CatMenta)
    "cat_moradia" -> VisualCategoria(R.drawable.ic_cat_home, Cores.CatAzul)
    "cat_alimentacao" -> VisualCategoria(R.drawable.ic_cat_restaurant, Cores.CatAmbar)
    "cat_transporte" -> VisualCategoria(R.drawable.ic_cat_bus, Cores.CatVioleta)
    "cat_assinaturas" -> VisualCategoria(R.drawable.ic_cat_iphone, Cores.CatAzul)
    "cat_eletronicos" -> VisualCategoria(R.drawable.ic_cat_laptop, Cores.CatTurquesa)
    "cat_lazer" -> VisualCategoria(R.drawable.ic_cat_clapperboard, Cores.CatOrquidea)
    else -> VisualCategoria(R.drawable.ic_cat_outros, Cores.CatCinza)
}

fun categoriaOuPadrao(categoriaId: String?): Categoria =
    Catalogo.categoria(categoriaId) ?: Catalogo.categoriaDesconhecida

@Composable
fun IconeCategoria(
    categoriaId: String?,
    modifier: Modifier = Modifier,
    tamanho: Dp = 36.dp,
    raio: Dp = 12.dp
) {
    val visual = visualDaCategoria(categoriaId)
    val nome = categoriaOuPadrao(categoriaId).nome
    val descricao = stringResource(R.string.desc_icone_categoria, nome)
    Box(
        modifier = modifier
            .size(tamanho)
            .clip(RoundedCornerShape(raio))
            .background(visual.cor.copy(alpha = 0.13f))
            .semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(visual.icone),
            contentDescription = null,
            tint = visual.cor,
            modifier = Modifier.size(tamanho * 0.5f)
        )
    }
}

@Composable
fun Cabecalho(
    titulo: String,
    modifier: Modifier = Modifier,
    onVoltar: (() -> Unit)? = null,
    acoes: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Cores.Fundo)
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onVoltar != null) {
            IconButton(onClick = onVoltar) {
                Icon(
                    painter = painterResource(R.drawable.ic_voltar),
                    contentDescription = stringResource(R.string.desc_voltar),
                    tint = Cores.TextoPrincipal
                )
            }
        } else {
            Spacer(Modifier.size(14.dp))
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            color = Cores.TextoPrincipal,
            modifier = Modifier.weight(1f)
        )
        acoes()
    }
}

@Composable
fun EstadoCarregando(mensagem: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Cores.Lavanda)
        Spacer(Modifier.height(16.dp))
        Text(mensagem, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSecundario)
    }
}

@Composable
fun EstadoErro(
    mensagem: String,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
    textoAcaoSecundaria: String? = null,
    onAcaoSecundaria: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Cores.Coral.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_alerta),
                contentDescription = null,
                tint = Cores.Coral
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.erro_titulo),
            style = MaterialTheme.typography.titleMedium,
            color = Cores.TextoPrincipal
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = Cores.TextoSecundario,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onTentarNovamente) {
            Text(stringResource(R.string.acao_tentar_novamente))
        }
        if (textoAcaoSecundaria != null && onAcaoSecundaria != null) {
            TextButton(onClick = onAcaoSecundaria) {
                Text(textoAcaoSecundaria, color = Cores.TextoSecundario)
            }
        }
    }
}

@Composable
fun Pilula(texto: String, modifier: Modifier = Modifier, destaque: Boolean = false) {
    val formato = RoundedCornerShape(7.dp)
    Text(
        text = texto,
        style = Textos.Metadado,
        color = if (destaque) Cores.Lavanda else Cores.TextoSecundario,
        modifier = modifier
            .clip(formato)
            .background(if (destaque) Cores.LavandaWash else Cores.SuperficieInterna)
            .border(1.dp, if (destaque) Cores.LavandaBorda else Cores.Linha, formato)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}

@Composable
fun CardFinanceiro(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val formato = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(formato)
            .background(Cores.Superficie)
            .border(1.dp, Cores.Linha, formato)
            .padding(16.dp)
    ) {
        content()
    }
}
