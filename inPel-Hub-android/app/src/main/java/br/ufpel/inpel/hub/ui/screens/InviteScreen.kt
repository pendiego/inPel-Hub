package br.ufpel.inpel.hub.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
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
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

private const val LINK = "inpelhub.app/e/cafe-10dez"

/** 03 Convidar alguem: back bar, event summary, ready-made message, share actions and QR. */
@Composable
fun InviteScreen(state: AppState) {
    val clipboard = LocalContext.current.getSystemService(ClipboardManager::class.java)
    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            Row(Modifier.fillMaxWidth().height(56.dp).padding(end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).noRippleClick(state::back), contentAlignment = Alignment.Center) {
                    InpelIcon(R.drawable.ic_arrow_back, 24.dp, InpelColors.texto)
                }
                BasicText(
                    "Convidar alguém",
                    modifier = Modifier.weight(1f),
                    softWrap = false,
                    style = poppins(20.sp, 26.sp, InpelColors.texto),
                )
            }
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
                    DateBadge("DEZ", "10", "QUI")
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(
                            "Café com inovação:\no que é o inPel?",
                            style = poppins(20.sp, 26.sp, InpelColors.texto),
                        )
                        BasicText(
                            "Mercado Público · 19h",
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
                            Modifier.height(44.dp).padding(start = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InpelIcon(R.drawable.ic_edit, 20.dp, InpelColors.primaria)
                            BasicText("Editar", softWrap = false, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria))
                        }
                    }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                InpelColors.verdeSuave,
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp),
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BasicText(
                            "Oi! Vai ter um encontro aberto sobre inovação em Pelotas: Café com inovação, quinta (10/12), 19h, no Mercado Público. É de graça e sem cadastro. Vamos juntos?",
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                        )
                        BasicText(
                            LINK,
                            style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria)
                                .copy(textDecoration = TextDecoration.Underline),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton(
                        label = "Enviar no WhatsApp",
                        icon = R.drawable.ic_chat,
                        container = InpelColors.primaria,
                        contentColor = InpelColors.sobrePrimaria,
                        modifier = Modifier.fillMaxWidth(),
                        hPad = 20.dp,
                        onClick = { state.navigate(Screen.InviteReceived, Transition.Dissolve) },
                    )
                    ActionButton(
                        label = "Copiar link",
                        icon = R.drawable.ic_content_copy,
                        container = InpelColors.superficie,
                        contentColor = InpelColors.primaria,
                        modifier = Modifier.fillMaxWidth(),
                        border = InpelColors.primaria,
                        hPad = 20.dp,
                        onClick = {
                            clipboard.setPrimaryClip(ClipData.newPlainText("link", LINK))
                            state.navigate(Screen.InviteReceived, Transition.Dissolve)
                        },
                    )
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
                            "Quem escanear vê a agenda, sem cadastro.",
                            style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                        )
                    }
                }
            }
            HomeIndicatorSpacer()
        }
    }
}
