package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Proposal
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.nav.lastProposal
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.ErroCampo
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InlineError
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.WhatsAppMask
import br.ufpel.inpel.hub.ui.components.bringIntoViewOnFocus
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val FieldShape = RoundedCornerShape(12.dp)
private val BAIRROS = listOf("Centro", "Fragata", "Três Vendas", "Areal", "Laranjal", "Porto", "São Gonçalo", "Barragem")
private val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private const val IDEA_MIN_LENGTH = 10

/** Spec 06: propose an idea. Errors appear after the first send; send moves to the sent confirmation. */
@Composable
fun ProposeIdeaScreen(state: AppState) {
    val focusManager = LocalFocusManager.current
    var idea by remember { mutableStateOf("") }
    var bairro by remember { mutableStateOf(state.bairro) }
    var bairroOpen by remember { mutableStateOf(false) }
    var whatsapp by remember { mutableStateOf(state.auth.whatsapp) }
    var email by remember { mutableStateOf("") }
    var reply by remember { mutableIntStateOf(0) }
    var attempted by remember { mutableStateOf(false) }

    val ideaError = if (idea.trim().length < IDEA_MIN_LENGTH) "Escreva pelo menos $IDEA_MIN_LENGTH caracteres." else null
    val bairroError = if (bairro.isEmpty()) "Escolha o seu bairro." else null
    val contactError = when (reply) {
        0 -> if (whatsapp.length !in 10..11) "Digite o WhatsApp com DDD: 10 ou 11 números." else null
        1 -> if (!EMAIL_PATTERN.matches(email.trim())) "Digite um e-mail válido, como voce@email.com." else null
        else -> null
    }
    val shownIdeaError = if (attempted) ideaError else null
    val shownBairroError = if (attempted) bairroError else null
    val shownContactError = if (attempted) contactError else null
    val replyLabel = when (reply) {
        0 -> "WhatsApp"
        1 -> "e-mail"
        else -> ""
    }

    fun send() {
        attempted = true
        if (ideaError != null || bairroError != null || contactError != null) return
        val created = state.ideas.propose(idea, bairro, state.displayName)
        lastProposal = Proposal(created, replyLabel)
        state.navigate(Screen.IdeaSent, Transition.Dissolve)
    }

    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        Row(Modifier.fillMaxWidth().height(56.dp).padding(end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).noRippleClick { state.back() }, contentAlignment = Alignment.Center) {
                InpelIcon(R.drawable.ic_arrow_back, 24.dp, InpelColors.texto)
            }
            BasicText(
                "Propor uma ideia",
                modifier = Modifier.weight(1f),
                style = poppins(20.sp, 26.sp, InpelColors.texto),
                softWrap = false,
            )
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BasicText(
                "Nossa equipe lê todas as ideias. Outras pessoas podem curtir e comentar a sua.",
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Sua ideia ou problema")
                    Box(
                        Modifier
                            .bringIntoViewOnFocus()
                            .fillMaxWidth()
                            .height(96.dp)
                            .background(InpelColors.superficie, FieldShape)
                            .strokeInside(1.5.dp, if (shownIdeaError != null) ErroCampo else InpelColors.bordaControle, FieldShape)
                            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
                    ) {
                        FieldText(
                            value = idea,
                            onValueChange = { if (it.length <= 500) idea = it },
                            placeholder = "Ex.: visitas de escolas ao Parque Tecnológico",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                        )
                    }
                }
                InlineError(shownIdeaError)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    BasicText(
                        "${idea.length}/500",
                        style = inter(13.sp, 16.sp, FontWeight.Medium, InpelColors.suave),
                        softWrap = false,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Seu bairro")
                Row(
                    Modifier.pressableClick { bairroOpen = !bairroOpen }
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(InpelColors.superficie, FieldShape)
                        .strokeInside(1.5.dp, if (shownBairroError != null) ErroCampo else InpelColors.bordaControle, FieldShape)
                        .padding(start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasicText(
                        bairro.ifEmpty { "Escolha o bairro" },
                        Modifier.weight(1f),
                        style = inter(16.sp, 24.sp, FontWeight.Normal, if (bairro.isEmpty()) InpelColors.placeholder else InpelColors.texto),
                        softWrap = false,
                    )
                    val chevron by animateFloatAsState(if (bairroOpen) 180f else 0f, tween(200, easing = EaseOutStrong), label = "chevron")
                    InpelIcon(R.drawable.ic_expand_more, 24.dp, InpelColors.suave, Modifier.rotate(chevron))
                }
                InlineError(shownBairroError)
                AnimatedVisibility(
                    visible = bairroOpen,
                    enter = expandVertically(tween(200, easing = EaseOutStrong), expandFrom = Alignment.Top) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(150), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(InpelColors.superficie, FieldShape)
                            .strokeInside(1.5.dp, InpelColors.bordaControle, FieldShape),
                    ) {
                        for (b in BAIRROS) {
                            BasicText(
                                b,
                                Modifier
                                    .fillMaxWidth()
                                    .noRippleClick { bairro = b; bairroOpen = false }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                style = inter(16.sp, 24.sp, if (b == bairro) FontWeight.SemiBold else FontWeight.Normal, InpelColors.texto),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Quer receber resposta?")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReplyChip("WhatsApp", reply == 0) { reply = 0; focusManager.clearFocus() }
                    ReplyChip("E-mail", reply == 1) { reply = 1; focusManager.clearFocus() }
                    ReplyChip("Não preciso", reply == 2) { reply = 2; focusManager.clearFocus() }
                }
            }

            if (reply != 2) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel(if (reply == 0) "Seu WhatsApp" else "Seu e-mail")
                    Row(
                        Modifier
                            .bringIntoViewOnFocus()
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(InpelColors.superficie, FieldShape)
                            .strokeInside(1.5.dp, if (shownContactError != null) ErroCampo else InpelColors.bordaControle, FieldShape)
                            .padding(start = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (reply == 0) {
                            FieldText(
                                value = whatsapp,
                                onValueChange = { whatsapp = it.filter(Char::isDigit).take(11) },
                                placeholder = "(53) 9 0000-0000",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Phone,
                                visualTransformation = WhatsAppMask,
                                imeAction = ImeAction.Send,
                                onImeAction = ::send,
                            )
                        } else {
                            FieldText(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = "voce@email.com",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Send,
                                onImeAction = ::send,
                            )
                        }
                    }
                    InlineError(shownContactError)
                }
            }
        }

        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            ActionButton(
                label = "Enviar ideia",
                icon = R.drawable.ic_send_3,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = ::send,
            )
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun FieldLabel(text: String) {
    BasicText(text, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
}

@Composable
private fun FieldText(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
        cursorBrush = SolidColor(InpelColors.primaria),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onSend = { onImeAction?.invoke() },
        ),
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        decorationBox = { inner ->
            if (value.isEmpty()) {
                BasicText(
                    placeholder,
                    style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder),
                    softWrap = !singleLine,
                )
            }
            inner()
        },
    )
}

@Composable
private fun ReplyChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .height(44.dp)
            .then(
                if (selected) Modifier.background(InpelColors.primaria, FieldShape)
                else Modifier.background(InpelColors.superficie, FieldShape).strokeInside(1.5.dp, InpelColors.bordaControle, FieldShape),
            )
            .noRippleClick(onClick)
            .padding(start = if (selected) 10.dp else 13.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) InpelIcon(R.drawable.ic_check, 18.dp, InpelColors.sobrePrimaria)
        BasicText(
            label,
            style = inter(15.sp, 20.sp, FontWeight.SemiBold, if (selected) InpelColors.sobrePrimaria else InpelColors.texto),
            softWrap = false,
        )
    }
}
