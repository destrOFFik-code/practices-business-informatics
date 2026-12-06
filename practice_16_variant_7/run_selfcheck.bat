@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
set "sources=src\ru\edu\pr13"
javac --release 17 -encoding UTF-8 -d out "%sources%\BatchProcessor.java" "%sources%\BatchResult.java" "%sources%\Document.java" "%sources%\DocumentProcessor.java" "%sources%\DocumentRules.java" "%sources%\Main.java" "%sources%\ProcessingResult.java" "%sources%\SelfCheck.java"
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr13.SelfCheck
exit /b %errorlevel%
