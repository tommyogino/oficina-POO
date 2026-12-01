@echo off
chcp 65001 > nul
rem Compila e executa o AutoLog (Windows)
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d bin @fontes.txt
set ERRO=%errorlevel%
del fontes.txt
if not "%ERRO%"=="0" (
  echo Erro na compilacao.
  pause
  exit /b 1
)
java -Dstdout.encoding=UTF-8 -cp bin manutencao.Main
pause
