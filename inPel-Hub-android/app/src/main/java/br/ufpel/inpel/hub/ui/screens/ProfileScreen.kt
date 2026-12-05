package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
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
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.Avatar
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Perfil 10: profile header, stats, next event, own ideas, preferences, no-account card. */
@Composable
fun ProfileScreen(state: AppState) {
    var whatsapp by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Seu perfil")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar("DR", 64.dp, InpelColors.primariaSuave, inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText("Diego Ruas", style = poppins(24.sp, 30.sp, InpelColors.texto))
                    BasicText("${state.bairro} · no inPel Hub desde nov 2026", style = inter(15.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                }
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .strokeInside(1.5.dp, InpelColors.primaria, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    InpelIcon(R.drawable.ic_edit_2, 22.dp, InpelColors.primaria)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("3", "encontros", InpelColors.laranjaSuave, Modifier.weight(1f))
                StatCard("2", "ideias", InpelColors.rosaSuave, Modifier.weight(1f))
                StatCard("14", "curtidas", InpelColors.verdeSuave, Modifier.weight(1f))
            }

            DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                BasicText("Seu próximo encontro", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                Row(
                    Modifier.fillMaxWidth().noRippleClick {
                        state.goingCard1 = true
                        state.navigate(Screen.Agenda, Transition.Dissolve)
                    },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DateBadge("DEZ", "10", "QUI")
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText("Café com inovação: o que é o inPel?", style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            InpelIcon(R.drawable.ic_check_circle_2, 18.dp, InpelColors.verdeEscuro)
                            BasicText("Você vai · Mercado Público, 19h", style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.verdeEscuro))
                        }
                    }
                }
            }

            DetailCard(gap = 8.dp, padding = PaddingValues(16.dp)) {
                Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Suas ideias", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                    Row(
                        Modifier.noRippleClick { state.navigate(Screen.Ideas, Transition.Dissolve) },
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText("Ver todas", style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.primaria))
                        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.primaria)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText("Visitas de escolas ao Parque Tecnológico", style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        TagPill("Em análise", R.drawable.ic_schedule_2, InpelColors.amareloSuave)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            InpelIcon(R.drawable.ic_favorite_6, 18.dp, InpelColors.rosa)
                            BasicText("12", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                            InpelIcon(R.drawable.ic_chat_bubble_2, 18.dp, InpelColors.suave)
                            BasicText("3", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                        }
                    }
                }
            }

            DetailCard(gap = 0.dp, padding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
                BasicText("Preferências", style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                PrefRow(R.drawable.ic_location_on_2, "Bairro", state.bairro)
                PrefDivider()
                PrefRow(R.drawable.ic_interests, "Interesses", "${state.interesses.size}")
                PrefDivider()
                Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    InpelIcon(R.drawable.ic_notifications, 24.dp, InpelColors.texto)
                    BasicText(
                        "Avisos pelo WhatsApp",
                        modifier = Modifier.weight(1f),
                        style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto),
                    )
                    Toggle(whatsapp) { whatsapp = !whatsapp }
                }
                PrefDivider()
                PrefRow(R.drawable.ic_format_size, "Tamanho do texto", "Grande")
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(InpelColors.primariaSuave)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InpelIcon(R.drawable.ic_smartphone, 22.dp, InpelColors.texto)
                    BasicText(
                        "Sem cadastro: seus dados ficam neste celular.",
                        modifier = Modifier.weight(1f),
                        style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto),
                    )
                }
                BasicText(
                    "Quer usar em outro aparelho? Crie uma conta só com seu WhatsApp.",
                    style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.texto),
                )
                ActionButton(
                    label = "Salvar em outro aparelho",
                    icon = R.drawable.ic_smartphone_2,
                    container = InpelColors.superficie,
                    contentColor = InpelColors.primaria,
                    modifier = Modifier.fillMaxWidth(),
                    border = InpelColors.primaria,
                    hPad = 20.dp,
                    onClick = { state.navigate(Screen.CreateAccount) },
                )
            }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun StatCard(number: String, label: String, fill: Color, modifier: Modifier) {
    Column(
        modifier
            .height(76.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(fill)
            .padding(12.dp),
    ) {
        BasicText(number, style = poppins(28.sp, 32.sp, InpelColors.texto))
        BasicText(label, style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
    }
}

@Composable
private fun PrefRow(icon: Int, label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().height(56.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InpelIcon(icon, 24.dp, InpelColors.texto)
        BasicText(label, modifier = Modifier.weight(1f), style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(value, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
            InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.suave)
        }
    }
}

@Composable
private fun PrefDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(InpelColors.bordaCartao))
}

/** 52x32 switch: primaria track with knob at the right when on, control-border track with knob at the left when off. */
@Composable
private fun Toggle(on: Boolean, onToggle: () -> Unit) {
    Box(
        Modifier
            .size(52.dp, 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (on) InpelColors.primaria else InpelColors.bordaControle)
            .noRippleClick(onToggle)
            .padding(4.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(InpelColors.superficie))
    }
}
