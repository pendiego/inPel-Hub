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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.ORG_NAME
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.abrirAgenda
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EventSummaryRow
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgPhotoTile
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.StatusTone
import br.ufpel.inpel.hub.ui.components.VerifiedName
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgPanelScreen(state: AppState) {
    val agenda = state.agenda
    val eventos = agenda.orgEvents
    val proximo = eventos.firstOrNull()
    val ideias = eventos.mapNotNull { it.ideaId }.distinct().size
    val pessoas = eventos.sumOf { agenda.attendees(it) }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(start = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText("Painel da organização", style = poppins(20.sp, 26.sp, InpelColors.texto), softWrap = false)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.height(44.dp).noRippleClick {
                    state.org.encerrarSessao()
                    state.navigate(Screen.OrgIntro)
                }.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText("Sair", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val logo = state.org.logoPublicado
                if (logo != null) {
                    OrgPhotoTile(logo, size = 64.dp, radius = 16.dp)
                } else {
                    Box(
                        Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(InpelColors.primariaSuave),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText("H8", style = poppins(22.sp, 28.sp, InpelColors.primaria))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    VerifiedName(ORG_NAME)
                    BasicText(state.orgPanel.tagline, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                }
                Box(
                    Modifier.pressableClick { state.navigate(Screen.OrgEditProfile) }
                        .size(44.dp)
                        .clip(CircleShape)
                        .strokeInside(1.5.dp, InpelColors.primaria, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    InpelIcon(R.drawable.ic_edit_5, 22.dp, InpelColors.primaria)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(eventos.size, "evento", "eventos", InpelColors.laranjaSuave, Modifier.weight(1f))
                StatTile(ideias, "ideia", "ideias", InpelColors.rosaSuave, Modifier.weight(1f))
                StatTile(pessoas, "pessoa", "pessoas", InpelColors.verdeSuave, Modifier.weight(1f))
            }

            if (state.orgPanel.photosInReview) ReviewBanner(state)

            if (proximo != null) {
                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    BasicText("Seu próximo evento", style = poppins(16.sp, 24.sp, InpelColors.texto))
                    EventSummaryRow(proximo) { state.abrirAgenda(proximo.id) }
                }
            }

            DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                BasicText("Seus eventos", style = poppins(16.sp, 24.sp, InpelColors.texto))
                if (eventos.isEmpty()) {
                    BasicText(
                        "Você ainda não tem eventos. Hospede uma ideia da cidade ou crie um evento do zero.",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                    )
                    PanelButton(
                        label = "Hospedar uma ideia",
                        container = InpelColors.primaria,
                        contentColor = InpelColors.sobrePrimaria,
                        modifier = Modifier.fillMaxWidth(),
                        icon = R.drawable.ic_lightbulb_5,
                        onClick = { state.navigate(Screen.OrgIdeas) },
                    )
                } else {
                    eventos.forEach { evento ->
                        EventSummaryRow(evento) { state.abrirAgenda(evento.id) }
                    }
                }
            }

            PanelButton(
                label = "Hospedar uma ideia",
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                icon = R.drawable.ic_lightbulb_5,
                onClick = { state.navigate(Screen.OrgIdeas) },
            )
            PanelButton(
                label = "Criar evento do zero",
                container = InpelColors.superficie,
                contentColor = InpelColors.primaria,
                modifier = Modifier.fillMaxWidth(),
                icon = R.drawable.ic_add,
                border = InpelColors.primaria,
                onClick = { state.navigate(Screen.OrgCreateEvent) },
            )
            PanelButton(
                label = "Entrar como cidadão",
                container = Color.Transparent,
                contentColor = InpelColors.primaria,
                modifier = Modifier.fillMaxWidth(),
                onClick = { state.navigate(Screen.SignIn) },
            )
        }
        HomeIndicatorSpacer()
    }
}

/** Photos sent for review. The public profile keeps the published ones until approval. */
@Composable
private fun ReviewBanner(state: AppState) {
    Column(
        Modifier.pressableClick { state.navigate(Screen.OrgProfile) }
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(InpelColors.amareloSuave)
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InpelIcon(R.drawable.ic_info, 20.dp, StatusTone.Amarelo.ink)
            BasicText(
                "Fotos e logo enviados para revisão. O perfil público mantém os atuais até a aprovação. Toque para ver o perfil público.",
                Modifier.weight(1f),
                style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier.pressableClick {
                    state.org.aprovarFotos()
                    state.orgPanel.photosInReview = false
                }.height(44.dp).padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText("Simular aprovação", style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
            }
        }
    }
}

@Composable
private fun StatTile(value: Int, singular: String, plural: String, fill: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(fill)
            .padding(12.dp),
    ) {
        BasicText(value.toString(), style = poppins(26.sp, 30.sp, InpelColors.texto))
        BasicText(if (value == 1) singular else plural, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
    }
}
