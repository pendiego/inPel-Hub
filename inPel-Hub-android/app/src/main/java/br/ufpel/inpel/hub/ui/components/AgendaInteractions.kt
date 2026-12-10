package br.ufpel.inpel.hub.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class FeedbackState {
    var message by mutableStateOf("")
        private set
    var shown by mutableIntStateOf(0)
        private set

    fun show(text: String) {
        message = text
        shown++
    }
}

@Composable
fun rememberFeedback(): FeedbackState = remember { FeedbackState() }

@Composable
fun BoxScope.FeedbackHost(feedback: FeedbackState, bottom: Dp) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(feedback.shown) {
        if (feedback.shown == 0) return@LaunchedEffect
        visible = true
        delay(2000)
        visible = false
    }
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(220, easing = EaseOutStrong)) { it } + fadeIn(tween(160, easing = EaseOutStrong)),
        exit = slideOutVertically(tween(180, easing = EaseOutStrong)) { it } + fadeOut(tween(120)),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(start = 16.dp, end = 16.dp, bottom = bottom),
    ) {
        ToastBar(feedback.message)
    }
}

@Composable
fun ToastBar(message: String, action: String? = null, onAction: () -> Unit = {}) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.texto)
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        InpelIcon(R.drawable.ic_check_2, 20.dp, InpelColors.verde)
        BasicText(
            message,
            modifier = Modifier.weight(1f),
            style = inter(15.sp, 20.sp, FontWeight.Medium, InpelColors.sobrePrimaria),
        )
        if (action != null) {
            Box(Modifier.size(82.dp, 44.dp).noRippleClick(onAction), contentAlignment = Alignment.Center) {
                BasicText(action, style = inter(15.sp, 20.sp, FontWeight.Bold, InpelColors.amarelo))
            }
        }
    }
}

fun AgendaEvent.shareUrl(): String = "https://$link"

fun AgendaEvent.inviteText(message: String): String = "$message\n${shareUrl()}"

private val CLOCK = Regex("""(\d{1,2})(?:[h:](\d{2})?)?""")
private val SAO_PAULO: ZoneId = ZoneId.of("America/Sao_Paulo")

/**
 * Start and end of [AgendaEvent.time] ("19h às 21h", "9h às 12h") in epoch millis.
 * The end is null when only one time is written; null overall when no time can be read.
 */
fun AgendaEvent.calendarRange(): Pair<Long, Long?>? {
    val clocks = CLOCK.findAll(time).toList()
    fun millisAt(match: MatchResult): Long? = runCatching {
        val hour = match.groupValues[1].toInt()
        val minute = match.groupValues[2].ifEmpty { "0" }.toInt()
        LocalDateTime.of(date, LocalTime.of(hour, minute)).atZone(SAO_PAULO).toInstant().toEpochMilli()
    }.getOrNull()
    val begin = clocks.getOrNull(0)?.let(::millisAt) ?: return null
    val end = clocks.getOrNull(1)?.let(::millisAt)
    return begin to end
}

fun Context.openMap(event: AgendaEvent): Boolean =
    startIfPossible(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(event.place)}")))

fun Context.addToCalendar(event: AgendaEvent): Boolean {
    val (begin, end) = event.calendarRange() ?: return false
    val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
        .putExtra(CalendarContract.Events.TITLE, event.plainTitle)
        .putExtra(CalendarContract.Events.EVENT_LOCATION, event.place)
        .putExtra(CalendarContract.Events.DESCRIPTION, "Evento aberto do inPel Hub: ${event.shareUrl()}")
    if (end != null) intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
    return startIfPossible(intent)
}

fun Context.sendWhatsApp(text: String) {
    val opened = startIfPossible(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(text)}")))
    if (!opened) shareText(text, "Enviar convite")
}

fun Context.shareText(text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, title))
}

fun Context.copyText(label: String, text: String) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(label, text))
}

fun Context.startIfPossible(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
