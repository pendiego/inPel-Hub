package br.ufpel.inpel.hub.ui.screens

import br.ufpel.inpel.hub.ui.components.riseIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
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
import br.ufpel.inpel.hub.ui.components.OnboardingEnterBar
import br.ufpel.inpel.hub.ui.components.OnboardingFooter
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TextLinkButton
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun WelcomeScreen(state: AppState) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        OnboardingEnterBar { state.navigate(Screen.SignIn) }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.riseIn().fillMaxWidth().height(236.dp).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.logo_completo), contentDescription = null, modifier = Modifier.size(220.dp))
            }
            Column(
                Modifier.riseIn(70).fillMaxWidth(),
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
            // Figma keeps two empty 0dp frames here, which add 40dp between the text and the guarantee line.
            Spacer(Modifier.height(0.dp))
            Spacer(Modifier.height(0.dp))
            Row(Modifier.riseIn(140), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                InpelIcon(R.drawable.ic_verified_user, 20.dp, InpelColors.verdeEscuro)
                BasicText(
                    "Gratuito. Entre com seu WhatsApp.",
                    style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                    softWrap = false,
                )
            }
            TextLinkButton("Sou de uma organização", { state.navigate(Screen.OrgIntro) })
        }
        OnboardingFooter(page = 0, label = "Começar") { state.navigate(Screen.HowItWorks) }
        HomeIndicatorSpacer()
    }
}
