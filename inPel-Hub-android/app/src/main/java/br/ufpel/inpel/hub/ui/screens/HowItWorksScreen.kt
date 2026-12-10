package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun HowItWorksScreen(state: AppState) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        OnboardingEnterBar(onSkip = { state.navigate(Screen.Personalize) }) { state.navigate(Screen.SignIn) }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            BasicText(
                "Como funciona",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em).centered(),
            )
            Feature(
                R.drawable.ic_calendar_month_5, InpelColors.laranjaSuave, "Agenda aberta",
                "Encontros de inovação abertos a qualquer pessoa. Entre com sua conta e apareça.",
            )
            Feature(R.drawable.ic_person_add_2, InpelColors.rosaSuave, "Convide alguém", "Mande o convite pelo WhatsApp, link ou QR code.")
            Feature(R.drawable.ic_monitoring, InpelColors.verdeSuave, "Veja o que saiu", "Depois de cada encontro: quem veio, ideias e decisões.")
            Feature(R.drawable.ic_lightbulb, InpelColors.amareloSuave, "Ideias da cidade", "Proponha, curta e comente ideias para Pelotas.")
        }
        OnboardingFooter(page = 1, label = "Continuar") { state.navigate(Screen.Personalize) }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun Feature(icon: Int, fill: Color, title: String, body: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(fill),
            contentAlignment = Alignment.Center,
        ) {
            InpelIcon(icon, 24.dp, InpelColors.texto)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(title, style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
            BasicText(body, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
        }
    }
}
