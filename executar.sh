#!/bin/sh
# Compila e executa o AutoLog (Linux/macOS)
rm -rf bin && mkdir bin
javac -encoding UTF-8 -d bin $(find src -name "*.java") || exit 1
java -Dstdout.encoding=UTF-8 -cp bin manutencao.Main
