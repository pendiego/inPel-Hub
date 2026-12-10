package br.ufpel.inpel.hub.nav

private val ORG_REGISTRATION: Set<Screen> = setOf(
    Screen.OrgIntro,
    Screen.OrgSignIn,
    Screen.OrgSignInCode,
    Screen.OrgData,
    Screen.OrgLink,
    Screen.OrgPhotos,
    Screen.OrgSignupCode,
    Screen.OrgPending,
)

/** Pops the registration and code screens so the panel replaces them: back from it must not return to a form. */
fun AppState.entrarNoPainel() {
    while (canGoBack && current in ORG_REGISTRATION) back()
    if (current != Screen.OrgPanel) navigate(Screen.OrgPanel)
}

fun AppState.voltarAoPainel() {
    while (canGoBack && current != Screen.OrgPanel) back()
    if (current != Screen.OrgPanel) navigate(Screen.OrgPanel, Transition.Dissolve)
}

fun AppState.abrirAgenda(eventoId: String? = null) {
    agenda.focusId = eventoId
    navigate(Screen.Agenda)
}

fun AgendaState.eventoDaIdeia(idea: Idea): AgendaEvent? = events.firstOrNull { it.ideaId == idea.id }

fun AppState.ideiaHospedada(idea: Idea): Boolean = idea.hostedBy != null || agenda.eventoDaIdeia(idea) != null
