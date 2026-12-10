package br.ufpel.inpel.hub.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.ui.theme.InpelColors
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private const val AVATAR_PX = 512

fun avatarFile(context: Context) = File(context.filesDir, "avatar.jpg")

@Composable
fun ProfileAvatar(state: AppState, initials: String, size: Dp, initialsStyle: TextStyle) {
    val context = LocalContext.current
    val version = state.avatarVersion
    val bitmap by produceState<ImageBitmap?>(null, version) {
        value = if (version == 0) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(avatarFile(context).path)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    val image = bitmap
    if (image == null) {
        Avatar(initials, size, InpelColors.primaria, initialsStyle)
    } else {
        Image(
            bitmap = image,
            contentDescription = null,
            modifier = Modifier.size(size).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
    }
}

suspend fun stageAvatar(context: Context, uri: Uri): File? = withContext(Dispatchers.IO) {
    var staged: File? = null
    val compressed = runCatching {
        val file = File.createTempFile("avatar", ".tmp", context.filesDir).also { staged = it }
        val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) decodeAvatar(context, uri) else decodeAvatarLegacy(context, uri)
        val side = minOf(decoded.width, decoded.height)
        val square = Bitmap.createBitmap(decoded, (decoded.width - side) / 2, (decoded.height - side) / 2, side, side)
        file.outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, 90, it) }
    }.getOrDefault(false)
    if (compressed && isActive) {
        staged
    } else {
        staged?.delete()
        null
    }
}

fun commitAvatar(context: Context, staged: File): Boolean = staged.renameTo(avatarFile(context))

@RequiresApi(Build.VERSION_CODES.P)
private fun decodeAvatar(context: Context, uri: Uri): Bitmap {
    val source = ImageDecoder.createSource(context.contentResolver, uri)
    return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val shortSide = minOf(info.size.width, info.size.height)
        if (shortSide > AVATAR_PX) {
            val scale = AVATAR_PX.toFloat() / shortSide
            decoder.setTargetSize((info.size.width * scale).toInt(), (info.size.height * scale).toInt())
        }
    }
}

private fun decodeAvatarLegacy(context: Context, uri: Uri): Bitmap {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (minOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= AVATAR_PX) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = requireNotNull(resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) })
    val orientation = resolver.openInputStream(uri)?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
