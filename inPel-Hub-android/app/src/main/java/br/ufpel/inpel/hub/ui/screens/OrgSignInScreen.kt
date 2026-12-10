package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.whatsappErro
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgField
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.WhatsAppMask
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgSignInScreen(state: AppState) {
    val org = state.org
    var tentou by remember { mutableStateOf(false) }
    val erro = if (tentou) whatsappErro(org.whatsappEntrada) else null
    fun receberCodigo() {
        if (whatsappErro(org.whatsappEntrada) == null) state.navigate(Screen.OrgSignInCode) else tentou = true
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
                InpelIcon(R.drawable.ic_apartment, 36.dp, InpelColors.primaria)
            }
            BasicText(
                "Entrar na organização",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                "Digite o WhatsApp do responsável cadastrado. Enviamos um código para confirmar.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            OrgField(
                label = "WhatsApp do responsável",
                placeholder = "(53) 9 0000-0000",
                value = org.whatsappEntrada,
                onValueChange = {
                    org.whatsappEntrada = it.filter(Char::isDigit).take(11)
                },
                keyboardType = KeyboardType.Phone,
                visualTransformation = WhatsAppMask,
                error = erro,
                imeAction = ImeAction.Done,
                onImeDone = ::receberCodigo,
            )
        },
        footer = {
            OrgButton("Receber código no WhatsApp", onClick = ::receberCodigo, icon = R.drawable.ic_send_5)
            OrgButton("Cadastrar organização", onClick = { state.navigate(Screen.OrgData) }, filled = false)
        },
    )
}
