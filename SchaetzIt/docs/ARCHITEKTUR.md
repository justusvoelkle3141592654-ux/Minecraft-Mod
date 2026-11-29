# Architektur und technische Entscheidungen

## Technologie

**Kotlin + Jetpack Compose (nativ Android).** Begründung:

- Compose bietet direkte Gestensteuerung (`pointerInput`, `detectDragGestures`) und
  physikalische Federanimationen (`Animatable` + `spring`) – genau das, was Karte, Balken,
  Halter-Drehung (`graphicsLayer.rotationY`) und einrastende Klötzchen brauchen.
- Kein Web-View, keine Game-Engine nötig → kleine APK (Release ca. 1,6 MB) und flüssige
  Darstellung auf allen Bildschirmgrößen.
- Die Spiellogik ist in reinem Kotlin geschrieben und wird von App **und** Server-Tests
  gemeinsam genutzt.

## Module

```
core   (JVM)   GameEngine, Phasen, Punkte, KI, Fragen, Protokoll      → JUnit-Tests
app    (Android) UI, Gesten, Animationen, Audio, Speicherung, Online-Client → JVM-Tests
server (JVM)   Ktor-WebSocket-Relay mit Raumverwaltung                → JUnit-Tests
```

### Spiel-Logik (`core`)

- `GameEngine.apply(state, action)` ist eine **reine Funktion**: unveränderlicher
  `GameState` rein, neuer `GameState` raus, ungültige Aktionen werfen `RuleViolation`.
- Jede physische Handlung ist eine eigene Aktion (`DrawCard`, `FlipHolder`, `InsertCard`,
  `CloseWindow`, `AdvanceCard`, `PlaceBlock`, `ConfirmPlacement`, `Doubt`, `RevealFinal`,
  `PullCard`). Die UI übersetzt Gesten 1:1 in diese Aktionen. Dadurch sehen andere Spieler
  (Online) und KI-Züge exakt dieselben Bewegungen.
- `version` steigt mit jeder Aktion → Grundlage für Synchronisation und Konsistenzschutz.
- Punktevergabe passiert ausschließlich in der Engine (`score()`), die UI zeigt nur an.

### KI (`core/Ai.kt`)

- Jede KI „kennt“ jeden Wert nur mit einem persönlichen, stabilen Fehler
  (log-normal; Stärke abhängig von Stufe, Kartenschwierigkeit und Kategorie-Stärken der
  Persönlichkeit). Sie sieht die Lösung nur, wenn das Kontrollfenster für alle offen ist.
- Einordnen: Position mit den wenigsten Widersprüchen zur eigenen Einschätzung.
- Zweifeln: Monte-Carlo-Schätzung der Wahrscheinlichkeit, dass die Reihe stimmt, dann
  Erwartungswert-Vergleich (eigene Punkte minus Anteil der Gegnerpunkte, Risiko der
  Verantwortungsübernahme) plus Persönlichkeits-Bias und „Bauchgefühl“-Rauschen.
- Tests belegen: Profis schätzen messbar besser als Anfänger, „Zocker-Zora“ zweifelt öfter
  als „Prof. Pixel“.

### App (`app`)

- `AppViewModel`: Navigation (einfacher Screen-Stack), Einstellungen, aktive Spielsitzung.
- `GameSession` (abstrakt) mit `LocalSession` (KI + ein Gerät) und `OnlineSession`.
  Die KI läuft als Coroutine, pausiert während dramatischer Einblendungen (`holdAi`).
- `ui/board/Board.kt`: Geometrie (`BoardGeometry`) wird aus der verfügbaren Fläche
  berechnet → passt sich an Bildschirmgröße und Seitenverhältnis an. Snap-Zonen:
  Pfeil-Feld (Einfügeposition aus der Fingerposition, Nachbarn rücken zur Seite),
  Kontrollfenster (Balken rastet ein), Schwellen für Wischen/Schieben.
- Speicherung: JSON-Dateien mit atomarem Schreiben (`JsonStore`): Einstellungen,
  Statistiken, Spielstand (nach jeder Aktion), Geräte-Token.
- Audio: alle Sounds und die Musik werden zur Laufzeit synthetisiert (`SoundEngine`) –
  keine fremden Audiodateien.
- Texte: `tr(de, en)` direkt an der Verwendungsstelle → beide Sprachen sind immer
  vollständig.

### Online (`server` + `OnlineSession`)

- **Host-autoritativ:** Das Gerät des Raum-Erstellers führt die Engine aus und
  veröffentlicht jeden neuen Zustand. Andere senden `Intent`s; der Host prüft sie mit der
  Engine und verwirft veraltete (`baseVersion` ≠ aktuelle Version).
- **Server** speichert den letzten Zustand, akzeptiert nur Zustände vom Host mit höherer
  Version, leitet Intents nur für den eigenen Spieler weiter, begrenzt Räume auf 5 Spieler.
- **Verbindungsabbruch:** Client verbindet automatisch neu (exponentielles Backoff) und
  tritt mit seinem Geräte-Token wieder bei → Server gibt ihm Platz und letzten Zustand.
- **Host-Wechsel:** Ist der Host länger als 10 s weg, wird ein verbundener Spieler Host
  und setzt mit dem zuletzt empfangenen Zustand fort.
- **Autopilot:** Ist ein Spieler 25 s offline und am Zug, spielt die KI des Hosts für ihn.
- Bekannte Grenze: Zustände werden vollständig an alle gesendet (inkl. Lösung). Für ein
  Spiel unter Freunden ausreichend; gegen Manipulation per Netzwerkanalyse schützt das nicht.

## Tests

| Bereich | Datei |
|---|---|
| Regeln, Punkte, Phasen, Rundenwechsel, Spielende, Konfiguration | `core/src/test/.../GameEngineTest.kt` |
| Fragen-Datenbank (Format, Werteabstände, Übersetzungen) | `QuestionDatabaseTest.kt` |
| KI (komplette Spiele 2–5 Spieler, alle Stufen, Unterschiede) | `AiTest.kt` |
| Protokoll-Serialisierung, Raumcodes | `ProtocolTest.kt` |
| Server: Räume, Rechte, Versionen, Reconnect, Host-Wechsel, WebSocket | `server/src/test/.../RoomManagerTest.kt` |
| App: Speicherung, Statistik, Formatierung, URLs | `app/src/test/.../AppLogicTest.kt` |
| Online Ende-zu-Ende über echten Server: komplette Partie, Netzabbruch, Host-Wechsel + Autopilot | `app/src/test/.../OnlineEndToEndTest.kt` |
| Echte Compose-Oberfläche (Robolectric): Rundenaufbau und erster Zug ausschließlich per Gesten (Karte ziehen, Halter drehen, einschieben, Balken auflegen, Karte schieben, Klötzchen ziehen, anzweifeln), Screenshots aller Bildschirme nach `app/build/screenshots/` | `app/src/test/.../UiFlowTest.kt` |

Hinweis: Ein Test auf einem echten Gerät bzw. hardwarebeschleunigten Emulator stand in der
Entwicklungsumgebung nicht zur Verfügung (kein KVM). Die Oberfläche wurde mit Robolectric
gerendert und bedient.
