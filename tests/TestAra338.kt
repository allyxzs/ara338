// TestAra338.kt — harness próprio de testes do ARA 338 (sem JUnit).
// Roda as asserções e sai com código 1 se alguma falhar.
// Uso: make test
package ara338

import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

var passaram = 0
var falharam = 0
val falhas = mutableListOf<String>()

fun check(nome: String, cond: Boolean) {
    if (cond) passaram++ else { falharam++; falhas.add(nome) }
}

fun aprox(a: Double, b: Double, tol: Double = 1e-9): Boolean = abs(a - b) <= tol

fun aproxVetor(a: Vetor, b: Vetor, tol: Double = 1e-9): Boolean {
    if (a.size != b.size) return false
    return a.indices.all { aprox(a[it], b[it], tol) }
}

fun main() {
    // ---------- Normas ----------
    val v1234 = doubleArrayOf(1.0, 2.0, 3.0, 4.0)
    check("L1 (1,2,3,4) = 10", aprox(normaL1(v1234), 10.0))
    check("L2 (1,2,3,4) = √30", aprox(normaL2(v1234), sqrt(30.0)))
    check("Linf (1,2,3,4) = 4", aprox(normaInf(v1234), 4.0))
    check("norma l1 via norma()", aprox(norma(v1234, 1), 10.0))
    check("norma l2 via norma()", aprox(norma(v1234, 2), sqrt(30.0)))
    check("norma inf via norma()", aprox(norma(v1234, 0), 4.0))
    check("norma do zero é 0", aprox(normaL2(doubleArrayOf(0.0, 0.0)), 0.0))
    check("norma de (-3,4) = 5", aprox(normaL2(doubleArrayOf(-3.0, 4.0)), 5.0))
    check("L1 com negativos", aprox(normaL1(doubleArrayOf(-1.0, 2.0, -3.0)), 6.0))
    check("Linf com negativos", aprox(normaInf(doubleArrayOf(-1.0, 2.0, -3.0)), 3.0))
    check("homogeneidade ‖2v‖ = 2‖v‖", aprox(normaL2(escalar(2.0, v1234)), 2.0 * normaL2(v1234)))
    check("desigualdade triangular", normaL2(soma(v1234, doubleArrayOf(1.0, 0.0, 0.0, 0.0))) <= normaL2(v1234) + 1.0 + 1e-12)
    check("norma p inválido lança exceção", try { norma(v1234, 3); false } catch (e: IllegalArgumentException) { true })

    // ---------- Produto interno ----------
    val u2010 = doubleArrayOf(2.0, 0.0, 1.0, 0.0)
    check("<u,v> = 5", aprox(produtoInterno(u2010, v1234), 5.0))
    check("simetria <u,v> = <v,u>", aprox(produtoInterno(u2010, v1234), produtoInterno(v1234, u2010)))
    check("<v,v> = ‖v‖²", aprox(produtoInterno(v1234, v1234), normaL2(v1234) * normaL2(v1234)))
    check("linearidade <2u,v> = 2<u,v>", aprox(produtoInterno(escalar(2.0, u2010), v1234), 2.0 * produtoInterno(u2010, v1234)))
    check("ortogonalidade (1,0)·(0,1)", saoOrtogonais(doubleArrayOf(1.0, 0.0), doubleArrayOf(0.0, 1.0)))
    check("não-ortogonal (1,1)·(1,0)", !saoOrtogonais(doubleArrayOf(1.0, 1.0), doubleArrayOf(1.0, 0.0)))
    check("distância (0,0)-(3,4) = 5", aprox(distancia(doubleArrayOf(0.0, 0.0), doubleArrayOf(3.0, 4.0)), 5.0))
    check("normalizar (3,4) = (0.6,0.8)", aproxVetor(normalizar(doubleArrayOf(3.0, 4.0)), doubleArrayOf(0.6, 0.8)))
    check("normalizar zero lança exceção", try { normalizar(doubleArrayOf(0.0, 0.0)); false } catch (e: IllegalArgumentException) { true })
    check("produto interno tamanhos diferentes lança exceção", try { produtoInterno(doubleArrayOf(1.0), doubleArrayOf(1.0, 2.0)); false } catch (e: IllegalArgumentException) { true })

    // ---------- Cauchy-Schwarz e Minkowski ----------
    val (csE, csD) = cauchySchwarz(u2010, v1234)
    check("Cauchy-Schwarz: 5 ≤ 12,247449", aprox(csE, 5.0) && aprox(csD, sqrt(5.0) * sqrt(30.0), 1e-6) && csE <= csD)
    val (mkE, mkD) = minkowski(u2010, v1234)
    check("Minkowski: ‖u+v‖ ≤ ‖u‖+‖v‖", mkE <= mkD + 1e-12)
    check("Minkowski valor ‖u+v‖ = √45", aprox(mkE, sqrt(45.0)))
    val (csE2, csD2) = cauchySchwarz(doubleArrayOf(1.0, 1.0), doubleArrayOf(1.0, -1.0))
    check("Cauchy-Schwarz com ortogonais: 0 ≤ 2", aprox(csE2, 0.0) && aprox(csD2, 2.0))

    // ---------- Gram-Schmidt ----------
    val gsIn = listOf(
        doubleArrayOf(1.0, 1.0, 0.0),
        doubleArrayOf(1.0, 0.0, 1.0),
        doubleArrayOf(0.0, 1.0, 1.0)
    )
    val base = gramSchmidt(gsIn)
    check("Gram-Schmidt devolve 3 vetores", base.size == 3)
    check("e1 = (1,1,0)/√2", aproxVetor(base[0], doubleArrayOf(1.0 / sqrt(2.0), 1.0 / sqrt(2.0), 0.0)))
    check("e2 = (1,-1,2)/√6", aproxVetor(base[1], doubleArrayOf(1.0 / sqrt(6.0), -1.0 / sqrt(6.0), 2.0 / sqrt(6.0))))
    check("e3 = (-1,1,1)/√3", aproxVetor(base[2], doubleArrayOf(-1.0 / sqrt(3.0), 1.0 / sqrt(3.0), 1.0 / sqrt(3.0))))
    check("base é ortonormal", eOrtonormal(base))
    check("<e1,e2> ≈ 0", aprox(produtoInterno(base[0], base[1]), 0.0))
    check("<e1,e3> ≈ 0", aprox(produtoInterno(base[0], base[2]), 0.0))
    check("<e2,e3> ≈ 0", aprox(produtoInterno(base[1], base[2]), 0.0))
    check("‖e1‖ = 1", aprox(normaL2(base[0]), 1.0))
    check("‖e2‖ = 1", aprox(normaL2(base[1]), 1.0))
    check("‖e3‖ = 1", aprox(normaL2(base[2]), 1.0))
    val coef = coeficientesFourier(doubleArrayOf(1.0, 2.0, 3.0), base)
    val rec = reconstruir(coef, base)
    check("reconstrução de (1,2,3) pela base", aproxVetor(rec, doubleArrayOf(1.0, 2.0, 3.0), 1e-8))
    check("projeção de (1,0,0) sobre (1,1,0)", aproxVetor(projecao(doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(1.0, 1.0, 0.0)), doubleArrayOf(0.5, 0.5, 0.0)))
    check("Gram-Schmidt com dependentes lança exceção", try { gramSchmidt(listOf(doubleArrayOf(1.0, 0.0), doubleArrayOf(2.0, 0.0))); false } catch (e: IllegalArgumentException) { true })
    check("Gram-Schmidt com 1 vetor normaliza", aproxVetor(gramSchmidt(listOf(doubleArrayOf(3.0, 4.0))).first(), doubleArrayOf(0.6, 0.8)))
    val (bSoma, bNorma) = bessel(doubleArrayOf(1.0, 2.0, 3.0), base.subList(0, 2))
    check("Bessel: soma ≤ ‖x‖²", bSoma <= bNorma + 1e-9)
    check("Bessel: soma = 8,666667", aprox(bSoma, 8.666666666666666, 1e-6))
    check("Bessel completa = Parseval: soma = ‖x‖²", aprox(bessel(doubleArrayOf(1.0, 2.0, 3.0), base).first, 14.0, 1e-8))

    // ---------- Funções em C[0,1] ----------
    val f = amostrar({ x -> x }, 101)
    check("amostrar f(x)=x tem 101 pontos", f.size == 101)
    check("‖x‖₁ ≈ 0,5", aprox(normaL1Funcao(f), 0.5, 1e-2))
    check("‖x‖₂ ≈ 1/√3", aprox(normaL2Funcao(f), 1.0 / sqrt(3.0), 1e-2))
    check("‖x‖∞ = 1", aprox(normaSupFuncao(f), 1.0))
    check("<x, x> ≈ 1/3", aprox(produtoInternoFuncao(f, f), 1.0 / 3.0, 1e-2))
    val g = amostrar({ x -> x * x }, 101)
    check("<x, x²> ≈ 1/4", aprox(produtoInternoFuncao(f, g), 0.25, 1e-2))

    // ---------- Fourier e Parseval ----------
    check("b1 = 2", aprox(fourierBn(1), 2.0))
    check("b2 = -1", aprox(fourierBn(2), -1.0))
    check("b3 = 2/3", aprox(fourierBn(3), 2.0 / 3.0))
    check("b4 = -1/2", aprox(fourierBn(4), -0.5))
    check("b5 = 2/5", aprox(fourierBn(5), 0.4))
    check("S10(0) = 0", aprox(somaParcialFourier(0.0, 10), 0.0))
    check("S10(π/2) ≈ π/2 (erro < 0,2)", abs(somaParcialFourier(PI / 2, 10) - PI / 2) < 0.2)
    check("S100(π/2) ≈ π/2 (erro < 0,05)", abs(somaParcialFourier(PI / 2, 100) - PI / 2) < 0.05)
    check("Parseval exato = 2π²/3", aprox(parsevalExato(), 2.0 * PI * PI / 3.0))
    check("Parseval parcial (1000) perto do exato", abs(parsevalSomaParcial(1000) - parsevalExato()) < 0.005)
    check("Parseval parcial cresce com N", parsevalSomaParcial(100) < parsevalSomaParcial(1000))

    // ---------- Ponto fixo de Banach ----------
    val (fixo, _) = pontoFixoBanach({ x -> x / 2.0 + 1.0 }, 0.0, 20)
    check("Banach: x20 ≈ 2", aprox(fixo, 2.0, 1e-5))
    check("Banach: x20 = 2 - 2^-19", aprox(fixo, 2.0 - Math.pow(2.0, -19.0), 1e-9))
    val (fixo2, _) = pontoFixoBanach({ x -> x / 3.0 + 2.0 }, 100.0, 30)
    check("Banach: T(x)=x/3+2 -> 3", aprox(fixo2, 3.0, 1e-6))

    // ---------- Operadores ----------
    val a = arrayOf(doubleArrayOf(2.0, 1.0), doubleArrayOf(1.0, 2.0))
    check("A é simétrica", eSimetrica(a))
    check("adjunto de A = A", diferencaMaxima(adjunto(a), a) < 1e-12)
    check("‖A‖_F = √10", aprox(normaFrobenius(a), sqrt(10.0)))
    check("‖A‖ = 3", aprox(normaOperador(a), 3.0, 1e-6))
    val (lam, vec) = metodoPotencias(a)
    check("potências: λₘₐₓ = 3", aprox(lam, 3.0, 1e-9))
    check("potências: autovetor ≈ (1,1)/√2", aprox(abs(produtoInterno(vec, doubleArrayOf(1.0 / sqrt(2.0), 1.0 / sqrt(2.0)))), 1.0, 1e-9))
    val (vals, q) = jacobi(a)
    val ordenados = vals.sortedDescending()
    check("Jacobi: λ1 = 3", aprox(ordenados[0], 3.0, 1e-9))
    check("Jacobi: λ2 = 1", aprox(ordenados[1], 1.0, 1e-9))
    check("Jacobi: traço = 4", aprox(vals.sum(), 4.0, 1e-9))
    check("Jacobi: determinante = 3", aprox(vals[0] * vals[1], 3.0, 1e-9))
    check("espectral: Q·D·Qᵀ = A", diferencaMaxima(reconstruirEspectral(vals, q), a) < 1e-9)
    check("Q é ortogonal: QᵀQ = I", diferencaMaxima(multiplicar(adjunto(q), q), identidade(2)) < 1e-9)
    val b = arrayOf(doubleArrayOf(3.0, 0.0), doubleArrayOf(0.0, 4.0))
    check("‖diag(3,4)‖ = 4", aprox(normaOperador(b), 4.0, 1e-6))
    check("‖diag(3,4)‖_F = 5", aprox(normaFrobenius(b), 5.0))
    val (lamB, _) = metodoPotencias(b)
    check("potências diag(3,4): λ = 4", aprox(lamB, 4.0, 1e-9))
    check("A·I = A", diferencaMaxima(multiplicar(a, identidade(2)), a) < 1e-12)
    check("aplicar A em (1,0) = (2,1)", aproxVetor(aplicar(a, doubleArrayOf(1.0, 0.0)), doubleArrayOf(2.0, 1.0)))
    check("matriz não simétrica detectada", !eSimetrica(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))))
    check("Jacobi em não simétrica lança exceção", try { jacobi(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))); false } catch (e: IllegalArgumentException) { true })

    // ---------- JSON ----------
    check("jsonEscape aspas", jsonEscape("a\"b") == "a\\\"b")
    check("jsonEscape barra", jsonEscape("a\\b") == "a\\\\b")
    check("jsonEscape newline", jsonEscape("a\nb") == "a\\nb")
    check("jsonEscape tab", jsonEscape("a\tb") == "a\\tb")
    check("jsonNum usa ponto", jsonNum(5.477225575051661) == "5.477226")
    check("jsonObj monta objeto", jsonObj(listOf(Pair("ok", "true"), Pair("n", "3"))) == "{\"ok\": true, \"n\": 3}")

    // ---------- Formatação ----------
    check("fmtBr usa vírgula", fmtBr(5.477225575051661) == "5,477226")
    check("fmt usa ponto", fmt(5.477225575051661) == "5.477226")

    // ---------- SVG ----------
    val svg1 = graficoSvgTexto()
    val svg2 = graficoSvgTexto()
    check("SVG determinístico", svg1 == svg2)
    check("SVG começa com <?xml", svg1.startsWith("<?xml"))
    check("SVG termina com quebra de linha", svg1.endsWith("</svg>\n"))
    check("SVG contém polilinhas", svg1.contains("<polyline") && svg1.contains("S₁₀(x)"))
    check("SVG tem viewBox 640x400", svg1.contains("viewBox=\"0 0 640 400\""))
    val arquivoSvg = File("assets/grafico.svg")
    check("assets/grafico.svg existe", arquivoSvg.exists())
    check("assets/grafico.svg é igual à saída do gerador", arquivoSvg.exists() && arquivoSvg.readText(Charsets.UTF_8) == svg1)
    val arquivoLogo = File("assets/logo.svg")
    check("assets/logo.svg existe", arquivoLogo.exists())

    // ---------- Web (despachante puro) ----------
    val rNorma = responder("GET", "/api/norma?tipo=l2&v=1,2,3,4")
    check("GET /api/norma -> 200", rNorma.status == 200)
    check("/api/norma contém 5.477226", rNorma.corpo.contains("5.477226"))
    check("/api/norma sem tipo -> 400", responder("GET", "/api/norma?v=1,2").status == 400)
    check("/api/norma sem v -> 400", responder("GET", "/api/norma?tipo=l2").status == 400)
    check("/api/norma tipo inválido -> 400", responder("GET", "/api/norma?tipo=l9&v=1,2").status == 400)
    check("/api/norma v inválido -> 400", responder("GET", "/api/norma?tipo=l2&v=a,b").status == 400)
    check("GET / -> 200 com título", responder("GET", "/").let { it.status == 200 && it.corpo.contains("ARA 338") })
    val rGs = responder("GET", "/api/gram-schmidt?v1=1,1,0&v2=1,0,1&v3=0,1,1")
    check("GET /api/gram-schmidt -> 200", rGs.status == 200)
    check("/api/gram-schmidt ortonormal true", rGs.corpo.contains("\"ortonormal\": true"))
    check("/api/gram-schmidt sem params -> 400", responder("GET", "/api/gram-schmidt").status == 400)
    check("/api/gram-schmidt dependentes -> 400", responder("GET", "/api/gram-schmidt?v1=1,0&v2=2,0").status == 400)
    val rOp = responder("GET", "/api/operador?a=2,1;1,2")
    check("GET /api/operador -> 200", rOp.status == 200)
    check("/api/operador norma_operador 3", rOp.corpo.contains("\"norma_operador\": 3.000000"))
    check("/api/operador autovalores 3 e 1", rOp.corpo.contains("3.000000") && rOp.corpo.contains("1.000000"))
    check("/api/operador sem a -> 400", responder("GET", "/api/operador").status == 400)
    check("/api/operador não quadrada -> 400", responder("GET", "/api/operador?a=1,2,3;4,5,6").status == 400)
    check("GET /api/grafico.svg -> 200", responder("GET", "/api/grafico.svg").let { it.status == 200 && it.corpo == svg1 })
    check("rota desconhecida -> 404", responder("GET", "/nada").status == 404)
    check("POST -> 405", responder("POST", "/api/norma?tipo=l2&v=1,2").status == 405)
    check("POST / -> 405", responder("POST", "/").status == 405)

    // ---------- Parsing ----------
    check("parseVetor ok", parseVetor("1,2,3")?.contentEquals(doubleArrayOf(1.0, 2.0, 3.0)) == true)
    check("parseVetor inválido -> null", parseVetor("a,b") == null)
    check("parseVetor vazio -> null", parseVetor("") == null)
    check("parseMatriz ok", parseMatriz("2,1;1,2")?.let { diferencaMaxima(it, a) < 1e-12 } == true)
    check("parseMatriz irregular -> null", parseMatriz("1,2;3") == null)

    // ---------- Resumo ----------
    println("$passaram testes passaram")
    if (falharam > 0) {
        println("$falharam testes FALHARAM:")
        falhas.forEach { println("  - $it") }
        kotlin.system.exitProcess(1)
    }
}
