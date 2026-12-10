package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.EventCheck
import br.ufpel.inpel.hub.ui.components.EventDraft
import br.ufpel.inpel.hub.ui.components.EventFormFields
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.digitosData
import br.ufpel.inpel.hub.ui.components.primeiraDataLivre
import br.ufpel.inpel.hub.ui.components.verificar
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

@Composable
fun OrgHostIdeaScreen(state: AppState) {
    val idea = state.orgPanel.hostIdeaId?.let(state.ideas::byId)
    val draft = remember(idea?.id) {
        EventDraft(
            initialName = idea?.title.orEmpty(),
            initialDate = primeiraDataLivre(state.agenda).digitosData(),
            initialTime = "10h às 12h",
            initialPlace = "Parque Tecnológico, sala 2",
            initialSeats = "40",
        )
    }
    var tentou by remember { mutableStateOf(false) }
    var enviado by remember { mutableStateOf(false) }
    val erros = (draft.verificar(AGENDA_TODAY) as? EventCheck.Invalido)?.erros
    fun enviar() {
        if (enviado || idea == null) return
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
            ideaId = idea.id,
        )
        state.orgPanel.lastEventId = criado.id
        state.navigate(Screen.OrgEventSent)
    }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Hospedar ideia")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (idea != null) OriginCard(author = idea.author, title = idea.title)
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

@Composable
private fun OriginCard(author: String, title: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(InpelColors.primariaSuave)
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InpelIcon(R.drawable.ic_lightbulb_5, 20.dp, InpelColors.primaria)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText("Ideia de $author", style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.suave))
            BasicText(title, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
        }
    }
}
