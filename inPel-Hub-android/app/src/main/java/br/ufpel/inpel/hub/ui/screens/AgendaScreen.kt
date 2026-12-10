package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.EventStatus
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.nav.isThisWeek
import br.ufpel.inpel.hub.ui.components.AgendaCompactCard
import br.ufpel.inpel.hub.ui.components.AgendaHeroCard
import br.ufpel.inpel.hub.ui.components.AgendaToast
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private const val CENTRO = "Centro"

private enum class AgendaFilter(val label: String) {
    Todos("Todos"),
    Semana("Esta semana"),
    PertoDeMim("Perto de mim");

    fun accepts(event: AgendaEvent, bairro: String): Boolean = when (this) {
        Todos -> true
        Semana -> event.isThisWeek()
        PertoDeMim -> event.bairro == bairro || event.bairro == CENTRO
    }
}

@Composable
fun AgendaScreen(state: AppState) {
    val agenda = state.agenda
    var filter by remember { mutableStateOf(AgendaFilter.Todos) }
    val focused = agenda.focusId?.let(agenda::byId)
    val listed = if (focused != null) listOf(focused) else agenda.published.filter { filter.accepts(it, state.bairro) }
    val bottomInset = maxOf(24.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            AppBar(
                onProfile = { state.navigate(Screen.Profile) },
                onSearch = { state.navigate(Screen.Search) },
            )
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText("Agenda aberta", style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em))
                    BasicText(
                        "Eventos de inovação abertos a qualquer pessoa. Gratuitos. Para participar, entre com sua conta.",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                    )
                }
                if (focused != null) {
                    FocusBanner(onShowAll = { agenda.focusId = null })
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterRow(filter) { filter = it }
                        if (filter == AgendaFilter.PertoDeMim) {
                            BasicText(
                                "Mostra os eventos do seu bairro, ${state.bairro}, e os do Centro.",
                                style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                            )
                        }
                    }
                }
                if (listed.isEmpty()) {
                    EmptyCard(
                        filter = filter,
                        bairro = state.bairro,
                        onShowAll = { filter = AgendaFilter.Todos },
                        onChangeBairro = { state.navigate(Screen.EditPreferences) },
                    )
                }
                val hero = focused ?: listed.firstOrNull { it.date >= AGENDA_TODAY }
                hero?.let { AgendaItem(state, it, hero = true) }
                listed.filter { it != hero }.forEach { AgendaItem(state, it, hero = false) }
            }
            TabBar(selected = Tab.Agenda) { tab ->
                when (tab) {
                    Tab.Agenda -> Unit
                    Tab.Resultados -> state.navigate(Screen.Results, Transition.Dissolve)
                    Tab.Ideias -> state.navigate(Screen.Ideas, Transition.Dissolve)
                }
            }
        }
        AnimatedVisibility(
            visible = agenda.showToast,
            enter = slideInVertically(tween(220, easing = EaseOutStrong)) { it } + fadeIn(tween(160, easing = EaseOutStrong)),
            exit = slideOutVertically(tween(180, easing = EaseOutStrong)) { it } + fadeOut(tween(120)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = bottomInset + 88.dp),
        ) {
            AgendaToast(onUndo = agenda::undoLastGoing)
        }
    }
}

@Composable
private fun FilterRow(selected: AgendaFilter, onSelect: (AgendaFilter) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AgendaFilter.entries.forEach { option ->
            FilterChip(option.label, selected == option) { onSelect(option) }
        }
    }
}

/** Shown when the agenda is focused on one event (search result, org preview, invite landing). */
@Composable
private fun FocusBanner(onShowAll: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(InpelColors.primariaSuave)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            "Mostrando 1 evento · ",
            modifier = Modifier.weight(1f),
            style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
        )
        Box(Modifier.height(48.dp).noRippleClick(onShowAll), contentAlignment = Alignment.Center) {
            BasicText(
                "Ver toda a agenda",
                style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.primaria),
                softWrap = false,
            )
        }
    }
}

@Composable
private fun EmptyCard(filter: AgendaFilter, bairro: String, onShowAll: () -> Unit, onChangeBairro: () -> Unit) {
    val (title, body) = when (filter) {
        AgendaFilter.Todos -> "Nenhum evento aberto por enquanto." to
            "Os próximos eventos aparecem aqui quando forem publicados."
        AgendaFilter.Semana -> "Nenhum evento nos próximos 7 dias." to
            "Veja todos os eventos para ver o que vem depois."
        AgendaFilter.PertoDeMim -> "Nenhum evento em $bairro ou no Centro." to
            "Mude seu bairro para ver os eventos de outro lugar."
    }
    Column(
        Modifier.fillMaxWidth().cardSurface().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(title, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
        BasicText(body, style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave))
        when (filter) {
            AgendaFilter.Todos -> Unit
            AgendaFilter.Semana -> EmptyAction("Ver todos os eventos", onShowAll)
            AgendaFilter.PertoDeMim -> EmptyAction("Mudar meu bairro", onChangeBairro)
        }
    }
}

@Composable
private fun EmptyAction(label: String, onClick: () -> Unit) {
    Row(
        Modifier.noRippleClick(onClick).height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
    }
}

@Composable
private fun AgendaItem(state: AppState, event: AgendaEvent, hero: Boolean) {
    val agenda = state.agenda
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (event.status == EventStatus.EmRevisao) {
            TagPill("Prévia · em revisão", R.drawable.ic_hourglass_top, InpelColors.amareloSuave)
        }
        if (hero) {
            AgendaHeroCard(
                event = event,
                attendees = agenda.attendees(event),
                going = agenda.isGoing(event),
                onGoingChange = { agenda.setGoing(event, it) },
                onInvite = {
                    agenda.invite = event
                    state.navigate(Screen.Invite)
                },
                onHost = { state.navigate(Screen.OrgProfile) },
                onOpen = { state.openEvent(event.id) },
            )
        } else {
            AgendaCompactCard(
                event = event,
                onHost = { state.navigate(Screen.OrgProfile) },
                onOpen = { state.openEvent(event.id) },
            )
        }
    }
}
