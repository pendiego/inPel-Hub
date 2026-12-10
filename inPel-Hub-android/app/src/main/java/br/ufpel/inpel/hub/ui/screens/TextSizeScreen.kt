package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import br.ufpel.inpel.hub.nav.TextSize
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.ToastHost
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.rememberToast
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/**
 * Tamanho do texto: applied app-wide through the font density in MainActivity, so the example
 * below already shows the chosen size as you tap.
 */
@Composable
fun TextSizeScreen(state: AppState) {
    val toast = rememberToast()
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Tamanho do texto")
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BasicText(
                    "Escolha o tamanho que fica mais confortável de ler.",
                    style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                )
                Column(Modifier.fillMaxWidth().cardSurface().padding(horizontal = 16.dp)) {
                    TextSize.entries.forEachIndexed { index, size ->
                        val selected = state.textSize == size
                        Row(
                            Modifier.pressableClick {
                                state.chooseTextSize(size)
                                toast.show("Salvo")
                            }.fillMaxWidth().height(52.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InpelIcon(
                                if (selected) R.drawable.ic_radio_button_checked else R.drawable.ic_radio_button_unchecked,
                                24.dp,
                                if (selected) InpelColors.primaria else InpelColors.bordaControle,
                            )
                            BasicText(size.label, Modifier.weight(1f), style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto))
                        }
                        if (index < TextSize.entries.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(InpelColors.bordaCartao))
                        }
                    }
                }
                Column(
                    Modifier.fillMaxWidth().background(InpelColors.primariaSuave, RoundedCornerShape(20.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BasicText("Exemplo", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                    BasicText("Café com inovação: o que é o inPel?", style = poppins(20.sp, 26.sp, InpelColors.texto))
                    BasicText("Quinta, 19h, no Mercado Público. De graça.", style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
                }
            }
            HomeIndicatorSpacer()
        }
        ToastHost(toast)
    }
}
