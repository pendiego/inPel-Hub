package br.ufpel.inpel.hub.nav

sealed interface Screen {
    data object Welcome : Screen
    data object HowItWorks : Screen
    data object Personalize : Screen
    data object CreateAccount : Screen
    data object ConfirmCode : Screen
    data object Agenda : Screen
    data object Invite : Screen
    data object InviteReceived : Screen
    data object Results : Screen
    data object ProposeIdea : Screen
    data object IdeaSent : Screen
    data object Ideas : Screen
    data object IdeaDetail : Screen
    data object Profile : Screen
}
