package br.ufpel.inpel.hub.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.EventKind
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun AgendaHeroCard(
    event: AgendaEvent,
    attendees: Int,
    going: Boolean,
    onGoingChange: (Boolean) -> Unit,
    onInvite: () -> Unit,
    onHost: () -> Unit,
    onOpen: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .pressableClick(onOpen)
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.superficie)
            .border(1.dp, InpelColors.bordaCartao, shape),
    ) {
        Column(
            Modifier.fillMaxWidth().background(InpelColors.primaria).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(
                "${event.kind.label.uppercase()} · ${event.weekday}",
                style = inter(12.sp, 16.sp, FontWeight.Bold, InpelColors.sobrePrimaria, 0.04.em),
            )
            BasicText("${event.day} ${event.month}", style = poppins(34.sp, 40.sp, InpelColors.sobrePrimaria))
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText(event.title, style = poppins(20.sp, 26.sp, InpelColors.texto))
                event.host?.let { HostChip(it, onHost) }
            }
            Column {
                MetaLine(R.drawable.ic_location_on, event.place, onClick = null)
                MetaLine(R.drawable.ic_schedule, "${event.time} · $attendees pessoas vão", onClick = null)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GoingActions(going, onGoingChange, onInvite)
            }
        }
    }
}

@Composable
fun AgendaCompactCard(event: AgendaEvent, onHost: () -> Unit, onOpen: () -> Unit) {
    CardContainer(Modifier.pressableClick(onOpen)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateBadge(event.month, event.day, event.weekday)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EventTag(event.kind)
                BasicText(event.title, style = poppins(18.sp, 24.sp, InpelColors.texto))
                event.host?.let { HostChip(it, onHost) }
                BasicText(event.searchMeta, style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave))
            }
        }
    }
}

@Composable
fun EventTag(kind: EventKind) {
    when (kind) {
        EventKind.Encontro -> TagPill(kind.label, R.drawable.ic_groups, InpelColors.laranjaSuave)
        EventKind.Oficina -> TagPill(kind.label, R.drawable.ic_handyman_2, InpelColors.rosaSuave)
    }
}

@Composable
fun AgendaToast(onUndo: () -> Unit) {
    ToastBar("Você está na lista.", "Desfazer", onUndo)
}

/** Icon and text row, 44dp tall for touch; tappable when [onClick] is set. */
@Composable
fun MetaLine(icon: Int, text: String, onClick: (() -> Unit)?) {
    Row(
        Modifier.pressableClick(onClick).fillMaxWidth().heightIn(min = 44.dp),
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

@Composable
fun CalendarAction(onClick: (() -> Unit)?) {
    Row(
        Modifier.pressableClick(onClick).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        InpelIcon(R.drawable.ic_event, 20.dp, InpelColors.primaria)
        BasicText(
            "Adicionar ao calendário",
            style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria),
            softWrap = false,
        )
    }
}

@Composable
fun RowScope.GoingActions(going: Boolean, onGoingChange: (Boolean) -> Unit, onInvite: () -> Unit) {
    AnimatedContent(
        targetState = going,
        transitionSpec = { fadeIn(tween(150, easing = EaseOutStrong)) togetherWith fadeOut(tween(100)) },
        label = "going",
    ) { isGoing ->
        if (isGoing) {
            ActionButton(
                "Você vai", R.drawable.ic_check_circle,
                InpelColors.verdeSuave, InpelColors.verdeEscuro,
                Modifier.width(132.dp),
                onClick = { onGoingChange(false) },
            )
        } else {
            ActionButton(
                "Quero ir", R.drawable.ic_check_2,
                InpelColors.primaria, InpelColors.sobrePrimaria,
                Modifier.width(132.dp),
                onClick = { onGoingChange(true) },
            )
        }
    }
    ActionButton(
        "Convidar", R.drawable.ic_person_add,
        if (going) InpelColors.primaria else InpelColors.superficie,
        if (going) InpelColors.sobrePrimaria else InpelColors.primaria,
        Modifier.weight(1f),
        border = if (going) null else InpelColors.primaria,
        hPad = 20.dp,
        onClick = onInvite,
    )
}

@Composable
fun HostChip(host: String, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick)
            .clip(RoundedCornerShape(10.dp))
            .background(InpelColors.primariaSuave)
            .padding(start = 10.dp, top = 6.dp, end = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(R.drawable.ic_verified, 18.dp, InpelColors.primaria)
        BasicText(
            "Organizado por $host",
            style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria),
            softWrap = false,
        )
    }
}
