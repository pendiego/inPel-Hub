package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.EventKind
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.CalendarAction
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EventTag
import br.ufpel.inpel.hub.ui.components.GoingActions
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.HostChip
import br.ufpel.inpel.hub.ui.components.MetaLine
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.ToastHost
import br.ufpel.inpel.hub.ui.components.addToCalendar
import br.ufpel.inpel.hub.ui.components.openMap
import br.ufpel.inpel.hub.ui.components.rememberToast
import br.ufpel.inpel.hub.ui.components.shareUrl
import br.ufpel.inpel.hub.ui.components.startShare
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun EventDetailScreen(state: AppState) {
    val event = state.agenda.byId(state.detailEventId)
    if (event == null) LeaveMissingEvent(state) else EventDetailContent(state, event)
}

@Composable
private fun LeaveMissingEvent(state: AppState) {
    LaunchedEffect(Unit) { state.back() }
}

@Composable
private fun EventDetailContent(state: AppState, event: AgendaEvent) {
    val agenda = state.agenda
    val context = LocalContext.current
    val toast = rememberToast()
    val going = agenda.isGoing(event)
    val attendees = agenda.attendees(event)
    val seatsLeft = event.seats?.let { (it - attendees).coerceAtLeast(0) }

    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = event.kind.label)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DetailCard(gap = 16.dp, padding = PaddingValues(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DateBadge(event.month, event.day, event.weekday)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EventTag(event.kind)
                            BasicText(event.title, style = poppins(22.sp, 28.sp, InpelColors.texto))
                            event.host?.let { HostChip(it) { state.navigate(Screen.OrgProfile) } }
                        }
                    }
                    Column {
                        MetaLine(R.drawable.ic_location_on, event.place) {
                            if (!context.openMap(event)) toast.show("Nenhum app de mapas para abrir o local.")
                        }
                        MetaLine(R.drawable.ic_schedule, event.time) {
                            if (!context.addToCalendar(event)) toast.show("Não foi possível abrir o calendário.")
                        }
                        MetaLine(R.drawable.ic_group, "$attendees pessoas vão", onClick = null)
                        seatsLeft?.let {
                            MetaLine(R.drawable.ic_event, if (it == 0) "Vagas esgotadas" else "$it vagas restantes", onClick = null)
                        }
                    }
                    CalendarAction {
                        if (!context.addToCalendar(event)) toast.show("Não foi possível abrir o calendário.")
                    }
                }
                if (event.description.isNotEmpty()) {
                    DetailCard(gap = 8.dp, padding = PaddingValues(16.dp)) {
                        BasicText(
                            if (event.kind == EventKind.Oficina) "Sobre a oficina" else "Sobre o encontro",
                            style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                        )
                        BasicText(event.description, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
                        BasicText(
                            "Aberto a qualquer pessoa. Gratuito. ${event.bairro}.",
                            style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                        )
                    }
                }
                Row(
                    Modifier
                        .pressableClick {
                            startShare(
                                context,
                                subject = event.plainTitle,
                                text = "${event.plainTitle}, ${event.searchMeta}. ${event.shareUrl()}",
                                chooserTitle = "Compartilhar evento",
                            )
                        }
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InpelIcon(R.drawable.ic_share, 20.dp, InpelColors.primaria)
                    BasicText(
                        "Compartilhar evento",
                        modifier = Modifier.padding(vertical = 10.dp),
                        style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria),
                    )
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .dropShadow(RectangleShape, Shadow(radius = 0.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-1).dp)))
                    .dropShadow(RectangleShape, Shadow(radius = 24.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-8).dp)))
                    .background(InpelColors.superficie)
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GoingActions(
                    going = going,
                    onGoingChange = {
                        agenda.setGoing(event, it)
                        if (it) toast.show("Você está na lista.")
                    },
                    onInvite = {
                        agenda.invite = event
                        state.navigate(Screen.Invite)
                    },
                )
            }
            HomeIndicatorSpacer()
        }
        ToastHost(toast, bottom = 112.dp)
    }
}
