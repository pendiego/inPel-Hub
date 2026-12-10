package br.ufpel.inpel.hub.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.ufpel.inpel.hub.R

const val ORG_CODIGO_TESTE = "123456"

/** [cnpj] holds digits only; masks are applied in the UI. */
class OrgState {
    var nome by mutableStateOf("")
    var cnpj by mutableStateOf("")
    var email by mutableStateOf("")
    var responsavel by mutableStateOf("")
    var whatsappResponsavel by mutableStateOf("")
    var aceiteTermos by mutableStateOf(false)
    var vinculo by mutableStateOf(OrgVinculo.Parque)
    var descricaoVinculo by mutableStateOf("")
    var whatsappEntrada by mutableStateOf("")
    var codigo by mutableStateOf("")

    var logo by mutableStateOf<OrgPhoto?>(null)
    val fotos = mutableStateListOf<OrgPhoto>()

    /** Public profile. Changes only when the picks are approved. */
    var logoPublicado by mutableStateOf<OrgPhoto?>(OrgPhoto.Res(R.drawable.org_logo))
    val fotosPublicadas = mutableStateListOf<OrgPhoto>(
        OrgPhoto.Res(R.drawable.org_foto_1),
    )

    val cnpjInvalido: Boolean get() = cnpjInvalid(cnpj)

    fun aprovarFotos() {
        logoPublicado = logo
        fotosPublicadas.clear()
        fotosPublicadas.addAll(fotos)
    }

    fun encerrarSessao() {
        codigo = ""
        whatsappEntrada = ""
        whatsappResponsavel = ""
    }
}

enum class OrgVinculo(val label: String) {
    Parque("Parque Tecnológico"),
    Conectar("Incubadora Conectar"),
    Universidade("Universidade ou instituto"),
    Apoio("Empresa ou entidade apoiadora"),
    Outro("Outro vínculo"),
}

class OrgDadosErros(
    val nome: String?,
    val cnpj: String?,
    val email: String?,
    val responsavel: String?,
    val whatsapp: String?,
    val termos: String?,
) {
    val algum: Boolean get() = listOf(nome, cnpj, email, responsavel, whatsapp, termos).any { it != null }
}

fun OrgState.validarDados(): OrgDadosErros = OrgDadosErros(
    nome = if (nome.trim().length < 3) "Informe o nome da organização. Use pelo menos 3 letras." else null,
    cnpj = when {
        cnpjInvalido -> CNPJ_INVALIDO
        cnpj.length < 14 -> "Digite os 14 números do CNPJ."
        else -> null
    },
    email = emailErro(email),
    responsavel = if (responsavel.trim().length < 3) "Informe o nome e o cargo do responsável." else null,
    whatsapp = whatsappErro(whatsappResponsavel),
    termos = if (aceiteTermos) null else "Aceite os termos para continuar.",
)

fun OrgState.erroDescricaoVinculo(): String? =
    if (vinculo == OrgVinculo.Outro && descricaoVinculo.isBlank()) "Descreva seu vínculo com o inPel." else null

fun whatsappErro(digits: String): String? =
    if (digits.length in 10..11) null else "Digite o WhatsApp com DDD, com 10 ou 11 números."

fun emailErro(email: String): String? =
    if (EMAIL.matches(email.trim())) null else "Digite um e-mail válido, como nome@organizacao.com.br."

fun codigoErro(digits: String): String? = when {
    digits.length < 6 -> "Digite os 6 números do código."
    digits != ORG_CODIGO_TESTE -> "Código incorreto. Confira os 6 números e tente de novo."
    else -> null
}

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

const val CNPJ_INVALIDO = "CNPJ inválido. Confira os 14 números."

/**
 * CNPJ check digits (modulus 11). Checked as soon as the 13th digit is typed: the first check digit
 * already decides whether the number can be valid, so the error shows before all 14 digits exist.
 */
internal fun cnpjInvalid(digits: String): Boolean {
    if (digits.length < 13) return false
    if (digits[12] - '0' != cnpjCheckDigit(digits, 12, PESOS_PRIMEIRO)) return true
    return digits.length == 14 && digits[13] - '0' != cnpjCheckDigit(digits, 13, PESOS_SEGUNDO)
}

private val PESOS_PRIMEIRO = intArrayOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
private val PESOS_SEGUNDO = intArrayOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)

private fun cnpjCheckDigit(digits: String, length: Int, pesos: IntArray): Int {
    val soma = (0 until length).sumOf { (digits[it] - '0') * pesos[it] }
    val resto = soma % 11
    return if (resto < 2) 0 else 11 - resto
}
