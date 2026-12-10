package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.nav.resultsEvents
import br.ufpel.inpel.hub.nav.resultsFor
import br.ufpel.inpel.hub.nav.EventResults
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.DecisionMarker
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.NumberTile
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.TextLink
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.shareText
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** 05 Resultados: event filter chips, outcome tiles, decisions and the results tab bar. */
@Composable
fun ResultsScreen(state: AppState) {
    val context = LocalContext.current
    val results: EventResults = resultsFor(state.resultsEvent)
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            AppBar(onProfile = { state.navigate(Screen.Profile) }, showSearch = false)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText("Resultados", style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em))
                    BasicText(
                        "O que cada encontro aberto gerou.",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                    )
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    resultsEvents.forEach { event ->
                        FilterChip(event.label, state.resultsEvent == event.label) { state.resultsEvent = event.label }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberTile(results.people, "pessoas vieram", R.drawable.ic_groups_2, InpelColors.laranjaSuave)
                        NumberTile(results.ideas, "ideias surgiram", R.drawable.ic_lightbulb, InpelColors.amareloSuave)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberTile(results.bairros, "bairros presentes", R.drawable.ic_location_city, InpelColors.verdeSuave)
                        NumberTile(results.newPeople, "pessoas novas", R.drawable.ic_person_add_2, InpelColors.rosaSuave)
                    }
                }
                Column(
                    Modifier.fillMaxWidth().cardSurface().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicText(
                        "Decisões do encontro",
                        style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                    )
                    results.decisions.take(3).forEachIndexed { index, text ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DecisionMarker(index + 1)
                            BasicText(
                                text,
                                modifier = Modifier.weight(1f),
                                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                            )
                        }
                    }
                    TextLink("Ver as ${results.decisions.size} decisões") { state.navigate(Screen.Decisions) }
                }
                ActionButton(
                    label = "Compartilhar resultados",
                    icon = R.drawable.ic_share,
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    hPad = 20.dp,
                    onClick = { context.shareText(results.shareSummary(), "Compartilhar resultados") },
                )
                TextLink("Ver ideias que surgiram") { state.navigate(Screen.Ideas) }
            }
            TabBar(selected = Tab.Resultados) { tab ->
                when (tab) {
                    Tab.Agenda -> {
                        state.agenda.focusId = null
                        state.navigate(Screen.Agenda, Transition.Dissolve)
                    }
                    Tab.Ideias -> state.navigate(Screen.Ideas, Transition.Dissolve)
                    Tab.Resultados -> Unit
                }
            }
        }
    }
}
