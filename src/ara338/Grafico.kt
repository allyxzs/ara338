// Grafico.kt — gráfico SVG construído à mão (sem biblioteca gráfica).
// ARA 338 — Análise Funcional, por allyxzs.
// O gráfico mostra f(x) = x em [−π, π] (tracejada) e a soma parcial
// S₁₀ da sua série de Fourier (azul), com o fenômeno de Gibbs visível
// perto das bordas. Tudo é aritmética + StringBuilder: a saída é
// idêntica em qualquer versão do JDK/Kotlin. Termina com quebra de
// linha (convenção POSIX): o editor web do GitHub sempre salva assim.
package ara338

import kotlin.math.PI

/** Texto do SVG do gráfico, determinístico, terminado em "\n". */
fun graficoSvgTexto(): String {
    val largura = 640.0
    val altura = 400.0
    val esq = 60.0
    val dir = 20.0
    val topo = 40.0
    val base = 40.0
    val plotL = largura - esq - dir
    val plotA = altura - topo - base
    val nPontos = 200
    val sb = StringBuilder()
    fun xTela(x: Double): Double = esq + (x + PI) / (2.0 * PI) * plotL
    fun yTela(y: Double): Double = topo + (1.0 - (y + PI) / (2.0 * PI)) * plotA
    fun f2(x: Double): String = String.format(java.util.Locale.US, "%.2f", x)

    sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
    sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"640\" height=\"400\" viewBox=\"0 0 640 400\">\n")
    sb.append("<rect width=\"640\" height=\"400\" fill=\"#ffffff\"/>\n")
    sb.append("<text x=\"320\" y=\"28\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"18\" text-anchor=\"middle\" fill=\"#1a5276\">Série de Fourier de f(x) = x — soma parcial S₁₀</text>\n")
    // Eixos.
    sb.append("<line x1=\"${f2(esq)}\" y1=\"${f2(topo + plotA / 2)}\" x2=\"${f2(esq + plotL)}\" y2=\"${f2(topo + plotA / 2)}\" stroke=\"#888888\" stroke-width=\"1\"/>\n")
    sb.append("<line x1=\"${f2(esq + plotL / 2)}\" y1=\"${f2(topo)}\" x2=\"${f2(esq + plotL / 2)}\" y2=\"${f2(topo + plotA)}\" stroke=\"#888888\" stroke-width=\"1\"/>\n")
    // f(x) = x, tracejada.
    sb.append("<polyline fill=\"none\" stroke=\"#27ae60\" stroke-width=\"1.5\" stroke-dasharray=\"6,4\" points=\"")
    for (i in 0 until nPontos) {
        val x = -PI + 2.0 * PI * i / (nPontos - 1)
        sb.append("${f2(xTela(x))},${f2(yTela(x))} ")
    }
    sb.append("\"/>\n")
    // S₁₀(x), azul.
    sb.append("<polyline fill=\"none\" stroke=\"#1a5276\" stroke-width=\"2\" points=\"")
    for (i in 0 until nPontos) {
        val x = -PI + 2.0 * PI * i / (nPontos - 1)
        sb.append("${f2(xTela(x))},${f2(yTela(somaParcialFourier(x, 10)))} ")
    }
    sb.append("\"/>\n")
    // Rótulos dos eixos.
    sb.append("<text x=\"${f2(esq + 4)}\" y=\"${f2(topo + plotA + 24)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#555555\">−π</text>\n")
    sb.append("<text x=\"${f2(esq + plotL - 12)}\" y=\"${f2(topo + plotA + 24)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#555555\">π</text>\n")
    sb.append("<text x=\"${f2(esq + plotL / 2 - 4)}\" y=\"${f2(topo + plotA + 24)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#555555\">0</text>\n")
    sb.append("<text x=\"${f2(esq + plotL + 8)}\" y=\"${f2(topo + 6)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#555555\">π</text>\n")
    sb.append("<text x=\"${f2(esq + plotL + 8)}\" y=\"${f2(topo + plotA)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#555555\">−π</text>\n")
    // Legenda.
    sb.append("<line x1=\"${f2(esq + 10)}\" y1=\"${f2(topo + 16)}\" x2=\"${f2(esq + 40)}\" y2=\"${f2(topo + 16)}\" stroke=\"#1a5276\" stroke-width=\"2\"/>\n")
    sb.append("<text x=\"${f2(esq + 48)}\" y=\"${f2(topo + 21)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#1a5276\">S₁₀(x)</text>\n")
    sb.append("<line x1=\"${f2(esq + 10)}\" y1=\"${f2(topo + 38)}\" x2=\"${f2(esq + 40)}\" y2=\"${f2(topo + 38)}\" stroke=\"#27ae60\" stroke-width=\"1.5\" stroke-dasharray=\"6,4\"/>\n")
    sb.append("<text x=\"${f2(esq + 48)}\" y=\"${f2(topo + 43)}\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" fill=\"#27ae60\">f(x) = x</text>\n")
    sb.append("<text x=\"320\" y=\"388\" font-family=\"DejaVu Sans, sans-serif\" font-size=\"13\" text-anchor=\"middle\" fill=\"#555555\">ARA 338 — Análise Funcional: bₙ = 2·(−1)ⁿ⁺¹/n, Parseval Σ bₙ² = 2π²/3</text>\n")
    sb.append("</svg>\n")
    return sb.toString()
}
