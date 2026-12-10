package br.ufpel.inpel.hub.ui.screens

import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.PhoneEntry
import java.time.format.TextStyle
import java.util.Locale

private val PtBr = Locale.forLanguageTag("pt-BR")

@Composable
fun InviteSignInScreen(state: AppState) {
    PhoneEntry(
        auth = state.auth,
        title = "Entre para\nconfirmar presença",
        body = conviteResumo(state.agenda.invite),
        onBack = state::back,
        onReceiveCode = { state.navigate(Screen.InviteCode) },
        onCreateAccount = { state.navigate(Screen.InviteCreateAccount) },
    )
}

private fun conviteResumo(evento: AgendaEvent): String {
    val dia = evento.date.dayOfWeek.getDisplayName(TextStyle.FULL, PtBr).substringBefore('-')
    val data = "%02d/%02d".format(evento.date.dayOfMonth, evento.date.monthValue)
    val hora = evento.time.substringBefore(' ')
    return "${evento.plainTitle}, $dia, $data, $hora. Use o WhatsApp da sua conta. Enviamos um código para confirmar."
}
