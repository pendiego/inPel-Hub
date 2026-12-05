package br.ufpel.inpel.hub.ui.components

import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition

/** Tab bar routing shared by the idea screens: Ideias is the current tab, so it stays put. */
fun selectIdeasTab(state: AppState, tab: Tab) {
    when (tab) {
        Tab.Agenda -> state.navigate(Screen.Agenda, Transition.Dissolve)
        Tab.Resultados -> state.navigate(Screen.Results, Transition.Dissolve)
        Tab.Ideias -> Unit
    }
}
