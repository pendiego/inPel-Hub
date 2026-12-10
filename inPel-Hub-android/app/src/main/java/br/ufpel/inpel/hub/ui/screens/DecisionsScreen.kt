package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.resultsFor
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DecisionRow
import br.ufpel.inpel.hub.ui.components.FeedbackHost
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.copyText
import br.ufpel.inpel.hub.ui.components.rememberFeedback
import br.ufpel.inpel.hub.ui.components.shareText
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Decisões do encontro: the full list behind "Ver as N decisões" in Resultados, for the chosen event. */
@Composable
fun DecisionsScreen(state: AppState) {
    val context = LocalContext.current
    val feedback = rememberFeedback()
    val results = resultsFor(state.resultsEvent)
    val bottomInset = maxOf(24.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Decisões do encontro")
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BasicText(
                    state.resultsEvent,
                    style = poppins(28.sp, 32.sp, InpelColors.texto, (-0.01).em),
                )
                BasicText(
                    "O que as pessoas decidiram juntas. Segure uma decisão para copiar, ou toque em compartilhar.",
                    style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave),
                )
                Column(Modifier.fillMaxWidth().cardSurface().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    results.decisions.forEachIndexed { index, text ->
                        DecisionRow(
                            number = index + 1,
                            text = text,
                            onCopy = {
                                context.copyText("Decisão", text)
                                feedback.show("Decisão copiada")
                            },
                            onShare = { context.shareText(results.decisionShareText(index), "Compartilhar decisão") },
                        )
                    }
                }
            }
            HomeIndicatorSpacer()
        }
        FeedbackHost(feedback, bottom = bottomInset + 16.dp)
    }
}
