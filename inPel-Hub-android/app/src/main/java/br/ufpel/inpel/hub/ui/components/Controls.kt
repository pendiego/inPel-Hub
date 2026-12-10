package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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

val EaseOutStrong = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** Put it first in the modifier chain so backgrounds scale too. */
@Composable
fun Modifier.pressScale(source: InteractionSource, pressedScale: Float = 0.97f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(if (pressed) 100 else 160, easing = EaseOutStrong),
        label = "press",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** The press scale only reaches content declared after it in the chain. */
@Composable
fun Modifier.noRippleClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return pressScale(source).clickable(interactionSource = source, indication = null, onClick = onClick)
}

/** Start the chain with it so the whole control, background included, scales on press. */
@Composable
fun Modifier.pressableClick(onClick: (() -> Unit)?): Modifier {
    val source = remember { MutableInteractionSource() }
    val scaled = pressScale(source)
    return if (onClick == null) this else scaled.clickable(interactionSource = source, indication = null, onClick = onClick)
}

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

fun Modifier.dashedStrokeInside(width: Dp, color: Color, cornerRadius: Dp, dash: Dp = 6.dp, gap: Dp = 4.dp): Modifier =
    drawBehind {
        val w = width.toPx()
        drawRoundRect(
            color,
            topLeft = Offset(w / 2, w / 2),
            size = Size(size.width - w, size.height - w),
            cornerRadius = CornerRadius((cornerRadius.toPx() - w / 2).coerceAtLeast(0f)),
            style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx()))),
        )
    }.padding(width)

/** Vector icon. Pass [tint] for mono icons; null keeps the icon's own fills. */
@Composable
fun InpelIcon(icon: Int, size: Dp, tint: Color? = null, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}

@Composable
fun Modifier.popOnActivate(active: Boolean): Modifier {
    val scale = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(active) {
        if (first) {
            first = false
        } else if (active) {
            scale.snapTo(0.75f)
            scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
        }
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

@Composable
fun Modifier.popIn(delayMillis: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }
    return graphicsLayer {
        val p = progress.value
        scaleX = 0.6f + 0.4f * p
        scaleY = 0.6f + 0.4f * p
        alpha = (p * 2f).coerceAtMost(1f)
    }
}

@Composable
fun Modifier.riseIn(delayMillis: Int = 0, distance: Dp = 12.dp): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, tween(320, easing = EaseOutStrong))
    }
    val rise = with(LocalDensity.current) { distance.toPx() }
    return graphicsLayer {
        alpha = progress.value
        translationY = rise * (1f - progress.value)
    }
}

@Composable
fun InpelCheckbox(checked: Boolean, onToggle: () -> Unit) {
    val box = RoundedCornerShape(6.dp)
    val fill by animateColorAsState(
        if (checked) InpelColors.primaria else InpelColors.superficie,
        tween(150, easing = EaseOutStrong),
        label = "checkboxFill",
    )
    val edge by animateColorAsState(
        if (checked) InpelColors.primaria else InpelColors.bordaControle,
        tween(150, easing = EaseOutStrong),
        label = "checkboxEdge",
    )
    Box(
        Modifier.pressableClick(onToggle)
            .size(24.dp)
            .clip(box)
            .background(fill)
            .strokeInside(1.5.dp, edge, box),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(tween(150, easing = EaseOutStrong), initialScale = 0.5f) + fadeIn(tween(120)),
            exit = fadeOut(tween(100)),
        ) {
            InpelIcon(R.drawable.ic_check, 18.dp, InpelColors.sobrePrimaria)
        }
    }
}

/** Filter chip (no Material). Selected chips show a check icon. */
@Composable
fun FilterChip(label: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(22.dp)
    val chipFill by animateColorAsState(
        if (selected) InpelColors.primaria else InpelColors.superficie,
        tween(150, easing = EaseOutStrong),
        label = "chipFill",
    )
    Row(
        Modifier.pressableClick(onClick)
            .height(44.dp)
            .clip(shape)
            .background(chipFill)
            .then(if (selected) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, shape))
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
    val containerColor by animateColorAsState(container, tween(150, easing = EaseOutStrong), label = "buttonFill")
    val labelColor by animateColorAsState(contentColor, tween(150, easing = EaseOutStrong), label = "buttonContent")
    // The design lets wide labels overrun the side padding instead of wrapping; keep it on one line, centered.
    Box(
        modifier.pressableClick(onClick)
            .height(52.dp)
            .clip(shape)
            .background(containerColor)
            .then(if (border != null) Modifier.strokeInside(1.5.dp, border, shape) else Modifier)
            .padding(horizontal = hPad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.wrapContentWidth(unbounded = true),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InpelIcon(icon, 20.dp, labelColor)
            BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, labelColor), softWrap = false)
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
