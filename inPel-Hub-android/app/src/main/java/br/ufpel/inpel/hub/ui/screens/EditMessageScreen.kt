package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.bringIntoViewOnFocus
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

private const val MAX_LENGTH = 280
private val Erro = Color(0xFFB3261E)

@Composable
fun EditMessageScreen(state: AppState) {
    val agenda = state.agenda
    val event = agenda.invite
    var draft by remember(event) { mutableStateOf(agenda.messageDraft(event)) }
    var blankError by remember(event) { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize().keyboardPadding()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Editar mensagem")
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Mensagem", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    BasicText(
                        "${draft.length}/$MAX_LENGTH",
                        style = inter(14.sp, 20.sp, FontWeight.Normal, if (draft.length >= MAX_LENGTH) Erro else InpelColors.suave),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MessageField(draft) {
                        draft = it.take(MAX_LENGTH)
                        blankError = false
                    }
                    if (blankError) InlineError("Escreva a mensagem antes de salvar.")
                }
                NoticeBox()
                Spacer(Modifier.weight(1f))
                TextAction("Restaurar mensagem original", Color.Transparent, InpelColors.primaria) {
                    draft = event.inviteMessage
                    blankError = false
                }
                TextAction("Salvar", InpelColors.primaria, InpelColors.sobrePrimaria) {
                    if (draft.isBlank()) {
                        blankError = true
                    } else {
                        agenda.saveMessage(event, draft)
                        state.back()
                    }
                }
                TextAction("Cancelar", Color.Transparent, InpelColors.primaria, state::back)
            }
            HomeIndicatorSpacer()
        }
    }
}

@Composable
private fun MessageField(value: String, onValueChange: (String) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .bringIntoViewOnFocus()
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(2.dp, InpelColors.primaria, shape)
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxSize(),
            textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
            cursorBrush = SolidColor(InpelColors.primaria),
        )
    }
}

@Composable
private fun InlineError(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        InpelIcon(R.drawable.ic_info_4, 16.dp, Erro)
        BasicText(text, style = inter(14.sp, 20.sp, FontWeight.Medium, Erro))
    }
}

@Composable
private fun NoticeBox() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(InpelColors.primariaSuave)
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        InpelIcon(R.drawable.ic_info, 20.dp, InpelColors.primaria)
        BasicText(
            "O link do evento vai no fim da mensagem quando você enviar.",
            modifier = Modifier.weight(1f),
            style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
        )
    }
}

@Composable
private fun TextAction(label: String, container: Color, labelColor: Color, onClick: () -> Unit) {
    Box(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, labelColor))
    }
}
