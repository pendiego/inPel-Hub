package br.ufpel.inpel.hub.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** [whatsapp] holds digits only. */
class AuthState {
    var nome by mutableStateOf("")
    var whatsapp by mutableStateOf("")
    var aceito by mutableStateOf(false)
}
