package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgButton
import br.ufpel.inpel.hub.ui.components.OrgCard
import br.ufpel.inpel.hub.ui.components.OrgFormPage
import br.ufpel.inpel.hub.ui.components.centered
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgIntroScreen(state: AppState) {
    OrgFormPage(
        onBack = { state.back() },
        title = null,
        gap = 16.dp,
        alignment = Alignment.CenterHorizontally,
        body = {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(InpelColors.primariaSuave),
                contentAlignment = Alignment.Center,
            ) {
                InpelIcon(R.drawable.ic_apartment, 36.dp, InpelColors.primaria)
            }
            BasicText(
                "Sua organização",
                modifier = Modifier.fillMaxWidth(),
                style = poppins(32.sp, 38.sp, InpelColors.texto).centered(),
            )
            BasicText(
                "Para empresas, universidades e instituições envolvidas com o inPel. Anuncie eventos e hospede ideias.",
                modifier = Modifier.fillMaxWidth(),
                style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave).centered(),
            )
            OrgCard(gap = 10.dp) {
                BasicText("Como funciona o acesso", style = poppins(16.sp, 24.sp, InpelColors.texto), softWrap = false)
                AccessRow(R.drawable.ic_id_card, "Cadastro com CNPJ")
                AccessRow(R.drawable.ic_verified_5, "Aprovação do inPel e do Parque Tecnológico")
                AccessRow(R.drawable.ic_event, "Depois, hospede ideias e crie eventos")
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InpelColors.primariaSuave)
                    .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                InpelIcon(R.drawable.ic_shield, 20.dp, InpelColors.primaria)
                BasicText(
                    "Cidadãos e organizações entram com conta. Organizações precisam de cadastro aprovado.",
                    modifier = Modifier.weight(1f),
                    style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
                )
            }
        },
        footer = {
            OrgButton("Cadastrar organização", onClick = { state.navigate(Screen.OrgData) }, icon = R.drawable.ic_add)
            OrgButton("Já tenho cadastro", onClick = { state.navigate(Screen.OrgSignIn) }, filled = false)
        },
    )
}

@Composable
private fun AccessRow(icon: Int, text: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        InpelIcon(icon, 24.dp, InpelColors.primaria)
        BasicText(text, modifier = Modifier.weight(1f), style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto))
    }
}
