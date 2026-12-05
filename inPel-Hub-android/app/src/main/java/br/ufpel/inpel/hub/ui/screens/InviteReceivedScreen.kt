package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.CardContainer
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.MetaRow
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** 04 Convite recebido: invitation card with RSVP actions, guarantee and what-is-inPel block. */
@Composable
fun InviteReceivedScreen(state: AppState) {
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            AppBar(onProfile = null, showSearch = false)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        InpelIcon(R.drawable.ic_mail, 20.dp, InpelColors.suave)
                        BasicText("Convite", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                    }
                    BasicText(
                        "Diego te convidou para um evento aberto",
                        style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em),
                    )
                }
                CardContainer {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DateBadge("DEZ", "10", "QUI")
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagPill("Encontro", R.drawable.ic_groups, InpelColors.laranjaSuave)
                            BasicText(
                                "Café com inovação:\no que é o inPel?",
                                style = poppins(20.sp, 26.sp, InpelColors.texto),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaRow(R.drawable.ic_location_on, "Mercado Público, Centro")
                        MetaRow(R.drawable.ic_schedule, "19h às 21h")
                        MetaRow(R.drawable.ic_group, "23 pessoas vão")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActionButton(
                            label = "Quero ir",
                            icon = R.drawable.ic_check_2,
                            container = InpelColors.primaria,
                            contentColor = InpelColors.sobrePrimaria,
                            modifier = Modifier.width(132.dp),
                            onClick = {
                                state.goingCard1 = true
                                state.navigate(Screen.Agenda, Transition.Dissolve)
                            },
                        )
                        ActionButton(
                            label = "Convidar alguém",
                            icon = R.drawable.ic_person_add,
                            container = InpelColors.superficie,
                            contentColor = InpelColors.primaria,
                            modifier = Modifier.weight(1f),
                            border = InpelColors.primaria,
                            hPad = 20.dp,
                            onClick = { state.navigate(Screen.Invite) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    InpelIcon(R.drawable.ic_verified_user, 20.dp, InpelColors.verdeEscuro)
                    BasicText(
                        "Entrada gratuita. Não precisa de cadastro.",
                        modifier = Modifier.weight(1f),
                        style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto),
                    )
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(InpelColors.primariaSuave, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasicText("O que é o inPel Hub?", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    BasicText(
                        "O inPel reúne universidades, empresas, prefeitura e moradores para pensar a inovação em Pelotas. Veja a agenda e participe quando quiser.",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                    )
                }
                ActionButton(
                    label = "Ver toda a agenda",
                    icon = R.drawable.ic_calendar_month_2,
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    hPad = 20.dp,
                    onClick = { state.navigate(Screen.Agenda, Transition.Dissolve) },
                )
            }
            HomeIndicatorSpacer()
        }
    }
}
