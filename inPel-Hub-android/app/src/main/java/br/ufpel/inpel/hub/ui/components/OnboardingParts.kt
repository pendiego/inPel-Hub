package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

fun TextStyle.centered() = copy(textAlign = TextAlign.Center)

/** Top bar with an optional "Pular" action before "Entrar". */
@Composable
fun OnboardingEnterBar(onSkip: (() -> Unit)? = null, onEnter: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        if (onSkip != null) {
            Box(Modifier.height(44.dp).noRippleClick(onSkip).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                BasicText("Pular", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.suave), softWrap = false)
            }
        }
        Box(Modifier.height(44.dp).noRippleClick(onEnter).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
            BasicText("Entrar", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
        }
    }
}

/** Page dots plus full-width 52dp CTA, pad h16 b8, gap 20. page is 0-based, 3 pages. */
@Composable
fun OnboardingFooter(page: Int, label: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { i ->
                val active = i == page
                Box(
                    Modifier.size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (active) InpelColors.primaria else InpelColors.bordaControle)
                )
            }
        }
        Box(
            Modifier.pressableClick(onClick).fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).background(InpelColors.primaria),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.sobrePrimaria), softWrap = false)
        }
    }
}

/** 44dp pill chip. Selected: primary fill with check. Unselected: surface with 1.5dp border and an empty ring in the check slot, so the width never changes. */
@Composable
fun OnboardingChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.pressableClick(onClick).height(44.dp)
            .semantics { role = Role.Checkbox; this.selected = selected }
            .clip(shape)
            .background(if (selected) InpelColors.primaria else InpelColors.superficie)
            .then(if (selected) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, shape))
            .padding(start = 10.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) {
            InpelIcon(R.drawable.ic_check, 18.dp, InpelColors.sobrePrimaria)
        } else {
            Box(Modifier.size(18.dp).border(1.5.dp, InpelColors.bordaControle, CircleShape))
        }
        BasicText(
            label,
            style = inter(15.sp, 20.sp, FontWeight.SemiBold, if (selected) InpelColors.sobrePrimaria else InpelColors.texto),
            softWrap = false,
        )
    }
}
