package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.EventCheck
import br.ufpel.inpel.hub.ui.components.EventDraft
import br.ufpel.inpel.hub.ui.components.EventFormFields
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.verificar
import br.ufpel.inpel.hub.ui.theme.InpelColors

@Composable
fun OrgCreateEventScreen(state: AppState) {
    val draft = remember { EventDraft("", "", "", "", "") }
    var tentou by remember { mutableStateOf(false) }
    var enviado by remember { mutableStateOf(false) }
    val erros = (draft.verificar(AGENDA_TODAY) as? EventCheck.Invalido)?.erros
    fun enviar() {
        if (enviado) return
        tentou = true
        val check = draft.verificar(AGENDA_TODAY)
        if (check !is EventCheck.Valido) return
        enviado = true
        val evento = check.evento
        val criado = state.agenda.submitOrgEvent(
            name = evento.name,
            kind = evento.kind,
            date = evento.date,
            time = evento.time,
            place = evento.place,
            seats = evento.seats,
            ideaId = null,
        )
        state.orgPanel.lastEventId = criado.id
        state.navigate(Screen.OrgEventSent)
    }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Criar evento")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        ) {
            EventFormFields(draft, erros = if (tentou) erros else null, onSubmit = ::enviar)
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
            PanelButton(
                label = "Enviar para revisão",
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                icon = R.drawable.ic_send_5,
                onClick = ::enviar,
            )
        }
        HomeIndicatorSpacer()
    }
}
