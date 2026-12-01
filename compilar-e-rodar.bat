@echo off
cd /d "%~dp0"

if not exist out mkdir out

dir /s /b src\*.java > fontes.txt

javac -encoding UTF-8 -cp "lib\postgresql-42.7.15.jar" -d out @fontes.txt

if errorlevel 1 (
    del fontes.txt
    exit /b 1
)

del fontes.txt

chcp 65001 > nul

java -Dfile.encoding=UTF-8 -cp "out;lib\postgresql-42.7.15.jar" view.Main
