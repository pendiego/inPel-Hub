package br.ufpel.inpel.hub.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.ORG_CODIGO_TESTE
import br.ufpel.inpel.hub.nav.codigoErro
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins
import kotlinx.coroutines.delay

internal object OrgColors {
    val erro = Color(0xFFB3261E)
    val aviso = Color(0xFF8A4B00)
}

private const val REENVIO_SEGUNDOS = 30

@Composable
fun OrgFormPage(
    onBack: () -> Unit,
    title: String?,
    gap: Dp,
    body: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    alignment: Alignment.Horizontal = Alignment.Start,
) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = onBack, title = title)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalAlignment = alignment,
            content = body,
        )
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = footer,
        )
        HomeIndicatorSpacer()
    }
}

@Composable
fun OrgStepHeader(step: Int, label: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(
            "Passo $step de 4 · $label",
            style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria),
            softWrap = false,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i ->
                Box(
                    Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                        .background(if (i < step) InpelColors.primaria else InpelColors.bordaCartao),
                ) {}
            }
        }
    }
}

@Composable
fun OrgButton(
    label: String,
    onClick: () -> Unit,
    icon: Int? = null,
    filled: Boolean = true,
    enabled: Boolean = true,
) {
    val color = if (filled) InpelColors.sobrePrimaria else InpelColors.primaria
    Row(
        Modifier.pressableClick(if (enabled) onClick else null)
            .fillMaxWidth()
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(12.dp))
            .then(if (filled) Modifier.background(InpelColors.primaria) else Modifier)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) InpelIcon(icon, 20.dp, if (filled) InpelColors.sobrePrimaria else InpelColors.primaria)
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, color), softWrap = false)
    }
}

@Composable
fun OrgCard(gap: Dp, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.dp, InpelColors.bordaCartao, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}

/** Inline error under a field, in the same red as the CNPJ error. */
@Composable
fun OrgErrorLine(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        InpelIcon(R.drawable.ic_info_4, 16.dp, OrgColors.erro)
        BasicText(text, Modifier.weight(1f), style = inter(14.sp, 20.sp, FontWeight.Medium, OrgColors.erro))
    }
}

/**
 * Text field of the organization forms. Enter moves to the next field; [onImeDone] runs on the
 * last one (keyboard Done). [error] replaces [hint] and keeps the last message while it collapses.
 */
@Composable
fun OrgField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    hint: String? = null,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    onImeDone: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor by animateColorAsState(
        if (error != null) OrgColors.erro else InpelColors.bordaControle,
        tween(150, easing = EaseOutStrong),
        label = "fieldBorder",
    )
    var lastError by remember { mutableStateOf("") }
    if (error != null) lastError = error
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
        Box(
            Modifier.bringIntoViewOnFocus().fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(InpelColors.superficie)
                .strokeInside(1.5.dp, borderColor, shape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                cursorBrush = SolidColor(InpelColors.primaria),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = KeyboardActions(
                    onNext = { focus.moveFocus(FocusDirection.Next) },
                    onDone = {
                        keyboard?.hide()
                        focus.clearFocus()
                        onImeDone?.invoke()
                    },
                ),
                visualTransformation = visualTransformation,
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        BasicText(placeholder, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder), softWrap = false)
                    }
                    inner()
                },
            )
        }
        AnimatedVisibility(
            visible = error != null,
            enter = expandVertically(tween(180, easing = EaseOutStrong), expandFrom = Alignment.Top) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(140), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
        ) {
            OrgErrorLine(lastError)
        }
        if (error == null && hint != null) {
            BasicText(hint, style = inter(13.sp, 18.sp, FontWeight.Normal, InpelColors.suave))
        }
    }
}

@Composable
fun OrgTextArea(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    max: Int,
    error: String? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (error != null) OrgColors.erro else InpelColors.bordaControle
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
            Spacer(Modifier.weight(1f))
            BasicText("${value.length}/$max", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave), softWrap = false)
        }
        Box(
            Modifier.fillMaxWidth()
                .height(88.dp)
                .clip(shape)
                .background(InpelColors.superficie)
                .strokeInside(1.5.dp, borderColor, shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = { if (it.length <= max) onValueChange(it) },
                modifier = Modifier.fillMaxSize(),
                textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                cursorBrush = SolidColor(InpelColors.primaria),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        BasicText(placeholder, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder))
                    }
                    inner()
                },
            )
        }
        if (error != null) OrgErrorLine(error)
    }
}

class DigitMask(private val separators: Map<Int, String>) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val out = StringBuilder()
        val rawToOut = IntArray(raw.length + 1)
        raw.forEachIndexed { i, c ->
            rawToOut[i] = out.length
            separators[i]?.let { out.append(it) }
            out.append(c)
        }
        rawToOut[raw.length] = out.length
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = rawToOut[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int) = out.take(offset.coerceIn(0, out.length)).count(Char::isDigit)
        }
        return TransformedText(AnnotatedString(out.toString()), mapping)
    }
}

object CnpjMask : VisualTransformation by DigitMask(mapOf(2 to ".", 5 to ".", 8 to "/", 12 to "-"))

/**
 * Six-digit code entry. The demo code is [ORG_CODIGO_TESTE]; anything else, or a short code, shows
 * an inline error. [whatsapp] is the number the code was sent to (digits only).
 */
@Composable
fun OrgCodePage(state: AppState, whatsapp: String, onConfirm: () -> Unit) {
    var segundos by remember { mutableIntStateOf(REENVIO_SEGUNDOS) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val codigo = state.org.codigo
    fun confirmar() {
        val motivo = codigoErro(codigo)
        if (motivo == null) onConfirm() else erro = motivo
    }
    LaunchedEffect(Unit) {
        focus.requestFocus()
        keyboard?.show()
    }
    LaunchedEffect(segundos) {
        if (segundos > 0) {
            delay(1000)
            segundos--
        }
    }
    OrgFormPage(
        onBack = { state.back() },
        title = null,
        gap = 16.dp,
        alignment = Alignment.CenterHorizontally,
        body = {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(InpelColors.primariaSuave),
                contentAlignment = Alignment.Center,
            ) {
                InpelIcon(R.drawable.ic_icon_3, 32.dp, InpelColors.primaria)
            }
            BasicText(
                "Digite o código",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                "Enviamos 6 números para o WhatsApp do responsável ${formatarWhatsApp(whatsapp)}.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            BasicTextField(
                value = codigo,
                modifier = Modifier.focusRequester(focus),
                onValueChange = {
                    if (it.length <= 6 && it.all(Char::isDigit)) {
                        state.org.codigo = it
                        erro = null
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { confirmar() }),
                decorationBox = { inner ->
                    Box {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(6) { i -> CodeDigit(codigo.getOrNull(i), focused = i == codigo.length) }
                        }
                        Box(Modifier.matchParentSize().alpha(0f)) { inner() }
                    }
                },
            )
            erro?.let { OrgErrorLine(it) }
            BasicText(
                "Código de teste: $ORG_CODIGO_TESTE",
                style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto),
                softWrap = false,
            )
            Box(
                Modifier.height(44.dp).noRippleClick {
                    if (segundos == 0) {
                        segundos = REENVIO_SEGUNDOS
                        state.org.codigo = ""
                        erro = null
                        aviso = "Código reenviado. Use o código de teste."
                    }
                },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    if (segundos > 0) "Reenviar código em 0:%02d".format(segundos) else "Reenviar código",
                    style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.suave),
                    softWrap = false,
                )
            }
            aviso?.let {
                BasicText(it, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.verdeEscuro).centered())
            }
        },
        footer = {
            OrgButton("Confirmar e entrar", onClick = { confirmar() }, icon = R.drawable.ic_check_2)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InpelIcon(R.drawable.ic_icon_2, 18.dp, InpelColors.verdeEscuro)
                BasicText(
                    "Usamos seu número só para entrar. Nada de spam.",
                    modifier = Modifier.weight(1f, fill = false),
                    style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave).centered(),
                )
            }
        },
    )
}

@Composable
private fun CodeDigit(digit: Char?, focused: Boolean) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.size(width = 48.dp, height = 56.dp)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(if (focused) 2.dp else 1.5.dp, if (focused) InpelColors.primaria else InpelColors.bordaControle, shape),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(digit?.toString() ?: "", style = poppins(24.sp, 30.sp, InpelColors.texto).centered())
    }
}
