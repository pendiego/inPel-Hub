package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

import br.ufpel.inpel.hub.ui.components.cardSurface

private data class Rule(val icon: Int, val title: String, val body: String)

private val rules = listOf(
    Rule(R.drawable.ic_chat_bubble_4, "Converse com respeito", "Discorde das ideias, não das pessoas. Ofensas são removidas."),
    Rule(R.drawable.ic_lightbulb_4, "Fique no assunto", "Comente sobre a ideia. Propaganda e links de venda não entram."),
    Rule(R.drawable.ic_lock, "Proteja seus dados", "Não publique telefone, endereço ou documentos, seus ou de outras pessoas."),
    Rule(R.drawable.ic_info_3, "Avise quando algo estiver errado", "Toque nos três pontos da ideia e escolha Denunciar. A equipe do inPel analisa."),
)

/** Regras da comunidade: opened from "Regras" in Ideia e comentários. */
@Composable
fun CommunityRulesScreen(state: AppState) {
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Regras")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BasicText("Regras da comunidade", style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em))
            BasicText(
                "Para todo mundo se sentir à vontade de opinar.",
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
            )
            rules.forEach { rule ->
                Row(
                    Modifier.fillMaxWidth().cardSurface().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    InpelIcon(rule.icon, 24.dp, InpelColors.primaria)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(rule.title, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                        BasicText(rule.body, style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave))
                    }
                }
            }
        }
        HomeIndicatorSpacer()
    }
}
