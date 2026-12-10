package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Comment
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.abrirAgenda
import br.ufpel.inpel.hub.nav.eventoDaIdeia
import br.ufpel.inpel.hub.nav.ideiaHospedada
import br.ufpel.inpel.hub.ui.components.Avatar
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EventSummaryRow
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.HostedBadge
import br.ufpel.inpel.hub.ui.components.IdeaStatusTag
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgIdeaDetailScreen(state: AppState) {
    val ideas = state.ideas
    val idea = state.orgPanel.hostIdeaId?.let(ideas::byId)
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Ideia")
        if (idea != null) {
            val hospedada = state.ideiaHospedada(idea)
            val evento = state.agenda.eventoDaIdeia(idea)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(idea.initials, 40.dp, idea.avatar, inter(14.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
                    Column(Modifier.weight(1f)) {
                        BasicText(idea.author, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                        BasicText(idea.meta, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave), softWrap = false)
                    }
                    IdeaStatusTag(idea, hospedada)
                }

                BasicText(idea.title, style = poppins(24.sp, 30.sp, InpelColors.texto))
                BasicText(idea.body, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    InpelIcon(R.drawable.ic_favorite_7, 18.dp, InpelColors.rosa)
                    BasicText(ideas.likes(idea).toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                    InpelIcon(R.drawable.ic_chat_bubble_5, 18.dp, InpelColors.suave)
                    BasicText(ideas.commentCount(idea).toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                }

                BasicText("Comentários (${ideas.commentCount(idea)})", style = poppins(16.sp, 24.sp, InpelColors.texto))
                val comentarios = ideas.comments(idea)
                if (comentarios.isEmpty()) {
                    BasicText("Ainda não há comentários.", style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
                } else {
                    comentarios.forEach { CommentRow(it) }
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (hospedada) {
                    if (evento != null) {
                        DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                            BasicText("Evento desta ideia", style = poppins(16.sp, 24.sp, InpelColors.texto))
                            EventSummaryRow(evento) { state.abrirAgenda(evento.id) }
                        }
                    }
                    HostedBadge()
                } else {
                    PanelButton(
                        label = "Hospedar esta ideia",
                        container = InpelColors.primaria,
                        contentColor = InpelColors.sobrePrimaria,
                        modifier = Modifier.fillMaxWidth(),
                        icon = R.drawable.ic_lightbulb_5,
                        onClick = {
                            state.navigate(Screen.OrgHostIdea)
                        },
                    )
                }
            }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Avatar(comment.initials, 40.dp, comment.avatar, inter(14.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(comment.name, style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                BasicText("· ${comment.whenLabel}", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave), softWrap = false)
            }
            BasicText(comment.text, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
        }
    }
}
