package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.IdeaStatus
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val CardShape = RoundedCornerShape(20.dp)
private val PillShape = RoundedCornerShape(22.dp)

/** Tab bar routing shared by the idea screens: Ideias is the current tab, so it stays put. */
fun selectIdeasTab(state: AppState, tab: Tab) {
    when (tab) {
        Tab.Agenda -> {
            state.agenda.focusId = null
            state.navigate(Screen.Agenda, Transition.Dissolve)
        }
        Tab.Resultados -> state.navigate(Screen.Results, Transition.Dissolve)
        Tab.Ideias -> Unit
    }
}

val IdeaStatus.statusIcon: Int
    get() = when (this) {
        IdeaStatus.EmAnalise -> R.drawable.ic_schedule_2
        IdeaStatus.LevadaAoBoard -> R.drawable.ic_check_4
    }

val IdeaStatus.statusFill: Color
    get() = when (this) {
        IdeaStatus.EmAnalise -> InpelColors.amareloSuave
        IdeaStatus.LevadaAoBoard -> InpelColors.verdeSuave
    }

/** The idea body when it adds something to the title; null when it only repeats a one-line title. */
fun Idea.extraBody(): String? =
    body.takeIf { it.isNotBlank() && it.trimEnd('.', '…', ' ') != title.trimEnd('.', '…', ' ') }

@Composable
fun IdeaCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .cardShadow(CardShape)
            .background(InpelColors.superficie, CardShape)
            .strokeInside(1.dp, InpelColors.bordaCartao, CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun IdeaCardTop(
    initials: String,
    avatar: Color,
    name: String,
    meta: String,
    status: IdeaStatus?,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(40.dp).background(avatar, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(initials, style = inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.texto), softWrap = false)
            }
            Column(Modifier.weight(1f)) {
                BasicText(name, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
                BasicText(meta, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
            }
        }
        if (status != null) IdeaStatusPill(status.label, status.statusIcon, status.statusFill)
    }
}

@Composable
fun IdeaStatusPill(label: String, icon: Int, container: Color) {
    Row(
        Modifier
            .height(28.dp)
            .background(container, RoundedCornerShape(14.dp))
            .padding(start = 10.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(icon, 16.dp, InpelColors.texto)
        BasicText(label, style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
    }
}

@Composable
fun IdeaText(title: String, body: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BasicText(title, style = poppins(20.sp, 26.sp, InpelColors.texto))
        if (body != null) BasicText(body, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
    }
}

@Composable
fun IdeaLikeButton(count: Int, liked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick)
            .height(44.dp)
            .then(
                if (liked) Modifier.background(InpelColors.rosaSuave, PillShape)
                else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, PillShape),
            )
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(
            if (liked) R.drawable.ic_favorite else R.drawable.ic_favorite_2,
            22.dp,
            if (liked) InpelColors.rosa else InpelColors.suave,
            Modifier.popOnActivate(liked),
        )
        BasicText(
            "$count",
            style = inter(15.sp, 20.sp, FontWeight.SemiBold, if (liked) InpelColors.texto else InpelColors.suave),
            softWrap = false,
        )
    }
}

@Composable
fun IdeaCommentButton(count: String, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick)
            .height(44.dp)
            .strokeInside(1.5.dp, InpelColors.bordaControle, PillShape)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(R.drawable.ic_chat_bubble_3, 22.dp, InpelColors.suave)
        BasicText(count, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave), softWrap = false)
    }
}
