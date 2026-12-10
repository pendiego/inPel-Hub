package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.OrgPhotoEditor
import br.ufpel.inpel.hub.ui.components.OrgStepHeader
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgPhotosScreen(state: AppState) {
    val org = state.org
    OrgFormPage(
        onBack = { state.back() },
        title = "Cadastro da organização",
        gap = 12.dp,
        body = {
            OrgStepHeader(3, "Fotos")
            BasicText(
                "Fotos da organização",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(28.sp, 34.sp, InpelColors.texto),
            )
            BasicText(
                "Opcional. Adicione o logo e até 5 fotos. A equipe confere antes de publicar.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
            )
            OrgPhotoEditor(
                logo = org.logo,
                fotos = org.fotos,
                onLogo = { org.logo = it },
                onAddFoto = { org.fotos.add(it) },
                onRemoveFoto = { org.fotos.remove(it) },
            )
        },
        footer = {
            OrgButton("Continuar", onClick = { state.navigate(Screen.OrgSignupCode) })
            OrgButton(
                "Pular por agora",
                onClick = {
                    org.logo = null
                    org.fotos.clear()
                    state.navigate(Screen.OrgSignupCode)
                },
                filled = false,
            )
        },
    )
}
