@echo off
cd /d "%~dp0"

if not exist out mkdir out

dir /s /b src\*.java > fontes.txt

javac -encoding UTF-8 -cp "lib\postgresql-42.x.x.jar" -d out @fontes.txt

if errorlevel 1 exit /b 1

del fontes.txt

chcp 65001 > nul

java -Dfile.encoding=UTF-8 -cp "out;lib\postgresql-42.x.x.jar" view.Main
