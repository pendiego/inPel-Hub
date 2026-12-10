package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.FieldError
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.OnboardingChip
import br.ufpel.inpel.hub.ui.components.OnboardingEnterBar
import br.ufpel.inpel.hub.ui.components.OnboardingFooter
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private val BAIRROS = listOf("Centro", "Fragata", "Três Vendas", "Areal", "Laranjal", "Porto", "São Gonçalo", "Barragem")
private val INTERESSES = listOf("Tecnologia", "Empreender", "Educação", "Acessibilidade", "Meio ambiente", "Cultura")
private const val ERRO_INTERESSE = "Escolha pelo menos um interesse"

@Composable
fun PersonalizeScreen(state: AppState) {
    var tentou by remember { mutableStateOf(false) }
    val semInteresse = tentou && state.interesses.isEmpty()
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        OnboardingEnterBar { state.navigate(Screen.SignIn) }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    "Personalize",
                    modifier = Modifier.fillMaxWidth(),
                    style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em).centered(),
                )
                BasicText(
                    "Mostramos primeiro o que acontece perto de você.",
                    modifier = Modifier.fillMaxWidth(),
                    style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
                )
            }
            ChipGroup("Seu bairro", BAIRROS, { it == state.bairro }) { state.chooseBairro(it) }
            ChipGroup(
                "O que te interessa?",
                INTERESSES,
                { it in state.interesses },
                erro = if (semInteresse) ERRO_INTERESSE else null,
            ) {
                state.toggleInteresse(it)
            }
            BasicText(
                "Você pode mudar isso depois no seu perfil.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
        }
        OnboardingFooter(page = 2, label = "Continuar") {
            tentou = true
            if (state.interesses.isNotEmpty()) state.navigate(Screen.CreateAccount)
        }
        HomeIndicatorSpacer()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroup(
    label: String,
    options: List<String>,
    isSelected: (String) -> Boolean,
    erro: String? = null,
    onToggle: (String) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(
            label,
            modifier = Modifier.fillMaxWidth(),
            style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto).centered(),
        )
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option -> OnboardingChip(option, isSelected(option)) { onToggle(option) } }
        }
        FieldError(erro)
    }
}
