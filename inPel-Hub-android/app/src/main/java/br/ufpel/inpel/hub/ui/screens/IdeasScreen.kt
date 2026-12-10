package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.IdeaSort
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.IdeaCard
import br.ufpel.inpel.hub.ui.components.IdeaCardTop
import br.ufpel.inpel.hub.ui.components.IdeaCommentButton
import br.ufpel.inpel.hub.ui.components.IdeaLikeButton
import br.ufpel.inpel.hub.ui.components.IdeaText
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.extraBody
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.selectIdeasTab
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Ideias da cidade (08): the list is derived from [AppState.ideas] and the chosen sort. */
@Composable
fun IdeasScreen(state: AppState) {
    val ideas = state.ideas
    val shown: List<Idea> = when (ideas.sortMode) {
        IdeaSort.MaisVotadas -> ideas.all.sortedByDescending(ideas::likes)
        IdeaSort.Recentes -> ideas.all
        IdeaSort.MeuBairro -> ideas.all.filter { it.bairro == state.bairro }
    }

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
            IdeasHeader(onPropose = { state.navigate(Screen.ProposeIdea) })

            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IdeaSort.entries.forEach { sort ->
                    FilterChip(sort.label, selected = ideas.sortMode == sort, onClick = { ideas.sortMode = sort })
                }
            }

            if (shown.isEmpty()) {
                NeighborhoodEmpty(bairro = state.bairro, onPropose = { state.navigate(Screen.ProposeIdea) })
            } else {
                shown.forEach { IdeaListCard(state, it) }
            }
        }

        TabBar(selected = Tab.Ideias, onSelect = { selectIdeasTab(state, it) })
    }
}

@Composable
private fun IdeaListCard(state: AppState, idea: Idea) {
    val ideas = state.ideas
    IdeaCard(onClick = { state.openIdea(idea.id) }) {
        IdeaCardTop(
            initials = idea.initials,
            avatar = idea.avatar,
            name = idea.author,
            meta = idea.meta,
            status = idea.status,
        )
        val host = idea.hostedBy
        if (host != null) TagPill("Hospedada por $host", R.drawable.ic_apartment, InpelColors.primariaSuave)
        IdeaText(idea.title, idea.extraBody())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IdeaLikeButton(count = ideas.likes(idea), liked = ideas.isLiked(idea), onClick = { ideas.toggleLike(idea) })
            IdeaCommentButton(count = "${ideas.commentCount(idea)}", onClick = { state.openIdea(idea.id) })
        }
    }
}

@Composable
private fun NeighborhoodEmpty(bairro: String, onPropose: () -> Unit) {
    IdeaCard {
        BasicText(
            "Nenhuma ideia do seu bairro ainda",
            style = poppins(20.sp, 26.sp, InpelColors.texto),
        )
        BasicText(
            "Seja a primeira pessoa a propor uma ideia para $bairro.",
            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
        )
        ActionButton(
            label = "Propor ideia",
            icon = R.drawable.ic_add,
            container = InpelColors.primaria,
            contentColor = InpelColors.sobrePrimaria,
            modifier = Modifier.fillMaxWidth(),
            hPad = 20.dp,
            onClick = onPropose,
        )
    }
}

@Composable
private fun IdeasHeader(onPropose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                "Ideias da cidade",
                modifier = Modifier.weight(1f),
                style = poppins(28.sp, 32.sp, InpelColors.texto, letterSpacing = (-0.01).em),
                softWrap = false,
            )
            Row(
                Modifier.pressableClick(onPropose)
                    .height(44.dp)
                    .background(InpelColors.primaria, RoundedCornerShape(22.dp))
                    .padding(start = 12.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InpelIcon(R.drawable.ic_add, 20.dp, InpelColors.sobrePrimaria)
                BasicText(
                    "Propor",
                    style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.sobrePrimaria),
                    softWrap = false,
                )
            }
        }
        BasicText(
            "Curta as ideias que você apoia. As mais votadas vão ao Board do inPel.",
            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
        )
    }
}
