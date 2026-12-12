#!/usr/bin/env sh
# ==========================================================
#  SAPRU - compilar y ejecutar en macOS / Linux
#  Uso:  ./ejecutar.sh              -> abre la ventana (prototipo)
#        ./ejecutar.sh pruebas      -> pruebas funcionales
#        ./ejecutar.sh rendimiento  -> analisis de rendimiento (tarda 1-3 min)
# ==========================================================
cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo 'No se encontro "javac". Instale el JDK 17 o superior y vuelva a intentarlo.'
    exit 1
fi

echo "Compilando..."
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java") || { echo "Error al compilar."; exit 1; }

case "$1" in
    pruebas)     java -cp bin unal.residencias.pruebas.PruebasFuncionales ;;
    rendimiento) java -Xmx3g -cp bin unal.residencias.pruebas.MainPruebasRendimiento ;;
    *)           echo "Abriendo la ventana de SAPRU..."; java -Xmx2g -cp bin unal.residencias.Main ;;
esac
