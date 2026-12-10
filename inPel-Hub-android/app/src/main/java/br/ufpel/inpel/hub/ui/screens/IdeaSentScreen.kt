package br.ufpel.inpel.hub.ui.screens

import br.ufpel.inpel.hub.ui.components.popIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.nav.lastProposal
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.cardShadow
import br.ufpel.inpel.hub.ui.components.extraBody
import br.ufpel.inpel.hub.ui.components.selectIdeasTab
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Spec 07: idea sent confirmation for [lastProposal]. Scroll region keeps the actions reachable when they overflow. */
@Composable
fun IdeaSentScreen(state: AppState) {
    val proposal = requireNotNull(lastProposal) { "Ideia enviada aberta sem proposta" }
    val idea = proposal.idea
    val cardShape = RoundedCornerShape(20.dp)

    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        AppBar(onProfile = { state.navigate(Screen.Profile) }, showSearch = false)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.popIn().size(96.dp).clip(CircleShape).background(InpelColors.verdeSuave),
                    contentAlignment = Alignment.Center,
                ) {
                    InpelIcon(R.drawable.ic_check_3, 48.dp, InpelColors.verdeEscuro)
                }
                Spacer(Modifier.height(4.dp))
                BasicText(
                    "Ideia enviada",
                    style = poppins(28.sp, 32.sp, InpelColors.texto).copy(textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth(),
                    softWrap = false,
                )
                BasicText(
                    "Obrigado! Sua ideia já aparece em Ideias da cidade para as pessoas curtirem e comentarem." +
                        if (proposal.replyLabel.isEmpty()) "" else " A resposta da equipe chega pelo seu ${proposal.replyLabel}.",
                    style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).copy(textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .cardShadow(cardShape)
                    .background(InpelColors.superficie, cardShape)
                    .strokeInside(1.dp, InpelColors.bordaCartao, cardShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BasicText(
                    "Sua ideia",
                    style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                    softWrap = false,
                )
                BasicText(idea.title, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                idea.extraBody()?.let { BasicText(it, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto)) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InpelIcon(R.drawable.ic_location_on, 20.dp, InpelColors.suave)
                    BasicText(
                        idea.bairro,
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                        softWrap = false,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionButton(
                    label = "Ver ideias da cidade",
                    icon = R.drawable.ic_forum_2,
                    container = InpelColors.primaria,
                    contentColor = InpelColors.sobrePrimaria,
                    modifier = Modifier.fillMaxWidth(),
                    hPad = 20.dp,
                    onClick = { state.navigate(Screen.Ideas, Transition.Dissolve) },
                )
                ActionButton(
                    label = "Ver minha ideia",
                    icon = R.drawable.ic_chat_bubble_3,
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    hPad = 20.dp,
                    onClick = { state.openIdea(idea.id) },
                )
                ActionButton(
                    label = "Propor outra ideia",
                    icon = R.drawable.ic_lightbulb_2,
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    hPad = 20.dp,
                    onClick = { state.navigate(Screen.ProposeIdea, Transition.Dissolve) },
                )
            }
        }

        TabBar(selected = Tab.Ideias, onSelect = { selectIdeasTab(state, it) })
    }
}
