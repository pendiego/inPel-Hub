package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AuthState
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun PhoneEntry(
    auth: AuthState,
    title: String,
    body: String,
    onBack: () -> Unit,
    onReceiveCode: () -> Unit,
    onCreateAccount: () -> Unit,
) {
    val focus = LocalFocusManager.current
    var erroWhatsApp by remember { mutableStateOf<String?>(null) }
    fun enviar() {
        erroWhatsApp = validarWhatsApp(auth.whatsapp)
        if (erroWhatsApp == null) onReceiveCode()
    }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(title, modifier = Modifier.fillMaxWidth(), style = poppins(32.sp, 38.sp, InpelColors.texto).centered())
            BasicText(
                body,
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            LabeledField(
                "Seu WhatsApp", "(53) 9 0000-0000", auth.whatsapp,
                { auth.whatsapp = it.filter(Char::isDigit).take(11); erroWhatsApp = null },
                KeyboardType.Phone, WhatsAppMask,
                error = erroWhatsApp,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); enviar() }),
            )
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ActionButton(
                label = "Receber código no WhatsApp",
                icon = R.drawable.ic_send_5,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = { enviar() },
            )
            TextLinkButton(
                "Não tenho conta. Criar conta",
                onCreateAccount,
                Modifier.fillMaxWidth().height(52.dp),
            )
        }
        HomeIndicatorSpacer()
    }
}

@Composable
fun AccountForm(auth: AuthState, onBack: () -> Unit, onReceiveCode: () -> Unit) {
    val focus = LocalFocusManager.current
    val nomeFocus = remember { FocusRequester() }
    val whatsAppFocus = remember { FocusRequester() }
    var erroNome by remember { mutableStateOf<String?>(null) }
    var erroWhatsApp by remember { mutableStateOf<String?>(null) }
    var erroTermos by remember { mutableStateOf<String?>(null) }
    fun enviar() {
        erroNome = validarNome(auth.nome)
        erroWhatsApp = validarWhatsApp(auth.whatsapp)
        erroTermos = if (auth.aceito) null else ERRO_TERMOS
        when {
            erroNome != null -> nomeFocus.requestFocus()
            erroWhatsApp != null -> whatsAppFocus.requestFocus()
        }
        if (erroNome == null && erroWhatsApp == null && erroTermos == null) onReceiveCode()
    }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.logo_marca), contentDescription = null, modifier = Modifier.size(56.dp), contentScale = ContentScale.Fit)
            BasicText(
                "Crie sua conta",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                "Para participar, entre com sua conta. Suas ideias, curtidas e encontros ficam salvos em qualquer celular.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LabeledField(
                    "Seu nome", "Como quer ser chamado", auth.nome,
                    { auth.nome = it; erroNome = null },
                    KeyboardType.Text,
                    error = erroNome,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { whatsAppFocus.requestFocus() }),
                    focusRequester = nomeFocus,
                )
                LabeledField(
                    "Seu WhatsApp", "(53) 9 0000-0000", auth.whatsapp,
                    { auth.whatsapp = it.filter(Char::isDigit).take(11); erroWhatsApp = null },
                    KeyboardType.Phone, WhatsAppMask,
                    error = erroWhatsApp,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); enviar() }),
                    focusRequester = whatsAppFocus,
                )
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InpelCheckbox(auth.aceito) {
                        auth.aceito = !auth.aceito
                        erroTermos = null
                    }
                    BasicText(
                        "Li e aceito os termos de uso e a política de privacidade.",
                        modifier = Modifier.weight(1f),
                        style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.texto),
                    )
                }
                FieldError(erroTermos)
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
            ActionButton(
                label = "Receber código no WhatsApp",
                icon = R.drawable.ic_chat_2,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = { enviar() },
            )
        }
        HomeIndicatorSpacer()
    }
}

@Composable
fun TextLinkButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.noRippleClick(onClick).padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
    }
}
