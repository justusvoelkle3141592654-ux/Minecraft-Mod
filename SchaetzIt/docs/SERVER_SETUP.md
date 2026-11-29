# Online-Server betreiben

Der Online-Modus braucht einen kleinen Server (Ordner `server/`, Ktor/Kotlin). Es ist **kein**
kostenpflichtiger Dienst eingerichtet. Der Server ist **autoritativ**: Er erstellt das Spiel,
prüft jeden Zug mit derselben Spiel-Engine wie die App, spielt KI-Gegner und den Autopiloten
und verteilt den Spielstand an alle. Er speichert nichts dauerhaft.

## Variante A: Im eigenen WLAN (am einfachsten)

Voraussetzung: Java 17 oder neuer auf einem PC im selben WLAN.

```bash
./run-server.sh              # Linux/macOS  (baut die JAR beim ersten Mal)
run-server.bat               # Windows
PORT=9000 ./run-server.sh    # anderer Port
```

1. IP-Adresse des PCs herausfinden (z. B. `192.168.0.10`).
2. In der App: Einstellungen → Online-Server → `192.168.0.10:8080` → „Testen“.
3. Hauptmenü → Spielmodus → Online → Raum erstellen, Code an die anderen schicken.

Prüfen im Browser: `http://192.168.0.10:8080/health` liefert z. B.
`{"status":"ok","protocol":3,"rooms":0,"questions":1065}`.

## Variante B: Docker

```bash
./gradlew :server:fatJar
docker compose up -d          # nutzt docker-compose.yml und server/Dockerfile
docker compose down
```

Hinweis: Die Docker-Dateien wurden **nicht** in einem laufenden Docker getestet (in der
Build-Umgebung war kein Docker-Daemon verfügbar). Getestet wurde der Start über
`run-server.sh` und der Health-Check.

## Variante C: Im Internet

Jeder Anbieter, der einen Java-Prozess oder Docker-Container mit WebSocket-Unterstützung
ausführt, funktioniert. Hinter HTTPS (empfohlen) lautet die Adresse in der App z. B.
`https://mein-server.example` – die App wandelt das in `wss://mein-server.example/ws` um.
Ohne HTTPS erlaubt die App unverschlüsselte Verbindungen (`usesCleartextTraffic`), damit
der WLAN-Betrieb ohne Zertifikat klappt.

## Verhalten

| Thema | Wert |
|---|---|
| Heartbeat | Server pingt alle 10 s, trennt nach 30 s Stille; App pingt alle 10 s |
| Wiederverbinden (App) | automatisch, Wartezeit 1, 2, 4, 8, dann max. 15 s; ohne Raum nach 3 Versuchen „Fehlgeschlagen“ mit „Erneut versuchen“ / „Offline gegen KI“ |
| Wiedererkennung | zufällige Geräte-ID (Token); nach dem Wiederverbinden kommt der volle Spielstand |
| Doppelte Nachrichten | jede Nachricht hat eine Sequenznummer; Wiederholungen werden ignoriert; Züge auf veraltetem Stand werden abgelehnt (`stale_version`) |
| Host weg | nach 10 s übernimmt der nächste verbundene Spieler die Host-Rolle |
| Spieler offline | nach 60 s (im Raum einstellbar) spielt der Server-Autopilot (KI Stufe Mittel) für ihn |
| Aufräumen | Räume ohne Aktivität werden nach 30 min gelöscht |
| Raumcode | 5 Zeichen ohne 0/O/1/I |
| Max. Spieler | 5 (Menschen + KI) |

## Protokoll (Version 3)

WebSocket `/ws`, JSON-Nachrichten mit Feld `type`:

- Client → Server: `create`, `join`, `settings` (nur Host), `start` (nur Host), `intent`, `leave`, `ping`
- Server → Client: `welcome`, `room`, `state`, `ack`, `error`, `pong`

Definition: `core/src/main/kotlin/de/schaetzit/core/protocol/Protocol.kt`.
Fehlercodes: `room_not_found`, `invalid_code`, `already_started`, `room_full`,
`protocol_mismatch`, `not_host`, `invalid_config`, `bad_rules`, `empty_name`,
`wrong_player`, `rule_violation`, `stale_version`, `not_started`, `bad_message`.
