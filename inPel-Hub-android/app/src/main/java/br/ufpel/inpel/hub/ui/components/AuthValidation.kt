package br.ufpel.inpel.hub.ui.components

const val CODIGO_TESTE = "123456"

const val ERRO_NOME = "Digite seu nome com pelo menos 2 letras."
const val ERRO_WHATSAPP = "Confira o número com DDD: são 10 ou 11 dígitos."
const val ERRO_TERMOS = "Aceite os termos para continuar."
const val ERRO_CODIGO_INCOMPLETO = "Digite os 6 números do código."
const val ERRO_CODIGO_INCORRETO = "Código incorreto. Confira e tente de novo."

fun validarNome(nome: String): String? {
    val limpo = nome.trim()
    val letras = limpo.count { it.isLetter() }
    val caracteresValidos = limpo.all { it.isLetter() || it == ' ' || it == '-' || it == '\'' }
    return if (letras >= 2 && caracteresValidos) null else ERRO_NOME
}

fun validarWhatsApp(digitos: String): String? = if (digitos.length in 10..11) null else ERRO_WHATSAPP

fun formatarWhatsApp(digitos: String): String {
    val ddd = digitos.take(2)
    val numero = digitos.drop(2)
    val corte = numero.length - 4
    if (corte <= 0) return "($ddd) $numero"
    return "($ddd) ${numero.take(corte)}-${numero.drop(corte)}"
}
