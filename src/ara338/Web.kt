// Web.kt — despachante HTTP puro + servidor com com.sun.net.httpserver.
// ARA 338 — Análise Funcional, por allyxzs.
// O despachante `responder` é puro e testável sem socket: recebe o
// método e o caminho (com query) e devolve (status, tipo, corpo).
// O servidor escuta apenas em 127.0.0.1.
package ara338

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLDecoder

/** Resposta do despachante: status, content-type e corpo. */
data class Resposta(val status: Int, val tipo: String, val corpo: String)

fun decodificarUrl(s: String): String =
    URLDecoder.decode(s.replace("+", "%20"), "UTF-8")

fun parseQuery(q: String?): Map<String, String> {
    if (q.isNullOrEmpty()) return emptyMap()
    val out = LinkedHashMap<String, String>()
    for (par in q.split("&")) {
        val partes = par.split("=", limit = 2)
        val chave = decodificarUrl(partes[0])
        val valor = if (partes.size > 1) decodificarUrl(partes[1]) else ""
        out[chave] = valor
    }
    return out
}

/** "1,2,3" -> doubleArrayOf(1, 2, 3); null se inválido. */
fun parseVetor(s: String?): Vetor? {
    if (s.isNullOrBlank()) return null
    return try {
        s.split(",").map { it.trim().toDouble() }.toDoubleArray()
    } catch (e: NumberFormatException) {
        null
    }
}

/** "2,1;1,2" -> matriz 2x2; null se inválido. */
fun parseMatriz(s: String?): Matriz? {
    if (s.isNullOrBlank()) return null
    return try {
        val linhas = s.split(";").map { linha ->
            linha.split(",").map { it.trim().toDouble() }.toDoubleArray()
        }
        val n = linhas.first().size
        if (linhas.any { it.size != n }) return null
        linhas.toTypedArray()
    } catch (e: NumberFormatException) {
        null
    }
}

fun paginaInicial(): String = """
    <!DOCTYPE html>
    <html lang="pt-BR">
    <head>
    <meta charset="utf-8">
    <title>ARA 338 — Análise Funcional</title>
    </head>
    <body>
    <h1>ARA 338 — Análise Funcional</h1>
    <p><em>“O infinito, um vetor de cada vez.”</em> — agente de análise funcional em Kotlin, por allyxzs.</p>
    <img src="/api/grafico.svg" alt="Série de Fourier" width="640" height="400">
    <h2>API</h2>
    <ul>
    <li><a href="/api/norma?tipo=l2&amp;v=1,2,3,4">/api/norma?tipo=l2&amp;v=1,2,3,4</a> — normas de um vetor (l1, l2, inf)</li>
    <li><a href="/api/gram-schmidt?v1=1,1,0&amp;v2=1,0,1&amp;v3=0,1,1">/api/gram-schmidt?v1=1,1,0&amp;v2=1,0,1&amp;v3=0,1,1</a> — base ortonormal</li>
    <li><a href="/api/operador?a=2,1;1,2">/api/operador?a=2,1;1,2</a> — norma, adjunto e autovalores</li>
    <li><a href="/api/grafico.svg">/api/grafico.svg</a> — série de Fourier em SVG</li>
    </ul>
    </body>
    </html>
    """.trimIndent()

fun responder(metodo: String, caminhoRaw: String): Resposta {
    if (metodo != "GET") {
        return Resposta(405, "application/json; charset=utf-8",
            jsonErro("método não permitido: use GET"))
    }
    val partes = caminhoRaw.split("?", limit = 2)
    val caminho = partes[0]
    val query = parseQuery(if (partes.size > 1) partes[1] else null)
    return when (caminho) {
        "/" -> Resposta(200, "text/html; charset=utf-8", paginaInicial())
        "/api/norma" -> {
            val tipo = query["tipo"]
            val v = parseVetor(query["v"])
            when {
                tipo == null -> Resposta(400, "application/json; charset=utf-8",
                    jsonErro("parâmetro 'tipo' obrigatório (l1, l2 ou inf)"))
                v == null -> Resposta(400, "application/json; charset=utf-8",
                    jsonErro("parâmetro 'v' obrigatório, ex.: v=1,2,3,4"))
                tipo !in listOf("l1", "l2", "inf") -> Resposta(400, "application/json; charset=utf-8",
                    jsonErro("tipo desconhecido: $tipo (use l1, l2 ou inf)"))
                else -> {
                    val n = when (tipo) {
                        "l1" -> normaL1(v)
                        "l2" -> normaL2(v)
                        else -> normaInf(v)
                    }
                    Resposta(200, "application/json; charset=utf-8",
                        jsonOk(Pair("tipo", jsonString(tipo)),
                            Pair("vetor", formataVetorJson(v)),
                            Pair("norma", jsonNum(n))))
                }
            }
        }
        "/api/gram-schmidt" -> {
            val chaves = query.keys.filter { it.matches(Regex("v\\d+")) }.sorted()
            if (chaves.isEmpty()) {
                Resposta(400, "application/json; charset=utf-8",
                    jsonErro("parâmetros 'v1', 'v2', ... obrigatórios, ex.: v1=1,1,0&v2=1,0,1"))
            } else {
                val vetores = chaves.map { parseVetor(query[it]) }
                if (vetores.any { it == null }) {
                    Resposta(400, "application/json; charset=utf-8",
                        jsonErro("vetor inválido: use números separados por vírgula"))
                } else {
                    try {
                        val base = gramSchmidt(vetores.filterNotNull())
                        val baseJson = "[" + base.joinToString(", ") { formataVetorJson(it) } + "]"
                        Resposta(200, "application/json; charset=utf-8",
                            jsonOk(Pair("ortonormal", jsonBool(eOrtonormal(base))),
                                Pair("base", baseJson)))
                    } catch (e: IllegalArgumentException) {
                        Resposta(400, "application/json; charset=utf-8",
                            jsonErro(e.message ?: "vetores inválidos"))
                    }
                }
            }
        }
        "/api/operador" -> {
            val a = parseMatriz(query["a"])
            when {
                a == null -> Resposta(400, "application/json; charset=utf-8",
                    jsonErro("parâmetro 'a' obrigatório, ex.: a=2,1;1,2"))
                linhas(a) != colunas(a) -> Resposta(400, "application/json; charset=utf-8",
                    jsonErro("a matriz deve ser quadrada"))
                else -> {
                    val (lambdaMax, _) = metodoPotencias(a)
                    val autovalores = if (eSimetrica(a)) {
                        val (vals, _) = jacobi(a)
                        "[" + vals.sortedDescending().joinToString(", ") { fmt(it) } + "]"
                    } else "null"
                    Resposta(200, "application/json; charset=utf-8",
                        jsonOk(Pair("matriz", formataMatrizJson(a)),
                            Pair("adjunta", formataMatrizJson(adjunto(a))),
                            Pair("norma_frobenius", jsonNum(normaFrobenius(a))),
                            Pair("norma_operador", jsonNum(normaOperador(a))),
                            Pair("autovalor_dominante", jsonNum(lambdaMax)),
                            Pair("autovalores", autovalores)))
                }
            }
        }
        "/api/grafico.svg" ->
            Resposta(200, "image/svg+xml; charset=utf-8", graficoSvgTexto())
        else -> Resposta(404, "application/json; charset=utf-8",
            jsonErro("rota desconhecida"))
    }
}

/** Sobe o servidor web em 127.0.0.1:porta (bloqueia o terminal). */
fun servir(porta: Int) {
    val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", porta), 0)
    servidor.createContext("/") { troca ->
        val resp = responder(troca.requestMethod, troca.requestURI.rawPath +
            (troca.requestURI.rawQuery?.let { "?$it" } ?: ""))
        val bytes = resp.corpo.toByteArray(Charsets.UTF_8)
        troca.responseHeaders.set("Content-Type", resp.tipo)
        troca.sendResponseHeaders(resp.status, bytes.size.toLong())
        troca.responseBody.use { it.write(bytes) }
    }
    servidor.executor = null
    servidor.start()
    println("ARA 338 servindo em http://127.0.0.1:$porta/ (Ctrl+C para parar)")
    // Mantém o processo vivo até Ctrl+C.
    Object().apply { synchronized(this) { wait() } }
}
