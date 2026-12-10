// Operadores.kt — operadores lineares em dimensão finita (matrizes).
// ARA 338 — Análise Funcional, por allyxzs.
// Uma matriz é Array<DoubleArray>. O adjunto é a transposta (caso
// real). A norma de operador é a maior raiz dos autovalores de AᵀA;
// o método das potências estima o autovalor dominante; o método de
// Jacobi diagonaliza matrizes simétricas (teorema espectral).
package ara338

import kotlin.math.abs
import kotlin.math.sqrt

typealias Matriz = Array<DoubleArray>

fun linhas(a: Matriz): Int = a.size
fun colunas(a: Matriz): Int = if (a.isEmpty()) 0 else a[0].size

/** Multiplicação de matrizes. */
fun multiplicar(a: Matriz, b: Matriz): Matriz {
    require(colunas(a) == linhas(b)) { "dimensões incompatíveis" }
    return Array(linhas(a)) { i ->
        DoubleArray(colunas(b)) { j ->
            var s = 0.0
            for (k in a[i].indices) s += a[i][k] * b[k][j]
            s
        }
    }
}

/** Multiplicação matriz-vetor. */
fun aplicar(a: Matriz, v: Vetor): Vetor {
    require(colunas(a) == v.size) { "dimensões incompatíveis" }
    return DoubleArray(linhas(a)) { i -> a[i].indices.sumOf { a[i][it] * v[it] } }
}

/** Adjunto (transposta, no caso real). */
fun adjunto(a: Matriz): Matriz =
    Array(colunas(a)) { j -> DoubleArray(linhas(a)) { i -> a[i][j] } }

/** Matriz identidade n×n. */
fun identidade(n: Int): Matriz =
    Array(n) { i -> DoubleArray(n) { j -> if (i == j) 1.0 else 0.0 } }

/** Norma de Frobenius: √(Σ aᵢⱼ²). */
fun normaFrobenius(a: Matriz): Double = sqrt(a.sumOf { linha -> linha.sumOf { it * it } })

/**
 * Método das potências: estima o autovalor de maior módulo e o
 * autovetor associado. Devolve (autovalor, autovetor unitário).
 */
fun metodoPotencias(a: Matriz, iteracoes: Int = 200): Pair<Double, Vetor> {
    require(linhas(a) == colunas(a)) { "a matriz deve ser quadrada" }
    val n = linhas(a)
    var v = DoubleArray(n) { 1.0 }
    v = normalizar(v)
    var lambda = 0.0
    repeat(iteracoes) {
        val w = aplicar(a, v)
        lambda = produtoInterno(v, w)
        v = normalizar(w)
    }
    return Pair(lambda, v)
}

/**
 * Norma de operador (norma espectral): ‖A‖ = √(λₘₐₓ(AᵀA)),
 * calculada pelo método das potências em AᵀA.
 */
fun normaOperador(a: Matriz): Double {
    val ata = multiplicar(adjunto(a), a)
    val (lambda, _) = metodoPotencias(ata)
    return sqrt(lambda)
}

/** Verifica se a matriz é simétrica (Aᵀ = A). */
fun eSimetrica(a: Matriz, tol: Double = 1e-9): Boolean {
    if (linhas(a) != colunas(a)) return false
    for (i in a.indices) for (j in a[i].indices) {
        if (abs(a[i][j] - a[j][i]) > tol) return false
    }
    return true
}

/**
 * Método de Jacobi: diagonaliza uma matriz simétrica por rotações.
 * Devolve (autovalores, autovetores como colunas de Q), com
 * A = Q·diag(λ)·Qᵀ — o teorema espectral, verificado nos testes.
 */
fun jacobi(a: Matriz, iteracoesMax: Int = 100): Pair<DoubleArray, Matriz> {
    require(eSimetrica(a)) { "Jacobi exige matriz simétrica" }
    val n = linhas(a)
    val d = Array(n) { a[it].copyOf() }
    val q = identidade(n)
    repeat(iteracoesMax) {
        // Maior elemento fora da diagonal.
        var p = 0
        var r = 1
        var maior = 0.0
        for (i in 0 until n) for (j in i + 1 until n) {
            if (abs(d[i][j]) > maior) { maior = abs(d[i][j]); p = i; r = j }
        }
        if (maior < 1e-12) return Pair(DoubleArray(n) { d[it][it] }, q)
        val app = d[p][p]
        val aqq = d[r][r]
        val apq = d[p][r]
        val theta = (aqq - app) / (2.0 * apq)
        val t = if (theta >= 0) 1.0 / (theta + sqrt(theta * theta + 1.0))
                else -1.0 / (-theta + sqrt(theta * theta + 1.0))
        val c = 1.0 / sqrt(t * t + 1.0)
        val s = t * c
        for (k in 0 until n) {
            val dkp = d[k][p]
            val dkr = d[k][r]
            d[k][p] = c * dkp - s * dkr
            d[k][r] = s * dkp + c * dkr
        }
        for (k in 0 until n) {
            val dpk = d[p][k]
            val drk = d[r][k]
            d[p][k] = c * dpk - s * drk
            d[r][k] = s * dpk + c * drk
        }
        for (k in 0 until n) {
            val qkp = q[k][p]
            val qkr = q[k][r]
            q[k][p] = c * qkp - s * qkr
            q[k][r] = s * qkp + c * qkr
        }
    }
    return Pair(DoubleArray(n) { d[it][it] }, q)
}

/** Reconstrói A a partir da decomposição espectral: Q·diag(λ)·Qᵀ. */
fun reconstruirEspectral(autovalores: DoubleArray, q: Matriz): Matriz {
    val n = autovalores.size
    val diag = Array(n) { i -> DoubleArray(n) { j -> if (i == j) autovalores[i] else 0.0 } }
    return multiplicar(multiplicar(q, diag), adjunto(q))
}

/** Maior |aᵢⱼ − bᵢⱼ| entre duas matrizes (para conferir igualdades). */
fun diferencaMaxima(a: Matriz, b: Matriz): Double {
    var m = 0.0
    for (i in a.indices) for (j in a[i].indices) {
        m = maxOf(m, abs(a[i][j] - b[i][j]))
    }
    return m
}

/** Formata uma matriz como [[2,000000; 1,000000], [1,000000; 2,000000]] (pt-BR). */
fun formataMatriz(a: Matriz): String =
    "[" + a.joinToString(", ") { "[" + it.joinToString("; ") { x -> fmtBr(x) } + "]" } + "]"

/** Formata uma matriz em JSON: [[2.000000, 1.000000], [1.000000, 2.000000]]. */
fun formataMatrizJson(a: Matriz): String =
    "[" + a.joinToString(", ") { "[" + it.joinToString(", ") { x -> fmt(x) } + "]" } + "]"
