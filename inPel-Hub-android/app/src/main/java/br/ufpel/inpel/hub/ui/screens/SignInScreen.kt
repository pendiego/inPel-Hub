package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.PhoneEntry

@Composable
fun SignInScreen(state: AppState) {
    PhoneEntry(
        auth = state.auth,
        title = "Entrar",
        body = "Use o WhatsApp da sua conta. Enviamos um código para confirmar.",
        onBack = state::back,
        onReceiveCode = { state.navigate(Screen.ConfirmCode) },
        onCreateAccount = { state.navigate(Screen.CreateAccount) },
    )
}
