package br.ufpel.inpel.hub.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.OrgPhoto
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.Avatar
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.OrgErrorLine
import br.ufpel.inpel.hub.ui.components.OrgField
import br.ufpel.inpel.hub.ui.components.OrgPhotoImage
import br.ufpel.inpel.hub.ui.components.OrgTextArea
import br.ufpel.inpel.hub.ui.components.PanelButton
import br.ufpel.inpel.hub.ui.components.ProfileAvatar
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.avatarFile
import br.ufpel.inpel.hub.ui.components.commitAvatar
import br.ufpel.inpel.hub.ui.components.stageAvatar
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import kotlinx.coroutines.launch

private const val NAME_MIN = 2
private const val BIO_MAX = 120

@Composable
fun EditProfileScreen(state: AppState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nome by remember { mutableStateOf(state.displayName) }
    var bio by remember { mutableStateOf(state.bio) }
    var novaFoto by remember { mutableStateOf<Uri?>(null) }
    var removida by remember { mutableStateOf(false) }
    var tentou by remember { mutableStateOf(false) }
    var erroFoto by remember { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf(false) }
    val temFoto = novaFoto != null || (state.avatarVersion != 0 && !removida)
    val escolher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            novaFoto = uri
            removida = false
            erroFoto = null
        }
    }
    val iniciais = nome.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1).uppercase() }
        .ifEmpty { "?" }
    val avatarStyle = inter(32.sp, 36.sp, FontWeight.Bold, InpelColors.sobrePrimaria)

    fun salvar() {
        tentou = true
        if (salvando || nome.trim().length < NAME_MIN) return
        salvando = true
        scope.launch {
            val foto = novaFoto
            val staged = foto?.let { stageAvatar(context, it) }
            val falhou = if (foto != null) staged == null || !commitAvatar(context, staged) else false
            if (falhou) {
                staged?.delete()
                erroFoto = "Não foi possível usar esta foto. Escolha uma imagem JPG ou PNG."
                salvando = false
                return@launch
            }
            if (foto != null) {
                state.avatarChanged(true)
            } else if (removida) {
                avatarFile(context).delete()
                state.avatarChanged(false)
            }
            state.saveProfile(nome.trim(), bio.trim())
            state.back()
        }
    }

    Column(Modifier.fillMaxSize().background(InpelColors.fundo)) {
        StatusBarSpacer()
        BackTopBar(onBack = state::back, title = "Editar perfil")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(112.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                    val foto = novaFoto
                    when {
                        foto != null -> OrgPhotoImage(OrgPhoto.Picked(foto), Modifier.size(112.dp))
                        removida -> Avatar(iniciais, 112.dp, InpelColors.primaria, avatarStyle)
                        else -> ProfileAvatar(state, iniciais, 112.dp, avatarStyle)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PanelButton(
                        label = if (temFoto) "Trocar foto" else "Adicionar foto",
                        container = Color.Transparent,
                        contentColor = InpelColors.primaria,
                        modifier = Modifier.weight(1f),
                        onClick = { escolher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    )
                    if (temFoto) {
                        PanelButton(
                            label = "Remover foto",
                            container = Color.Transparent,
                            contentColor = InpelColors.suave,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                novaFoto = null
                                removida = true
                            },
                        )
                    }
                }
            }
            erroFoto?.let { OrgErrorLine(it) }
            OrgField(
                label = "Seu nome",
                placeholder = "Ex.: Maria Silva",
                value = nome,
                onValueChange = { nome = it },
                keyboardType = KeyboardType.Text,
                hint = "É assim que as pessoas veem você nas ideias e comentários.",
                error = if (tentou && nome.trim().length < NAME_MIN) "Digite pelo menos 2 letras." else null,
            )
            OrgTextArea(
                label = "Sobre você",
                placeholder = "Conte em uma frase o que te move no bairro.",
                value = bio,
                onValueChange = { bio = it },
                max = BIO_MAX,
            )
            PanelButton(
                label = "Bairro e interesses",
                container = Color.Transparent,
                contentColor = InpelColors.primaria,
                modifier = Modifier.fillMaxWidth(),
                onClick = { state.navigate(Screen.EditPreferences) },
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
