@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac --release 21 -encoding UTF-8 -d out src\main\java\ru\edu\pr11\BonusCalculator.java src\main\java\ru\edu\pr11\EmployeePerformance.java src\main\java\ru\edu\pr11\Main.java src\main\java\ru\edu\pr11\SelfCheck.java
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr11.SelfCheck
exit /b %errorlevel%
