package br.ufpel.inpel.hub.nav

class EventResults(
    val label: String,
    val people: Int,
    val ideas: Int,
    val bairros: Int,
    val newPeople: Int,
    val decisions: List<String>,
) {
    fun decisionShareText(index: Int): String = "Decisão de $label no inPel Hub: ${decisions[index]}"

    fun shareSummary(): String = buildString {
        appendLine("Resultados de $label no inPel Hub")
        appendLine("$people pessoas vieram, $ideas ideias surgiram, $bairros bairros presentes e $newPeople pessoas novas.")
        appendLine()
        appendLine("Decisões:")
        decisions.forEachIndexed { i, text -> appendLine("${i + 1}. $text") }
    }.trimEnd()
}

val resultsEvents: List<EventResults> = listOf(
    EventResults(
        label = "Workshop · 4 nov",
        people = 38,
        ideas = 14,
        bairros = 9,
        newPeople = 12,
        decisions = listOf(
            "Criar um grupo sobre acessibilidade nas calçadas",
            "Repetir o encontro todo mês, com agenda aqui",
            "Levar 3 ideias dos moradores ao Board do inPel",
            "Marcar a próxima oficina em um bairro fora do Centro",
            "Publicar os resultados aqui em até uma semana",
        ),
    ),
    EventResults(
        label = "Encontro · 6 out",
        people = 52,
        ideas = 21,
        bairros = 11,
        newPeople = 19,
        decisions = listOf(
            "Montar uma rede de mentoria entre empresas juniores e lojas do Centro",
            "Abrir o Parque Tecnológico a visitas de moradores um sábado por mês",
            "Levar os 5 temas mais votados ao Board do inPel",
            "Pedir ônibus extra dos bairros para os próximos eventos",
            "Mandar uma pesquisa curta para quem não pôde ir",
        ),
    ),
)

fun resultsFor(label: String): EventResults = resultsEvents.first { it.label == label }
