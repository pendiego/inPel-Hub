package br.ufpel.inpel.hub.nav

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Transition { Push, PushBack, Dissolve, Instant }

enum class TextSize(val label: String, val scale: Float) {
    Normal("Normal", 0.9f),
    Grande("Grande", 1f),
    MuitoGrande("Muito grande", 1.1f),
}

class AppState(private val prefs: SharedPreferences) {
    private val stack = mutableStateListOf<Screen>(
        if (prefs.getBoolean(KEY_ONBOARDED, false)) Screen.Agenda else Screen.Welcome,
    )

    var transition by mutableStateOf(Transition.Dissolve)
        private set

    val current: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    val auth = AuthState().apply { nome = prefs.getString(KEY_PROFILE_NAME, "").orEmpty() }
    val agenda = AgendaState()
    val org = OrgState()
    val orgPanel = OrgPanelState(prefs)
    val ideas = IdeasState()

    val displayName: String get() = auth.nome.trim().ifEmpty { "Diego Ruas" }

    var bio by mutableStateOf(prefs.getString(KEY_PROFILE_BIO, "").orEmpty())
        private set

    var avatarVersion by mutableIntStateOf(prefs.getInt(KEY_AVATAR_VERSION, 0))
        private set

    fun saveProfile(nome: String, bio: String) {
        auth.nome = nome
        this.bio = bio
        prefs.edit().putString(KEY_PROFILE_NAME, nome).putString(KEY_PROFILE_BIO, bio).apply()
    }

    fun avatarChanged(has: Boolean) {
        avatarVersion = if (has) avatarVersion + 1 else 0
        prefs.edit().putInt(KEY_AVATAR_VERSION, avatarVersion).apply()
    }

    var resultsEvent by mutableStateOf("Workshop · 4 nov")

    var textSize by mutableStateOf(
        TextSize.entries.firstOrNull { it.name == prefs.getString(KEY_TEXT_SIZE, null) } ?: TextSize.Grande,
    )
        private set

    fun chooseTextSize(size: TextSize) {
        textSize = size
        prefs.edit().putString(KEY_TEXT_SIZE, size.name).apply()
    }

    var bairro by mutableStateOf(prefs.getString(KEY_BAIRRO, "Fragata").orEmpty())
        private set
    val interesses = mutableStateListOf<String>().apply {
        addAll((prefs.getString(KEY_INTERESSES, "Tecnologia|Acessibilidade").orEmpty()).split("|").filter(String::isNotEmpty))
    }

    fun chooseBairro(value: String) {
        bairro = value
        prefs.edit().putString(KEY_BAIRRO, value).apply()
    }

    fun toggleInteresse(value: String) {
        if (!interesses.remove(value)) interesses.add(value)
        prefs.edit().putString(KEY_INTERESSES, interesses.joinToString("|")).apply()
    }

    var detailIdeaId by mutableStateOf("maria-lab")

    fun openIdea(id: String) {
        detailIdeaId = id
        navigate(Screen.IdeaDetail)
    }

    var detailEventId by mutableStateOf("cafe")

    fun openEvent(id: String) {
        detailEventId = id
        navigate(Screen.EventDetail)
    }

    /** Push adds on top; Dissolve and Instant replace the top route. */
    fun navigate(screen: Screen, transition: Transition = Transition.Push) {
        this.transition = transition
        if (transition == Transition.Push) stack.add(screen) else stack[stack.lastIndex] = screen
    }

    fun back() {
        transition = Transition.PushBack
        stack.removeAt(stack.lastIndex)
    }

    fun signOut() {
        prefs.edit()
            .putBoolean(KEY_ONBOARDED, false)
            .remove(KEY_PROFILE_NAME)
            .remove(KEY_PROFILE_BIO)
            .remove(KEY_AVATAR_VERSION)
            .apply()
        auth.nome = ""
        bio = ""
        avatarVersion = 0
        auth.whatsapp = ""
        auth.aceito = false
        transition = Transition.Dissolve
        stack.clear()
        stack.add(Screen.Welcome)
    }

    fun finishOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
        transition = Transition.Dissolve
        stack.clear()
        stack.add(Screen.Agenda)
    }

    companion object {
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_TEXT_SIZE = "text_size"
        const val KEY_PROFILE_NAME = "profile_name"
        const val KEY_PROFILE_BIO = "profile_bio"
        const val KEY_AVATAR_VERSION = "avatar_version"
        const val KEY_BAIRRO = "bairro"
        const val KEY_INTERESSES = "interesses"
    }
}
