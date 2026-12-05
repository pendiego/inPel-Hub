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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.components.bringIntoViewOnFocus
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val FieldShape = RoundedCornerShape(12.dp)

/** Spec 06: propose an idea. Back is instant; send moves to the sent confirmation. */
@Composable
fun ProposeIdeaScreen(state: AppState) {
    var idea by remember { mutableStateOf("") }
    var bairro by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var reply by remember { mutableIntStateOf(0) }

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
                            .strokeInside(1.5.dp, InpelColors.bordaControle, FieldShape)
                            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
                    ) {
                        FieldText(
                            idea,
                            { if (it.length <= 500) idea = it },
                            "Ex.: visitas de escolas ao Parque Tecnológico",
                            Modifier.fillMaxWidth(),
                            singleLine = false,
                        )
                    }
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    BasicText(
                        "${idea.length}/500",
                        style = inter(13.sp, 16.sp, FontWeight.Medium, InpelColors.suave),
                        softWrap = false,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldLabel("Seu bairro")
                    BasicText(
                        "(opcional)",
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                        softWrap = false,
                    )
                }
                var bairroOpen by remember { mutableStateOf(false) }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(InpelColors.superficie, FieldShape)
                        .strokeInside(1.5.dp, InpelColors.bordaControle, FieldShape)
                        .noRippleClick { bairroOpen = !bairroOpen }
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
                    InpelIcon(R.drawable.ic_expand_more, 24.dp, InpelColors.suave)
                }
                if (bairroOpen) {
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
                    ReplyChip("WhatsApp", reply == 0) { reply = 0 }
                    ReplyChip("E-mail", reply == 1) { reply = 1 }
                    ReplyChip("Não preciso", reply == 2) { reply = 2 }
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
                            .strokeInside(1.5.dp, InpelColors.bordaControle, FieldShape)
                            .padding(start = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (reply == 0) {
                            FieldText(whatsapp, { whatsapp = it }, "(53) 9 0000-0000", Modifier.weight(1f), KeyboardType.Phone)
                        } else {
                            FieldText(email, { email = it }, "voce@email.com", Modifier.weight(1f), KeyboardType.Email)
                        }
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            ActionButton(
                label = "Enviar ideia",
                icon = R.drawable.ic_send,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = {
                    if (idea.isNotBlank()) {
                        state.sentIdea = idea.trim()
                        state.sentIdeaBairro = bairro
                        state.sentIdeaReply = reply
                        state.navigate(Screen.IdeaSent, Transition.Dissolve)
                    }
                },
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
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
        cursorBrush = SolidColor(InpelColors.primaria),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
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

private val BAIRROS = listOf("Centro", "Fragata", "Três Vendas", "Areal", "Laranjal", "Porto", "São Gonçalo", "Barragem")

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
