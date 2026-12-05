package br.ufpel.inpel.hub

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.screens.AgendaScreen
import br.ufpel.inpel.hub.ui.screens.ConfirmCodeScreen
import br.ufpel.inpel.hub.ui.screens.CreateAccountScreen
import br.ufpel.inpel.hub.ui.screens.HowItWorksScreen
import br.ufpel.inpel.hub.ui.screens.PersonalizeScreen
import br.ufpel.inpel.hub.ui.screens.WelcomeScreen
import br.ufpel.inpel.hub.ui.screens.IdeaDetailScreen
import br.ufpel.inpel.hub.ui.screens.ProfileScreen
import br.ufpel.inpel.hub.ui.screens.IdeaSentScreen
import br.ufpel.inpel.hub.ui.screens.IdeasScreen
import br.ufpel.inpel.hub.ui.screens.InviteReceivedScreen
import br.ufpel.inpel.hub.ui.screens.InviteScreen
import br.ufpel.inpel.hub.ui.screens.ProposeIdeaScreen
import br.ufpel.inpel.hub.ui.screens.ResultsScreen

@Composable
fun InpelApp(state: AppState) {
    BackHandler(enabled = state.canGoBack) { state.back() }
    AnimatedContent(
        targetState = state.current,
        transitionSpec = {
            when (state.transition) {
                Transition.Push -> slideInHorizontally(tween(250, easing = EaseOut)) { it } togetherWith
                    slideOutHorizontally(tween(250, easing = EaseOut)) { -it / 3 }
                Transition.Dissolve -> fadeIn(tween(250)) togetherWith fadeOut(tween(250))
                Transition.Instant -> EnterTransition.None togetherWith ExitTransition.None
            }
        },
        label = "route",
    ) { screen ->
        when (screen) {
            Screen.Agenda -> AgendaScreen(state)
            Screen.Invite -> InviteScreen(state)
            Screen.InviteReceived -> InviteReceivedScreen(state)
            Screen.Results -> ResultsScreen(state)
            Screen.ProposeIdea -> ProposeIdeaScreen(state)
            Screen.IdeaSent -> IdeaSentScreen(state)
            Screen.Ideas -> IdeasScreen(state)
            Screen.IdeaDetail -> IdeaDetailScreen(state)
            Screen.Profile -> ProfileScreen(state)
            Screen.Welcome -> WelcomeScreen(state)
            Screen.HowItWorks -> HowItWorksScreen(state)
            Screen.Personalize -> PersonalizeScreen(state)
            Screen.CreateAccount -> CreateAccountScreen(state)
            Screen.ConfirmCode -> ConfirmCodeScreen(state)
        }
    }
}
