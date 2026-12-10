// Formatacao.kt — formatação de números (pt-BR com vírgula, JSON com ponto).
// ARA 338 — Análise Funcional, por allyxzs.
package ara338

import java.util.Locale

/** Formata com 6 casas decimais e vírgula (pt-BR), para o demo e a CLI. */
fun fmtBr(x: Double): String = String.format(Locale.forLanguageTag("pt-BR"), "%.6f", x)

/** Formata com 6 casas decimais e ponto, para o JSON da API. */
fun fmt(x: Double): String = String.format(Locale.US, "%.6f", x)

/** Formata com notação científica curta (pt-BR). */
fun fmtCientificoBr(x: Double): String =
    String.format(Locale.forLanguageTag("pt-BR"), "%.2e", x)
