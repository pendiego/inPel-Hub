package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Click without the default ripple indication. */
@Composable
fun Modifier.noRippleClick(onClick: () -> Unit): Modifier = clickable(
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    onClick = onClick,
)

/** Design card/toast double drop shadow. */
fun Modifier.cardShadow(shape: Shape): Modifier = this
    .dropShadow(shape, Shadow(radius = 2.dp, color = InpelColors.texto.copy(alpha = 0.039f), offset = DpOffset(0.dp, 1.dp)))
    .dropShadow(shape, Shadow(radius = 16.dp, color = InpelColors.texto.copy(alpha = 0.051f), offset = DpOffset(0.dp, 6.dp)))

/**
 * Inside stroke as the design draws it: the design's auto layout counts strokes in the box ("strokes
 * included"), so content is inset by the stroke width on top of the frame's own padding.
 */
fun Modifier.strokeInside(width: Dp, color: Color, shape: Shape): Modifier =
    border(width, color, shape).padding(width)

/** Vector icon. Pass [tint] for mono icons; null keeps the icon's own fills. */
@Composable
fun InpelIcon(icon: Int, size: Dp, tint: Color? = null) {
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(size),
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}

/** Filter chip (no Material). Selected chips show a check icon. */
@Composable
fun FilterChip(label: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .height(44.dp)
            .clip(shape)
            .background(if (selected) InpelColors.primaria else InpelColors.superficie)
            .then(if (selected) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, shape))
            .then(if (onClick != null) Modifier.noRippleClick(onClick) else Modifier)
            .padding(start = if (selected) 10.dp else 13.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) InpelIcon(R.drawable.ic_check, 18.dp, InpelColors.sobrePrimaria)
        BasicText(
            label,
            style = inter(
                15.sp, 20.sp, FontWeight.SemiBold,
                if (selected) InpelColors.sobrePrimaria else InpelColors.texto,
            ),
            softWrap = false,
        )
    }
}

/** 52dp action button, radius 12. [border] draws an inside stroke; null [onClick] renders inert. */
@Composable
fun ActionButton(
    label: String,
    icon: Int,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    border: Color? = null,
    hPad: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    // The design lets wide labels overrun the side padding instead of wrapping; keep it on one line, centered.
    Box(
        modifier
            .height(52.dp)
            .clip(shape)
            .background(container)
            .then(if (border != null) Modifier.strokeInside(1.5.dp, border, shape) else Modifier)
            .then(if (onClick != null) Modifier.noRippleClick(onClick) else Modifier)
            .padding(horizontal = hPad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.wrapContentWidth(unbounded = true),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InpelIcon(icon, 20.dp, contentColor)
            BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, contentColor), softWrap = false)
        }
    }
}

/** Event card: 1dp inside border, radius 20, pad 16, gap 16, double shadow. */
@Composable
fun CardContainer(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.dp, InpelColors.bordaCartao, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

/** 60x76 date badge: month, day, weekday stacked. */
@Composable
fun DateBadge(month: String, day: String, weekday: String) {
    Column(
        Modifier
            .size(60.dp, 76.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(InpelColors.primariaSuave),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BasicText(month, style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.suave, 0.04.em))
        BasicText(day, style = poppins(26.sp, 30.sp, InpelColors.primaria))
        BasicText(weekday, style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.suave, 0.04.em))
    }
}

/** 28dp tag pill with a 16dp icon. */
@Composable
fun TagPill(label: String, icon: Int, fill: Color) {
    Row(
        Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(fill)
            .padding(start = 10.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(icon, 16.dp, InpelColors.texto)
        BasicText(label, style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.texto))
    }
}

/** Icon plus secondary text row used for location, time and attendance. */
@Composable
fun MetaRow(icon: Int, text: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        InpelIcon(icon, 20.dp, InpelColors.suave)
        BasicText(
            text,
            modifier = Modifier.weight(1f),
            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
        )
    }
}
