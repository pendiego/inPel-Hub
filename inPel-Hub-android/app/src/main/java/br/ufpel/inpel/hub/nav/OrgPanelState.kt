package br.ufpel.inpel.hub.nav

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val ORG_TAGLINE = "Empresa Júnior de Computação da UFPel"
const val ORG_DESCRIPTION = "Empresa Júnior de Computação da UFPel. Criamos sites, aplicativos mobile e sistemas sob medida, com estudantes de Ciência e Engenharia da Computação e orientação de professores do CDTec/UFPel."

val ORG_SERVICES = listOf(
    "Plataformas web" to "Sites rápidos, responsivos e otimizados para SEO e conversão.",
    "Aplicativos mobile" to "Apps modernos para Android e iOS.",
    "Soluções personalizadas" to "Engenharia de software e automação empresarial sob medida.",
    "Consultoria em TI" to "Diagnóstico técnico e arquitetura de software para modernização digital.",
)

class OrgPanelState(private val prefs: SharedPreferences) {
    /** Photos or logo changed in Editar perfil wait for approval; the public profile keeps the published ones. */
    var photosInReview by mutableStateOf(false)

    var tagline by mutableStateOf(prefs.getString("org_tagline", ORG_TAGLINE).orEmpty())
        private set

    var description by mutableStateOf(prefs.getString("org_description", ORG_DESCRIPTION).orEmpty())
        private set

    var site by mutableStateOf(prefs.getString("org_site", "https://www.hut8.com.br/").orEmpty())
        private set

    var email by mutableStateOf(prefs.getString("org_email", "hut8@inf.ufpel.edu.br").orEmpty())
        private set

    var phone by mutableStateOf(prefs.getString("org_phone", "(51) 99746-7149").orEmpty())
        private set

    var address by mutableStateOf(prefs.getString("org_address", "Rua Gomes Carneiro, 1 · Campus Porto, Pelotas - RS").orEmpty())
        private set

    fun saveProfile(tagline: String, description: String, site: String, email: String, phone: String, address: String) {
        this.tagline = tagline
        this.description = description
        this.site = site
        this.email = email
        this.phone = phone
        this.address = address
        prefs.edit()
            .putString("org_tagline", tagline)
            .putString("org_description", description)
            .putString("org_site", site)
            .putString("org_email", email)
            .putString("org_phone", phone)
            .putString("org_address", address)
            .apply()
    }

    var hostIdeaId by mutableStateOf<String?>(null)

    var lastEventId by mutableStateOf<String?>(null)
}

fun orgSiteUrl(site: String): String {
    val s = site.trim()
    return if (s.startsWith("http://") || s.startsWith("https://")) s else "https://$s"
}

fun orgSiteLabel(site: String): String =
    site.trim().removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/')

fun orgPhoneDial(phone: String): String {
    val digits = phone.filter(Char::isDigit)
    return if (digits.length > 11) "+$digits" else "+55$digits"
}

fun orgSiteErro(site: String): String? =
    if (site.isBlank() || Regex("^[^\\s.]+(\\.[^\\s.]+)+(/\\S*)?$").matches(orgSiteLabel(site))) null
    else "Digite um endereço válido, como www.suaorganizacao.com.br."

fun orgEmailErro(email: String): String? = if (email.isBlank()) null else emailErro(email)

fun orgPhoneErro(phone: String): String? =
    if (phone.isBlank() || phone.filter(Char::isDigit).length in 10..13) null
    else "Digite o telefone com DDD."
