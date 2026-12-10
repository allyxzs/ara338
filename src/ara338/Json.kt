// Json.kt — JSON montado à mão, sem pacotes externos.
// ARA 338 — Análise Funcional, por allyxzs.
package ara338

/** Escapa uma string para JSON. */
fun jsonEscape(s: String): String {
    val sb = StringBuilder()
    for (c in s) {
        when (c) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(c)
        }
    }
    return sb.toString()
}

fun jsonString(s: String): String = "\"" + jsonEscape(s) + "\""

fun jsonNum(n: Double): String = fmt(n)

fun jsonBool(b: Boolean): String = if (b) "true" else "false"

/** Monta {"chave": valor, ...} a partir de pares (chave, valor-pronto). */
fun jsonObj(pares: List<Pair<String, String>>): String =
    "{" + pares.joinToString(", ") { (k, v) -> jsonString(k) + ": " + v } + "}"

fun jsonOk(vararg pares: Pair<String, String>): String =
    jsonObj(listOf(Pair("ok", "true")) + pares.toList())

fun jsonErro(mensagem: String): String =
    jsonObj(listOf(Pair("ok", "false"), Pair("erro", jsonString(mensagem))))
