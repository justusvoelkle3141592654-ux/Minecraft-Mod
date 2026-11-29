# Schätz it! – Android-Spiel

Digitale Umsetzung der Spielmechanik von „Schätz it – if you can!“ (moses. Verlag) als
Android-App mit Kartenhalter, Karte, Holzbalken, Pfeil-Feld und neun farbigen Klötzchen –
bedient über Ziehen, Wischen und Schieben statt über Ersatz-Buttons.

> Privates Projekt, nicht mit dem Verlag verbunden. Alle Grafiken, Sounds, Musik und Fragen
> sind eigens erstellt. „Schätz it!“ ist ein Projektname – vor einer öffentlichen oder
> kommerziellen Veröffentlichung Marken- und Nutzungsrechte prüfen.

## Fertige APK

| Datei | Zweck |
|---|---|
| `release/SchaetzIt-1.0.0-release.apk` | Signierte Release-APK zum Installieren |
| `app/build/outputs/apk/release/app-release.apk` | Gleiche APK direkt aus dem Build (nicht im Git, entsteht beim Bauen) |

### Installation auf dem Handy

1. APK auf das Android-Gerät kopieren (USB, Cloud, Messenger …).
2. Datei antippen. Beim ersten Mal fragt Android, ob die App (z. B. „Dateien“) unbekannte
   Apps installieren darf → erlauben.
3. Installieren, öffnen, spielen. Mindestversion: Android 8.0 (API 26).

Per USB mit ADB: `adb install release/SchaetzIt-1.0.0-release.apk`

## Funktionsumfang

- **Spielmodi:** gegen KI (5 Persönlichkeiten × 4 Stufen), Multiplayer an einem Gerät (2–5
  Personen, Weitergabe-Bildschirm), Online-Multiplayer (privater Raum, Einladungscode,
  Wiederverbinden, Host-Wechsel, KI-Autopilot für Abwesende).
- **Regeln** nach der gedruckten Anleitung, inkl. „Ein letztes Mal anzweifeln“. Offene Punkte
  sind einstellbar und in [docs/REGELN.md](docs/REGELN.md) als Annahme gekennzeichnet.
- **Gesten:** Karte vom Stapel ziehen, Kartenhalter per Wischen drehen, Karte von unten
  einschieben, Holzbalken auflegen/wegziehen (= Zweifel), Karte hochschieben (= weiter /
  „Alles korrekt!“), Klötzchen mit Einrast-Zonen auf das Pfeil-Feld ziehen.
- **62 Fragekarten** mit je 9 Begriffen in 12 Kategorien und 3 Schwierigkeitsstufen.
- **Statistiken** (Siege, Niederlagen, Punkte, Bestwert, richtige Schätzungen, erfolgreiche
  Zweifel, Historie, Rangliste, Diagramm), **Spielstand fortsetzen**, Einstellungen (DE/EN,
  Musik, Effekte, Lautstärke, Haptik, Animationen reduzieren, Hell/Dunkel, Datenverwaltung).
- Offline voll spielbar (KI und ein Gerät). Online braucht den mitgelieferten Server.

## Projektstruktur

```
SchaetzIt/
├── core/      Reines Kotlin: Regeln (GameEngine), KI, Fragen-Datenbank, Online-Protokoll + Tests
├── app/       Android-App (Jetpack Compose): Spielbrett, Menüs, Assistent, Audio, Speicherung
├── server/    Online-Server (Ktor, WebSocket): Räume, Codes, Synchronisation + Tests
├── tools/     build_questions.py – erzeugt die Fragen-JSON-Dateien
├── docs/      Architektur, Regeln/Annahmen, Server-Betrieb
└── release/   Fertige APK
```

## Bauen

Voraussetzungen: JDK 17+ und Android SDK (Platform 35, Build-Tools 35). Pfad zum SDK in
`local.properties` (`sdk.dir=…`).

```bash
./gradlew :core:test :server:test :app:testDebugUnitTest   # alle Tests
./gradlew :app:assembleDebug                              # Debug-APK
./gradlew :app:assembleRelease                            # Release-APK (signiert, s. u.)
./gradlew :server:fatJar                                  # Server als einzelne JAR
```

**Signatur:** Der Release-Build liest `keystore/keystore.properties` (nicht im Git). Fehlt
die Datei, wird mit dem Debug-Schlüssel signiert. Neuen Schlüssel anlegen:

```bash
keytool -genkeypair -keystore keystore/release.jks -alias schaetzit -keyalg RSA -keysize 2048 -validity 10000
# keystore/keystore.properties:
# storeFile=keystore/release.jks
# storePassword=…
# keyAlias=schaetzit
# keyPassword=…
```

Wichtig: Updates einer installierten App sind nur mit demselben Schlüssel möglich.

## Änderungen in Zukunft

- **Neue Fragen:** in `tools/build_questions.py` eine `card(...)` ergänzen und
  `python3 tools/build_questions.py` ausführen – oder direkt eine JSON-Datei in
  `core/src/main/resources/questions/` erweitern. Der Test `QuestionDatabaseTest` prüft
  automatisch: genau 9 Begriffe, keine doppelten Werte/Namen, Mindestabstand zwischen
  benachbarten Werten, Übersetzungen, Quelle.
- **Regeln/Punkte:** `core/src/main/kotlin/de/schaetzit/core/GameModel.kt` (`RuleConfig`) und
  `GameEngine.kt`. Danach `./gradlew :core:test`.
- **KI:** `core/.../Ai.kt` (Persönlichkeiten in `AiPersonas`, Fehlerstärke in `AiBrain.sigma`).
- **Aussehen:** Farben/Schriften in `app/.../ui/theme/Theme.kt`, Spielbrett in
  `app/.../ui/board/Board.kt`.
- **Texte:** Jeder UI-Text steht direkt zweisprachig im Code: `tr("Deutsch", "English")`.

Weitere Details: [docs/ARCHITEKTUR.md](docs/ARCHITEKTUR.md), [docs/SERVER.md](docs/SERVER.md).
