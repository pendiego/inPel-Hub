package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.OrgCodePage

@Composable
fun OrgSignupCodeScreen(state: AppState) {
    OrgCodePage(state, whatsapp = state.org.whatsappResponsavel) { state.navigate(Screen.OrgPending) }
}
