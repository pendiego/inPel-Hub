package br.ufpel.inpel.hub.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

enum class EventKind(val label: String) { Encontro("Encontro"), Oficina("Oficina") }

enum class EventStatus { Publicado, EmRevisao }

enum class SearchKind(val label: String) { Todos("Todos"), Eventos("Eventos"), Ideias("Ideias") }

private val PtBr = Locale.forLanguageTag("pt-BR")

class AgendaEvent(
    val id: String,
    val kind: EventKind,
    val date: LocalDate,
    /** Card title; "\n" is the design's line break. */
    val title: String,
    val place: String,
    val time: String,
    val bairro: String,
    val baseAttendees: Int,
    val inviteMessage: String,
    val link: String,
    val keywords: List<String> = emptyList(),
    val host: String? = null,
    val status: EventStatus = EventStatus.Publicado,
    val ideaId: String? = null,
    val seats: Int? = null,
    val description: String = "",
) {
    val day: String get() = date.dayOfMonth.toString()
    val weekday: String get() = date.dayOfWeek.getDisplayName(TextStyle.SHORT, PtBr).trimEnd('.').uppercase(PtBr)
    val month: String get() = date.month.getDisplayName(TextStyle.SHORT, PtBr).trimEnd('.').uppercase(PtBr)
    val plainTitle: String get() = title.replace('\n', ' ')
    private val placeShort: String get() = place.substringBefore(',')
    val inviteMeta: String get() = "$placeShort · ${time.substringBefore(' ')}"
    val searchMeta: String get() = "$placeShort · $time"
    val editSuggestion: String get() = "$inviteMessage Te espero lá!"

    override fun equals(other: Any?) = other is AgendaEvent && other.id == id
    override fun hashCode() = id.hashCode()

    companion object {
        val Cafe = AgendaEvent(
            id = "cafe",
            kind = EventKind.Encontro,
            date = LocalDate.of(2026, 12, 10),
            title = "Café com inovação:\no que é o inPel?",
            place = "Mercado Público, Centro",
            time = "19h às 21h",
            bairro = "Centro",
            baseAttendees = 23,
            inviteMessage = "Oi! Vai ter um encontro aberto sobre inovação em Pelotas: Café com inovação, quinta (10/12), 19h, no Mercado Público. É de graça. Entre no inPel Hub com seu WhatsApp para ir. Vamos juntos?",
            link = "inpelhub.app/e/cafe-10dez",
            description = "Uma conversa aberta para conhecer o inPel e a inovação que acontece em Pelotas. Venha tomar um café, ouvir quem está construindo coisas na cidade e contar o que você gostaria de ver no seu bairro. Não precisa saber nada de tecnologia.",
        )

        val Oficina = AgendaEvent(
            id = "oficina",
            kind = EventKind.Oficina,
            date = LocalDate.of(2026, 12, 13),
            title = "Ideias para um bairro\nmais acessível",
            place = "Centro comunitário, Três Vendas",
            time = "9h às 12h",
            bairro = "Três Vendas",
            baseAttendees = 11,
            inviteMessage = "Oi! Vai ter uma oficina aberta sobre inovação em Pelotas: Ideias para um bairro mais acessível, sábado (13/12), 9h, no Centro comunitário, Três Vendas. É de graça. Entre no inPel Hub com seu WhatsApp para ir. Vamos juntos?",
            link = "inpelhub.app/e/oficina-13dez",
            keywords = listOf("Acessibilidade"),
            description = "Uma manhã para pensar, juntos, como deixar o bairro mais fácil para todo mundo circular, usar e participar. Você conta o que dificulta o seu dia a dia e a gente transforma em ideias para o Hub.",
        )

        val Visitas = AgendaEvent(
            id = "visitas",
            kind = EventKind.Encontro,
            date = LocalDate.of(2026, 12, 17),
            title = "Visitas de escolas ao\nParque Tecnológico",
            place = "Parque Tecnológico, sala 1",
            time = "14h às 16h",
            bairro = "Areal",
            baseAttendees = 18,
            inviteMessage = "Oi! Vai ter um encontro aberto sobre inovação em Pelotas: Visitas de escolas ao Parque Tecnológico, quinta (17/12), 14h, no Parque Tecnológico. É de graça. Entre no inPel Hub com seu WhatsApp para ir. Vamos juntos?",
            link = "inpelhub.app/e/visitas-17dez",
            keywords = listOf("Escolas"),
            description = "Estudantes de escolas da região conhecem o Parque Tecnológico por dentro e conversam com quem trabalha lá. Uma visita para despertar curiosidade sobre ciência, tecnologia e inovação.",
            host = ORG_NAME,
            ideaId = "diego-visitas",
            seats = 40,
        )

        val seeds = listOf(Cafe, Oficina, Visitas)

    }
}

const val ORG_NAME = "Hut8"

/** Parses the digits typed in the Data field (ddMMyyyy); null when incomplete or not a calendar date. */
fun parseEventDate(digits: String): LocalDate? {
    if (digits.length != 8) return null
    return runCatching {
        LocalDate.of(digits.substring(4).toInt(), digits.substring(2, 4).toInt(), digits.substring(0, 2).toInt())
    }.getOrNull()
}

class AgendaState {
    val events = mutableStateListOf<AgendaEvent>().apply { addAll(AgendaEvent.seeds) }

    val published: List<AgendaEvent> get() = events.filter { it.status == EventStatus.Publicado }.sortedBy { it.date }

    val orgEvents: List<AgendaEvent> get() = events.filter { it.host == ORG_NAME }.sortedBy { it.date }

    fun byId(id: String): AgendaEvent? = events.firstOrNull { it.id == id }

    /**
     * When set, the agenda lists only this event (search result, org preview, invite landing)
     * with a way back to the whole agenda. Null shows the full agenda.
     */
    var focusId by mutableStateOf<String?>(null)

    var invite by mutableStateOf(AgendaEvent.Cafe)

    var searchQuery by mutableStateOf("")
    var searchKind by mutableStateOf(SearchKind.Todos)

    fun resetSearch() {
        searchQuery = ""
        searchKind = SearchKind.Todos
    }


    /** Searches the user ran, newest first. */
    val recentSearches = mutableStateListOf("laboratório aberto", "café com inovação")

    fun rememberSearch(query: String) {
        val q = query.trim()
        if (q.isEmpty()) return
        recentSearches.removeAll { it.equals(q, ignoreCase = true) }
        recentSearches.add(0, q)
        while (recentSearches.size > 5) recentSearches.removeAt(recentSearches.lastIndex)
    }

    fun forgetSearch(query: String) {
        recentSearches.remove(query)
    }

    private val going = mutableStateListOf<AgendaEvent>()
    private val editedMessages = mutableStateMapOf<AgendaEvent, String>()

    val goingEvents: List<AgendaEvent> get() = going.sortedBy { it.date }

    val showToast: Boolean get() = going.isNotEmpty()

    fun isGoing(event: AgendaEvent): Boolean = event in going

    fun setGoing(event: AgendaEvent, value: Boolean) {
        if (value) {
            if (event !in going) going.add(event)
        } else {
            going.remove(event)
        }
    }

    fun undoLastGoing() {
        if (going.isNotEmpty()) going.removeAt(going.lastIndex)
    }

    fun attendees(event: AgendaEvent): Int = event.baseAttendees + if (isGoing(event)) 1 else 0

    fun inviteMessage(event: AgendaEvent): String = editedMessages[event] ?: event.inviteMessage

    fun messageDraft(event: AgendaEvent): String = editedMessages[event] ?: event.editSuggestion

    fun saveMessage(event: AgendaEvent, text: String) {
        editedMessages[event] = text
    }

    fun submitOrgEvent(
        name: String,
        kind: EventKind,
        date: LocalDate,
        time: String,
        place: String,
        seats: Int?,
        ideaId: String?,
    ): AgendaEvent {
        val title = name.trim()
        val placeShort = place.substringBefore(',').trim()
        val start = time.trim().substringBefore(' ')
        val weekday = date.dayOfWeek.getDisplayName(TextStyle.FULL, PtBr).substringBefore('-')
        val noun = if (kind == EventKind.Oficina) "uma oficina aberta" else "um encontro aberto"
        val slug = "%02d%s".format(date.dayOfMonth, date.month.getDisplayName(TextStyle.SHORT, PtBr).trimEnd('.'))
        val message = "Oi! Vai ter $noun sobre inovação em Pelotas: $title, $weekday (%02d/%02d), %s, no %s. É de graça. Entre no inPel Hub com seu WhatsApp para ir. Vamos juntos?"
            .format(date.dayOfMonth, date.monthValue, start, placeShort)
        val event = AgendaEvent(
            id = "org-${events.size}-${title.lowercase().filter(Char::isLetterOrDigit).take(12)}",
            kind = kind,
            date = date,
            title = title,
            place = place.trim(),
            time = time.trim(),
            bairro = "Parque Tecnológico",
            baseAttendees = 0,
            inviteMessage = message,
            link = "inpelhub.app/e/${title.lowercase().filter(Char::isLetterOrDigit).take(14)}-$slug",
            host = ORG_NAME,
            status = EventStatus.EmRevisao,
            ideaId = ideaId,
            seats = seats,
        )
        events.add(event)
        return event
    }
}

val AGENDA_TODAY: LocalDate = LocalDate.of(2026, 12, 7)

fun AgendaEvent.isThisWeek(today: LocalDate = AGENDA_TODAY): Boolean = date >= today && date < today.plusDays(7)
