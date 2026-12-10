package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.OnboardingChip
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

private val BAIRROS = listOf("Centro", "Fragata", "Três Vendas", "Areal", "Laranjal", "Porto", "São Gonçalo", "Barragem")
private val INTERESSES = listOf("Tecnologia", "Empreender", "Educação", "Acessibilidade", "Meio ambiente", "Cultura")

/** Bairro e interesses: edits the onboarding 00c choices from Perfil. Choices apply as you tap. */
@Composable
fun EditPreferencesScreen(state: AppState) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Bairro e interesses")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Group("Seu bairro", "Mostramos primeiro o que acontece perto de você.", BAIRROS, { it == state.bairro }) { state.chooseBairro(it) }
            Group(
                "O que te interessa?",
                if (state.interesses.isEmpty()) "Escolha quantos quiser. Pode deixar em branco." else "${state.interesses.size} escolhidos. Toque de novo para tirar.",
                INTERESSES,
                { it in state.interesses },
            ) { state.toggleInteresse(it) }
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
            ActionButton(
                label = "Pronto",
                icon = R.drawable.ic_check_2,
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                hPad = 20.dp,
                onClick = state::back,
            )
        }
        HomeIndicatorSpacer()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(label: String, hint: String, options: List<String>, isSelected: (String) -> Boolean, onToggle: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText(label, modifier = Modifier.fillMaxWidth(), style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto).centered())
        BasicText(hint, modifier = Modifier.fillMaxWidth(), style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave).centered())
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option -> OnboardingChip(option, isSelected(option)) { onToggle(option) } }
        }
    }
}
