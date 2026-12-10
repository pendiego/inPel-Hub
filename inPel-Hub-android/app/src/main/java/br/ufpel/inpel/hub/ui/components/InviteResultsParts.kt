package br.ufpel.inpel.hub.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Card surface: radius 20, superficie fill, 1dp inside bordaCartao stroke, double shadow. */
internal fun Modifier.cardSurface(): Modifier {
    val shape = RoundedCornerShape(20.dp)
    return this.cardShadow(shape).background(InpelColors.superficie, shape).strokeInside(1.dp, InpelColors.bordaCartao, shape)
}

/** Outcome tile: the number counts to its new value when the chip changes. */
@Composable
fun RowScope.NumberTile(number: Int, label: String, icon: Int, fill: Color) {
    val shown by animateIntAsState(number, tween(320, easing = EaseOutStrong), label = "count")
    Column(
        Modifier
            .weight(1f)
            .background(fill, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText("$shown", style = poppins(36.sp, 40.sp, InpelColors.texto))
            InpelIcon(icon, 24.dp, InpelColors.texto)
        }
        BasicText(label, style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
    }
}

@Composable
fun DecisionMarker(number: Int) {
    Box(
        Modifier.size(28.dp).background(InpelColors.verde, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        BasicText("$number", style = inter(14.sp, 16.sp, FontWeight.Bold, InpelColors.texto))
    }
}

/** Decision with a share icon; a long press copies it. */
@Composable
fun DecisionRow(number: Int, text: String, onCopy: () -> Unit, onShare: () -> Unit) {
    val copy by rememberUpdatedState(onCopy)
    Row(
        Modifier.fillMaxWidth().pointerInput(text) { detectTapGestures(onLongPress = { copy() }) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DecisionMarker(number)
        BasicText(
            text,
            Modifier.weight(1f),
            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
        )
        Box(Modifier.size(44.dp).noRippleClick(onShare), contentAlignment = Alignment.Center) {
            InpelIcon(R.drawable.ic_share, 20.dp, InpelColors.primaria)
        }
    }
}

/** Blue text link with a chevron, 44dp tall. */
@Composable
fun TextLink(label: String, onClick: () -> Unit) {
    Row(
        Modifier.noRippleClick(onClick).height(44.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, softWrap = false, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria))
        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.primaria)
    }
}
