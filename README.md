# ARA 338 — Análise Funcional

![ARA 338](assets/logo.svg)

> **“O infinito, um vetor de cada vez.”**

Agente de **análise funcional** em **Kotlin**, por [allyxzs](https://github.com/allyxzs).
Espaços normados, produto interno, Gram-Schmidt, séries de Fourier,
operadores lineares e o teorema espectral — tudo em Kotlin puro, com
só a stdlib e o JDK, sem nenhuma dependência externa.

![Demo](assets/demo.gif)

![Print](assets/print.png)

## O que é análise funcional?

A análise funcional estuda os espaços de funções como se fossem
vetores: um espaço vetorial com uma **norma** (um jeito de medir o
tamanho) e, quando há um **produto interno**, uma noção de ângulo e
ortogonalidade. Com isso, ideias da geometria — projeção, base
ortonormal, decomposição — passam a valer para funções, séries e
operadores.

Este agente trabalha com cinco ideias:

1. **Espaços normados** — sequências em ℓ² e funções em C[0,1]
   discretizado, com as normas ‖·‖₁, ‖·‖₂ e ‖·‖∞.
2. **Produto interno e ortogonalidade** — ângulo entre vetores,
   projeção ortogonal, Gram-Schmidt e bases ortonormais.
3. **Séries de Fourier** — a base trigonométrica de L², a desigualdade
   de Bessel e a identidade de Parseval.
4. **Operadores lineares** — norma de operador, adjunto, o método das
   potências para o autovalor dominante e o teorema espectral para
   matrizes simétricas.
5. **Teoremas** — Cauchy-Schwarz, Minkowski e o ponto fixo de Banach
   para contrações.

## Instalação

Pré-requisitos: **JDK 17** e **Kotlin 2.1.0** (só a distribuição base),
e **Python 3 com PIL** (só para regenerar os GIFs).

```bash
sudo apt install openjdk-17-jdk
curl -sL https://github.com/JetBrains/kotlin/releases/download/v2.1.0/kotlin-compiler-2.1.0.zip -o /tmp/kotlin.zip
unzip -q /tmp/kotlin.zip -d $HOME
git clone https://github.com/allyxzs/ara338.git
cd ara338
make build
```

## Uso

```bash
./bin/ara338 --version
./bin/ara338 demo
```

### CLI

| Comando | O que faz |
|---|---|
| `demo` | Mostra a demonstração do ARA 338 |
| `--version` | Mostra a versão (`ARA 338 1.0.0`) |
| `norma <l1\|l2\|inf> <v>` | Norma de um vetor, ex.: `norma l2 1,2,3,4` |
| `produto-interno <u> <v>` | Produto interno `<u, v>` |
| `gram-schmidt <v1> [v2 ...]` | Base ortonormal de Gram-Schmidt |
| `operador <matriz>` | Norma, adjunto e espectro, ex.: `operador 2,1;1,2` |
| `autovalor <matriz>` | Autovalor dominante (método das potências) |
| `serve [--port 3380]` | Sobe o servidor web local |

### Exemplos

```bash
./bin/ara338 norma l2 1,2,3,4
./bin/ara338 produto-interno 2,0,1,0 1,2,3,4
./bin/ara338 gram-schmidt 1,1,0 1,0,1 0,1,1
./bin/ara338 operador 2,1;1,2
./bin/ara338 autovalor 2,1;1,2
./bin/ara338 serve --port 3380
```

## Demonstração

```
ARA 338 — Análise Funcional
O infinito, um vetor de cada vez.
== Espaços e normas ==
v = (1, 2, 3, 4): ‖v‖₁ = 10,000000; ‖v‖₂ = 5,477226; ‖v‖∞ = 4,000000
<u, v> = 5,000000; Cauchy-Schwarz: 5,000000 ≤ 12,247449 OK
Minkowski: ‖u + v‖₂ = 6,708204 ≤ ‖u‖₂ + ‖v‖₂ = 7,713294 OK
== Gram-Schmidt ==
e1 = (0,707107; 0,707107; 0,000000)
e2 = (0,408248; -0,408248; 0,816497)
e3 = (-0,577350; 0,577350; 0,577350)
base ortonormal: sim; <e₁, e₂> = 0,000000
== Fourier e Parseval ==
b₁ = 2,000000; b₂ = -1,000000; b₃ = 0,666667; b₄ = -0,500000
Σ bₙ² (n=1..1000) = 6,575738; 2π²/3 = 6,579736; erro = 0,003998
Bessel (x=(1, 2, 3), e₁, e₂): 8,666667 ≤ ‖x‖² = 14,000000 OK
== Operadores ==
A = [[2,000000; 1,000000], [1,000000; 2,000000]]; Aᵀ = A (simétrica)
‖A‖_F = 3,162278; ‖A‖ = 3,000000; λₘₐₓ = 3,000000 (potências)
espectro: λ₁ = 3,000000; λ₂ = 1,000000; Q·D·Qᵀ = A OK
== Ponto fixo de Banach ==
T(x) = x/2 + 1, contração q = 0,500000; x₂₀ = 1,999998; ponto fixo 2,000000; iterações: 20
```

## A matemática, passo a passo

### 1. Normas: três jeitos de medir um vetor

Em ℝⁿ, a mesma lista de números pode ser medida de jeitos
diferentes — e cada norma conta uma história:

- **‖v‖₁ = Σ |vᵢ|** — a norma de Manhattan: soma dos módulos.
- **‖v‖₂ = √(Σ vᵢ²)** — a norma euclidiana: o comprimento usual.
- **‖v‖∞ = max |vᵢ|** — a norma do máximo: só o maior componente.

Para `v = (1, 2, 3, 4)`: ‖v‖₁ = 10, ‖v‖₂ = √30 ≈ 5,477226 e
‖v‖∞ = 4. Toda norma satisfaz a **desigualdade triangular**,
‖u + v‖ ≤ ‖u‖ + ‖v‖, e a **homogeneidade**, ‖a·v‖ = |a|·‖v‖.
Em C[0,1], as mesmas ideias valem para funções amostradas:
‖f‖₁ ≈ ∫|f|, ‖f‖₂ ≈ √(∫f²) e ‖f‖∞ = sup|f|.

### 2. Produto interno e Cauchy-Schwarz

O produto interno `<u, v> = Σ uᵢ·vᵢ` mede quanto dois vetores
apontam na mesma direção. Dele saem a norma (‖v‖₂ = √<v, v>) e o
ângulo (cos θ = <u, v> / ‖u‖‖v‖). A **desigualdade de
Cauchy-Schwarz** diz que |<u, v>| ≤ ‖u‖·‖v‖, com igualdade só quando
os vetores são paralelos. No demo: `<u, v> = 5` e
‖u‖·‖v‖ = √5 · √30 ≈ 12,247449. A **desigualdade de Minkowski** é a
triangular para a norma ‖·‖₂: ‖u + v‖₂ = √45 ≈ 6,708204 ≤
√5 + √30 ≈ 7,713294.

### 3. Gram-Schmidt: uma base ortonormal para qualquer subespaço

Dado um conjunto linearmente independente, o processo de
**Gram-Schmidt** subtrai de cada vetor a sua projeção sobre os
anteriores e normaliza o resto:

```
e₁ = v₁ / ‖v₁‖
e₂ = (v₂ − <v₂, e₁>·e₁) / ‖v₂ − <v₂, e₁>·e₁‖
e₃ = (v₃ − <v₃, e₁>·e₁ − <v₃, e₂>·e₂) / ‖…‖
```

Para `v₁ = (1,1,0)`, `v₂ = (1,0,1)`, `v₃ = (0,1,1)`, o agente obtém:

| Vetor | Valor |
|---|---|
| e₁ | (0,707107; 0,707107; 0,000000) |
| e₂ | (0,408248; −0,408248; 0,816497) |
| e₃ | (−0,577350; 0,577350; 0,577350) |

Numa base ortonormal, todo vetor se escreve como `x = Σ <x, eᵢ>·eᵢ`
— os coeficientes são os **coeficientes de Fourier** de x. Se a base
é incompleta, vale a **desigualdade de Bessel**:
Σ <x, eᵢ>² ≤ ‖x‖². No demo, com x = (1, 2, 3) e só e₁, e₂:
8,666667 ≤ 14. Com a base completa, a desigualdade vira igualdade:
é a **identidade de Parseval** em dimensão finita.

### 4. Séries de Fourier e Parseval

Em L²[−π, π], as funções seno e cosseno formam uma base ortogonal.
A função `f(x) = x` tem série só de senos, com coeficientes
`bₙ = 2·(−1)ⁿ⁺¹/n`: b₁ = 2, b₂ = −1, b₃ = 2/3, b₄ = −1/2. A soma
parcial S₁₀ já aproxima bem a reta no meio do intervalo — e oscila
perto das bordas: é o **fenômeno de Gibbs**, visível no gráfico
`assets/grafico.svg`.

A **identidade de Parseval** diz que a energia se conserva:

```
(1/π)·∫₋π^π x² dx = Σ bₙ² = 2π²/3 ≈ 6,579736
```

Com 1000 termos, o agente soma 6,575738 — erro de 0,003998, que é
exatamente a cauda `4·Σₙ₌₁₀₀₁^∞ 1/n²`.

### 5. Operadores: norma, adjunto e o teorema espectral

Um operador linear em dimensão finita é uma matriz. O **adjunto**
Aᵀ é a transposta (no caso real); A é **auto-adjunto** quando Aᵀ = A.
A **norma de operador** ‖A‖ é o maior fator de ampliação:
‖A‖ = √(λₘₐₓ(AᵀA)). Para `A = [[2,1],[1,2]]`: ‖A‖_F = √10 ≈
3,162278 e ‖A‖ = 3.

O **método das potências** estima o autovalor dominante iterando
`v ← A·v / ‖A·v‖`: para A, converge para λₘₐₓ = 3 com autovetor
(1, 1)/√2. O **teorema espectral** diz que toda matriz simétrica se
diagonaliza por uma base ortonormal de autovetores: `A = Q·D·Qᵀ`.
O agente calcula a decomposição pelo **método de Jacobi** (rotações
que zeram os elementos fora da diagonal) e confere que
`Q·D·Qᵀ = A` com erro menor que 10⁻⁹. O espectro de A é {3, 1}:
traço 4, determinante 3.

### 6. Ponto fixo de Banach

Se `T` é uma **contração** — `d(Tx, Ty) ≤ q·d(x, y)` com q < 1 —,
então T tem um único ponto fixo, e iterar `xₖ₊₁ = T(xₖ)` converge
para ele a partir de qualquer ponto inicial. Para
`T(x) = x/2 + 1` (q = 1/2), o ponto fixo é x = 2: partindo de 0,
após 20 iterações o agente chega a 1,999998 — o erro é
`2⁻¹⁹ ≈ 0,000002`, exatamente o previsto pela teoria.

## API web

Suba o servidor e acesse `http://127.0.0.1:3380/`:

```bash
./bin/ara338 serve --port 3380
```

| Rota | O que devolve |
|---|---|
| `GET /` | Página inicial com o gráfico de Fourier |
| `GET /api/norma?tipo=l2&v=1,2,3,4` | Norma de um vetor (`l1`, `l2`, `inf`) |
| `GET /api/gram-schmidt?v1=1,1,0&v2=1,0,1&v3=0,1,1` | Base ortonormal de Gram-Schmidt |
| `GET /api/operador?a=2,1;1,2` | Norma, adjunto e autovalores |
| `GET /api/grafico.svg` | A série de Fourier em SVG |

Contrato de erros: **400** sem parâmetro ou com parâmetro inválido,
**404** rota desconhecida, **405** método diferente de GET.

Exemplos com `curl`:

```bash
curl "http://127.0.0.1:3380/api/norma?tipo=l2&v=1,2,3,4"
curl "http://127.0.0.1:3380/api/gram-schmidt?v1=1,1,0&v2=1,0,1&v3=0,1,1"
curl "http://127.0.0.1:3380/api/operador?a=2,1;1,2"
curl "http://127.0.0.1:3380/api/grafico.svg"
```

## Testes

```bash
make test
```

São **125 testes**, cobrindo normas, produto interno, Cauchy-Schwarz
e Minkowski, Gram-Schmidt, Bessel, funções em C[0,1], Fourier e
Parseval, ponto fixo de Banach, operadores (norma, potências, Jacobi,
teorema espectral), JSON, o despachante web, o SVG gerado e a CLI.

## Estrutura do projeto

```
ara338/
├── README.md
├── LICENSE
├── CHANGELOG.md
├── Makefile
├── .gitignore
├── .gitattributes
├── .github/workflows/ci.yml
├── src/
│   └── ara338/
│       ├── Main.kt             # CLI
│       ├── Vetores.kt          # normas, produto interno
│       ├── Formatacao.kt       # números pt-BR e JSON
│       ├── GramSchmidt.kt      # Gram-Schmidt, projeções, Bessel
│       ├── Espacos.kt          # C[0,1], Fourier, Parseval, Banach
│       ├── Operadores.kt       # matrizes, potências, Jacobi
│       ├── Demo.kt             # demonstração
│       ├── Json.kt             # JSON montado à mão
│       ├── Grafico.kt          # SVG construído à mão
│       └── Web.kt              # despachante e servidor (HttpServer)
├── tests/
│   └── TestAra338.kt           # 125 testes (harness próprio)
├── tools/
│   ├── make_gifs.py            # gera demo.gif e print.png (PIL)
│   └── gerar_svg.sh            # gera assets/grafico.svg
├── bin/
│   └── ara338                  # lançador (java -jar)
└── assets/
    ├── logo.svg
    ├── grafico.svg             # série de Fourier (gerado pelo projeto)
    ├── demo.gif
    └── print.png
```

## Limitações conhecidas

- As funções em C[0,1] são **discretizadas** em amostras: as normas
  são aproximações de Riemann, exatas só no limite.
- O método das potências estima o autovalor **dominante**; se dois
  autovalores tiverem o mesmo módulo, a convergência pode falhar.
- O método de Jacobi vale só para matrizes **simétricas**; o agente
  recusa matrizes não simétricas.
- O servidor web é sequencial e escuta apenas em `127.0.0.1`.
- `demo.gif` e `print.png` são terminais simulados com PIL, com o texto
  real da saída do demo.

## Licença

MIT — veja [LICENSE](LICENSE).
