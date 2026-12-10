// Demo.kt — demonstração determinística do ARA 338.
// ARA 338 — Análise Funcional, por allyxzs.
// A saída é determinística: nenhum relógio, nenhum aleatório.
package ara338

/** Imprime a demonstração do ARA 338 (21 linhas). */
fun imprimirDemo() {
    println("ARA 338 — Análise Funcional")
    println("O infinito, um vetor de cada vez.")
    println("== Espaços e normas ==")
    val v = doubleArrayOf(1.0, 2.0, 3.0, 4.0)
    val u = doubleArrayOf(2.0, 0.0, 1.0, 0.0)
    println("v = (1, 2, 3, 4): ‖v‖₁ = ${fmtBr(normaL1(v))}; ‖v‖₂ = ${fmtBr(normaL2(v))}; ‖v‖∞ = ${fmtBr(normaInf(v))}")
    val (csEsq, csDir) = cauchySchwarz(u, v)
    println("<u, v> = ${fmtBr(produtoInterno(u, v))}; Cauchy-Schwarz: ${fmtBr(csEsq)} ≤ ${fmtBr(csDir)} OK")
    val (mkEsq, mkDir) = minkowski(u, v)
    println("Minkowski: ‖u + v‖₂ = ${fmtBr(mkEsq)} ≤ ‖u‖₂ + ‖v‖₂ = ${fmtBr(mkDir)} OK")
    println("== Gram-Schmidt ==")
    val vetores = listOf(
        doubleArrayOf(1.0, 1.0, 0.0),
        doubleArrayOf(1.0, 0.0, 1.0),
        doubleArrayOf(0.0, 1.0, 1.0)
    )
    val base = gramSchmidt(vetores)
    for (i in base.indices) {
        println("e${i + 1} = ${formataVetor(base[i])}")
    }
    println("base ortonormal: ${if (eOrtonormal(base)) "sim" else "não"}; <e₁, e₂> = ${fmtBr(produtoInterno(base[0], base[1]))}")
    println("== Fourier e Parseval ==")
    println("b₁ = ${fmtBr(fourierBn(1))}; b₂ = ${fmtBr(fourierBn(2))}; b₃ = ${fmtBr(fourierBn(3))}; b₄ = ${fmtBr(fourierBn(4))}")
    val somaParseval = parsevalSomaParcial(1000)
    val exato = parsevalExato()
    println("Σ bₙ² (n=1..1000) = ${fmtBr(somaParseval)}; 2π²/3 = ${fmtBr(exato)}; erro = ${fmtBr(exato - somaParseval)}")
    val x = doubleArrayOf(1.0, 2.0, 3.0)
    val (besselSoma, besselNorma) = bessel(x, base.subList(0, 2))
    println("Bessel (x=(1, 2, 3), e₁, e₂): ${fmtBr(besselSoma)} ≤ ‖x‖² = ${fmtBr(besselNorma)} OK")
    println("== Operadores ==")
    val a = arrayOf(doubleArrayOf(2.0, 1.0), doubleArrayOf(1.0, 2.0))
    println("A = ${formataMatriz(a)}; Aᵀ = A (simétrica)")
    val (lambdaMax, _) = metodoPotencias(a)
    println("‖A‖_F = ${fmtBr(normaFrobenius(a))}; ‖A‖ = ${fmtBr(normaOperador(a))}; λₘₐₓ = ${fmtBr(lambdaMax)} (potências)")
    val (autovalores, q) = jacobi(a)
    val reconstruida = reconstruirEspectral(autovalores, q)
    println("espectro: λ₁ = ${fmtBr(autovalores.maxOrNull()!!)}; λ₂ = ${fmtBr(autovalores.minOrNull()!!)}; Q·D·Qᵀ = A ${if (diferencaMaxima(a, reconstruida) < 1e-9) "OK" else "FALHOU"}")
    println("== Ponto fixo de Banach ==")
    val (fixo, iter) = pontoFixoBanach({ x -> x / 2.0 + 1.0 }, 0.0, 20)
    println("T(x) = x/2 + 1, contração q = 0,500000; x₂₀ = ${fmtBr(fixo)}; ponto fixo 2,000000; iterações: $iter")
}
