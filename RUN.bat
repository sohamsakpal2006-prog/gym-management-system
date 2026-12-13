@echo off
setlocal
cd /d "%~dp0"
title Gym Management System - One Click Launcher

REM Use the JDK 17 installation already found on the user's laptop.
if exist "%USERPROFILE%\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\javac.exe" (
    set "JAVA_HOME=%USERPROFILE%\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

REM Use the Maven installation already found on the user's laptop if needed.
where mvn >nul 2>nul
if errorlevel 1 if exist "C:\Program Files\Apache\apache-maven-3.10.3\bin\mvn.cmd" (
    set "PATH=C:\Program Files\Apache\apache-maven-3.10.3\bin;%PATH%"
)

where java >nul 2>nul || (echo Java was not found. Install JDK 17 and try again.& pause & exit /b 1)
where javac >nul 2>nul || (echo Java JDK compiler was not found. Make sure JDK 17 is installed.& pause & exit /b 1)
where mvn >nul 2>nul || (echo Maven was not found. Install Apache Maven or add it to PATH.& pause & exit /b 1)

if not defined GYM_DB_USER set "GYM_DB_USER=root"
if not defined GYM_DB_PASSWORD (
    echo.
    echo Enter your MySQL password. If your MySQL root password is blank, just press Enter.
    set /p "GYM_DB_PASSWORD=MySQL password: "
)
if not defined GYM_DB_URL set "GYM_DB_URL=jdbc:mysql://localhost:3306/gym_management_new?useSSL=false&serverTimezone=UTC"

 echo.
echo Starting Gym Management System...
echo Database: gym_management_new
 echo Browser will open automatically when the server is ready.
echo Keep this window open while using the application.
echo.

REM Wait for the web server, then open the browser automatically.
start "" /b powershell -NoProfile -ExecutionPolicy Bypass -Command "$end=(Get-Date).AddSeconds(120); while((Get-Date) -lt $end){ try { Invoke-WebRequest -UseBasicParsing 'http://localhost:8080' -TimeoutSec 2 | Out-Null; Start-Process 'http://localhost:8080'; exit 0 } catch { Start-Sleep -Seconds 2 } }; Write-Host 'The server did not become ready. Check the messages in this window.'"

call mvn clean compile exec:java
if errorlevel 1 (
    echo.
    echo The application could not start. Check the message above.
    pause
)
endlocal
