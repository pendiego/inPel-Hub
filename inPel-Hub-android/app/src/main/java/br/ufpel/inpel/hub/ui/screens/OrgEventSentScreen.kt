package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.ORG_NAME
import br.ufpel.inpel.hub.nav.abrirAgenda
import br.ufpel.inpel.hub.nav.voltarAoPainel
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EventSummaryRow
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.components.popIn
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgEventSentScreen(state: AppState) {
    val evento = state.orgPanel.lastEventId?.let(state.agenda::byId)
    val ideia = evento?.ideaId?.let(state.ideas::byId)
    val daIdeia = ideia != null
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back)
        Column(
            Modifier
                .weight(1f)
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.popIn()
                    .size(if (daIdeia) 72.dp else 96.dp)
                    .clip(CircleShape)
                    .background(InpelColors.verdeSuave),
                contentAlignment = Alignment.Center,
            ) {
                if (daIdeia) {
                    InpelIcon(R.drawable.ic_check_circle_3, 36.dp, InpelColors.verdeEscuro)
                } else {
                    InpelIcon(R.drawable.ic_check_circle_4, 48.dp, InpelColors.verdeEscuro)
                }
            }
            BasicText(
                "Evento enviado para revisão",
                Modifier.fillMaxWidth(),
                style = if (daIdeia) {
                    poppins(32.sp, 38.sp, InpelColors.texto).centered()
                } else {
                    poppins(30.sp, 36.sp, InpelColors.texto).centered()
                },
            )
            BasicText(
                if (ideia != null) {
                    "A equipe do inPel confere e publica na agenda com o selo “Organizado por $ORG_NAME”. A ideia “${ideia.title}” passa a mostrar “Hospedada por $ORG_NAME”."
                } else {
                    "A equipe do inPel confere e publica na agenda como Organizado por $ORG_NAME."
                },
                Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            if (evento != null) {
                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    EventSummaryRow(evento)
                }
            }
            if (daIdeia) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(InpelColors.primariaSuave)
                        .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    InpelIcon(R.drawable.ic_info, 20.dp, InpelColors.primaria)
                    BasicText(
                        "A resposta chega no WhatsApp do responsável.",
                        Modifier.weight(1f),
                        style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            PanelButton(
                label = "Voltar ao painel",
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                onClick = { state.voltarAoPainel() },
            )
            if (evento != null) {
                PanelButton(
                    label = "Ver como aparece na agenda",
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    onClick = { state.abrirAgenda(evento.id) },
                )
            }
        }
        HomeIndicatorSpacer()
    }
}
