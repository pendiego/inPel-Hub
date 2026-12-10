package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.entrarNoPainel
import br.ufpel.inpel.hub.ui.components.OrgCodePage

@Composable
fun OrgSignInCodeScreen(state: AppState) {
    OrgCodePage(state, whatsapp = state.org.whatsappEntrada) { state.entrarNoPainel() }
}
