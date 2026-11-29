# Audit von Version 1.0.0

Stand: Beginn der Arbeiten an Version 2.0.0. Grundlage: Quellcode im Repository
(ca. 6 500 Zeilen Kotlin), Testergebnisse des letzten V1-Builds, Masterprompt V2.

## Was funktioniert (übernommen und erweitert)

| Bereich | Befund |
|---|---|
| Modulstruktur | `core` (reines Kotlin), `app` (Compose), `server` (Ktor) – passt zur V2-Vorgabe. |
| Spiel-Engine | Reine Funktion `GameEngine.apply`, 14 Phasen, alle Punkte aus dem Regelheft, 21 Unit-Tests grün. |
| Gesten | Karte ziehen, Halter drehen, einschieben, Balken auflegen/wegziehen, Karte schieben, Klötzchen ziehen – per Robolectric-UI-Test mit simulierten Touch-Eingaben nachgewiesen. |
| KI | Log-normales Wissensmodell, Monte-Carlo-Zweifel, 5 Persönlichkeiten, 4 Stufen. |
| Online | Ktor-Server mit Räumen, Codes, Reconnect, Host-Wechsel, Autopilot; Ende-zu-Ende-Test mit 2 Clients. |
| Persistenz | JSON-Dateien mit atomarem Schreiben (Einstellungen, Statistiken, Spielstand). |
| Audio | Prozedural synthetisierte Effekte und ein Musik-Loop. |
| Release | Signierte, minifizierte Release-APK (1,6 MB). |

## Was fehlt oder fehlerhaft ist (in V2 zu beheben)

| Nr. | Befund | Schwere | Maßnahme V2 |
|---|---|---|---|
| 1 | Nur 62 Fragekarten (3–8 je Kategorie). | hoch | ≥ 480 Karten, ≥ 40 je Kategorie, 30/40/30 Schwierigkeit. |
| 2 | Karte „Telefonvorwahl“ ist keine Schätzaufgabe (Codes). Ebenso „Ordnungszahl“ (Kennzahl). | hoch | Entfernen; Validierung verbietet solche Einheiten. |
| 3 | Quellen generisch („Wikipedia-Artikel der einzelnen Tierarten“). | hoch | Konkrete Quelle je Karte (Titel, Herausgeber, Stand, URL), Status `needs-review`. |
| 4 | Mindestabstand benachbarter Werte nur 3 %. | mittel | 8 % (Jahre: ≥ 2 Jahre). |
| 5 | Online: Host-Gerät ist autoritativ, der Server prüft keine Züge; der vollständige Zustand geht an alle. | hoch | Server-autoritativ: Server führt die Engine aus, prüft Intents (Sequenznummer, Version), spielt KI und Autopilot. |
| 6 | Kein Start-Skript, kein docker-compose, kein `/health`, Anleitung knapp. | mittel | `run-server.sh/.bat`, `docker-compose.yml`, `/health`, `docs/SERVER_SETUP.md`. |
| 7 | Online-Test nur mit 2 Clients. | mittel | Integrationstest mit 3 Clients inkl. Abbruch/Reconnect. |
| 8 | KI: 5 Persönlichkeiten, Rauschwerte nicht nach Vorgabe, keine Denkzeit-Variation, keine Simulation über viele Partien. | mittel | ≥ 6 Persönlichkeiten mit Avatar, Rauschwerte 3,0/1,8/1,35/1,15, Denkzeit 0,8–2,5 s, Simulation 10 000 Partien mit Bericht. |
| 9 | Wizard hat 5 Schritte (Vorgabe: 8), keine „gemischt“-Schwierigkeit, kein „Standard zurücksetzen“, Online ohne Server wählbar. | mittel | 8-Schritt-Wizard nach Vorgabe. |
| 10 | „Spiel starten“ startet sofort statt Wizard mit letzten Einstellungen; „Neues Spiel“ warnt nicht vor Überschreiben; „Spielmodus“ ist identisch mit „Neues Spiel“. | mittel | Menü nach Vorgabe 17.1. |
| 11 | Übergabebildschirm ohne Halte-Geste; geheime Prüfung beim letzten Zweifel nur automatisch; kein Sichtschutz in der App-Übersicht. | mittel | Halten zum Starten (0,6 s), „Gedrückt halten zum Ansehen“, `FLAG_SECURE`. |
| 12 | Gesten-Schwellen im Code verstreut, keine Fling-Erkennung, keine Neigung, kein Clip beim Einschieben, keine Zonen-Hervorhebung, kein Wackeln bei ungültigem Ziel. | mittel | `GestureConfig`, Fling, Neigung, Clip, Hervorhebung, Wackeln. |
| 13 | Kein Querformat-Layout (Szene nur gestapelt). | mittel | Eigenes Querformat-Layout. |
| 14 | Keine Bedienhilfen (Alternativ-Bedienung, Inhaltsbeschreibungen). | mittel | Einstellbare Alternativ-Bedienung, Content Descriptions. |
| 15 | Statistik: keine Unentschieden, Durchschnitt, Top 10, Kategorie-Statistik, Filter, Detailansicht, nur ein Diagramm; Logik in der App statt in `core`. | mittel | Statistik-Logik nach `core`, Erweiterungen, mehrere Diagramme. |
| 16 | Einstellungen: nur eine Lautstärke, kein Profil, kein Server-Verbindungstest, kein Export/Import. | niedrig | Ergänzen. |
| 17 | Kein Splash/Intro, Regeln einseitig ohne Mini-Demo, Kategorien ohne Beispielfrage. | niedrig | Ergänzen. |
| 18 | Spielstand ohne Versionsnummer. | mittel | Versionierung + kontrolliertes Verwerfen mit Hinweis. |
| 19 | Kein Version Catalog. | niedrig | `gradle/libs.versions.toml`. |
| 20 | Fehlende Doku: INSTALL, GESTURES, QUESTIONS_GUIDE, DESIGN, PRIVACY, LICENSES, HOWTO_CHANGE, CHANGELOG, TESTREPORT. | mittel | Erstellen. |
| 21 | Designbild lag nicht bei. | – | Farben nach Teil 15.2 der V2-Vorgabe. |

## In V1 bereits behobene Fehler (aus der V1-Entwicklung)

- Glossy-Buttons ohne feste Breite hatten Größe 0 („Fertig“-Knopf unsichtbar).
- Gesten-Handler hielten den Spieler der ersten Komposition fest (veraltete Closures).
- Autopilot wurde ohne Zustandsänderung nie ausgelöst.
