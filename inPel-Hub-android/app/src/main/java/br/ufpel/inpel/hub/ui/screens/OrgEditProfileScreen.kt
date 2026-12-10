package br.ufpel.inpel.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.OrgPhoto
import br.ufpel.inpel.hub.nav.orgEmailErro
import br.ufpel.inpel.hub.nav.orgPhoneErro
import br.ufpel.inpel.hub.nav.orgSiteErro
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.OrgField
import br.ufpel.inpel.hub.ui.components.OrgPhotoEditor
import br.ufpel.inpel.hub.ui.components.OrgTextArea
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

/**
 * Editing works on a copy: Cancelar discards it. Saving applies the description at once; logo or
 * photo changes wait for approval, so the public profile keeps the published ones until then.
 */
@Composable
fun OrgEditProfileScreen(state: AppState) {
    val org = state.org
    val panel = state.orgPanel
    val baseLogo = if (panel.photosInReview) org.logo else org.logoPublicado
    val baseFotos = if (panel.photosInReview) org.fotos.toList() else org.fotosPublicadas.toList()
    var logo by remember { mutableStateOf(baseLogo) }
    val fotos = remember { mutableStateListOf<OrgPhoto>().apply { addAll(baseFotos) } }
    var sobre by remember { mutableStateOf(panel.description) }
    var tagline by remember { mutableStateOf(panel.tagline) }
    var site by remember { mutableStateOf(panel.site) }
    var email by remember { mutableStateOf(panel.email) }
    var phone by remember { mutableStateOf(panel.phone) }
    var address by remember { mutableStateOf(panel.address) }
    var tentou by remember { mutableStateOf(false) }
    fun salvar() {
        tentou = true
        if (sobre.isBlank() || tagline.isBlank() || orgSiteErro(site) != null || orgEmailErro(email) != null || orgPhoneErro(phone) != null) return
        val mudou = logo != org.logoPublicado || fotos.toList() != org.fotosPublicadas.toList()
        panel.saveProfile(tagline.trim(), sobre.trim(), site.trim(), email.trim(), phone.trim(), address.trim())
        org.logo = logo
        org.fotos.clear()
        org.fotos.addAll(fotos)
        panel.photosInReview = mudou
        state.back()
    }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Editar perfil")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OrgPhotoEditor(
                logo = logo,
                fotos = fotos,
                onLogo = { logo = it },
                onAddFoto = { fotos.add(it) },
                onRemoveFoto = { fotos.remove(it) },
            )
            OrgField(
                label = "Resumo",
                placeholder = "Ex.: Empresa Júnior de Computação da UFPel",
                value = tagline,
                onValueChange = { tagline = it.take(60) },
                keyboardType = KeyboardType.Text,
                error = if (tentou && tagline.isBlank()) "Escreva uma frase curta sobre a organização." else null,
            )
            OrgTextArea(
                label = "Sobre a organização",
                placeholder = "Conte o que a organização faz na cidade.",
                value = sobre,
                onValueChange = { sobre = it },
                max = 200,
                error = if (tentou && sobre.isBlank()) "Escreva uma descrição para a organização." else null,
            )
            OrgField(
                label = "Site",
                placeholder = "www.suaorganizacao.com.br",
                value = site,
                onValueChange = { site = it },
                keyboardType = KeyboardType.Uri,
                error = if (tentou) orgSiteErro(site) else null,
            )
            OrgField(
                label = "E-mail de contato",
                placeholder = "contato@suaorganizacao.com.br",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email,
                error = if (tentou) orgEmailErro(email) else null,
            )
            OrgField(
                label = "Telefone",
                placeholder = "(53) 99999-9999",
                value = phone,
                onValueChange = { phone = it },
                keyboardType = KeyboardType.Phone,
                error = if (tentou) orgPhoneErro(phone) else null,
            )
            OrgField(
                label = "Endereço",
                placeholder = "Rua, número, bairro, cidade",
                value = address,
                onValueChange = { address = it },
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            )
            BasicText(
                "Fotos e texto passam por revisão antes de aparecer no perfil público.",
                Modifier.fillMaxWidth(),
                style = inter(13.sp, 18.sp, FontWeight.Normal, InpelColors.suave),
            )
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PanelButton(
                label = "Salvar",
                container = InpelColors.primaria,
                contentColor = InpelColors.sobrePrimaria,
                modifier = Modifier.fillMaxWidth(),
                onClick = ::salvar,
            )
            PanelButton(
                label = "Cancelar",
                container = Color.Transparent,
                contentColor = InpelColors.primaria,
                modifier = Modifier.fillMaxWidth(),
                onClick = { state.back() },
            )
        }
        HomeIndicatorSpacer()
    }
}
