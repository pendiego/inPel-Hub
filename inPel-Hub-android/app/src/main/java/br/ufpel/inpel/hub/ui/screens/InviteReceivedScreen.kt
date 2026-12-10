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
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.CardContainer
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.EventTag
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.MetaRow
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun InviteReceivedScreen(state: AppState) {
    val agenda = state.agenda
    val event = agenda.invite
    val hosted = event.host != null
    val inviter = state.displayName.substringBefore(' ')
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
                        "$inviter te convidou para um evento aberto",
                        style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em),
                    )
                }
                CardContainer {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DateBadge(event.month, event.day, event.weekday)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EventTag(event.kind)
                            BasicText(event.title, style = poppins(20.sp, 26.sp, InpelColors.texto))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaRow(R.drawable.ic_location_on, event.place)
                        MetaRow(R.drawable.ic_schedule, event.time)
                        MetaRow(R.drawable.ic_group, "${agenda.attendees(event)} pessoas vão")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActionButton(
                            label = "Quero ir",
                            icon = R.drawable.ic_check_2,
                            container = InpelColors.primaria,
                            contentColor = InpelColors.sobrePrimaria,
                            modifier = Modifier.width(132.dp),
                            onClick = {
                                if (hosted) {
                                    state.navigate(Screen.InviteSignIn)
                                } else {
                                    agenda.setGoing(event, true)
                                    agenda.focusId = null
                                    state.navigate(Screen.Agenda, Transition.Dissolve)
                                }
                            },
                        )
                        if (!hosted) {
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
                }
                GuaranteeRow()
                WhatIsInpelBox()
                if (!hosted) {
                    ActionButton(
                        label = "Ver toda a agenda",
                        icon = R.drawable.ic_calendar_month_4,
                        container = InpelColors.superficie,
                        contentColor = InpelColors.primaria,
                        modifier = Modifier.fillMaxWidth(),
                        border = InpelColors.primaria,
                        hPad = 20.dp,
                        onClick = {
                            agenda.focusId = null
                            state.navigate(Screen.Agenda, Transition.Dissolve)
                        },
                    )
                }
            }
            HomeIndicatorSpacer()
        }
    }
}

@Composable
private fun GuaranteeRow() {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InpelIcon(R.drawable.ic_verified_user, 20.dp, InpelColors.verdeEscuro)
        BasicText(
            "Entrada gratuita. Entre com sua conta para confirmar presença.",
            modifier = Modifier.weight(1f),
            style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto),
        )
    }
}

@Composable
private fun WhatIsInpelBox() {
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
}
