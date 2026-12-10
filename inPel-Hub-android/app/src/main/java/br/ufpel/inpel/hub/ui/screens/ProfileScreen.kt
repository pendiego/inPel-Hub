package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.nav.rememberWhatsappAlerts
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.BottomSheetHost
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.ProfileAvatar
import br.ufpel.inpel.hub.ui.components.StatCard
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.statusFill
import br.ufpel.inpel.hub.ui.components.statusIcon
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Perfil 10: name and stats from state, upcoming events, own ideas, preferences, account. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(state: AppState) {
    val context = LocalContext.current
    val agenda = state.agenda
    val ideas = state.ideas
    val whatsapp = rememberWhatsappAlerts(context)
    var signOutOpen by remember { mutableStateOf(false) }

    val myIdeas = ideas.mine
    val upcoming = agenda.goingEvents.filter { !it.date.isBefore(AGENDA_TODAY) }
    val suggestion = agenda.published.firstOrNull { !it.date.isBefore(AGENDA_TODAY) && !agenda.isGoing(it) }
    val encontros = 2 + agenda.goingEvents.size
    val curtidas = ideas.likesGiven + myIdeas.sumOf { ideas.likes(it) }

    fun openAgenda(eventId: String?) {
        agenda.focusId = eventId
        state.navigate(Screen.Agenda, Transition.Dissolve)
    }

    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Seu perfil")
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.pressableClick { state.navigate(Screen.EditProfile) }) {
                        ProfileAvatar(state, initialsOf(state.displayName), 72.dp, inter(24.sp, 28.sp, FontWeight.Bold, InpelColors.sobrePrimaria))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(state.displayName, style = poppins(24.sp, 30.sp, InpelColors.texto))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            InpelIcon(R.drawable.ic_location_on_2, 18.dp, InpelColors.suave)
                            BasicText(state.bairro, style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
                        }
                        BasicText("No Hub desde nov 2026", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                        if (state.bio.isNotBlank()) {
                            BasicText(state.bio, style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.texto))
                        }
                    }
                    Box(
                        Modifier
                            .noRippleClick { state.navigate(Screen.EditProfile) }
                            .size(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .strokeInside(1.5.dp, InpelColors.primaria, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        InpelIcon(R.drawable.ic_edit_4, 22.dp, InpelColors.primaria)
                    }
                }

                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("$encontros", if (encontros == 1) "encontro" else "encontros", InpelColors.laranjaSuave, Modifier.weight(1f)) { openAgenda(null) }
                    StatCard("${myIdeas.size}", if (myIdeas.size == 1) "ideia" else "ideias", InpelColors.rosaSuave, Modifier.weight(1f)) {
                        state.navigate(Screen.Ideas, Transition.Dissolve)
                    }
                    StatCard("$curtidas", if (curtidas == 1) "curtida" else "curtidas", InpelColors.verdeSuave, Modifier.weight(1f)) {
                        state.navigate(Screen.Ideas, Transition.Dissolve)
                    }
                }

                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    BasicText("Seus encontros", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    if (upcoming.isNotEmpty()) {
                        upcoming.forEach { event ->
                            EventRow(
                                event,
                                "Você vai · ${event.place.substringBefore(',')}, ${event.time.substringBefore(' ')}",
                                going = true,
                            ) { state.openEvent(event.id) }
                        }
                    } else {
                        BasicText(
                            "Você ainda não marcou nenhum encontro.",
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                        )
                        suggestion?.let { event ->
                            BasicText("Que tal este?", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                            EventRow(
                                event,
                                "${event.place.substringBefore(',')}, ${event.time.substringBefore(' ')}",
                                going = false,
                            ) { state.openEvent(event.id) }
                        }
                        ActionButton(
                            label = "Ver agenda",
                            icon = R.drawable.ic_calendar_month,
                            container = InpelColors.superficie,
                            contentColor = InpelColors.primaria,
                            modifier = Modifier.fillMaxWidth(),
                            border = InpelColors.primaria,
                            hPad = 20.dp,
                            onClick = { openAgenda(null) },
                        )
                    }
                }

                DetailCard(gap = 8.dp, padding = PaddingValues(16.dp)) {
                    Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        BasicText("Suas ideias", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                        Row(
                            Modifier.noRippleClick { state.navigate(Screen.Ideas, Transition.Dissolve) },
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BasicText("Ver todas", style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria))
                            InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.primaria)
                        }
                    }
                    if (myIdeas.isEmpty()) {
                        BasicText(
                            "Você ainda não propôs nenhuma ideia.",
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                        )
                        ActionButton(
                            label = "Propor ideia",
                            icon = R.drawable.ic_add,
                            container = InpelColors.primaria,
                            contentColor = InpelColors.sobrePrimaria,
                            modifier = Modifier.fillMaxWidth(),
                            hPad = 20.dp,
                            onClick = { state.navigate(Screen.ProposeIdea) },
                        )
                    } else {
                        myIdeas.forEach { idea -> MyIdeaRow(state, idea) }
                    }
                }

                DetailCard(gap = 0.dp, padding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
                    BasicText("Preferências", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    PrefRow(R.drawable.ic_location_on_2, "Bairro", state.bairro) { state.navigate(Screen.EditPreferences) }
                    PrefDivider()
                    PrefRow(R.drawable.ic_interests, "Interesses", null) { state.navigate(Screen.EditPreferences) }
                    if (state.interesses.isNotEmpty()) {
                        FlowRow(
                            Modifier.padding(start = 36.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.interesses.forEach { InterestChip(it) }
                        }
                    }
                    PrefDivider()
                    Row(
                        Modifier.pressableClick { whatsapp.value = !whatsapp.value }.fillMaxWidth().height(56.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InpelIcon(R.drawable.ic_notifications, 24.dp, InpelColors.texto)
                        BasicText(
                            "Avisos pelo WhatsApp",
                            modifier = Modifier.weight(1f),
                            style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto),
                        )
                        Toggle(whatsapp.value)
                    }
                    PrefDivider()
                    PrefRow(R.drawable.ic_format_size, "Tamanho do texto", state.textSize.label) { state.navigate(Screen.TextSizeSetting) }
                }

                DetailCard(gap = 0.dp, padding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
                    BasicText("Sobre o inPel", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    PrefRow(R.drawable.ic_info_3, "Regras da comunidade", null) { state.navigate(Screen.CommunityRules) }
                    PrefDivider()
                    PrefRow(R.drawable.ic_apartment, "Para organizações", null) { state.navigate(Screen.OrgIntro) }
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(InpelColors.primariaSuave)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InpelIcon(R.drawable.ic_smartphone_3, 22.dp, InpelColors.texto)
                        BasicText(
                            "Sua conta guarda seus encontros, ideias e curtidas.",
                            modifier = Modifier.weight(1f),
                            style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto),
                        )
                    }
                    BasicText(
                        "Em outro aparelho, entre com o mesmo WhatsApp.",
                        style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.texto),
                    )
                    ActionButton(
                        label = "Salvar em outro aparelho",
                        icon = R.drawable.ic_smartphone_4,
                        container = InpelColors.superficie,
                        contentColor = InpelColors.primaria,
                        modifier = Modifier.fillMaxWidth(),
                        border = InpelColors.primaria,
                        hPad = 20.dp,
                        onClick = { state.navigate(Screen.CreateAccount) },
                    )
                }

                Row(
                    Modifier.pressableClick { signOutOpen = true }.fillMaxWidth().height(52.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText("Sair da conta", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.suave))
                }
            }
            HomeIndicatorSpacer()
        }
        BottomSheetHost(open = signOutOpen, onDismiss = { signOutOpen = false }) {
            SignOutSheet(
                onCancel = { signOutOpen = false },
                onConfirm = {
                    signOutOpen = false
                    state.signOut()
                },
            )
        }
    }
}

@Composable
private fun SignOutSheet(onCancel: () -> Unit, onConfirm: () -> Unit) {
    BasicText("Sair?", style = poppins(20.sp, 26.sp, InpelColors.texto))
    BasicText(
        "Seus encontros e curtidas ficam neste aparelho.",
        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionButton(
            label = "Cancelar",
            icon = R.drawable.ic_close,
            container = InpelColors.superficie,
            contentColor = InpelColors.texto,
            modifier = Modifier.weight(1f),
            border = InpelColors.bordaControle,
            hPad = 12.dp,
            onClick = onCancel,
        )
        ActionButton(
            label = "Sair",
            icon = R.drawable.ic_logout,
            container = InpelColors.primaria,
            contentColor = InpelColors.sobrePrimaria,
            modifier = Modifier.weight(1f),
            hPad = 12.dp,
            onClick = onConfirm,
        )
    }
}

@Composable
private fun MyIdeaRow(state: AppState, idea: Idea) {
    val ideas = state.ideas
    Column(
        Modifier.pressableClick { state.openIdea(idea.id) }.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(idea.title, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            idea.status?.let { TagPill(it.label, it.statusIcon, it.statusFill) }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                InpelIcon(R.drawable.ic_favorite_6, 18.dp, InpelColors.rosa)
                BasicText("${ideas.likes(idea)}", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                InpelIcon(R.drawable.ic_chat_bubble_4, 18.dp, InpelColors.suave)
                BasicText("${ideas.commentCount(idea)}", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
            }
        }
    }
}

@Composable
private fun EventRow(event: AgendaEvent, caption: String, going: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DateBadge(event.month, event.day, event.weekday)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText(event.plainTitle, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (going) InpelIcon(R.drawable.ic_check_circle_2, 18.dp, InpelColors.verdeEscuro)
                BasicText(
                    caption,
                    style = inter(14.sp, 20.sp, FontWeight.Medium, if (going) InpelColors.verdeEscuro else InpelColors.suave),
                )
            }
        }
        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.suave)
    }
}

@Composable
private fun InterestChip(label: String) {
    Box(
        Modifier.clip(RoundedCornerShape(14.dp)).background(InpelColors.primariaSuave).padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        BasicText(label, style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria))
    }
}

private fun initialsOf(name: String): String =
    name.split(' ').filter(String::isNotBlank).take(2).joinToString("") { it.first().uppercase() }

@Composable
private fun PrefRow(icon: Int, label: String, value: String?, onClick: () -> Unit) {
    Row(
        Modifier.noRippleClick(onClick).fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InpelIcon(icon, 24.dp, InpelColors.texto)
        Column(Modifier.weight(1f)) {
            BasicText(label, style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto))
            if (value != null) BasicText(value, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
        }
        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.suave)
    }
}

@Composable
private fun PrefDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(InpelColors.bordaCartao))
}

/** 52x32 switch, shown inside a row that does the toggling: primaria track with knob right when on, control-border track with knob left when off. */
@Composable
private fun Toggle(on: Boolean) {
    val track by animateColorAsState(
        if (on) InpelColors.primaria else InpelColors.bordaControle,
        tween(180, easing = EaseOutStrong),
        label = "toggleTrack",
    )
    val knobX by animateDpAsState(if (on) 20.dp else 0.dp, tween(180, easing = EaseOutStrong), label = "toggleKnob")
    Box(
        Modifier
            .size(52.dp, 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(track)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = knobX).size(24.dp).clip(CircleShape).background(InpelColors.superficie))
    }
}
