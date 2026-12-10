// Main.kt — CLI do ARA 338.
// ARA 338 — Análise Funcional, por allyxzs.
// Uso: bin/ara338 <comando> [argumentos]
// Comandos: demo, --version, norma, produto-interno, gram-schmidt,
// operador, autovalor, serve, gerar-svg (interno, usado por tools/gerar_svg.sh).
// Uso inválido sai com código 1 e mensagem em português.

// Linguagem principal: Kotlin.

package ara338

import kotlin.system.exitProcess

const val VERSAO = "ARA 338 1.0.0"

fun uso() {
    System.err.println("Uso: bin/ara338 <comando> [argumentos]")
    System.err.println()
    System.err.println("Comandos:")
    System.err.println("  demo                        mostra a demonstração do ARA 338")
    System.err.println("  --version                   mostra a versão")
    System.err.println("  norma <l1|l2|inf> <v>       norma de v, ex.: norma l2 1,2,3,4")
    System.err.println("  produto-interno <u> <v>     <u, v>, ex.: produto-interno 2,0,1,0 1,2,3,4")
    System.err.println("  gram-schmidt <v1> [v2 ...]  base ortonormal, ex.: gram-schmidt 1,1,0 1,0,1 0,1,1")
    System.err.println("  operador <matriz>           norma, adjunto e autovalores, ex.: operador 2,1;1,2")
    System.err.println("  autovalor <matriz>          autovalor dominante (potências), ex.: autovalor 2,1;1,2")
    System.err.println("  serve [--port 3380]         sobe o servidor web local")
    System.err.println()
    System.err.println("Exemplo: bin/ara338 gram-schmidt 1,1,0 1,0,1 0,1,1")
}

fun erro(msg: String): Nothing {
    System.err.println("Erro: $msg")
    exitProcess(1)
}

fun cmdNorma(args: List<String>) {
    if (args.size < 2) erro("uso: norma <l1|l2|inf> <v1,v2,...>")
    val tipo = args[0]
    if (tipo !in listOf("l1", "l2", "inf")) erro("tipo desconhecido: $tipo (use l1, l2 ou inf)")
    val v = parseVetor(args[1]) ?: erro("vetor inválido: ${args[1]}")
    val n = when (tipo) {
        "l1" -> normaL1(v)
        "l2" -> normaL2(v)
        else -> normaInf(v)
    }
    println("‖${formataVetor(v)}‖_${if (tipo == "inf") "∞" else tipo} = ${fmtBr(n)}")
}

fun cmdProdutoInterno(args: List<String>) {
    if (args.size < 2) erro("uso: produto-interno <u> <v>")
    val u = parseVetor(args[0]) ?: erro("vetor inválido: ${args[0]}")
    val v = parseVetor(args[1]) ?: erro("vetor inválido: ${args[1]}")
    if (u.size != v.size) erro("vetores de tamanhos diferentes")
    println("<${formataVetor(u)}, ${formataVetor(v)}> = ${fmtBr(produtoInterno(u, v))}")
}

fun cmdGramSchmidt(args: List<String>) {
    if (args.isEmpty()) erro("uso: gram-schmidt <v1> [v2 ...]")
    val vetores = args.map { parseVetor(it) ?: erro("vetor inválido: $it") }
    val base = try {
        gramSchmidt(vetores)
    } catch (e: IllegalArgumentException) {
        erro(e.message ?: "vetores inválidos")
    }
    for (i in base.indices) println("e${i + 1} = ${formataVetor(base[i])}")
    println("base ortonormal: ${if (eOrtonormal(base)) "sim" else "não"}")
}

fun cmdOperador(args: List<String>) {
    if (args.isEmpty()) erro("uso: operador <matriz>, ex.: operador 2,1;1,2")
    val a = parseMatriz(args[0]) ?: erro("matriz inválida: ${args[0]}")
    if (linhas(a) != colunas(a)) erro("a matriz deve ser quadrada")
    println("A = ${formataMatriz(a)}")
    println("Aᵀ = ${formataMatriz(adjunto(a))}")
    println("‖A‖_F = ${fmtBr(normaFrobenius(a))}; ‖A‖ = ${fmtBr(normaOperador(a))}")
    val (lambdaMax, _) = metodoPotencias(a)
    println("λₘₐₓ = ${fmtBr(lambdaMax)} (método das potências)")
    if (eSimetrica(a)) {
        val (vals, q) = jacobi(a)
        println("espectro: ${vals.sortedDescending().joinToString("; ") { "λ = ${fmtBr(it)}" }}")
        val reconstruida = reconstruirEspectral(vals, q)
        println("Q·D·Qᵀ = A ${if (diferencaMaxima(a, reconstruida) < 1e-9) "OK" else "FALHOU"}")
    }
}

fun cmdAutovalor(args: List<String>) {
    if (args.isEmpty()) erro("uso: autovalor <matriz>, ex.: autovalor 2,1;1,2")
    val a = parseMatriz(args[0]) ?: erro("matriz inválida: ${args[0]}")
    if (linhas(a) != colunas(a)) erro("a matriz deve ser quadrada")
    val (lambda, vetor) = metodoPotencias(a)
    println("λₘₐₓ = ${fmtBr(lambda)}; autovetor ≈ ${formataVetor(vetor)}")
}

fun cmdServe(args: List<String>) {
    var porta = 3380
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--port" -> {
                if (i + 1 >= args.size) erro("--port precisa de um número")
                porta = args[i + 1].toIntOrNull() ?: erro("porta inválida: ${args[i + 1]}")
                i += 2
            }
            else -> erro("argumento desconhecido para serve: ${args[i]}")
        }
    }
    servir(porta)
}

fun main(args: Array<String>) {
    // Garante UTF-8 na saída mesmo com locale C/POSIX (o JVM usa o
    // charset padrão do sistema, que pode ser ASCII e corromperia os
    // símbolos matemáticos do demo).
    System.setOut(java.io.PrintStream(System.out, true, Charsets.UTF_8))
    System.setErr(java.io.PrintStream(System.err, true, Charsets.UTF_8))
    val lista = args.toList()
    if (lista.isEmpty()) { uso(); exitProcess(1) }
    when (lista[0]) {
        "--version" -> println(VERSAO)
        "demo" -> imprimirDemo()
        "norma" -> cmdNorma(lista.drop(1))
        "produto-interno" -> cmdProdutoInterno(lista.drop(1))
        "gram-schmidt" -> cmdGramSchmidt(lista.drop(1))
        "operador" -> cmdOperador(lista.drop(1))
        "autovalor" -> cmdAutovalor(lista.drop(1))
        "serve" -> cmdServe(lista.drop(1))
        "gerar-svg" -> print(graficoSvgTexto())
        else -> {
            System.err.println("Erro: comando desconhecido: ${lista[0]}.")
            uso()
            exitProcess(1)
        }
    }
}
