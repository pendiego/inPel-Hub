package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.nav.Transition
import br.ufpel.inpel.hub.ui.components.ActionButton
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.FeedbackHost
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.copyText
import br.ufpel.inpel.hub.ui.components.inviteText
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.rememberFeedback
import br.ufpel.inpel.hub.ui.components.sendWhatsApp
import br.ufpel.inpel.hub.ui.components.shareText
import br.ufpel.inpel.hub.ui.components.shareUrl
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun InviteScreen(state: AppState) {
    val agenda = state.agenda
    val event = agenda.invite
    val message = agenda.inviteMessage(event)
    val context = LocalContext.current
    val feedback = rememberFeedback()
    val received = if (event.host != null) Transition.Push else Transition.Dissolve
    val bottomInset = maxOf(24.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Convidar alguém")
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().cardSurface().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DateBadge(event.month, event.day, event.weekday)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(event.title, style = poppins(20.sp, 26.sp, InpelColors.texto))
                        BasicText(
                            event.inviteMeta,
                            style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.suave),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            "Mensagem pronta",
                            modifier = Modifier.weight(1f),
                            style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                        )
                        Row(
                            Modifier
                                .height(44.dp)
                                .noRippleClick { state.navigate(Screen.EditMessage) }
                                .padding(start = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InpelIcon(R.drawable.ic_edit_3, 20.dp, InpelColors.primaria)
                            BasicText("Editar", softWrap = false, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria))
                        }
                    }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(InpelColors.verdeSuave, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BasicText(
                            message,
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                        )
                        BasicText(
                            event.link,
                            style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria)
                                .copy(textDecoration = TextDecoration.Underline),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton(
                        label = "Enviar no WhatsApp",
                        icon = R.drawable.ic_chat_2,
                        container = InpelColors.primaria,
                        contentColor = InpelColors.sobrePrimaria,
                        modifier = Modifier.fillMaxWidth(),
                        hPad = 20.dp,
                        onClick = {
                            context.sendWhatsApp(event.inviteText(message))
                            state.navigate(Screen.InviteReceived, received)
                        },
                    )
                    ActionButton(
                        label = "Copiar link",
                        icon = R.drawable.ic_content_copy_2,
                        container = InpelColors.superficie,
                        contentColor = InpelColors.primaria,
                        modifier = Modifier.fillMaxWidth(),
                        border = InpelColors.primaria,
                        hPad = 20.dp,
                        onClick = {
                            context.copyText("link", event.shareUrl())
                            feedback.show("Link copiado")
                        },
                    )
                    MoreOptions {
                        context.shareText(event.inviteText(message), "Convidar para ${event.plainTitle}")
                    }
                }
                Row(
                    Modifier.fillMaxWidth().cardSurface().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InpelIcon(R.drawable.ic_qr_moldura, 122.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(
                            "Ou mostre o QR code",
                            style = inter(18.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto),
                        )
                        BasicText(
                            "Quem escanear vê a agenda e entra com a conta para ir.",
                            style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                        )
                    }
                }
            }
            HomeIndicatorSpacer()
        }
        FeedbackHost(feedback, bottom = bottomInset + 16.dp)
    }
}

@Composable
private fun MoreOptions(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(44.dp).noRippleClick(onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InpelIcon(R.drawable.ic_more_horiz, 20.dp, InpelColors.primaria)
        BasicText("Mais opções", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
    }
}
