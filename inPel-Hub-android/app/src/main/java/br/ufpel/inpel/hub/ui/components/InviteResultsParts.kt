package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufpel.inpel.hub.ui.theme.InpelColors

/** Card surface: radius 20, superficie fill, 1dp inside bordaCartao stroke, double shadow. */
internal fun Modifier.cardSurface(): Modifier {
    val shape = RoundedCornerShape(20.dp)
    return this.cardShadow(shape).background(InpelColors.superficie, shape).strokeInside(1.dp, InpelColors.bordaCartao, shape)
}
