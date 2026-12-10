package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** Status bar frame: max(44dp, top inset). Not drawn. */
@Composable
fun StatusBarSpacer() {
    Spacer(Modifier.fillMaxWidth().height(maxOf(44.dp, WindowInsets.statusBars.asPaddingValues().calculateTopPadding())))
}

/** Home indicator frame: max(24dp, bottom inset). Not drawn. */
@Composable
fun HomeIndicatorSpacer() {
    Spacer(Modifier.fillMaxWidth().height(maxOf(24.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())))
}

/** Lifts a screen above the keyboard; the screen's own HomeIndicatorSpacer still covers the navigation bar. */
@Composable
fun Modifier.keyboardPadding(): Modifier =
    windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))

/** Keeps a focused field fully visible, also after the keyboard finishes opening. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.bringIntoViewOnFocus(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(focused, imeBottom) { if (focused) requester.bringIntoView() }
    return bringIntoViewRequester(requester).onFocusChanged { focused = it.hasFocus }
}

/** 56dp app bar: logo group, optional search, profile avatar (opens Profile). */
@Composable
fun AppBar(onProfile: (() -> Unit)?, showSearch: Boolean = true, onSearch: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_marca),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                BasicText("inPel", style = poppins(20.sp, 26.sp, InpelColors.texto))
                BasicText("Hub", style = poppins(20.sp, 26.sp, InpelColors.primaria))
            }
        }
        Spacer(Modifier.weight(1f))
        if (showSearch) {
            Box(Modifier.size(48.dp).noRippleClick(onSearch), contentAlignment = Alignment.Center) {
                InpelIcon(R.drawable.ic_search, 24.dp, InpelColors.texto)
            }
        }
        if (onProfile != null) {
            Box(Modifier.size(48.dp).noRippleClick(onProfile), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(18.dp)).background(InpelColors.primariaSuave),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText("DR", style = inter(13.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
                }
            }
        }
    }
}

/** 56dp back bar with optional title. */
@Composable
fun BackTopBar(onBack: () -> Unit, title: String? = null) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).noRippleClick(onBack), contentAlignment = Alignment.Center) {
            InpelIcon(R.drawable.ic_arrow_back, 24.dp, InpelColors.texto)
        }
        if (title != null) BasicText(title, style = poppins(20.sp, 26.sp, InpelColors.texto))
    }
}

enum class Tab { Agenda, Resultados, Ideias }

/** Fixed bottom tab bar: 74dp tabs plus home indicator frame. Active tab gets a shard. */
@Composable
fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .dropShadow(shape, Shadow(radius = 0.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-1).dp)))
            .dropShadow(shape, Shadow(radius = 24.dp, color = InpelColors.texto.copy(alpha = 0.059f), offset = DpOffset(0.dp, (-8).dp)))
            .background(InpelColors.superficie, shape),
    ) {
        Row(Modifier.fillMaxWidth().height(74.dp).padding(horizontal = 8.dp)) {
            Tab.entries.forEach { TabItem(it, it == selected, onSelect) }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun RowScope.TabItem(tab: Tab, active: Boolean, onSelect: (Tab) -> Unit) {
    val (label, icon, shard) = when (tab) {
        Tab.Agenda -> Triple(
            "Agenda",
            if (active) R.drawable.ic_calendar_month else R.drawable.ic_calendar_month_3,
            R.drawable.ic_shard_agenda,
        )
        Tab.Resultados -> Triple("Resultados", R.drawable.ic_monitoring, R.drawable.ic_shard_resultados)
        Tab.Ideias -> Triple(
            "Ideias",
            if (active) R.drawable.ic_lightbulb_3 else R.drawable.ic_lightbulb,
            R.drawable.ic_shard_ideias,
        )
    }
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .noRippleClick { onSelect(tab) }
            .padding(top = 10.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(64.dp, 36.dp), contentAlignment = Alignment.Center) {
            if (active) Image(painterResource(shard), contentDescription = null, modifier = Modifier.fillMaxSize())
            InpelIcon(icon, 24.dp, if (active) Color.White else InpelColors.suave)
        }
        BasicText(
            label,
            style = inter(
                13.sp, 16.sp,
                if (active) FontWeight.Bold else FontWeight.Medium,
                if (active) InpelColors.texto else InpelColors.suave,
            ),
        )
    }
}
