// Vetores.kt — vetores em R^n: normas, produto interno, ortogonalidade.
// ARA 338 — Análise Funcional, por allyxzs.
// Um vetor é um DoubleArray; todas as operações são puras e determinísticas.
package ara338

import kotlin.math.abs
import kotlin.math.sqrt

typealias Vetor = DoubleArray

/** Norma ‖v‖₁ = Σ |vᵢ|. */
fun normaL1(v: Vetor): Double = v.sumOf { abs(it) }

/** Norma ‖v‖₂ = √(Σ vᵢ²), a norma euclidiana. */
fun normaL2(v: Vetor): Double = sqrt(v.sumOf { it * it })

/** Norma ‖v‖∞ = max |vᵢ|. */
fun normaInf(v: Vetor): Double = v.maxOf { abs(it) }

/** Norma ‖v‖_p para p = 1, 2 ou infinito (p = 0 significa ∞). */
fun norma(v: Vetor, p: Int): Double = when (p) {
    1 -> normaL1(v)
    2 -> normaL2(v)
    0 -> normaInf(v)
    else -> throw IllegalArgumentException("p deve ser 1, 2 ou 0 (infinito)")
}

/** Produto interno <u, v> = Σ uᵢ·vᵢ. */
fun produtoInterno(u: Vetor, v: Vetor): Double {
    require(u.size == v.size) { "vetores de tamanhos diferentes" }
    return u.indices.sumOf { u[it] * v[it] }
}

/** Soma u + v. */
fun soma(u: Vetor, v: Vetor): Vetor {
    require(u.size == v.size) { "vetores de tamanhos diferentes" }
    return DoubleArray(u.size) { u[it] + v[it] }
}

/** Multiplicação por escalar. */
fun escalar(a: Double, v: Vetor): Vetor = DoubleArray(v.size) { a * v[it] }

/** Distância d(u, v) = ‖u − v‖₂. */
fun distancia(u: Vetor, v: Vetor): Double = normaL2(DoubleArray(u.size) { u[it] - v[it] })

/** Dois vetores são ortogonais quando <u, v> = 0 (com tolerância). */
fun saoOrtogonais(u: Vetor, v: Vetor, tol: Double = 1e-9): Boolean =
    abs(produtoInterno(u, v)) <= tol

/** Vetor unitário na direção de v. */
fun normalizar(v: Vetor): Vetor {
    val n = normaL2(v)
    require(n > 0.0) { "não é possível normalizar o vetor nulo" }
    return escalar(1.0 / n, v)
}

/** Formata um vetor como (1,000000; 2,000000; 3,000000), em pt-BR. */
fun formataVetor(v: Vetor): String =
    "(" + v.joinToString("; ") { fmtBr(it) } + ")"

/** Formata um vetor como [1.000000, 2.000000] (JSON, ponto decimal). */
fun formataVetorJson(v: Vetor): String =
    "[" + v.joinToString(", ") { fmt(it) } + "]"
