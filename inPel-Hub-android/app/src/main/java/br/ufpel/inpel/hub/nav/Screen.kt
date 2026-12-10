package br.ufpel.inpel.hub.nav

sealed interface Screen {
    data object Welcome : Screen
    data object HowItWorks : Screen
    data object Personalize : Screen
    data object CreateAccount : Screen
    data object ConfirmCode : Screen
    data object Agenda : Screen
    data object EventDetail : Screen
    data object Invite : Screen
    data object InviteReceived : Screen
    data object Results : Screen
    data object ProposeIdea : Screen
    data object IdeaSent : Screen
    data object Ideas : Screen
    data object IdeaDetail : Screen
    data object Profile : Screen
    data object Decisions : Screen
    data object CommunityRules : Screen
    data object EditPreferences : Screen
    data object EditProfile : Screen
    data object TextSizeSetting : Screen

    data object SignIn : Screen
    data object InviteSignIn : Screen
    data object InviteCode : Screen
    data object InviteCreateAccount : Screen
    data object Search : Screen
    data object EditMessage : Screen

    data object OrgIntro : Screen
    data object OrgSignIn : Screen
    data object OrgSignInCode : Screen
    data object OrgData : Screen
    data object OrgLink : Screen
    data object OrgPhotos : Screen
    data object OrgSignupCode : Screen
    data object OrgPending : Screen
    data object OrgPanel : Screen
    data object OrgIdeas : Screen
    data object OrgIdeaDetail : Screen
    data object OrgHostIdea : Screen
    data object OrgCreateEvent : Screen
    data object OrgEventSent : Screen
    data object OrgProfile : Screen
    data object OrgEditProfile : Screen
}
