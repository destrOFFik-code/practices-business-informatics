@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out src\ru\edu\pr10\Booking.java src\ru\edu\pr10\BookingRepository.java src\ru\edu\pr10\BookingService.java src\ru\edu\pr10\Main.java src\ru\edu\pr10\SelfCheck.java
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr10.SelfCheck
exit /b %errorlevel%
