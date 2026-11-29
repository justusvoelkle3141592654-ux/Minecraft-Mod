# Online-Server betreiben

Der Online-Modus braucht einen kleinen Server (im Projekt: `server/`). Es ist **kein**
kostenpflichtiger Dienst eingerichtet. Der Server speichert nichts dauerhaft; Räume werden
2 Stunden nach dem letzten verbundenen Spieler gelöscht.

## Variante A: Im eigenen WLAN (am einfachsten)

1. Auf einem PC im gleichen WLAN (Java 17+ installiert):
   ```bash
   ./gradlew :server:run            # oder:
   ./gradlew :server:fatJar && java -jar server/build/libs/schaetzit-server.jar
   ```
   Der Server lauscht auf Port 8080 (änderbar mit Umgebungsvariable `PORT`).
2. IP-Adresse des PCs herausfinden (z. B. `192.168.0.10`).
3. In der App: Neues Spiel → Multiplayer online → Server-Adresse `192.168.0.10:8080`.
4. Raum erstellen, Code an Freunde schicken, diese treten mit demselben Server bei.

Test im Browser: `http://192.168.0.10:8080/` zeigt „Schätz it! server OK“.

## Variante B: Im Internet

Jeder Anbieter, der einen Java-Prozess oder Docker-Container mit WebSocket-Unterstützung
ausführt, funktioniert. Beispiel-Dockerfile liegt bei (`server/Dockerfile`):

```bash
./gradlew :server:fatJar
docker build -t schaetzit-server server
docker run -p 8080:8080 schaetzit-server
```

Hinter HTTPS (empfohlen) lautet die Adresse in der App z. B. `https://mein-server.example`
– die App wandelt das automatisch in `wss://mein-server.example/ws` um.

Hinweis: Ohne HTTPS (`ws://`) erlaubt Android unverschlüsselte Verbindungen nur, wenn die
App sie zulässt. Diese App erlaubt sie, damit der WLAN-Betrieb ohne Zertifikat klappt
(`android:usesCleartextTraffic`).

## Protokoll (Kurzfassung)

WebSocket `/ws`, JSON-Nachrichten mit Feld `type`:

- Client → Server: `create`, `join`, `settings`, `state` (nur Host), `intent`, `leave`, `ping`
- Server → Client: `welcome`, `room`, `state`, `intent` (nur an Host), `error`, `pong`

Definition: `core/src/main/kotlin/de/schaetzit/core/Protocol.kt`.
