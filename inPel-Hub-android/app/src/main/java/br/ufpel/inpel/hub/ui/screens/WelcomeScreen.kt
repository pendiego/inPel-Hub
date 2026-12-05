package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OnboardingFooter
import br.ufpel.inpel.hub.ui.components.OnboardingSkipBar
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun WelcomeScreen(state: AppState) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        OnboardingSkipBar { state.finishOnboarding() }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().height(236.dp).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.logo_completo), contentDescription = null, modifier = Modifier.size(220.dp))
            }
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    "A inovação\nde Pelotas\ntambém é sua.",
                    modifier = Modifier.fillMaxWidth(),
                    style = poppins(32.sp, 38.sp, InpelColors.texto, (-0.01).em).centered(),
                )
                BasicText(
                    "Veja encontros abertos, convide quem você conhece e acompanhe o que cada encontro gerou para a cidade.",
                    modifier = Modifier.fillMaxWidth(),
                    style = inter(17.sp, 26.sp, FontWeight.Normal, InpelColors.suave).centered(),
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                InpelIcon(R.drawable.ic_verified_user, 20.dp, InpelColors.verdeEscuro)
                BasicText(
                    "Gratuito e com cadastro opcional.",
                    style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                    softWrap = false,
                )
            }
        }
        OnboardingFooter(page = 0, label = "Começar") { state.navigate(Screen.HowItWorks) }
        HomeIndicatorSpacer()
    }
}
