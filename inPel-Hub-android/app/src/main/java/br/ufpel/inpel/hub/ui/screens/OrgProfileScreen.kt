package br.ufpel.inpel.hub.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.EventStatus
import br.ufpel.inpel.hub.nav.ORG_NAME
import br.ufpel.inpel.hub.nav.ORG_SERVICES
import br.ufpel.inpel.hub.nav.abrirAgenda
import br.ufpel.inpel.hub.nav.orgPhoneDial
import br.ufpel.inpel.hub.nav.orgSiteLabel
import br.ufpel.inpel.hub.nav.orgSiteUrl
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DetailCard
import br.ufpel.inpel.hub.ui.components.EventSummaryRow
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.OrgPhotoTile
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatCard
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.ToastHost
import br.ufpel.inpel.hub.ui.components.VerifiedName
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.rememberToast
import br.ufpel.inpel.hub.ui.components.startIfPossible
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

@Composable
fun OrgProfileScreen(state: AppState) {
    val org = state.org
    val ideas = state.ideas
    val agenda = state.agenda
    val context = LocalContext.current
    val toast = rememberToast()
    val proximos = agenda.orgEvents.filter { it.status == EventStatus.Publicado && !it.date.isBefore(AGENDA_TODAY) }
    val hospedadas = agenda.orgEvents.mapNotNull { it.ideaId }.distinct().mapNotNull(ideas::byId)
    val pessoas = proximos.sumOf(agenda::attendees)

    fun open(intent: Intent) {
        if (!context.startIfPossible(intent)) toast.show("Não foi possível abrir.")
    }

    Box(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        Column(Modifier.fillMaxSize()) {
            StatusBarSpacer()
            BackTopBar(onBack = state::back, title = "Perfil da organização")
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val logo = org.logoPublicado
                    if (logo != null) {
                        OrgPhotoTile(logo, size = 80.dp, radius = 22.dp)
                    } else {
                        Box(
                            Modifier.size(80.dp).clip(RoundedCornerShape(22.dp)).background(InpelColors.primariaSuave),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText("H8", style = poppins(24.sp, 30.sp, InpelColors.primaria))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        VerifiedName(ORG_NAME)
                        BasicText(state.orgPanel.tagline, style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
                        BasicText("Pelotas, RS · desde 2014", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                    }
                }

                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("${proximos.size}", if (proximos.size == 1) "evento" else "eventos", InpelColors.laranjaSuave, Modifier.weight(1f)) { state.abrirAgenda() }
                    StatCard("${hospedadas.size}", if (hospedadas.size == 1) "ideia" else "ideias", InpelColors.rosaSuave, Modifier.weight(1f))
                    StatCard("$pessoas", if (pessoas == 1) "pessoa vai" else "pessoas vão", InpelColors.verdeSuave, Modifier.weight(1f))
                }

                DetailCard(gap = 8.dp, padding = PaddingValues(16.dp)) {
                    BasicText("Sobre", style = poppins(16.sp, 24.sp, InpelColors.texto))
                    BasicText(state.orgPanel.description, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
                }

                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    BasicText("Serviços", style = poppins(16.sp, 24.sp, InpelColors.texto))
                    ORG_SERVICES.forEach { (nome, descricao) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            BasicText(nome, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
                            BasicText(descricao, style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave))
                        }
                    }
                }

                BasicText("Fotos", style = poppins(16.sp, 24.sp, InpelColors.texto))
                if (org.fotosPublicadas.isEmpty()) {
                    BasicText("Ainda não há fotos publicadas.", style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
                } else {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        org.fotosPublicadas.forEach { OrgPhotoTile(it, size = 148.dp, radius = 16.dp) }
                    }
                }

                DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                    BasicText("Próximos eventos", style = poppins(16.sp, 24.sp, InpelColors.texto))
                    if (proximos.isEmpty()) {
                        BasicText("Nenhum evento publicado por enquanto.", style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.suave))
                    } else {
                        proximos.forEach { evento ->
                            EventSummaryRow(evento) { state.openEvent(evento.id) }
                        }
                    }
                }

                if (hospedadas.isNotEmpty()) {
                    DetailCard(gap = 12.dp, padding = PaddingValues(16.dp)) {
                        BasicText("Ideias hospedadas", style = poppins(16.sp, 24.sp, InpelColors.texto))
                        hospedadas.forEach { idea ->
                            Row(
                                Modifier.pressableClick { state.openIdea(idea.id) }.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    BasicText(idea.title, style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        InpelIcon(R.drawable.ic_lightbulb_4, 18.dp, InpelColors.primaria)
                                        BasicText(
                                            "Ideia de ${idea.author} · ${ideas.likes(idea)} curtidas",
                                            style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                                        )
                                    }
                                }
                                InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.suave)
                            }
                        }
                    }
                }

                val panel = state.orgPanel
                if (listOf(panel.site, panel.email, panel.phone, panel.address).any { it.isNotBlank() }) {
                    DetailCard(gap = 4.dp, padding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
                        BasicText("Contato", style = poppins(16.sp, 24.sp, InpelColors.texto))
                        if (panel.site.isNotBlank()) {
                            ContactRow(R.drawable.ic_apartment, orgSiteLabel(panel.site)) {
                                open(Intent(Intent.ACTION_VIEW, Uri.parse(orgSiteUrl(panel.site))))
                            }
                        }
                        if (panel.email.isNotBlank()) {
                            ContactRow(R.drawable.ic_mail, panel.email.trim()) {
                                open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${panel.email.trim()}")))
                            }
                        }
                        if (panel.phone.isNotBlank()) {
                            ContactRow(R.drawable.ic_smartphone, panel.phone.trim()) {
                                open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${orgPhoneDial(panel.phone)}")))
                            }
                        }
                        if (panel.address.isNotBlank()) {
                            ContactRow(R.drawable.ic_location_on, panel.address.trim()) {
                                open(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(panel.address.trim())}")))
                            }
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
                PanelButton(
                    label = "Ver agenda",
                    container = InpelColors.primaria,
                    contentColor = InpelColors.sobrePrimaria,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { state.abrirAgenda() },
                )
            }
            HomeIndicatorSpacer()
        }
        ToastHost(toast, bottom = 96.dp)
    }
}

@Composable
private fun ContactRow(icon: Int, text: String, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick).fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InpelIcon(icon, 24.dp, InpelColors.texto)
        BasicText(text, modifier = Modifier.weight(1f), style = inter(16.sp, 24.sp, FontWeight.Medium, InpelColors.texto))
        InpelIcon(R.drawable.ic_chevron_right, 20.dp, InpelColors.suave)
    }
}
