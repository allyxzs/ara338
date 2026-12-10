// Espacos.kt — espaços de funções: C[0,1] discretizado e séries de Fourier.
// ARA 338 — Análise Funcional, por allyxzs.
// Uma função em C[0,1] é amostrada em n pontos; as normas são as de
// Riemann. A série de Fourier de f(x) = x em [−π, π] tem coeficientes
// bₙ = 2·(−1)ⁿ⁺¹/n e ilustra a identidade de Parseval:
// (1/π)·∫₋π^π x² dx = 2π²/3 = Σ bₙ².
package ara338

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** Amostra f em n pontos de [0,1]. */
fun amostrar(f: (Double) -> Double, n: Int): Vetor =
    DoubleArray(n) { f(it.toDouble() / (n - 1)) }

/** Norma L¹ discreta: (1/n)·Σ |fᵢ|. */
fun normaL1Funcao(f: Vetor): Double = f.sumOf { kotlin.math.abs(it) } / f.size

/** Norma L² discreta: √( (1/n)·Σ fᵢ² ). */
fun normaL2Funcao(f: Vetor): Double = sqrt(f.sumOf { it * it } / f.size)

/** Norma do sup: max |fᵢ|. */
fun normaSupFuncao(f: Vetor): Double = f.maxOf { kotlin.math.abs(it) }

/** Produto interno L² discreto: (1/n)·Σ fᵢ·gᵢ. */
fun produtoInternoFuncao(f: Vetor, g: Vetor): Double {
    require(f.size == g.size) { "funções com discretizações diferentes" }
    return f.indices.sumOf { f[it] * g[it] } / f.size
}

/** Coeficiente bₙ da série de Fourier de f(x) = x em [−π, π]. */
fun fourierBn(n: Int): Double {
    require(n >= 1) { "n deve ser ≥ 1" }
    return 2.0 * (if (n % 2 == 1) 1.0 else -1.0) / n
}

/** Soma parcial S_N(x) = Σₙ₌₁^N bₙ·sen(nx), para f(x) = x. */
fun somaParcialFourier(x: Double, nTermos: Int): Double {
    var s = 0.0
    for (n in 1..nTermos) s += fourierBn(n) * sin(n * x)
    return s
}

/** Soma parcial Σₙ₌₁^N bₙ² (lado direito de Parseval, truncado). */
fun parsevalSomaParcial(nTermos: Int): Double {
    var s = 0.0
    for (n in 1..nTermos) s += fourierBn(n) * fourierBn(n)
    return s
}

/** Lado esquerdo de Parseval para f(x) = x: (1/π)·∫₋π^π x² dx = 2π²/3. */
fun parsevalExato(): Double = 2.0 * PI * PI / 3.0

/**
 * Ponto fixo de Banach: itera xₖ₊₁ = t(xₖ) a partir de x₀. Se t é uma
 * contração (fator q < 1), a sequência converge para o único ponto
 * fixo. Devolve (ponto fixo aproximado, nº de iterações).
 */
fun pontoFixoBanach(t: (Double) -> Double, x0: Double, iteracoes: Int): Pair<Double, Int> {
    var x = x0
    repeat(iteracoes) { x = t(x) }
    return Pair(x, iteracoes)
}

/** Verifica Cauchy-Schwarz: |<u,v>| ≤ ‖u‖·‖v‖. Devolve (esquerda, direita). */
fun cauchySchwarz(u: Vetor, v: Vetor): Pair<Double, Double> =
    Pair(kotlin.math.abs(produtoInterno(u, v)), normaL2(u) * normaL2(v))

/** Verifica Minkowski: ‖u+v‖ ≤ ‖u‖ + ‖v‖. Devolve (esquerda, direita). */
fun minkowski(u: Vetor, v: Vetor): Pair<Double, Double> =
    Pair(normaL2(soma(u, v)), normaL2(u) + normaL2(v))
