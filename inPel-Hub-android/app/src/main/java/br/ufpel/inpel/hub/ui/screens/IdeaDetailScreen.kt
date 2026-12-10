package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.Avatar
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.BottomSheetHost
import br.ufpel.inpel.hub.ui.components.CommentItem
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.SheetAction
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.ToastHost
import br.ufpel.inpel.hub.ui.components.extraBody
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.popOnActivate
import br.ufpel.inpel.hub.ui.components.rememberToast
import br.ufpel.inpel.hub.ui.components.startShare
import br.ufpel.inpel.hub.ui.components.statusFill
import br.ufpel.inpel.hub.ui.components.statusIcon
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val LikeShape = RoundedCornerShape(12.dp)
private val ComposerShape = RoundedCornerShape(22.dp)

/** Ideia e comentários (09): shows the idea in [AppState.detailIdeaId] with live likes and comments. */
@Composable
fun IdeaDetailScreen(state: AppState) {
    val idea = state.ideas.byId(state.detailIdeaId)
    if (idea == null) LeaveMissingIdea(state) else IdeaDetailContent(state, idea)
}

@Composable
private fun LeaveMissingIdea(state: AppState) {
    LaunchedEffect(Unit) { state.back() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdeaDetailContent(state: AppState, idea: Idea) {
    val ideas = state.ideas
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val toast = rememberToast()
    var text by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val typing = focused || text.isNotEmpty()
    val comments = ideas.comments(idea)
    // Comments already on screen when it opened stay put; ones added afterwards animate in.
    val shownAtOpen = remember(idea.id) { comments.mapTo(HashSet()) { it.id } }
    val liked = ideas.isLiked(idea)
    val likes = ideas.likes(idea)
    val shareText = buildString {
        append(idea.title)
        idea.extraBody()?.let { append("\n\n").append(it) }
        append("\n\ninpelhub.app/i/").append(idea.id)
    }

    fun reply(name: String) {
        val mention = "@${name.substringBefore(' ')} "
        if (!text.startsWith(mention)) text = mention + text
        focusRequester.requestFocus()
    }

    fun send() {
        if (text.isBlank()) return
        ideas.addComment(idea, text, state.displayName)
        text = ""
        focusManager.clearFocus()
        toast.show("Comentário publicado.")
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
                        Avatar(idea.initials, 40.dp, idea.avatar, inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
                        Column(Modifier.weight(1f)) {
                            BasicText(idea.author, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                            BasicText(idea.meta, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                        }
                        Box(
                            Modifier.size(48.dp).noRippleClick { menuOpen = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            InpelIcon(R.drawable.ic_more_horiz, 24.dp, InpelColors.texto)
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        idea.status?.let { TagPill(it.label, it.statusIcon, it.statusFill) }
                        idea.hostedBy?.let { TagPill("Hospedada por $it", R.drawable.ic_apartment, InpelColors.primariaSuave) }
                        if (idea.mine) TagPill("Sua ideia", R.drawable.ic_edit_4, InpelColors.primariaSuave)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BasicText(idea.title, style = poppins(24.sp, 30.sp, InpelColors.texto))
                        idea.extraBody()?.let { BasicText(it, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.pressableClick { ideas.toggleLike(idea) }
                                .weight(1f)
                                .height(52.dp)
                                .clip(LikeShape)
                                .background(if (liked) InpelColors.rosaSuave else InpelColors.superficie)
                                .then(if (liked) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.primaria, LikeShape))
                                .padding(start = 14.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InpelIcon(
                                if (liked) R.drawable.ic_favorite_3 else R.drawable.ic_favorite_5,
                                24.dp,
                                if (liked) InpelColors.rosa else InpelColors.primaria,
                                Modifier.popOnActivate(liked),
                            )
                            BasicText(
                                if (liked) "Você curtiu · $likes" else "Curtir · $likes",
                                style = inter(16.sp, 24.sp, FontWeight.SemiBold, if (liked) InpelColors.texto else InpelColors.primaria),
                                softWrap = false,
                            )
                        }
                        Box(
                            Modifier
                                .pressableClick {
                                    startShare(
                                        context,
                                        subject = "Apoie uma ideia no inPel Hub",
                                        text = "Apoia essa ideia comigo no inPel Hub: ${idea.title}. inpelhub.app/i/${idea.id}",
                                        chooserTitle = "Convidar para apoiar",
                                    )
                                }
                                .size(52.dp)
                                .clip(LikeShape)
                                .strokeInside(1.5.dp, InpelColors.primaria, LikeShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            InpelIcon(R.drawable.ic_person_add_3, 22.dp, InpelColors.primaria)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        BasicText("Comentários (${ideas.commentCount(idea)})", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                        Box(Modifier.height(44.dp).noRippleClick { state.navigate(Screen.CommunityRules) }, contentAlignment = Alignment.Center) {
                            BasicText("Regras", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria))
                        }
                    }
                    comments.forEach { comment ->
                        key(comment.id) {
                            val visible = remember { MutableTransitionState(comment.id in shownAtOpen).apply { targetState = true } }
                            AnimatedVisibility(
                                visibleState = visible,
                                enter = fadeIn(tween(200, easing = EaseOutStrong)) +
                                    slideInVertically(tween(240, easing = EaseOutStrong)) { -it / 3 } +
                                    expandVertically(tween(240, easing = EaseOutStrong), expandFrom = Alignment.Top),
                            ) {
                                CommentItem(
                                    comment = comment,
                                    liked = ideas.isCommentLiked(comment),
                                    likes = ideas.commentLikes(comment),
                                    onLike = { ideas.toggleCommentLike(comment) },
                                    onReply = { reply(comment.name) },
                                )
                            }
                        }
                    }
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
                            .then(if (typing) Modifier else Modifier.height(48.dp))
                            .clip(ComposerShape)
                            .background(InpelColors.superficie)
                            .strokeInside(
                                if (typing) 2.dp else 1.5.dp,
                                if (typing) InpelColors.primaria else InpelColors.bordaControle,
                                ComposerShape,
                            )
                            .noRippleClick { focusRequester.requestFocus() }
                            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = text,
                            onValueChange = { text = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { focused = it.isFocused },
                            textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                            cursorBrush = SolidColor(InpelColors.primaria),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { send() }),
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
                        Modifier.pressableClick { send() }.size(48.dp).clip(CircleShape).background(InpelColors.primaria),
                        contentAlignment = Alignment.Center,
                    ) {
                        InpelIcon(R.drawable.ic_send_4, 22.dp, InpelColors.sobrePrimaria)
                    }
                }
                BasicText("Comente com respeito. Ofensas são removidas.", style = inter(13.sp, 16.sp, FontWeight.Medium, InpelColors.suave))
            }
            HomeIndicatorSpacer()
        }
        ToastHost(toast, bottom = 122.dp)
        BottomSheetHost(open = menuOpen, onDismiss = { menuOpen = false }) {
            SheetAction(R.drawable.ic_share, "Compartilhar ideia") {
                menuOpen = false
                startShare(context, subject = idea.title, text = shareText, chooserTitle = "Compartilhar ideia")
            }
            SheetAction(R.drawable.ic_flag, "Denunciar") {
                menuOpen = false
                toast.show("Denúncia enviada. Nossa equipe vai analisar.")
            }
        }
    }
}
