#!/bin/sh
# Gera assets/grafico.svg com o gerador do próprio projeto.
# Rode na raiz do projeto: sh tools/gerar_svg.sh
set -e
cd "$(dirname "$0")/.."
make build >/dev/null
./bin/ara338 gerar-svg > assets/grafico.svg
echo "assets/grafico.svg gerado"
