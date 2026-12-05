package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.CardContainer
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.MetaRow
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.cardShadow
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Agenda 01 / 02: [AppState.goingCard1] swaps the card 1 button, attendance and the toast. */
@Composable
fun AgendaScreen(state: AppState) {
    val bottomInset = maxOf(24.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            AppBar(onProfile = { state.navigate(Screen.Profile) })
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
                        "Eventos de inovação abertos a qualquer pessoa. Gratuitos e sem cadastro.",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var filter by remember { mutableStateOf("Todos") }
                    for (label in listOf("Todos", "Esta semana", "Perto de mim")) {
                        FilterChip(label, filter == label) { filter = label }
                    }
                }
                EventCard(
                    day = "10",
                    weekday = "QUI",
                    tagLabel = "Encontro",
                    tagIcon = R.drawable.ic_groups,
                    tagFill = InpelColors.laranjaSuave,
                    title = "Café com inovação:\no que é o inPel?",
                    place = "Mercado Público, Centro",
                    time = "19h às 21h",
                    attendees = if (state.goingCard1) "24 pessoas vão" else "23 pessoas vão",
                ) {
                    GoingButtons(state.goingCard1, { state.goingCard1 = it }) { state.navigate(Screen.Invite) }
                }
                var goingCard2 by remember { mutableStateOf(false) }
                EventCard(
                    day = "13",
                    weekday = "SÁB",
                    tagLabel = "Oficina",
                    tagIcon = R.drawable.ic_handyman,
                    tagFill = InpelColors.rosaSuave,
                    title = "Ideias para um bairro\nmais acessível",
                    place = "Centro comunitário, Três Vendas",
                    time = "9h às 12h",
                    attendees = if (goingCard2) "12 pessoas vão" else "11 pessoas vão",
                ) {
                    GoingButtons(goingCard2, { goingCard2 = it }) { state.navigate(Screen.Invite) }
                }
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
            visible = state.goingCard1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = bottomInset + 88.dp),
        ) {
            WarningToast(onUndo = { state.goingCard1 = false })
        }
    }
}

@Composable
private fun RowScope.GoingButtons(going: Boolean, setGoing: (Boolean) -> Unit, onInvite: () -> Unit) {
    if (going) {
        ActionButton(
            "Você vai", R.drawable.ic_check_circle,
            InpelColors.verdeSuave, InpelColors.verdeEscuro,
            Modifier.width(132.dp),
            onClick = { setGoing(false) },
        )
    } else {
        ActionButton(
            "Quero ir", R.drawable.ic_check_2,
            InpelColors.primaria, InpelColors.sobrePrimaria,
            Modifier.width(132.dp),
            onClick = { setGoing(true) },
        )
    }
    // 02: once going, inviting becomes the primary action (filled); 01: outlined.
    ActionButton(
        "Convidar alguém", R.drawable.ic_person_add,
        if (going) InpelColors.primaria else InpelColors.superficie,
        if (going) InpelColors.sobrePrimaria else InpelColors.primaria,
        Modifier.weight(1f),
        border = if (going) null else InpelColors.primaria,
        hPad = 20.dp,
        onClick = onInvite,
    )
}

@Composable
private fun EventCard(
    day: String,
    weekday: String,
    tagLabel: String,
    tagIcon: Int,
    tagFill: Color,
    title: String,
    place: String,
    time: String,
    attendees: String,
    actions: @Composable RowScope.() -> Unit,
) {
    CardContainer {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateBadge("DEZ", day, weekday)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TagPill(tagLabel, tagIcon, tagFill)
                BasicText(title, style = poppins(20.sp, 26.sp, InpelColors.texto))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetaRow(R.drawable.ic_location_on, place)
            MetaRow(R.drawable.ic_schedule, time)
            MetaRow(R.drawable.ic_group, attendees)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), content = actions)
    }
}

/** Toast shown on Agenda 02 after "Quero ir". Undo returns to 01. */
@Composable
private fun WarningToast(onUndo: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.texto)
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        InpelIcon(R.drawable.ic_check_2, 20.dp, InpelColors.verde)
        BasicText(
            "Você está na lista.",
            modifier = Modifier.weight(1f),
            style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.sobrePrimaria),
        )
        Box(Modifier.size(82.dp, 44.dp).noRippleClick(onUndo), contentAlignment = Alignment.Center) {
            BasicText("Desfazer", style = inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.amarelo))
        }
    }
}
