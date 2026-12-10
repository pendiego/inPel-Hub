package br.ufpel.inpel.hub.nav

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import br.ufpel.inpel.hub.ui.theme.InpelColors

enum class IdeaStatus(val label: String) {
    EmAnalise("Em análise"),
    LevadaAoBoard("Levada ao Board"),
}

class Comment(
    val id: String,
    val initials: String,
    val avatar: Color,
    val name: String,
    val whenLabel: String,
    val text: String,
    val baseLikes: Int,
    val mine: Boolean = false,
)

class Idea(
    val id: String,
    val initials: String,
    val avatar: Color,
    val author: String,
    val bairro: String,
    val whenLabel: String,
    val title: String,
    val body: String,
    val status: IdeaStatus?,
    val baseLikes: Int,
    /** Comments counted before the ones in [seedComments] and the ones the user adds. */
    val baseComments: Int,
    val seedComments: List<Comment>,
    val mine: Boolean = false,
    val hostedBy: String? = null,
) {
    val meta: String get() = "$bairro · $whenLabel"
}

class IdeasState {
    /** Newest first: ideas the user proposes go to the top. */
    val all = mutableStateListOf(
        Idea(
            id = "maria-lab",
            initials = "MS", avatar = InpelColors.laranjaSuave,
            author = "Maria Silva", bairro = "Três Vendas", whenLabel = "há 2 dias",
            title = "Laboratório aberto no Parque Tecnológico",
            body = "Moradores testam protótipos das startups. Um sábado por mês, com startups do Parque e da incubadora Conectar.",
            status = IdeaStatus.EmAnalise, baseLikes = 47, baseComments = 12,
            seedComments = listOf(
                Comment("c-maria-1", "RC", InpelColors.rosaSuave, "Rita Costa", "há 1 dia", "Eu iria! Nunca entrei no Parque e nem sei o que fazem lá dentro.", 9),
                Comment("c-maria-2", "PS", InpelColors.amareloSuave, "Paulo Souza", "há 1 dia", "Podia ter ônibus saindo dos bairros, senão só vai quem mora perto.", 6),
                Comment("c-maria-3", "LM", InpelColors.verdeSuave, "Lúcia Moraes", "há 3 h", "Apoio! E depois mostrar o que mudou com a opinião de quem foi.", 2),
            ),
        ),
        Idea(
            id = "joao-desafios",
            initials = "JP", avatar = InpelColors.verdeSuave,
            author = "João Pereira", bairro = "Areal", whenLabel = "há 5 dias",
            title = "Desafios reais dos bairros",
            body = "Startups e a UFPel ajudam a resolver problemas reais dos bairros, trazidos pelos próprios moradores.",
            status = IdeaStatus.LevadaAoBoard, baseLikes = 31, baseComments = 7,
            seedComments = listOf(
                Comment("c-joao-1", "TB", InpelColors.rosaSuave, "Tiago Braga", "há 4 dias", "No Areal o problema é o alagamento. Dá para levar isso pro desafio?", 5),
                Comment("c-joao-2", "LM", InpelColors.verdeSuave, "Lúcia Moraes", "há 3 dias", "Gostei de ver que já foi ao Board. Quero acompanhar o resultado.", 3),
            ),
        ),
        Idea(
            id = "ana-mentoria",
            initials = "AL", avatar = InpelColors.primariaSuave,
            author = "Ana Lima", bairro = "Centro", whenLabel = "há 1 semana",
            title = "Mentoria de inovação para o comércio local",
            body = "Empresas juniores ajudam lojas do bairro a usar tecnologia.",
            status = null, baseLikes = 22, baseComments = 4,
            seedComments = listOf(
                Comment("c-ana-1", "FN", InpelColors.laranjaSuave, "Felipe Nunes", "há 5 dias", "Tenho uma loja no Centro e toparia participar.", 3),
            ),
        ),
        Idea(
            id = "diego-visitas",
            initials = "DR", avatar = InpelColors.primariaSuave,
            author = "Diego Ruas", bairro = "Fragata", whenLabel = "há 2 semanas",
            title = "Visitas de escolas ao Parque Tecnológico",
            body = "Turmas do ensino médio conhecem as startups do Parque e conversam com quem trabalha lá.",
            status = IdeaStatus.EmAnalise, baseLikes = 12, baseComments = 3,
            seedComments = emptyList(),
            mine = true, hostedBy = ORG_NAME,
        ),
    )

    fun byId(id: String): Idea? = all.firstOrNull { it.id == id }

    val mine: List<Idea> get() = all.filter { it.mine }

    private val liked = mutableStateMapOf("maria-lab" to true)
    private val addedComments = mutableStateMapOf<String, List<Comment>>()
    private val likedComments = mutableStateMapOf<String, Boolean>()

    fun isLiked(idea: Idea): Boolean = liked[idea.id] == true

    fun toggleLike(idea: Idea) {
        liked[idea.id] = !isLiked(idea)
    }

    fun likes(idea: Idea): Int = idea.baseLikes + if (isLiked(idea)) 1 else 0

    val likesGiven: Int get() = liked.values.count { it }

    fun comments(idea: Idea): List<Comment> = (addedComments[idea.id].orEmpty().asReversed()) + idea.seedComments

    fun commentCount(idea: Idea): Int = idea.baseComments + addedComments[idea.id].orEmpty().size

    fun addComment(idea: Idea, text: String, authorName: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val initials = authorName.split(' ').filter(String::isNotBlank).take(2).joinToString("") { it.first().uppercase() }
        val c = Comment("c-${idea.id}-mine-${addedComments[idea.id].orEmpty().size}", initials, InpelColors.primariaSuave, authorName, "agora", clean, 0, mine = true)
        addedComments[idea.id] = addedComments[idea.id].orEmpty() + c
    }

    fun isCommentLiked(comment: Comment): Boolean = likedComments[comment.id] == true

    fun toggleCommentLike(comment: Comment) {
        likedComments[comment.id] = !isCommentLiked(comment)
    }

    fun commentLikes(comment: Comment): Int = comment.baseLikes + if (isCommentLiked(comment)) 1 else 0

    fun propose(text: String, bairro: String, authorName: String): Idea {
        val clean = text.trim()
        val firstLine = clean.lineSequence().first().trim()
        val title = if (firstLine.length <= 70) firstLine.trimEnd('.') else firstLine.take(67).trimEnd() + "…"
        val body = if (firstLine.length <= 70) clean.removePrefix(firstLine).trim() else clean
        val initials = authorName.split(' ').filter(String::isNotBlank).take(2).joinToString("") { it.first().uppercase() }
        val idea = Idea(
            id = "mine-${all.size}",
            initials = initials, avatar = InpelColors.primariaSuave,
            author = authorName, bairro = bairro.ifBlank { "Pelotas" }, whenLabel = "agora",
            title = title, body = body,
            status = IdeaStatus.EmAnalise, baseLikes = 0, baseComments = 0, seedComments = emptyList(), mine = true,
        )
        all.add(0, idea)
        return idea
    }

    var sortMode by mutableStateOf(IdeaSort.MaisVotadas)
}

enum class IdeaSort(val label: String) { MaisVotadas("Mais votadas"), Recentes("Recentes"), MeuBairro("Meu bairro") }
