# Schätz it! – Android-Spiel (Version 3.0.0)

Digitale Umsetzung der Spielmechanik von „Schätz it – if you can!“ (moses. Verlag) als
Android-App mit Kartenhalter, Karte, Holzbalken, Pfeil-Feld und neun farbigen Klötzchen –
bedient über Ziehen, Wischen und Schieben.

> Privates Projekt, nicht mit dem Verlag verbunden. Grafiken, Sounds, Musik und Fragen sind
> eigens erstellt. Vor einer Veröffentlichung Marken- und Nutzungsrechte prüfen (siehe
> [docs/LICENSES.md](docs/LICENSES.md)).

## Fertige APK

`deliverables/SchaetzIt-3.0.0/SchaetzIt-3.0.0-release.apk` – signiert, Android 8.0 (API 26) bis 15 (API 35).
Prüfsumme daneben (`.sha256`). Installation: [docs/INSTALL.md](docs/INSTALL.md). Neu in 3.0.0: [docs/FEATURES_V3.md](docs/FEATURES_V3.md).

## Funktionsumfang

- **Drei Designwelten** (Premium Glas, Bunte Party, Minimal) mit umfangreicher Personalisierung und Live-Vorschau.
- **Spielmodi:** gegen KI (11 Persönlichkeiten × 4 Stufen), mehrere Personen an einem Gerät
  (2–5, auch mit KI gemischt, Übergabe-Bildschirm mit 0,6 s Halten), online über den
  mitgelieferten, server-autoritativen Server (privater Raum, Code, Wiederverbinden,
  Host-Wechsel, Autopilot nach 60 s).
- **Regeln** nach der gedruckten Anleitung inkl. „Ein letztes Mal anzweifeln“ mit heimlichem
  Prüfen („Gedrückt halten zum Ansehen“). Annahmen und Abweichungen: [docs/RULES.md](docs/RULES.md).
- **Gesten** mit Fling, Neigung, Einrasten, Zielzonen-Leuchten und Wackeln bei ungültiger
  Ablage; alternative Tastensteuerung: [docs/GESTURES.md](docs/GESTURES.md).
- **1065 Fragekarten** in 16 Kategorien, 3 Schwierigkeitsstufen, mit Quellenangabe – alle als
  „zu prüfen“ markiert: [docs/QUESTIONS_GUIDE.md](docs/QUESTIONS_GUIDE.md).
- **Assistent** in 8 Schritten (merkt sich die letzten Eingaben), **Statistik** mit Filtern,
  Diagrammen, Entwicklung, Rangliste, Top 10 und Spieldetails, **Einstellungen** in 5 Reitern
  (Allgemein, Design, Animationen mit 4 Stufen, Spiel mit Sortieroptionen, Audio & Haptik).
- Offline voll spielbar; Hell/Dunkel; Hoch- und Querformat; Deutsch/Englisch.

## Projektstruktur

```
SchaetzIt/
├── core/          Kotlin: model, engine, ai, protocol, questions, stats + Tests/Simulation
├── app/           Android-App (Jetpack Compose)
├── server/        Online-Server (Ktor) + Dockerfile
├── questions/     Fragen als JSON (eine Datei pro Kategorie)
├── tools/         Fragen-Generator
├── docs/          Dokumentation und Screenshots
├── deliverables/  Fertige APKs
├── run-server.sh / run-server.bat / docker-compose.yml
```

## Bauen und testen

Voraussetzungen: JDK 17+, Android SDK (Platform 35). SDK-Pfad in `local.properties`.

```bash
./gradlew :core:test :server:test :app:testDebugUnitTest   # alle Tests
./gradlew :core:simulate                                   # 10.000 KI-Partien → docs/SIMULATION.md
./gradlew :app:assembleRelease                             # APK (signiert, wenn keystore/ vorhanden)
./run-server.sh                                            # Online-Server
```

## Dokumentation

[FEATURES_V3](docs/FEATURES_V3.md) · [INSTALL](docs/INSTALL.md) · [ARCHITECTURE](docs/ARCHITECTURE.md) · [RULES](docs/RULES.md) ·
[GESTURES](docs/GESTURES.md) · [QUESTIONS_GUIDE](docs/QUESTIONS_GUIDE.md) · [DESIGN](docs/DESIGN.md) ·
[SERVER_SETUP](docs/SERVER_SETUP.md) · [PRIVACY](docs/PRIVACY.md) · [LICENSES](docs/LICENSES.md) ·
[HOWTO_CHANGE](docs/HOWTO_CHANGE.md) · [CHANGELOG](docs/CHANGELOG.md) · [AUDIT_V1](docs/AUDIT_V1.md) ·
[TESTREPORT](docs/TESTREPORT.md) · [SIMULATION](docs/SIMULATION.md) · [QUESTIONS_REVIEW](docs/QUESTIONS_REVIEW.md)
