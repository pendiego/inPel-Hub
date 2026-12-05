package br.ufpel.inpel.hub.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import br.ufpel.inpel.hub.R

object InpelColors {
    val fundo = Color(0xFFF7F7FB)
    val superficie = Color(0xFFFFFFFF)
    val texto = Color(0xFF111111)
    val suave = Color(0xFF4A4A57)
    val placeholder = Color(0xFF6B6B78)
    val primaria = Color(0xFF0000FE)
    val primariaSuave = Color(0xFFE8E8FF)
    val verde = Color(0xFF16B900)
    val verdeSuave = Color(0xFFE4F7DF)
    val verdeEscuro = Color(0xFF0F5A00)
    val rosa = Color(0xFFFF0188)
    val rosaSuave = Color(0xFFFFE3F1)
    val laranja = Color(0xFFFEA000)
    val laranjaSuave = Color(0xFFFFF0D4)
    val amarelo = Color(0xFFFED919)
    val amareloSuave = Color(0xFFFFF7CC)
    val bordaCartao = Color(0xFFE6E6EE)
    val bordaControle = Color(0xFF70707F)
    val sobrePrimaria = Color(0xFFFFFFFF)
}

@OptIn(ExperimentalTextApi::class)
private fun interFont(weight: FontWeight) = Font(
    R.font.inter_variable,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

object InpelFonts {
    val Inter = FontFamily(
        interFont(FontWeight.Normal),
        interFont(FontWeight.Medium),
        interFont(FontWeight.SemiBold),
        interFont(FontWeight.Bold),
    )
    val Poppins = FontFamily(Font(R.font.poppins_bold, FontWeight.Bold))
}

private fun textStyle(
    family: FontFamily,
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    color: Color,
    letterSpacing: TextUnit,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    color = color,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

/** Inter text style. Letter spacing in em, e.g. `0.04.em` for +4%. */
fun inter(
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    color: Color,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) = textStyle(InpelFonts.Inter, size, lineHeight, weight, color, letterSpacing)

/** Poppins Bold text style. Letter spacing in em, e.g. `(-0.01).em` for -1%. */
fun poppins(
    size: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) = textStyle(InpelFonts.Poppins, size, lineHeight, FontWeight.Bold, color, letterSpacing)
