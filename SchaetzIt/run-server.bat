@echo off
rem Startet den Schaetz-it!-Online-Server (Java 17+ erforderlich).
rem Port ueber Umgebungsvariable PORT (Standard 8080), z. B.: set PORT=9000
cd /d "%~dp0"
if not exist server\build\libs\schaetzit-server.jar (
  echo Server-JAR fehlt - wird gebaut ...
  call gradlew.bat :server:fatJar || exit /b 1
)
if "%PORT%"=="" set PORT=8080
echo Server startet auf Port %PORT% (Health-Check: http://localhost:%PORT%/health)
java -jar server\build\libs\schaetzit-server.jar
