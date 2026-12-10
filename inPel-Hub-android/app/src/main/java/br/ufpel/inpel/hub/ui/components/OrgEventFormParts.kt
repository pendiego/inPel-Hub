package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.AGENDA_TODAY
import br.ufpel.inpel.hub.nav.AgendaState
import br.ufpel.inpel.hub.nav.EventKind
import br.ufpel.inpel.hub.nav.parseEventDate
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import java.time.LocalDate

/** Form values of a new event. [date] keeps digits only (ddMMyyyy); [DateMask] shows the slashes. */
class EventDraft(
    initialName: String,
    initialDate: String,
    initialTime: String,
    initialPlace: String,
    initialSeats: String,
    initialKind: EventKind = EventKind.Encontro,
) {
    var name by mutableStateOf(initialName)
    var date by mutableStateOf(initialDate)
    var time by mutableStateOf(initialTime)
    var place by mutableStateOf(initialPlace)
    var seats by mutableStateOf(initialSeats)
    var kind by mutableStateOf(initialKind)
}

class EventInput(
    val name: String,
    val kind: EventKind,
    val date: LocalDate,
    val time: String,
    val place: String,
    val seats: Int?,
)

class EventFieldErrors(
    val name: String?,
    val date: String?,
    val time: String?,
    val place: String?,
    val seats: String?,
) {
    val algum: Boolean get() = listOf(name, date, time, place, seats).any { it != null }
}

sealed interface EventCheck {
    class Invalido(val erros: EventFieldErrors) : EventCheck

    class Valido(val evento: EventInput) : EventCheck
}

fun EventDraft.verificar(hoje: LocalDate): EventCheck {
    val nome = name.trim()
    val lugar = place.trim()
    val horario = time.trim()
    val vagas = seats.trim()
    val data = parseEventDate(date)
    val numeroVagas = vagas.toIntOrNull()
    val erros = EventFieldErrors(
        name = if (nome.isEmpty()) "Informe o nome do evento." else null,
        date = when {
            date.length < 8 -> "Digite a data completa, como 12/12/2026."
            data == null -> "Data inválida. Confira dia, mês e ano."
            data.isBefore(hoje) -> "A data não pode ser antes de hoje."
            else -> null
        },
        time = if (horario.isEmpty()) "Informe o horário, como 10h às 12h." else null,
        place = if (lugar.isEmpty()) "Informe o local do evento." else null,
        seats = when {
            vagas.isEmpty() -> null
            numeroVagas == null || numeroVagas < 1 -> "Vagas precisa ser um número maior que zero."
            else -> null
        },
    )
    if (data == null || erros.algum) return EventCheck.Invalido(erros)
    return EventCheck.Valido(EventInput(nome, kind, data, horario, lugar, numeroVagas))
}

fun LocalDate.digitosData(): String = "%02d%02d%04d".format(dayOfMonth, monthValue, year)

@Composable
fun EventFormFields(draft: EventDraft, erros: EventFieldErrors?, onSubmit: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OrgField(
            label = "Nome do evento",
            placeholder = "Ex.: Oficina de prototipagem",
            value = draft.name,
            onValueChange = { draft.name = it },
            keyboardType = KeyboardType.Text,
            error = erros?.name,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicText("Tipo de evento", style = inter(16.sp, 24.sp, FontWeight.SemiBold, InpelColors.texto), softWrap = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventKind.entries.forEach { kind ->
                    FilterChip(kind.label, selected = draft.kind == kind, onClick = { draft.kind = kind })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.weight(1f)) {
                OrgField(
                    label = "Data",
                    placeholder = "dd/mm/aaaa",
                    value = draft.date,
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) draft.date = it },
                    keyboardType = KeyboardType.Number,
                    visualTransformation = DateMask,
                    error = erros?.date,
                )
            }
            Box(Modifier.weight(1f)) {
                OrgField(
                    label = "Horário",
                    placeholder = "00h às 00h",
                    value = draft.time,
                    onValueChange = { draft.time = it },
                    keyboardType = KeyboardType.Text,
                    error = erros?.time,
                )
            }
        }
        OrgField(
            label = "Local",
            placeholder = "Ex.: Parque Tecnológico, sala 1",
            value = draft.place,
            onValueChange = { draft.place = it },
            keyboardType = KeyboardType.Text,
            error = erros?.place,
        )
        OrgField(
            label = "Vagas (opcional)",
            placeholder = "Ex.: 40",
            value = draft.seats,
            onValueChange = { if (it.all(Char::isDigit)) draft.seats = it },
            keyboardType = KeyboardType.Number,
            error = erros?.seats,
            imeAction = ImeAction.Done,
            onImeDone = onSubmit,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(InpelColors.primariaSuave)
                .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InpelIcon(R.drawable.ic_lock, 20.dp, InpelColors.primaria)
            BasicText(
                "O evento é gratuito e aberto. Você vê só o total de pessoas, nunca os dados delas.",
                Modifier.weight(1f),
                style = inter(15.sp, 22.sp, FontWeight.Medium, InpelColors.texto),
            )
        }
    }
}

fun primeiraDataLivre(agenda: AgendaState): LocalDate {
    var data = AGENDA_TODAY.plusDays(1)
    while (agenda.events.any { it.date == data }) data = data.plusDays(1)
    return data
}

object DateMask : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val out = StringBuilder()
        val rawToOut = IntArray(raw.length + 1)
        raw.forEachIndexed { i, c ->
            rawToOut[i] = out.length
            if (i == 2 || i == 4) out.append('/')
            out.append(c)
        }
        rawToOut[raw.length] = out.length
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = rawToOut[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int) = out.take(offset.coerceIn(0, out.length)).count(Char::isDigit)
        }
        return TransformedText(AnnotatedString(out.toString()), mapping)
    }
}
