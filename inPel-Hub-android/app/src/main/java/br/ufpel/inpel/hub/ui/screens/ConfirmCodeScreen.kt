package br.ufpel.inpel.hub.ui.screens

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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins
import kotlinx.coroutines.delay

@Composable
fun ConfirmCodeScreen(state: AppState) {
    var codigo by remember { mutableStateOf("") }
    var segundos by remember { mutableIntStateOf(45) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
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
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = { state.back() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).fillMaxWidth().padding(start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(InpelColors.primariaSuave),
                contentAlignment = Alignment.Center,
            ) {
                InpelIcon(R.drawable.ic_icon, 32.dp, InpelColors.primaria)
            }
            BasicText(
                "Digite o código",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                "Enviamos 6 números para o WhatsApp\n(53) 99123-4567.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            // The hidden field sits above the boxes, so taps on the digits focus it.
            BasicTextField(
                value = codigo,
                modifier = Modifier.focusRequester(focus),
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) codigo = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = { inner ->
                    Box {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(6) { i -> CodeDigit(codigo.getOrNull(i), focused = i == codigo.length) }
                        }
                        Box(Modifier.matchParentSize().alpha(0f)) { inner() }
                    }
                },
            )
            Box(
                Modifier.height(44.dp).noRippleClick { if (segundos == 0) segundos = 45 },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    if (segundos > 0) "Reenviar código em 0:%02d".format(segundos) else "Reenviar código",
                    style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.suave),
                    softWrap = false,
                )
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ActionButton(
                label = "Confirmar e entrar",
                icon = R.drawable.ic_check_2,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = { state.finishOnboarding() },
            )
            Row(
                Modifier.wrapContentWidth(unbounded = true),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InpelIcon(R.drawable.ic_icon_2, 18.dp, InpelColors.verdeEscuro)
                BasicText(
                    "Usamos seu número só para entrar. Nada de spam.",
                    style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                    softWrap = false,
                )
            }
        }
        HomeIndicatorSpacer()
    }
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
        BasicText(
            digit?.toString() ?: "",
            style = poppins(24.sp, 30.sp, InpelColors.texto).centered(),
        )
    }
}
