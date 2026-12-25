@echo off
REM Compile puis lance l'application (Windows)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java && java -cp out Main
