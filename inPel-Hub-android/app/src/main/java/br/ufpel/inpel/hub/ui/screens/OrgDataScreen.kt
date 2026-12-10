package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.validarDados
import br.ufpel.inpel.hub.ui.components.CnpjMask
import br.ufpel.inpel.hub.ui.components.InpelCheckbox
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgErrorLine
import br.ufpel.inpel.hub.ui.components.OrgField
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.OrgStepHeader
import br.ufpel.inpel.hub.ui.components.WhatsAppMask
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgDataScreen(state: AppState) {
    val org = state.org
    var tentou by remember { mutableStateOf(false) }
    val erros = org.validarDados()
    fun continuar() {
        tentou = true
        if (!org.validarDados().algum) state.navigate(Screen.OrgLink)
    }
    OrgFormPage(
        onBack = { state.back() },
        title = "Cadastro da organização",
        gap = 10.dp,
        body = {
            OrgStepHeader(1, "Dados")
            BasicText(
                "Dados da organização",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(28.sp, 34.sp, InpelColors.texto),
            )
            OrgField(
                label = "Nome da organização",
                placeholder = "Ex.: Hut8",
                value = org.nome,
                onValueChange = { org.nome = it },
                keyboardType = KeyboardType.Text,
                error = if (tentou) erros.nome else null,
            )
            OrgField(
                label = "CNPJ",
                placeholder = "00.000.000/0000-00",
                value = org.cnpj,
                onValueChange = { org.cnpj = it.filter(Char::isDigit).take(14) },
                keyboardType = KeyboardType.Number,
                visualTransformation = CnpjMask,
                error = if (tentou || org.cnpjInvalido) erros.cnpj else null,
            )
            OrgField(
                label = "E-mail institucional",
                placeholder = "nome@organizacao.com.br",
                value = org.email,
                onValueChange = { org.email = it },
                keyboardType = KeyboardType.Email,
                error = if (tentou) erros.email else null,
            )
            OrgField(
                label = "Seu nome e cargo",
                placeholder = "Ex.: Ana Souza, diretora",
                value = org.responsavel,
                onValueChange = { org.responsavel = it },
                keyboardType = KeyboardType.Text,
                error = if (tentou) erros.responsavel else null,
            )
            OrgField(
                label = "WhatsApp do responsável",
                placeholder = "(53) 9 0000-0000",
                value = org.whatsappResponsavel,
                onValueChange = { org.whatsappResponsavel = it.filter(Char::isDigit).take(11) },
                keyboardType = KeyboardType.Phone,
                visualTransformation = WhatsAppMask,
                hint = "Enviamos um código para confirmar.",
                error = if (tentou) erros.whatsapp else null,
                imeAction = ImeAction.Done,
                onImeDone = ::continuar,
            )
            AceiteTermos(
                aceito = org.aceiteTermos,
                onToggle = { org.aceiteTermos = !org.aceiteTermos },
                erro = if (tentou) erros.termos else null,
            )
        },
        footer = {
            OrgButton("Continuar", onClick = ::continuar)
        },
    )
}

@Composable
private fun AceiteTermos(aceito: Boolean, onToggle: () -> Unit, erro: String?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            InpelCheckbox(aceito, onToggle)
            BasicText(
                "Li e aceito os termos de uso e a política de privacidade.",
                modifier = Modifier.weight(1f),
                style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.texto),
            )
        }
        if (erro != null) OrgErrorLine(erro)
    }
}
