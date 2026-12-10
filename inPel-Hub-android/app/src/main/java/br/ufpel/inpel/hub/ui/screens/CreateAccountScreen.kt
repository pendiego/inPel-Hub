package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.AccountForm

@Composable
fun CreateAccountScreen(state: AppState) {
    AccountForm(
        auth = state.auth,
        onBack = state::back,
        onReceiveCode = { state.navigate(Screen.ConfirmCode) },
    )
}
