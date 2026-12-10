package br.ufpel.inpel.hub.ui.components

import android.content.Context
import android.database.Cursor
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.ui.theme.poppins
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.OrgPhoto
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_FOTOS = 5
private const val MAX_FOTO_BYTES = 5L * 1024 * 1024
private const val EXIBICAO_PX = 512
private const val COLUNAS = 3

@Composable
fun OrgPhotoEditor(
    logo: OrgPhoto?,
    fotos: List<OrgPhoto>,
    onLogo: (OrgPhoto) -> Unit,
    onAddFoto: (OrgPhoto) -> Unit,
    onRemoveFoto: (OrgPhoto) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var erro by remember { mutableStateOf<String?>(null) }
    val escolherLogo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val motivo = checkPhoto(context, uri)
            if (motivo == null) {
                onLogo(OrgPhoto.Picked(uri))
                erro = null
            } else {
                erro = motivo
            }
        }
    }
    val escolherFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val motivo = when {
                fotos.size >= MAX_FOTOS -> "Já são 5 fotos. Remova uma para adicionar outra."
                fotos.contains(OrgPhoto.Picked(uri)) -> "Esta foto já está na lista."
                else -> checkPhoto(context, uri)
            }
            if (motivo == null) {
                onAddFoto(OrgPhoto.Picked(uri))
                erro = null
            } else {
                erro = motivo
            }
        }
    }
    val pedidoImagem = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LogoRow(logo) { escolherLogo.launch(pedidoImagem) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText("Fotos", style = poppins(16.sp, 24.sp, InpelColors.texto), softWrap = false)
            Spacer(Modifier.weight(1f))
            BasicText(
                "${fotos.size}/$MAX_FOTOS",
                style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave),
                softWrap = false,
            )
        }
        if (fotos.isEmpty()) {
            AddPhotosZone { escolherFoto.launch(pedidoImagem) }
        } else {
            val itens: List<OrgPhoto?> = if (fotos.size < MAX_FOTOS) fotos + null else fotos
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itens.chunked(COLUNAS).forEach { linha ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        linha.forEach { foto ->
                            if (foto == null) {
                                AddFotoTile { escolherFoto.launch(pedidoImagem) }
                            } else {
                                OrgPhotoTile(foto, size = 108.dp, radius = 12.dp) { onRemoveFoto(foto) }
                            }
                        }
                    }
                }
            }
        }
        erro?.let { OrgErrorLine(it) }
        BasicText(
            "JPG ou PNG, até 5 MB cada. Não envie fotos de pessoas sem autorização.",
            modifier = Modifier.fillMaxWidth(),
            style = inter(13.sp, 18.sp, FontWeight.Normal, InpelColors.suave),
        )
    }
}

@Composable
private fun LogoRow(logo: OrgPhoto?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (logo == null) {
            Box(
                Modifier.pressableClick(onClick)
                    .size(88.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InpelColors.primariaSuave)
                    .dashedStrokeInside(1.5.dp, InpelColors.primaria, 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                InpelIcon(R.drawable.ic_add_photo_alternate, 24.dp, InpelColors.primaria)
            }
        } else {
            Box(
                Modifier.pressableClick(onClick)
                    .size(88.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(InpelColors.bordaCartao),
            ) {
                OrgPhotoImage(logo, Modifier.fillMaxSize())
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText("Logo", style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
            BasicText("JPG ou PNG, até 5 MB.", style = inter(13.sp, 18.sp, FontWeight.Normal, InpelColors.suave), softWrap = false)
            Row(
                Modifier.pressableClick(onClick)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .strokeInside(1.5.dp, InpelColors.primaria, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InpelIcon(R.drawable.ic_photo_camera, 18.dp, InpelColors.primaria)
                BasicText(
                    if (logo == null) "Adicionar logo" else "Trocar logo",
                    style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.primaria),
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun AddPhotosZone(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .height(112.dp)
            .clip(shape)
            .background(InpelColors.primariaSuave)
            .dashedStrokeInside(1.5.dp, InpelColors.primaria, 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        InpelIcon(R.drawable.ic_add_photo_alternate, 24.dp, InpelColors.primaria)
        BasicText("Adicionar fotos", style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.primaria).centered(), softWrap = false)
    }
}

@Composable
private fun AddFotoTile(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier.pressableClick(onClick)
            .size(108.dp)
            .clip(shape)
            .background(InpelColors.primariaSuave)
            .dashedStrokeInside(1.5.dp, InpelColors.primaria, 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        InpelIcon(R.drawable.ic_add_photo_alternate, 24.dp, InpelColors.primaria)
        BasicText("Adicionar", style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.primaria), softWrap = false)
    }
}

@Composable
fun OrgPhotoTile(photo: OrgPhoto, size: Dp, radius: Dp, onRemove: (() -> Unit)? = null) {
    Box(Modifier.size(size).clip(RoundedCornerShape(radius)).background(InpelColors.bordaCartao)) {
        OrgPhotoImage(photo, Modifier.fillMaxSize())
        if (onRemove != null) {
            Box(
                Modifier.align(Alignment.TopEnd).pressableClick(onRemove).size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(InpelColors.texto.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    InpelIcon(R.drawable.ic_close, 16.dp, InpelColors.sobrePrimaria)
                }
            }
        }
    }
}

@Composable
fun OrgPhotoImage(photo: OrgPhoto, modifier: Modifier) {
    when (photo) {
        is OrgPhoto.Res -> Image(
            painter = painterResource(photo.id),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
        is OrgPhoto.Picked -> PickedPhoto(photo.uri, modifier)
    }
}

@Composable
private fun PickedPhoto(uri: Uri, modifier: Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) { runCatching { decodeParaExibicao(context, uri) }.getOrNull() }
    }
    bitmap?.let {
        Image(bitmap = it, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
    }
}

/** Decodes at a power-of-two sample so the largest side stays at or above [EXIBICAO_PX]. */
private fun decodeParaExibicao(context: Context, uri: Uri): ImageBitmap? {
    val resolver = context.contentResolver
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
    if (limites.outWidth <= 0 || limites.outHeight <= 0) return null
    var amostra = 1
    while (limites.outWidth / (amostra * 2) >= EXIBICAO_PX && limites.outHeight / (amostra * 2) >= EXIBICAO_PX) amostra *= 2
    val opcoes = BitmapFactory.Options().apply { inSampleSize = amostra }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opcoes) }?.asImageBitmap()
}

private suspend fun checkPhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val bytes = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor: Cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
        }
    }.getOrNull()
    if (bytes != null && bytes > MAX_FOTO_BYTES) return@withContext "Esta foto passa de 5 MB. Escolha outra."
    val legivel = runCatching {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        limites.outWidth > 0 && limites.outHeight > 0
    }.getOrDefault(false)
    if (legivel) null else "Não foi possível abrir esta foto. Use uma imagem JPG ou PNG."
}
