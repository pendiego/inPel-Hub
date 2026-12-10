package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.CODIGO_TESTE
import br.ufpel.inpel.hub.ui.components.CodeEntry

@Composable
fun ConfirmCodeScreen(state: AppState) {
    CodeEntry(
        onBack = state::back,
        onConfirm = state::finishOnboarding,
        expectedCode = CODIGO_TESTE,
        whatsapp = state.auth.whatsapp,
    )
}
