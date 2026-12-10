package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.EventStatus
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.IdeaStatus
import br.ufpel.inpel.hub.nav.ORG_NAME
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

enum class StatusTone(val fill: Color, val ink: Color) {
    Amarelo(InpelColors.amareloSuave, Color(0xFF8A4B00)),
    Laranja(InpelColors.laranjaSuave, Color(0xFF8A4B00)),
    Verde(InpelColors.verdeSuave, InpelColors.verdeEscuro),
}

@Composable
fun StatusTag(label: String, tone: StatusTone, icon: Int? = null) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tone.fill)
            .padding(start = 10.dp, top = 6.dp, end = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) InpelIcon(icon, 16.dp, tone.ink)
        BasicText(label, style = inter(13.sp, 16.sp, FontWeight.SemiBold, tone.ink), softWrap = false)
    }
}

/** Status of an idea. Without status and without host it asks for a host. */
@Composable
fun IdeaStatusTag(idea: Idea, hospedada: Boolean) {
    when (idea.status) {
        IdeaStatus.EmAnalise -> StatusTag("Em análise", StatusTone.Amarelo)
        IdeaStatus.LevadaAoBoard -> StatusTag("Levada ao Board", StatusTone.Verde, R.drawable.ic_check_5)
        null -> if (!hospedada) StatusTag("Sem anfitrião", StatusTone.Laranja)
    }
}

@Composable
fun HostedBadge() {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .height(44.dp)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.5.dp, InpelColors.bordaCartao, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(R.drawable.ic_verified_4, 18.dp, InpelColors.suave)
        BasicText("Hospedada por $ORG_NAME", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave), softWrap = false)
    }
}

@Composable
fun PanelButton(
    label: String,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    border: Color? = null,
    onClick: () -> Unit,
) {
    if (icon != null) {
        ActionButton(
            label = label,
            icon = icon,
            container = container,
            contentColor = contentColor,
            modifier = modifier,
            border = border,
            hPad = 20.dp,
            onClick = onClick,
        )
        return
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier.pressableClick(onClick)
            .height(52.dp)
            .clip(shape)
            .background(container)
            .then(if (border != null) Modifier.strokeInside(1.5.dp, border, shape) else Modifier)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, contentColor), softWrap = false)
    }
}

@Composable
fun VerifiedName(name: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(name, style = poppins(24.sp, 30.sp, InpelColors.texto), softWrap = false)
        InpelIcon(R.drawable.ic_verified_3, 22.dp, InpelColors.primaria)
    }
}

/** Date badge, title, place and time of an event. In review events show the status tag. */
@Composable
fun EventSummaryRow(event: AgendaEvent, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.pressableClick(onClick).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DateBadge(event.month, event.day, event.weekday)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (event.status == EventStatus.EmRevisao) {
                StatusTag("Em revisão", StatusTone.Amarelo, R.drawable.ic_hourglass_top)
            }
            BasicText(event.plainTitle, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
            BasicText("${event.place} · ${event.time}", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
        }
    }
}
