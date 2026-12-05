package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.AppBar
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.Tab
import br.ufpel.inpel.hub.ui.components.TabBar
import br.ufpel.inpel.hub.ui.components.cardShadow
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.selectIdeasTab
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val CardShape = RoundedCornerShape(20.dp)
private val PillShape = RoundedCornerShape(22.dp)

/**
 * Spec 08 family (08 / 08b / 08c): the two like buttons are driven by AppState,
 * so the screen shows the liked or unliked look from the state flags.
 */
@Composable
fun IdeasScreen(state: AppState) {
    var sort by remember { mutableIntStateOf(0) }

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
                        Modifier
                            .height(44.dp)
                            .background(InpelColors.primaria, PillShape)
                            .noRippleClick { state.navigate(Screen.ProposeIdea) }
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

            // 365dp of chips in a 358dp column: the design lets the row overrun the right padding.
            Row(
                Modifier.wrapContentWidth(Alignment.Start, unbounded = true),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Mais votadas", "Recentes", "Meu bairro").forEachIndexed { i, label ->
                    FilterChip(label, selected = sort == i, onClick = { sort = i })
                }
            }

            IdeaCard(onClick = { state.navigate(Screen.IdeaDetail) }) {
                IdeaCardTop(
                    initials = "MS",
                    avatar = InpelColors.laranjaSuave,
                    name = "Maria Silva",
                    meta = "Três Vendas · há 2 dias",
                    statusPill = {
                        StatusPill("Em análise", R.drawable.ic_schedule_2, InpelColors.amareloSuave)
                    },
                )
                IdeaText("Laboratório aberto no Parque Tecnológico", "Moradores testam protótipos das startups.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LikeButton(
                        count = if (state.likedIdea1) 48 else 47,
                        liked = state.likedIdea1,
                        onClick = { state.likedIdea1 = !state.likedIdea1 },
                    )
                    CommentButton(count = "${12 + state.myComments.size}", onClick = { state.navigate(Screen.IdeaDetail) })
                }
            }

            IdeaCard {
                IdeaCardTop(
                    initials = "JP",
                    avatar = InpelColors.verdeSuave,
                    name = "João Pereira",
                    meta = "Areal · há 5 dias",
                    statusPill = {
                        StatusPill("Levada ao Board", R.drawable.ic_check_4, InpelColors.verdeSuave)
                    },
                )
                IdeaText("Desafios reais dos bairros", "Startups e a UFPel ajudam a resolver.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LikeButton(
                        count = if (state.likedIdea2) 32 else 31,
                        liked = state.likedIdea2,
                        onClick = { state.likedIdea2 = !state.likedIdea2 },
                    )
                    CommentButton(count = "7", onClick = { state.navigate(Screen.IdeaDetail) })
                }
            }

            IdeaCard {
                IdeaCardTop(
                    initials = "AL",
                    avatar = InpelColors.primariaSuave,
                    name = "Ana Lima",
                    meta = "Centro · há 1 semana",
                    statusPill = null,
                )
                IdeaText(
                    "Mentoria de inovação para o comércio local",
                    "Empresas juniores ajudam lojas do bairro a usar tecnologia.",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LikeButton(count = 22, liked = false, onClick = {})
                    CommentButton(count = "4", onClick = {})
                }
            }
        }

        TabBar(selected = Tab.Ideias, onSelect = { selectIdeasTab(state, it) })
    }
}

@Composable
private fun IdeaCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .cardShadow(CardShape)
            .background(InpelColors.superficie, CardShape)
            .strokeInside(1.dp, InpelColors.bordaCartao, CardShape)
            .then(if (onClick != null) Modifier.noRippleClick(onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun IdeaCardTop(
    initials: String,
    avatar: Color,
    name: String,
    meta: String,
    statusPill: (@Composable () -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().height(40.dp),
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
                BasicText(
                    name,
                    style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto),
                    softWrap = false,
                )
                BasicText(
                    meta,
                    style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                    softWrap = false,
                )
            }
        }
        statusPill?.invoke()
    }
}

@Composable
private fun StatusPill(label: String, icon: Int, container: Color) {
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
private fun IdeaText(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BasicText(title, style = poppins(20.sp, 26.sp, InpelColors.texto))
        BasicText(body, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
    }
}

/** Liked: rosa-suave fill, rosa heart, texto count. Unliked: border, suave heart and count. */
@Composable
private fun LikeButton(count: Int, liked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .height(44.dp)
            .then(
                if (liked) Modifier.background(InpelColors.rosaSuave, PillShape)
                else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, PillShape),
            )
            .noRippleClick(onClick)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(
            if (liked) R.drawable.ic_favorite else R.drawable.ic_favorite_2,
            22.dp,
            if (liked) InpelColors.rosa else InpelColors.suave,
        )
        BasicText(
            "$count",
            style = inter(15.sp, 20.sp, FontWeight.SemiBold, if (liked) InpelColors.texto else InpelColors.suave),
            softWrap = false,
        )
    }
}

@Composable
private fun CommentButton(count: String, onClick: () -> Unit) {
    Row(
        Modifier
            .height(44.dp)
            .strokeInside(1.5.dp, InpelColors.bordaControle, PillShape)
            .noRippleClick(onClick)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        InpelIcon(R.drawable.ic_chat_bubble, 22.dp, InpelColors.suave)
        BasicText(count, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave), softWrap = false)
    }
}
