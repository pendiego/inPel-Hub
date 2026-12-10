package br.ufpel.inpel.hub.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.activity.compose.BackHandler
import br.ufpel.inpel.hub.nav.SearchKind
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AgendaEvent
import br.ufpel.inpel.hub.nav.AppState
import br.ufpel.inpel.hub.nav.Idea
import br.ufpel.inpel.hub.nav.Screen
import br.ufpel.inpel.hub.ui.components.BackTopBar
import br.ufpel.inpel.hub.ui.components.DateBadge
import br.ufpel.inpel.hub.ui.components.EaseOutStrong
import br.ufpel.inpel.hub.ui.components.EventTag
import br.ufpel.inpel.hub.ui.components.FilterChip
import br.ufpel.inpel.hub.ui.components.HomeIndicatorSpacer
import br.ufpel.inpel.hub.ui.components.InpelIcon
import br.ufpel.inpel.hub.ui.components.StatusBarSpacer
import br.ufpel.inpel.hub.ui.components.bringIntoViewOnFocus
import br.ufpel.inpel.hub.ui.components.TagPill
import br.ufpel.inpel.hub.ui.components.cardSurface
import br.ufpel.inpel.hub.ui.components.keyboardPadding
import br.ufpel.inpel.hub.ui.components.noRippleClick
import br.ufpel.inpel.hub.ui.components.pressableClick
import br.ufpel.inpel.hub.ui.components.strokeInside
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins
import java.text.Normalizer

private val suggestions = listOf("Encontro", "Oficina", "Parque Tecnológico", "Acessibilidade")
private val initialsInk = Color(0xFF8A4B00)
private val accentMarks = Regex("\\p{Mn}+")

private data class SearchView(val query: String, val kind: SearchKind)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(state: AppState) {
    val agenda = state.agenda
    val query = agenda.searchQuery
    val kind = agenda.searchKind
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }
    fun search(term: String) {
        agenda.searchQuery = term
        agenda.rememberSearch(term)
    }
    fun leave() {
        agenda.resetSearch()
        state.back()
    }
    BackHandler { leave() }
    Column(Modifier.fillMaxSize().background(InpelColors.fundo).keyboardPadding()) {
        StatusBarSpacer()
        BackTopBar(onBack = { leave() })
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SearchField(
                query,
                focus,
                onQueryChange = { agenda.searchQuery = it },
                onClear = { agenda.searchQuery = "" },
                onSearch = {
                    keyboard?.hide()
                    agenda.rememberSearch(query)
                },
            )
            AnimatedContent(
                targetState = SearchView(query, kind),
                contentKey = { it.query.isBlank() },
                transitionSpec = { fadeIn(tween(150, easing = EaseOutStrong)) togetherWith fadeOut(tween(100)) },
                label = "searchMode",
            ) { view ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (view.query.isBlank()) {
                        SectionTitle("Sugestões")
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 2,
                        ) {
                            suggestions.forEach { label -> SearchChip(label, Modifier.weight(1f).fillMaxRowHeight()) { search(label) } }
                        }
                        RecentSearches(state, onOpen = ::search)
                    } else {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SearchKind.entries.forEach { option ->
                                FilterChip(option.label, view.kind == option) { agenda.searchKind = option }
                            }
                        }
                        ResultsView(view.query, view.kind, state)
                    }
                }
            }
        }
        HomeIndicatorSpacer()
    }
}

@Composable
private fun SearchField(
    query: String,
    focus: FocusRequester,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSearch: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .bringIntoViewOnFocus()
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(2.dp, InpelColors.primaria, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InpelIcon(R.drawable.ic_search, 24.dp, InpelColors.suave)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                textStyle = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto),
                cursorBrush = SolidColor(InpelColors.primaria),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        BasicText(
                            "Buscar eventos e ideias",
                            style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.placeholder),
                            softWrap = false,
                        )
                    }
                    inner()
                },
            )
        }
        if (query.isNotEmpty()) {
            Box(Modifier.size(44.dp).noRippleClick(onClear), contentAlignment = Alignment.Center) {
                InpelIcon(R.drawable.ic_close, 20.dp, InpelColors.suave)
            }
        }
    }
}

@Composable
private fun RecentSearches(state: AppState, onOpen: (String) -> Unit) {
    val recents = state.agenda.recentSearches
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Buscas recentes")
            if (recents.isNotEmpty()) {
                Box(Modifier.height(44.dp).noRippleClick { recents.clear() }, contentAlignment = Alignment.Center) {
                    BasicText("Limpar", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.primaria))
                }
            }
        }
        if (recents.isEmpty()) {
            BasicText(
                "As buscas que você fizer aparecem aqui.",
                style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave),
            )
        }
        recents.toList().forEach { text ->
            RecentRow(text, onOpen = { onOpen(text) }, onRemove = { state.agenda.forgetSearch(text) })
        }
    }
}

@Composable
private fun ResultsView(query: String, kind: SearchKind, state: AppState) {
    val events = if (kind == SearchKind.Ideias) {
        emptyList()
    } else {
        state.agenda.published.filter { event ->
            matches(query, event.plainTitle, event.place, event.bairro, event.kind.label, event.keywords.joinToString(" "), event.description)
        }
    }
    val ideas = if (kind == SearchKind.Eventos) {
        emptyList()
    } else {
        state.ideas.all.filter { idea -> matches(query, idea.title, idea.body, idea.author, idea.bairro) }
    }
    if (events.isEmpty() && ideas.isEmpty()) {
        NoResults(query)
        return
    }
    if (events.isNotEmpty()) SectionTitle("Eventos (${events.size})")
    events.forEach { event ->
        EventResult(event, query, attendees = state.agenda.attendees(event), going = state.agenda.isGoing(event)) {
            state.agenda.rememberSearch(query)
            state.openEvent(event.id)
        }
    }
    if (ideas.isNotEmpty()) SectionTitle("Ideias (${ideas.size})")
    ideas.forEach { idea ->
        IdeaResult(idea, query, likes = state.ideas.likes(idea), comments = state.ideas.commentCount(idea)) {
            state.agenda.rememberSearch(query)
            state.openIdea(idea.id)
        }
    }
}

@Composable
private fun NoResults(query: String) {
    Column(
        Modifier.fillMaxWidth().cardSurface().padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(InpelColors.primariaSuave),
            contentAlignment = Alignment.Center,
        ) {
            InpelIcon(R.drawable.ic_search, 28.dp, InpelColors.primaria)
        }
        BasicText(
            "Nada encontrado para “${query.trim()}”",
            style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto).copy(textAlign = TextAlign.Center),
        )
        BasicText(
            "Confira a escrita ou tente outro termo, como Encontro ou Oficina.",
            style = inter(15.sp, 22.sp, FontWeight.Normal, InpelColors.suave).copy(textAlign = TextAlign.Center),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    BasicText(text, style = poppins(16.sp, 24.sp, InpelColors.texto))
}

@Composable
private fun SearchChip(label: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier.pressableClick(onClick)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.5.dp, InpelColors.bordaControle, shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            label,
            style = inter(15.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto).copy(textAlign = TextAlign.Center),
        )
    }
}

@Composable
private fun RecentRow(text: String, onOpen: () -> Unit, onRemove: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .fillMaxSize()
                .pressableClick(onOpen),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InpelIcon(R.drawable.ic_schedule, 20.dp, InpelColors.suave)
            BasicText(text, modifier = Modifier.weight(1f), style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
        }
        Box(Modifier.size(44.dp).noRippleClick(onRemove), contentAlignment = Alignment.Center) {
            InpelIcon(R.drawable.ic_close, 20.dp, InpelColors.suave)
        }
    }
}

@Composable
private fun EventResult(event: AgendaEvent, query: String, attendees: Int, going: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .cardSurface()
            .padding(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateBadge(event.month, event.day, event.weekday)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EventTag(event.kind)
                BasicText(
                    highlight(event.plainTitle, query),
                    style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto),
                )
                event.host?.let { host ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        InpelIcon(R.drawable.ic_verified_2, 16.dp, InpelColors.primaria)
                        BasicText(
                            "Organizado por $host",
                            style = inter(13.sp, 16.sp, FontWeight.SemiBold, InpelColors.primaria),
                            softWrap = false,
                        )
                    }
                }
                BasicText(event.searchMeta, style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                BasicText("$attendees pessoas vão", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
                if (going) TagPill("Você vai", R.drawable.ic_check_circle, InpelColors.verdeSuave)
            }
        }
    }
}

@Composable
private fun IdeaResult(idea: Idea, query: String, likes: Int, comments: Int, onClick: () -> Unit) {
    Column(
        Modifier.pressableClick(onClick)
            .fillMaxWidth()
            .cardSurface()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(InpelColors.amareloSuave),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(idea.initials, style = inter(14.sp, 20.sp, FontWeight.Bold, initialsInk))
            }
            Column {
                BasicText(idea.author, style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                BasicText(idea.meta, style = inter(13.sp, 16.sp, FontWeight.Normal, InpelColors.suave))
            }
        }
        BasicText(highlight(idea.title, query), style = inter(16.sp, 22.sp, FontWeight.SemiBold, InpelColors.texto))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            InpelIcon(R.drawable.ic_favorite_7, 18.dp, InpelColors.rosa)
            BasicText(likes.toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
            InpelIcon(R.drawable.ic_chat_bubble_5, 18.dp, InpelColors.suave)
            BasicText(comments.toString(), style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
        }
    }
}

private fun matches(query: String, vararg fields: String): Boolean {
    val haystack = fields.joinToString(" ") { it.searchKey() }
    return query.searchKey().split(' ').filter { it.isNotEmpty() }.all { it in haystack }
}

private fun String.searchKey(): String =
    accentMarks.replace(Normalizer.normalize(lowercase(), Normalizer.Form.NFD), "")

private fun highlight(text: String, query: String): AnnotatedString = buildAnnotatedString {
    append(text)
    val key = text.searchKey()
    if (key.length != text.length) return@buildAnnotatedString
    query.searchKey().split(' ').filter { it.isNotEmpty() }.forEach { term ->
        var from = key.indexOf(term)
        while (from >= 0) {
            addStyle(SpanStyle(color = InpelColors.primaria, background = InpelColors.primariaSuave), from, from + term.length)
            from = key.indexOf(term, from + term.length)
        }
    }
}
