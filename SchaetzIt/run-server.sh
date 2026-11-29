#!/usr/bin/env bash
# Startet den Schätz-it!-Online-Server (Java 17+ erforderlich).
# Port über Umgebungsvariable PORT (Standard 8080). Beispiel: PORT=9000 ./run-server.sh
set -euo pipefail
cd "$(dirname "$0")"
JAR=server/build/libs/schaetzit-server.jar
if [ ! -f "$JAR" ]; then
  echo "Server-JAR fehlt – wird gebaut ..."
  ./gradlew :server:fatJar
fi
echo "Server startet auf Port ${PORT:-8080} (Health-Check: http://localhost:${PORT:-8080}/health)"
exec java -jar "$JAR"
