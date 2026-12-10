package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.entrarNoPainel
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgCard
import br.ufpel.inpel.hub.ui.components.OrgColors
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.components.popIn
import br.ufpel.inpel.hub.ui.components.formatarWhatsApp
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgPendingScreen(state: AppState) {
    var ajustes by remember { mutableStateOf(false) }
    val whatsapp = formatarWhatsApp(state.org.whatsappResponsavel)
    OrgFormPage(
        onBack = { state.back() },
        title = null,
        gap = 16.dp,
        alignment = Alignment.CenterHorizontally,
        body = {
            Box(
                Modifier.popIn().size(72.dp).clip(CircleShape).background(InpelColors.amareloSuave),
                contentAlignment = Alignment.Center,
            ) {
                InpelIcon(if (ajustes) R.drawable.ic_info_2 else R.drawable.ic_hourglass_top_2, 36.dp, OrgColors.aviso)
            }
            BasicText(
                if (ajustes) "Precisamos de ajustes" else "Cadastro enviado",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                if (ajustes) {
                    "A equipe do inPel pediu ajustes no cadastro. Corrija e envie de novo."
                } else {
                    "A equipe do inPel e o Parque Tecnológico vão conferir os dados. Avisamos pelo WhatsApp $whatsapp."
                },
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            OrgCard(gap = 14.dp) {
                BasicText("Andamento", style = poppins(16.sp, 24.sp, InpelColors.texto), softWrap = false)
                StepRow(R.drawable.ic_check_circle_5, InpelColors.verdeEscuro, "Dados recebidos", "Recebido hoje")
                if (ajustes) {
                    StepRow(R.drawable.ic_info_3, OrgColors.aviso, "Equipe do inPel", "Pediu ajustes")
                } else {
                    StepRow(R.drawable.ic_hourglass_top_3, OrgColors.aviso, "Equipe do inPel", "Em análise")
                }
                StepRow(R.drawable.ic_schedule_3, InpelColors.placeholder, "Parque Tecnológico", "Aguardando")
            }
            if (ajustes) {
                OrgCard(gap = 12.dp) {
                    BasicText("O que ajustar", style = poppins(16.sp, 24.sp, InpelColors.texto), softWrap = false)
                    BasicText(
                        "O CNPJ não confere com o nome da organização. Confira os 14 números.",
                        modifier = Modifier.fillMaxWidth(),
                        style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                    )
                }
            }
        },
        footer = {
            if (ajustes) {
                OrgButton("Corrigir dados", onClick = { state.navigate(Screen.OrgData) })
            } else {
                OrgButton("Voltar ao início", onClick = { state.navigate(Screen.Welcome) })
                OrgButton(
                    "Simular aprovação",
                    onClick = {
                        state.org.aprovarFotos()
                        state.entrarNoPainel()
                    },
                    filled = false,
                )
                OrgButton("Ver ajustes pedidos", onClick = { ajustes = true }, filled = false)
            }
        },
    )
}

@Composable
private fun StepRow(icon: Int, tint: Color, title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        InpelIcon(icon, 24.dp, tint)
        Column(Modifier.weight(1f)) {
            BasicText(title, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
            BasicText(subtitle, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave), softWrap = false)
        }
    }
}
