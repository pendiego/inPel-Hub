package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.Avatar
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.cardShadow
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins
import kotlinx.coroutines.delay

/** Ideia e comentários: 09 base, 09b (unliked), 09c (typing), 09d (published toast), all in-place on AppState. */
@Composable
fun IdeaDetailScreen(state: AppState) {
    var text by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    var toastShown by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val typing = focused || text.isNotEmpty()
    val liked = state.likedIdea1
    val likes = 47 + if (liked) 1 else 0

    LaunchedEffect(toastShown) {
        if (toastShown) {
            delay(2500)
            toastShown = false
        }
    }

    fun send() {
        val comment = text.trim()
        if (comment.isEmpty()) return
        state.myComments.add(comment)
        text = ""
        focusManager.clearFocus()
        toastShown = true
    }

    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize().keyboardPadding()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Ideia")
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar("MS", 40.dp, InpelColors.laranjaSuave, inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
                        Column(Modifier.weight(1f)) {
                            BasicText("Maria Silva", style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                            BasicText("Três Vendas · há 2 dias", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                        }
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            InpelIcon(R.drawable.ic_more_horiz, 24.dp, InpelColors.texto)
                        }
                    }
                    TagPill("Em análise", R.drawable.ic_schedule_2, InpelColors.amareloSuave)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BasicText("Laboratório aberto no Parque Tecnológico", style = poppins(24.sp, 30.sp, InpelColors.texto))
                        BasicText(
                            "Moradores testam protótipos das startups. Um sábado por mês, com startups do Parque e da incubadora Conectar.",
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val likeShape = RoundedCornerShape(12.dp)
                        Row(
                            Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(likeShape)
                                .background(if (liked) InpelColors.rosaSuave else InpelColors.superficie)
                                .then(if (liked) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.primaria, likeShape))
                                .noRippleClick { state.likedIdea1 = !state.likedIdea1 }
                                .padding(start = 14.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InpelIcon(
                                if (liked) R.drawable.ic_favorite_3 else R.drawable.ic_favorite_5,
                                24.dp,
                                if (liked) InpelColors.rosa else InpelColors.primaria,
                            )
                            BasicText(
                                if (liked) "Você curtiu · $likes" else "Curtir · $likes",
                                style = inter(16.sp, 24.sp, FontWeight.SemiBold, if (liked) InpelColors.texto else InpelColors.primaria),
                                softWrap = false,
                            )
                        }
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .strokeInside(1.5.dp, InpelColors.primaria, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            InpelIcon(R.drawable.ic_person_add_3, 22.dp, InpelColors.primaria)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        BasicText("Comentários (${12 + state.myComments.size})", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                        BasicText("Regras", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria))
                    }
                    for (comment in state.myComments.asReversed()) {
                        CommentItem("DR", InpelColors.primariaSuave, "Diego Ruas", "agora", comment, 0)
                    }
                    CommentItem("RC", InpelColors.rosaSuave, "Rita Costa", "há 1 dia", "Eu iria! Nunca entrei no Parque e nem sei o que fazem lá dentro.", 9)
                    CommentItem("PS", InpelColors.amareloSuave, "Paulo Souza", "há 1 dia", "Podia ter ônibus saindo dos bairros, senão só vai quem mora perto.", 6)
                    CommentItem("LM", InpelColors.verdeSuave, "Lúcia Moraes", "há 3 h", "Apoio! E depois mostrar o que mudou com a opinião de quem foi.", 2)
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .dropShadow(RectangleShape, Shadow(radius = 0.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-1).dp)))
                    .dropShadow(RectangleShape, Shadow(radius = 24.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-8).dp)))
                    .background(InpelColors.superficie)
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(InpelColors.superficie)
                            .strokeInside(
                                if (typing) 2.dp else 1.5.dp,
                                if (typing) InpelColors.primaria else InpelColors.bordaControle,
                                RoundedCornerShape(22.dp),
                            )
                            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = if (typing) 16.dp else 12.dp),
                    ) {
                        BasicTextField(
                            value = text,
                            onValueChange = { text = it },
                            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
                            textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                            cursorBrush = SolidColor(InpelColors.primaria),
                            decorationBox = { inner ->
                                Box {
                                    if (text.isEmpty()) {
                                        BasicText("Escreva um comentário…", style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder))
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(InpelColors.primaria).noRippleClick { send() },
                        contentAlignment = Alignment.Center,
                    ) {
                        InpelIcon(R.drawable.ic_send_2, 22.dp, InpelColors.sobrePrimaria)
                    }
                }
                BasicText("Comente com respeito. Ofensas são removidas.", style = inter(13.sp, 16.sp, FontWeight.Medium, InpelColors.suave))
            }
            HomeIndicatorSpacer()
        }
        if (toastShown) {
            val toastShape = RoundedCornerShape(12.dp)
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 122.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .cardShadow(toastShape)
                    .clip(toastShape)
                    .background(InpelColors.texto)
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                InpelIcon(R.drawable.ic_check_2, 20.dp, InpelColors.verde)
                BasicText("Comentário publicado.", style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.sobrePrimaria))
            }
        }
    }
}

@Composable
private fun CommentItem(initials: String, fill: Color, name: String, time: String, text: String, likes: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar(initials, 36.dp, fill, inter(13.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(name, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                BasicText("· $time", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
            }
            BasicText(text, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
            var liked by remember { mutableStateOf(false) }
            Row(Modifier.height(36.dp), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.fillMaxHeight().noRippleClick { liked = !liked },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InpelIcon(
                        if (liked) R.drawable.ic_favorite_6 else R.drawable.ic_favorite_4,
                        18.dp,
                        if (liked) InpelColors.rosa else InpelColors.suave,
                    )
                    BasicText("Curtir · ${likes + if (liked) 1 else 0}", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                }
                BasicText("Responder", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
            }
        }
    }
}
