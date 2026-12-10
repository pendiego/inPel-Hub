package br.ufpel.inpel.hub

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.screens.AgendaScreen
import br.ufpel.inpel.hub.ui.screens.CommunityRulesScreen
import br.ufpel.inpel.hub.ui.screens.DecisionsScreen
import br.ufpel.inpel.hub.ui.screens.EditPreferencesScreen
import br.ufpel.inpel.hub.ui.screens.EditProfileScreen
import br.ufpel.inpel.hub.ui.screens.TextSizeScreen
import br.ufpel.inpel.hub.ui.screens.ConfirmCodeScreen
import br.ufpel.inpel.hub.ui.screens.CreateAccountScreen
import br.ufpel.inpel.hub.ui.screens.HowItWorksScreen
import br.ufpel.inpel.hub.ui.screens.PersonalizeScreen
import br.ufpel.inpel.hub.ui.screens.WelcomeScreen
import br.ufpel.inpel.hub.ui.screens.IdeaDetailScreen
import br.ufpel.inpel.hub.ui.screens.ProfileScreen
import br.ufpel.inpel.hub.ui.screens.EventDetailScreen
import br.ufpel.inpel.hub.ui.screens.IdeaSentScreen
import br.ufpel.inpel.hub.ui.screens.IdeasScreen
import br.ufpel.inpel.hub.ui.screens.InviteReceivedScreen
import br.ufpel.inpel.hub.ui.screens.InviteScreen
import br.ufpel.inpel.hub.ui.screens.ProposeIdeaScreen
import br.ufpel.inpel.hub.ui.screens.ResultsScreen
import br.ufpel.inpel.hub.ui.screens.SignInScreen
import br.ufpel.inpel.hub.ui.screens.InviteSignInScreen
import br.ufpel.inpel.hub.ui.screens.InviteCodeScreen
import br.ufpel.inpel.hub.ui.screens.InviteCreateAccountScreen
import br.ufpel.inpel.hub.ui.screens.SearchScreen
import br.ufpel.inpel.hub.ui.screens.EditMessageScreen
import br.ufpel.inpel.hub.ui.screens.OrgIntroScreen
import br.ufpel.inpel.hub.ui.screens.OrgSignInScreen
import br.ufpel.inpel.hub.ui.screens.OrgSignInCodeScreen
import br.ufpel.inpel.hub.ui.screens.OrgDataScreen
import br.ufpel.inpel.hub.ui.screens.OrgLinkScreen
import br.ufpel.inpel.hub.ui.screens.OrgPhotosScreen
import br.ufpel.inpel.hub.ui.screens.OrgSignupCodeScreen
import br.ufpel.inpel.hub.ui.screens.OrgPendingScreen
import br.ufpel.inpel.hub.ui.screens.OrgPanelScreen
import br.ufpel.inpel.hub.ui.screens.OrgIdeasScreen
import br.ufpel.inpel.hub.ui.screens.OrgIdeaDetailScreen
import br.ufpel.inpel.hub.ui.screens.OrgHostIdeaScreen
import br.ufpel.inpel.hub.ui.screens.OrgCreateEventScreen
import br.ufpel.inpel.hub.ui.screens.OrgEventSentScreen
import br.ufpel.inpel.hub.ui.screens.OrgProfileScreen
import br.ufpel.inpel.hub.ui.screens.OrgEditProfileScreen

private const val PUSH_MS = 280
private const val DISSOLVE_MS = 150

@Composable
fun InpelApp(state: AppState) {
    BackHandler(enabled = state.canGoBack) { state.back() }
    AnimatedContent(
        targetState = state.current,
        transitionSpec = {
            when (state.transition) {
                Transition.Push ->
                    (slideInHorizontally(tween(PUSH_MS, easing = EaseOutStrong)) { it } togetherWith
                        slideOutHorizontally(tween(PUSH_MS, easing = EaseOutStrong)) { -it / 4 })
                        .apply { targetContentZIndex = 1f }
                Transition.PushBack ->
                    (slideInHorizontally(tween(PUSH_MS, easing = EaseOutStrong)) { -it / 4 } togetherWith
                        slideOutHorizontally(tween(PUSH_MS, easing = EaseOutStrong)) { it })
                        .apply { targetContentZIndex = -1f }
                Transition.Dissolve ->
                    (fadeIn(tween(DISSOLVE_MS, easing = EaseOutStrong)) togetherWith ExitTransition.None)
                        .apply { targetContentZIndex = 1f }
                Transition.Instant -> EnterTransition.None togetherWith ExitTransition.None
            }
        },
        label = "route",
    ) { screen ->
        when (screen) {
            Screen.Agenda -> AgendaScreen(state)
            Screen.EventDetail -> EventDetailScreen(state)
            Screen.Invite -> InviteScreen(state)
            Screen.InviteReceived -> InviteReceivedScreen(state)
            Screen.Results -> ResultsScreen(state)
            Screen.ProposeIdea -> ProposeIdeaScreen(state)
            Screen.IdeaSent -> IdeaSentScreen(state)
            Screen.Ideas -> IdeasScreen(state)
            Screen.IdeaDetail -> IdeaDetailScreen(state)
            Screen.Profile -> ProfileScreen(state)
            Screen.Decisions -> DecisionsScreen(state)
            Screen.CommunityRules -> CommunityRulesScreen(state)
            Screen.EditPreferences -> EditPreferencesScreen(state)
            Screen.EditProfile -> EditProfileScreen(state)
            Screen.TextSizeSetting -> TextSizeScreen(state)
            Screen.Welcome -> WelcomeScreen(state)
            Screen.HowItWorks -> HowItWorksScreen(state)
            Screen.Personalize -> PersonalizeScreen(state)
            Screen.CreateAccount -> CreateAccountScreen(state)
            Screen.ConfirmCode -> ConfirmCodeScreen(state)
            Screen.SignIn -> SignInScreen(state)
            Screen.InviteSignIn -> InviteSignInScreen(state)
            Screen.InviteCode -> InviteCodeScreen(state)
            Screen.InviteCreateAccount -> InviteCreateAccountScreen(state)
            Screen.Search -> SearchScreen(state)
            Screen.EditMessage -> EditMessageScreen(state)
            Screen.OrgIntro -> OrgIntroScreen(state)
            Screen.OrgSignIn -> OrgSignInScreen(state)
            Screen.OrgSignInCode -> OrgSignInCodeScreen(state)
            Screen.OrgData -> OrgDataScreen(state)
            Screen.OrgLink -> OrgLinkScreen(state)
            Screen.OrgPhotos -> OrgPhotosScreen(state)
            Screen.OrgSignupCode -> OrgSignupCodeScreen(state)
            Screen.OrgPending -> OrgPendingScreen(state)
            Screen.OrgPanel -> OrgPanelScreen(state)
            Screen.OrgIdeas -> OrgIdeasScreen(state)
            Screen.OrgIdeaDetail -> OrgIdeaDetailScreen(state)
            Screen.OrgHostIdea -> OrgHostIdeaScreen(state)
            Screen.OrgCreateEvent -> OrgCreateEventScreen(state)
            Screen.OrgEventSent -> OrgEventSentScreen(state)
            Screen.OrgProfile -> OrgProfileScreen(state)
            Screen.OrgEditProfile -> OrgEditProfileScreen(state)
        }
    }
}
