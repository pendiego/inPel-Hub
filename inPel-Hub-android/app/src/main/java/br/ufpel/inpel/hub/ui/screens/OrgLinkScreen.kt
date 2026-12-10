package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.OrgVinculo
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.erroDescricaoVinculo
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.OrgStepHeader
import br.ufpel.inpel.hub.ui.components.OrgTextArea
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgLinkScreen(state: AppState) {
    val org = state.org
    var tentou by remember { mutableStateOf(false) }
    fun continuar() {
        tentou = true
        if (org.erroDescricaoVinculo() == null) state.navigate(Screen.OrgPhotos)
    }
    OrgFormPage(
        onBack = { state.back() },
        title = "Cadastro da organização",
        gap = 16.dp,
        body = {
            OrgStepHeader(2, "Vínculo")
            BasicText(
                "Como você se envolve com o inPel?",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(28.sp, 34.sp, InpelColors.texto),
            )
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OrgVinculo.entries.forEach { option ->
                    VinculoOption(option.label, selected = org.vinculo == option) { org.vinculo = option }
                }
            }
            OrgTextArea(
                label = if (org.vinculo == OrgVinculo.Outro) "Descreva seu vínculo" else "Como você participa?",
                placeholder = "Ex.: Recebemos visitas de escolas no Parque.",
                value = org.descricaoVinculo,
                onValueChange = { org.descricaoVinculo = it },
                max = 200,
                error = if (tentou) org.erroDescricaoVinculo() else null,
            )
        },
        footer = {
            OrgButton("Continuar", onClick = ::continuar)
        },
    )
}

@Composable
private fun VinculoOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) InpelColors.primariaSuave else InpelColors.superficie)
            .strokeInside(if (selected) 1.5.dp else 1.dp, if (selected) InpelColors.primaria else InpelColors.bordaCartao, shape)
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InpelIcon(
            if (selected) R.drawable.ic_radio_button_checked else R.drawable.ic_radio_button_unchecked,
            24.dp,
            if (selected) InpelColors.primaria else InpelColors.placeholder,
        )
        BasicText(
            label,
            modifier = Modifier.weight(1f),
            style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto),
        )
    }
}
