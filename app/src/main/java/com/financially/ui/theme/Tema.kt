package com.financially.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.financially.R

object Cores {
    val Fundo = Color(0xFF0E0E12)
    val Superficie = Color(0xFF17171D)
    val SuperficieInterna = Color(0xFF1E1E26)
    val Linha = Color(0xFF272733)
    val LinhaDestaque = Color(0xFF33333F)

    val TextoPrincipal = Color(0xFFECEAF3)
    val TextoSecundario = Color(0xFF9895A8)
    val TextoApoio = Color(0xFF827F95)

    val Lavanda = Color(0xFFC7B2F7)
    val SobreLavanda = Color(0xFF1A1424)
    val LavandaWash = Color(0x21C7B2F7)
    val LavandaBorda = Color(0x4DC7B2F7)

    val Menta = Color(0xFF89DCB2)
    val Coral = Color(0xFFF0A096)
    val Ambar = Color(0xFFE8C07A)

    val CatAzul = Color(0xFF8AA9F0)
    val CatVioleta = Color(0xFFB79BF0)
    val CatOrquidea = Color(0xFFD9A3D5)
    val CatAmbar = Color(0xFFE8C07A)
    val CatMenta = Color(0xFF89DCB2)
    val CatTurquesa = Color(0xFF7FC8D9)
    val CatCinza = Color(0xFF98A0B0)
}

val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold)
)

object Textos {
    val Saldo = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        letterSpacing = (-1).sp,
        color = Cores.TextoPrincipal
    )
    val ValorLista = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    )
    val RotuloMono = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.2.sp,
        color = Cores.TextoApoio
    )
    val Metadado = TextStyle(
        fontFamily = JetBrainsMono,
        fontSize = 10.5.sp,
        color = Cores.TextoApoio
    )
}

private val esquemaDeCores = darkColorScheme(
    primary = Cores.Lavanda,
    onPrimary = Cores.SobreLavanda,
    secondary = Cores.Lavanda,
    onSecondary = Cores.SobreLavanda,
    background = Cores.Fundo,
    onBackground = Cores.TextoPrincipal,
    surface = Cores.Superficie,
    onSurface = Cores.TextoPrincipal,
    surfaceVariant = Cores.SuperficieInterna,
    onSurfaceVariant = Cores.TextoSecundario,
    surfaceContainer = Cores.Superficie,
    surfaceContainerHigh = Cores.SuperficieInterna,
    surfaceContainerHighest = Cores.SuperficieInterna,
    inverseSurface = Cores.TextoPrincipal,
    inverseOnSurface = Cores.Fundo,
    outline = Cores.LinhaDestaque,
    outlineVariant = Cores.Linha,
    error = Cores.Coral,
    onError = Cores.SobreLavanda
)

private val tipografia: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = Outfit),
        displayMedium = base.displayMedium.copy(fontFamily = Outfit),
        displaySmall = base.displaySmall.copy(fontFamily = Outfit),
        headlineLarge = base.headlineLarge.copy(fontFamily = Outfit),
        headlineMedium = base.headlineMedium.copy(fontFamily = Outfit),
        headlineSmall = base.headlineSmall.copy(fontFamily = Outfit),
        titleLarge = base.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
        titleMedium = base.titleMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontFamily = Outfit),
        bodyMedium = base.bodyMedium.copy(fontFamily = Outfit),
        bodySmall = base.bodySmall.copy(fontFamily = Outfit),
        labelLarge = base.labelLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
        labelMedium = base.labelMedium.copy(fontFamily = Outfit),
        labelSmall = base.labelSmall.copy(fontFamily = Outfit)
    )
}

@Composable
fun FinanciallyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaDeCores,
        typography = tipografia,
        content = content
    )
}
