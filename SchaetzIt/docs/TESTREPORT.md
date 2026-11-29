# Testbericht Version 2.0.0

Stand: 29.11.2026. Alle Zahlen stammen aus dem letzten vollständigen Lauf
`./gradlew :core:test :server:test :app:testDebugUnitTest :app:lintRelease :app:assembleRelease --rerun-tasks`.

## Ergebnis

| Modul | Tests | Fehlgeschlagen | Laufzeit |
|---|---|---|---|
| core | 49 | 0 | 4,1 s |
| server | 13 | 0 | 2,5 s |
| app (JVM + Robolectric) | 20 | 0 | 47,6 s |
| **Summe** | **82** | **0** | |
| KI-Simulation (`:core:simulate`) | 10.000 Partien | 0 Abstürze, 0 ungültige Zustände | 10,4 s |

Android Lint (Release): 0 Fehler, 7 Warnungen (unnötiger SDK-Check, `mipmap-anydpi-v26`-Ordner,
ungenutzte Farbe `ic_bg`, 3× `Modifier.offset` ohne Lambda, kein monochromes Launcher-Icon).

## Was die Tests abdecken

- **Spiel-Engine (30):** alle Punkte-Regeln, letzter Zweifel mit/ohne Neusortierung, Rundenwechsel
  und Spielende, Rangliste mit geteilten Plätzen, jede ungültige Aktion in jeder Phase wird abgelehnt,
  Serialisierung in jeder Phase, Seed-Reproduzierbarkeit, eigene Punktwerte, Punkte nicht unter 0.
- **Fuzz (1):** zufällige Aktionsfolgen beschädigen den Zustand nie.
- **KI (6) + Simulation:** alle Spielerzahlen/Stufen spielen fertig; Denkzeit 0,8–2,5 s; ≥ 6
  Persönlichkeiten; Profis genauer als Anfänger; KI liest keine verdeckten Werte; riskante
  Persönlichkeit zweifelt öfter. Simulation: EXPERT schlägt EASY in 98,7 % (siehe SIMULATION.md).
- **Fragen (7):** alle 498 Karten bestehen den Validator, Mindestmengen, Schwierigkeitsmix,
  jede gezogene 9er-Auswahl ist gültig, keine Karte geht beim Laden verloren.
- **Statistik/Protokoll (5):** Siege/Unentschieden/Niederlagen/Durchschnitt, Filter, Top 10, Raumcodes, Nachrichten.
- **Server (13):** Erstellen/Beitreten, eindeutige Farben, nur Host darf Einstellungen/Start,
  Züge werden geprüft, doppelte Nachrichten nicht doppelt angewendet, Reconnect stellt Platz und
  Stand wieder her, Host-Wechsel nach Wartezeit, Autopilot, KI durch Server, max. 5 Spieler,
  Aufräumen verlassener Räume, `/health` und WebSocket, 3 Clients mit Reconnect.
- **App-Logik (11):** Einstellungen, Spielstand, defekte Dateien → Standardwerte, Statistik,
  Export/Import, alter Spielstand wird verworfen, Backoff 1–15 s, URL-Normalisierung, Formatierung.
- **Online Ende-zu-Ende (4):** echte App-Clients (`OnlineClient` + `OnlineSession`) gegen den echten
  Ktor-Server über WebSockets: 3 Menschen + Server-KI spielen eine ganze Partie; Netzabbruch mit
  automatischem Reconnect und Abgleich; Host verschwindet → neuer Host, Autopilot spielt für ihn;
  Zug auf veraltetem Stand wird abgelehnt.
- **UI (5, Robolectric):** Splash → Hauptmenü; alle Bildschirme in DE/hell, EN/dunkel und Querformat
  (Screenshots in `docs/screenshots/`); Rundenvorbereitung und erste Züge nur mit Wischgesten.

## Während der Tests gefundene und behobene Fehler

- Online: Der Client meldete „verbunden“ bereits beim Öffnen des Sockets, vor dem Re-Join; ein Zug
  in diesem Zeitfenster ging verloren (1 sporadischer Testfehlschlag). Jetzt erst nach der
  Welcome-Nachricht „verbunden“; danach 6 Wiederholungsläufe der Online-Tests ohne Fehler.
- Server-Start: DEBUG-Logausgaben von Netty → `logback.xml` mit Stufe INFO.

## Manuell geprüft

- `run-server.sh` baut und startet den Server; `/health` liefert `{"status":"ok","protocol":2,...}`.
- Release-APK: `apksigner verify` → gültig (Signaturschema v2), Zertifikat identisch mit 1.0.0;
  `apkanalyzer`: versionCode 2, versionName 2.0.0, minSdk 26, targetSdk 35.
- Screenshots visuell durchgesehen (Menü, Assistent, Einstellungen dunkel, Spielbrett hoch/quer).

## Nicht getestet

- **Kein echtes Gerät und kein Emulator** (Emulator ohne KVM in der Build-Umgebung zu langsam).
  Alle UI-Tests laufen mit Robolectric (simulierte Touch-Ereignisse und Rendering). Haptik, Audio-
  Ausgabe, Audio-Fokus, echte Touch-Physik, Leistung/Bildrate und Verhalten auf verschiedenen
  Bildschirmgrößen sind ungeprüft.
- Docker/Docker-Compose (kein Docker-Daemon verfügbar).
- Online über echtes WLAN/Internet mit mehreren Geräten (nur localhost).
- Update von einer installierten 1.0.0 mit echten Daten.
- TalkBack/Screenreader.
- Inhaltliche Richtigkeit der Fragenwerte (alle als „needs-review“ markiert).
