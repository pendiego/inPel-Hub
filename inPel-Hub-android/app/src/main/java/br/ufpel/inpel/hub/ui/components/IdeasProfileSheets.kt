package br.ufpel.inpel.hub.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import kotlinx.coroutines.delay

internal val ErroCampo = Color(0xFFB3261E)

private val SheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

class ToastState {
    var message by mutableStateOf("")
        private set
    var request by mutableIntStateOf(0)
        private set
    internal var visible by mutableStateOf(false)

    fun show(text: String) {
        message = text
        request++
    }
}

@Composable
fun rememberToast(): ToastState = remember { ToastState() }

@Composable
fun BoxScope.ToastHost(toast: ToastState, bottom: Dp = 32.dp) {
    LaunchedEffect(toast.request) {
        if (toast.request > 0) {
            toast.visible = true
            delay(2500)
            toast.visible = false
        }
    }
    AnimatedVisibility(
        visible = toast.visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(220, easing = EaseOutStrong)) { it } + fadeIn(tween(160, easing = EaseOutStrong)),
        exit = slideOutVertically(tween(180, easing = EaseOutStrong)) { it } + fadeOut(tween(120)),
    ) {
        val shape = RoundedCornerShape(12.dp)
        Row(
            Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = bottom)
                .fillMaxWidth()
                .height(52.dp)
                .cardShadow(shape)
                .clip(shape)
                .background(InpelColors.texto)
                .padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InpelIcon(R.drawable.ic_check_2, 20.dp, InpelColors.verde)
            BasicText(toast.message, style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.sobrePrimaria), softWrap = false)
        }
    }
}

@Composable
fun BoxScope.BottomSheetHost(
    open: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = open,
        modifier = Modifier.matchParentSize(),
        enter = fadeIn(tween(160, easing = EaseOutStrong)),
        exit = fadeOut(tween(140)),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(InpelColors.texto.copy(alpha = 0.4f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        )
    }
    AnimatedVisibility(
        visible = open,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(240, easing = EaseOutStrong)) { it },
        exit = slideOutVertically(tween(180, easing = EaseOutStrong)) { it },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .cardShadow(SheetShape)
                .clip(SheetShape)
                .background(InpelColors.superficie)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .keyboardPadding()
                .padding(start = 16.dp, top = 20.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
            HomeIndicatorSpacer()
        }
    }
}

@Composable
fun SheetAction(icon: Int, label: String, onClick: () -> Unit) {
    Row(
        Modifier.pressableClick(onClick).fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InpelIcon(icon, 24.dp, InpelColors.texto)
        BasicText(label, style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
    }
}

@Composable
fun InlineError(message: String?) {
    if (message == null) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        InpelIcon(R.drawable.ic_info_4, 16.dp, ErroCampo)
        BasicText(message, style = inter(14.sp, 20.sp, FontWeight.Medium, ErroCampo))
    }
}

fun startShare(context: Context, subject: String, text: String, chooserTitle: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, chooserTitle))
}
