package br.ufpel.inpel.hub.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins
import kotlinx.coroutines.delay

private const val DIGITOS = 6
private const val REENVIO_SEGUNDOS = 30
private const val AVISO_MS = 2400L

/**
 * Six-digit code entry. With [expectedCode] the code is checked: a wrong code shakes the boxes, clears them
 * and shows an inline error. Without it, [onConfirm] runs unchecked. [whatsapp] (digits) is shown in the subtitle.
 */
@Composable
fun CodeEntry(
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    expectedCode: String? = null,
    whatsapp: String? = null,
) {
    var codigo by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var erradas by remember { mutableIntStateOf(0) }
    var reenvios by remember { mutableIntStateOf(0) }
    var restante by remember { mutableIntStateOf(REENVIO_SEGUNDOS) }
    var avisos by remember { mutableIntStateOf(0) }
    var avisoVisivel by remember { mutableStateOf(false) }
    val tremor = remember { Animatable(0f) }
    val densidade = LocalDensity.current.density
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focus.requestFocus()
        keyboard?.show()
    }
    LaunchedEffect(reenvios) {
        restante = REENVIO_SEGUNDOS
        while (restante > 0) {
            delay(1000)
            restante--
        }
    }
    LaunchedEffect(avisos) {
        if (avisos > 0) {
            avisoVisivel = true
            delay(AVISO_MS)
            avisoVisivel = false
        }
    }
    LaunchedEffect(erradas) {
        if (erradas > 0) {
            tremor.animateTo(
                0f,
                keyframes {
                    durationMillis = 360
                    -10f at 60
                    10f at 120
                    -8f at 180
                    8f at 240
                    -4f at 300
                    0f at 360
                },
            )
        }
    }

    fun confirmar() {
        val esperado = expectedCode
        when {
            esperado == null -> onConfirm()
            codigo.length < DIGITOS -> erro = ERRO_CODIGO_INCOMPLETO
            codigo != esperado -> {
                erro = ERRO_CODIGO_INCORRETO
                codigo = ""
                erradas++
            }
            else -> onConfirm()
        }
    }

    fun reenviar() {
        codigo = ""
        erro = null
        reenvios++
        avisos++
    }

    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).fillMaxWidth().padding(start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
                if (whatsapp != null) "Enviamos 6 números para o WhatsApp\n${formatarWhatsApp(whatsapp)}." else "Enviamos 6 números para o seu WhatsApp.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            BasicTextField(
                value = codigo,
                modifier = Modifier.focusRequester(focus),
                onValueChange = { codigo = it.filter(Char::isDigit).take(DIGITOS); erro = null },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { confirmar() }),
                decorationBox = { inner ->
                    Box(Modifier.graphicsLayer { translationX = tremor.value * densidade }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(DIGITOS) { i -> CodeDigit(codigo.getOrNull(i)) }
                        }
                        Box(Modifier.matchParentSize().alpha(0f)) { inner() }
                    }
                },
            )
            if (expectedCode != null) {
                BasicText(
                    "Código de teste: $expectedCode",
                    style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.suave),
                    softWrap = false,
                )
            }
            FieldError(erro)
            val pronto = restante == 0
            Box(
                Modifier.height(44.dp).pressableClick(if (pronto) ::reenviar else null),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    if (pronto) "Reenviar código" else "Reenviar em ${restante}s",
                    style = inter(15.sp, 22.sp, FontWeight.SemiBold, if (pronto) InpelColors.primaria else InpelColors.suave),
                    softWrap = false,
                )
            }
            TextLinkButton("Trocar número", onBack)
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth()) {
                ActionButton(
                    label = "Confirmar e entrar",
                    icon = R.drawable.ic_check_2,
                    container = InpelColors.primaria,
                    contentColor = InpelColors.sobrePrimaria,
                    modifier = Modifier.fillMaxWidth(),
                    hPad = 20.dp,
                    onClick = { confirmar() },
                )
            ToastSobreBotao(avisoVisivel)
            }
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
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun CodeDigit(digit: Char?) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.size(width = 48.dp, height = 56.dp)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.5.dp, InpelColors.bordaControle, shape),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            digit?.toString() ?: "",
            style = poppins(24.sp, 30.sp, InpelColors.texto).centered(),
        )
    }
}

@Composable
private fun BoxScope.ToastSobreBotao(visivel: Boolean) {
    AnimatedVisibility(
        visible = visivel,
        modifier = Modifier.align(Alignment.TopCenter).offset(y = (-68).dp),
        enter = fadeIn(tween(150, easing = EaseOutStrong)),
        exit = fadeOut(tween(100)),
    ) {
        AuthToast("Código reenviado")
    }
}
