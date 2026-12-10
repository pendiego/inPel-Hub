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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.ideiaHospedada
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.HostedBadge
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.IdeaStatusTag
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgIdeasScreen(state: AppState) {
    val ideas = state.ideas
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Hospedar uma ideia")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BasicText("Escolha uma ideia", style = poppins(28.sp, 34.sp, InpelColors.texto))
            BasicText(
                "Hospede uma ideia da cidade como evento. As mais votadas aparecem primeiro.",
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
            )
            ideas.all.sortedByDescending { ideas.likes(it) }.forEach { idea ->
                IdeaHostCard(state, idea)
            }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun IdeaHostCard(state: AppState, idea: Idea) {
    val hospedada = state.ideiaHospedada(idea)
    Box(Modifier.noRippleClick { openIdea(state, idea) }) {
        DetailCard(gap = 8.dp, padding = PaddingValues(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText(
                    "${idea.author} · ${idea.bairro}",
                    Modifier.weight(1f),
                    style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                    softWrap = false,
                )
                IdeaStatusTag(idea, hospedada)
            }
            BasicText(idea.title, style = poppins(18.sp, 24.sp, InpelColors.texto))
            Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    InpelIcon(R.drawable.ic_favorite_7, 18.dp, InpelColors.rosa)
                    BasicText(state.ideas.likes(idea).toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                    InpelIcon(R.drawable.ic_chat_bubble_5, 18.dp, InpelColors.suave)
                    BasicText(state.ideas.commentCount(idea).toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                }
                Spacer(Modifier.weight(1f))
                if (hospedada) HostedBadge() else HostButton { hostIdea(state, idea) }
            }
        }
    }
}

private fun openIdea(state: AppState, idea: Idea) {
    state.orgPanel.hostIdeaId = idea.id
    state.navigate(Screen.OrgIdeaDetail)
}

private fun hostIdea(state: AppState, idea: Idea) {
    state.orgPanel.hostIdeaId = idea.id
    state.navigate(Screen.OrgHostIdea)
}

@Composable
private fun HostButton(onClick: () -> Unit) {
    Box(
        Modifier.pressableClick(onClick)
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(InpelColors.primaria)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText("Hospedar", style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.sobrePrimaria), softWrap = false)
    }
}
