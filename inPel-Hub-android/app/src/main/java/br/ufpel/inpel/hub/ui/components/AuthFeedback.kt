package br.ufpel.inpel.hub.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter

internal val AuthErro = Color(0xFFB3261E)

@Composable
fun FieldError(mensagem: String?) {
    var ultima by remember { mutableStateOf("") }
    if (mensagem != null) ultima = mensagem
    AnimatedVisibility(
        visible = mensagem != null,
        enter = expandVertically(tween(180, easing = EaseOutStrong), expandFrom = Alignment.Top) + fadeIn(tween(150)),
        exit = shrinkVertically(tween(140), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            InpelIcon(R.drawable.ic_info_4, 16.dp, AuthErro)
            BasicText(ultima, style = inter(14.sp, 20.sp, FontWeight.Medium, AuthErro), softWrap = false)
        }
    }
}

@Composable
fun AuthToast(mensagem: String) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.texto)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        InpelIcon(R.drawable.ic_check_2, 20.dp, InpelColors.verde)
        BasicText(mensagem, style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.sobrePrimaria))
    }
}
