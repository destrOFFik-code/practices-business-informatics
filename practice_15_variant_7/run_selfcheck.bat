@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
set "sources=src\ru\edu\pr12"
javac --release 17 -encoding UTF-8 -d out "%sources%\ChannelFactory.java" "%sources%\ChannelType.java" "%sources%\EmailChannel.java" "%sources%\InternalChannel.java" "%sources%\Main.java" "%sources%\NotificationChannel.java" "%sources%\NotificationRequest.java" "%sources%\NotificationResult.java" "%sources%\NotificationService.java" "%sources%\PushChannel.java" "%sources%\SelfCheck.java" "%sources%\SmsChannel.java"
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr12.SelfCheck
exit /b %errorlevel%
