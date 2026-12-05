package br.ufpel.inpel.hub.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.components.bringIntoViewOnFocus
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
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

@Composable
fun CreateAccountScreen(state: AppState) {
    var nome by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var aceito by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = { state.back() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).fillMaxWidth().padding(start = 24.dp, end = 24.dp),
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
                "É opcional. Com a conta, suas ideias, curtidas e encontros ficam salvos em qualquer celular.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LabeledField("Seu nome", "Como quer ser chamado", nome, { nome = it }, KeyboardType.Text)
                LabeledField("Seu WhatsApp", "(53) 9 0000-0000", whatsapp, { whatsapp = it.filter(Char::isDigit).take(11) }, KeyboardType.Phone, WhatsAppMask)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val box = RoundedCornerShape(6.dp)
                Box(
                    Modifier.size(24.dp)
                        .clip(box)
                        .background(if (aceito) InpelColors.primaria else InpelColors.superficie)
                        .then(if (aceito) Modifier else Modifier.strokeInside(1.5.dp, InpelColors.bordaControle, box))
                        .noRippleClick { aceito = !aceito },
                    contentAlignment = Alignment.Center,
                ) {
                    if (aceito) InpelIcon(R.drawable.ic_check, 18.dp, InpelColors.sobrePrimaria)
                }
                BasicText(
                    "Li e aceito os termos de uso e a política de privacidade.",
                    modifier = Modifier.weight(1f),
                    style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.texto),
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionButton(
                label = "Receber código no WhatsApp",
                icon = R.drawable.ic_chat,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = { state.navigate(Screen.ConfirmCode) },
            )
            Box(
                Modifier.fillMaxWidth().height(52.dp).noRippleClick { state.finishOnboarding() },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    "Agora não",
                    style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria),
                    softWrap = false,
                )
            }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun LabeledField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
        Box(
            Modifier.bringIntoViewOnFocus().fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(InpelColors.superficie)
                .strokeInside(1.5.dp, InpelColors.bordaControle, shape)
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
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = visualTransformation,
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        BasicText(
                            placeholder,
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder),
                            softWrap = false,
                        )
                    }
                    inner()
                },
            )
        }
    }
}

// Shows digits as "(53) 9 9123-4567"; the state keeps digits only.
private object WhatsAppMask : VisualTransformation {
    private val separators = mapOf(0 to "(", 2 to ") ", 3 to " ", 7 to "-")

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
