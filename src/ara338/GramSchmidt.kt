// GramSchmidt.kt — ortogonalização de Gram-Schmidt, projeções e bases.
// ARA 338 — Análise Funcional, por allyxzs.
// Dado um conjunto linearmente independente, Gram-Schmidt devolve uma
// base ortonormal do mesmo subespaço: cada novo vetor perde a parte
// paralela aos anteriores e é normalizado.
package ara338

import kotlin.math.abs

/** Projeção ortogonal de v sobre u: proj_u(v) = <v,u>/<u,u> · u. */
fun projecao(v: Vetor, u: Vetor): Vetor {
    val denom = produtoInterno(u, u)
    require(denom > 0.0) { "não é possível projetar sobre o vetor nulo" }
    return escalar(produtoInterno(v, u) / denom, u)
}

/**
 * Gram-Schmidt: devolve a base ortonormal (e₁, …, eₖ) do subespaço
 * gerado pelos vetores dados. Lança IllegalArgumentException se os
 * vetores forem linearmente dependentes (um resto ficar nulo).
 */
fun gramSchmidt(vetores: List<Vetor>): List<Vetor> {
    require(vetores.isNotEmpty()) { "é preciso ao menos um vetor" }
    val base = mutableListOf<Vetor>()
    for (v in vetores) {
        var resto = v.copyOf()
        for (e in base) {
            val p = projecao(resto, e)
            resto = DoubleArray(resto.size) { resto[it] - p[it] }
        }
        val n = normaL2(resto)
        require(n > 1e-9) { "vetores linearmente dependentes" }
        base.add(escalar(1.0 / n, resto))
    }
    return base
}

/** Coeficientes de Fourier de x na base ortonormal: cᵢ = <x, eᵢ>. */
fun coeficientesFourier(x: Vetor, base: List<Vetor>): DoubleArray =
    DoubleArray(base.size) { produtoInterno(x, base[it]) }

/** Reconstrói x a partir dos coeficientes: Σ cᵢ·eᵢ. */
fun reconstruir(coeficientes: DoubleArray, base: List<Vetor>): Vetor {
    require(coeficientes.size == base.size) { "tamanhos diferentes" }
    val n = base.first().size
    val out = DoubleArray(n)
    for (i in coeficientes.indices) {
        for (j in 0 until n) out[j] += coeficientes[i] * base[i][j]
    }
    return out
}

/**
 * Verifica a desigualdade de Bessel: Σ <x,eᵢ>² ≤ ‖x‖², para uma base
 * ortonormal (não necessariamente completa). Devolve (soma, norma²).
 */
fun bessel(x: Vetor, base: List<Vetor>): Pair<Double, Double> {
    val soma = coeficientesFourier(x, base).sumOf { it * it }
    return Pair(soma, normaL2(x) * normaL2(x))
}

/** Verifica se a lista é ortonormal (normas 1, produtos 0). */
fun eOrtonormal(base: List<Vetor>, tol: Double = 1e-9): Boolean {
    for (i in base.indices) {
        if (abs(normaL2(base[i]) - 1.0) > tol) return false
        for (j in i + 1 until base.size) {
            if (abs(produtoInterno(base[i], base[j])) > tol) return false
        }
    }
    return true
}
