package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** 05 Resultados: event filter chips, outcome tiles, decisions and the results tab bar. */
@Composable
fun ResultsScreen(state: AppState) {
    val events = listOf("Workshop · 4 nov", "Encontro · 6 out")
    var selected by remember { mutableStateOf(events[0]) }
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { label ->
                        FilterChip(label, selected == label, onClick = { selected = label })
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberTile("38", "pessoas vieram", R.drawable.ic_groups_2, InpelColors.laranjaSuave)
                        NumberTile("14", "ideias surgiram", R.drawable.ic_lightbulb, InpelColors.amareloSuave)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberTile("9", "bairros presentes", R.drawable.ic_location_city, InpelColors.verdeSuave)
                        NumberTile("12", "pessoas novas", R.drawable.ic_person_add_2, InpelColors.rosaSuave)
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
                    listOf(
                        "Criar um grupo sobre acessibilidade nas calçadas",
                        "Repetir o encontro todo mês, com agenda aqui",
                        "Levar 3 ideias dos moradores ao Board do inPel",
                    ).forEachIndexed { index, text ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier.size(28.dp).background(InpelColors.verde, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText("${index + 1}", style = inter(14.sp, 16.sp, FontWeight.Bold, InpelColors.texto))
                            }
                            BasicText(
                                text,
                                modifier = Modifier.weight(1f),
                                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                            )
                        }
                    }
                    Row(
                        Modifier.height(32.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText("Ver as 5 decisões", softWrap = false, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria))
                        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.primaria)
                    }
                }
            }
            TabBar(selected = Tab.Resultados) { tab ->
                when (tab) {
                    Tab.Agenda -> state.navigate(Screen.Agenda, Transition.Dissolve)
                    Tab.Ideias -> state.navigate(Screen.Ideas, Transition.Dissolve)
                    Tab.Resultados -> Unit
                }
            }
        }
    }
}

@Composable
private fun RowScope.NumberTile(number: String, label: String, icon: Int, fill: Color) {
    Column(
        Modifier
            .weight(1f)
            .background(fill, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText(number, style = poppins(36.sp, 40.sp, InpelColors.texto))
            InpelIcon(icon, 24.dp, InpelColors.texto)
        }
        BasicText(label, style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
    }
}
