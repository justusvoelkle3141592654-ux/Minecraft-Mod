# Architektur (Version 3.0.0)

## Technologie

Kotlin 2.0.21, Jetpack Compose (Material 3), Coroutines/Flow, kotlinx.serialization,
OkHttp (WebSocket-Client), Ktor 2.3.12 (Server), AGP 8.7.3, Gradle 8.14.3.
Alle Versionen stehen zentral in `gradle/libs.versions.toml`.

## Module

```
core   (JVM)      model · engine · ai · protocol · questions · stats      → JUnit-Tests, Simulation
app    (Android)  UI, Gesten, Animationen, Audio, Speicherung, Online-Client → JVM-/Robolectric-Tests
server (JVM)      Ktor-WebSocket-Server, server-autoritativ                → JUnit-Tests
questions/        12 JSON-Dateien (eine pro Kategorie), werden in core als Ressourcen gepackt
tools/            Python-Generator für die Fragen (tools/build_questions.py, tools/qdata/*.py)
```

### core

| Paket | Inhalt |
|---|---|
| `model` | `Question`, `GameState`, `GameAction`, `Phase`, `RuleConfig`, `Player`, Farben/Symbole |
| `engine` | `SortPlanner` (regelneutrale Komfort-Sortierung, minimale Züge); `GameEngine.reduce(state, action): Result<GameState>` – reine Funktion, Zufall nur über den Seed im Zustand; `validateConfig`, `ranking`, `availableQuestions` |
| `ai` | `AiBrain` V3 (Gedächtnis über `GameState.knownOrder`, Gegnermodell über `GameState.doubtLog`, Spielstand-Strategie, Merkmale `AiTrait`; V2-Verhalten per `v2Behaviour` für Vergleiche), Denkzeit 0,8–2,5 s, 11 Persönlichkeiten, Schätzrauschen je Stufe 3,0 / 1,8 / 1,35 / 1,15 |
| `protocol` | Online-Nachrichten (Version 2), Raumcodes |
| `questions` | Laden der JSON-Dateien, `QuestionValidator` (Mindestabstand 8 % bzw. 2 Jahre, ≥ 40 pro Kategorie, ≥ 480 gesamt, Einheiten-/Quellenprüfung) |
| `stats` | Statistik-Datenmodell und Berechnung (Profile, Verlauf, Rangliste, Top 10, Filter) |

Jede physische Handlung ist eine eigene Aktion (Karte ziehen, Halter drehen, einschieben,
Balken auflegen, Karte hochschieben, Klötzchen legen, bestätigen, anzweifeln, …). Die UI
übersetzt Gesten 1:1 in diese Aktionen; KI und Server verwenden dieselben Aktionen.

### app

| Paket | Inhalt |
|---|---|
| `AppViewModel`, `MainActivity` | Navigation (Stapel aus `Screen`), Einstellungen, Sitzung, FLAG_SECURE |
| `data` | `JsonStore` (atomare Schreibvorgänge über `.tmp` + rename), `Settings`, `SavedGame` (Schema-Version 2, alte Stände werden verworfen und gemeldet), Export/Import |
| `game` | `LocalSession` (KI-Züge lokal), `OnlineSession` (sendet nur Absichten, zeigt Server-Stand; lokale Vorschau, Rückfall nach 4 s ohne Bestätigung) |
| `online` | `OnlineClient` (Sequenznummern, Backoff 1–15 s, Re-Join mit Geräte-Token, Health-Test) |
| `data/Appearance.kt` | `DesignSettings`, `AnimSettings`, `PlaySettings` (V3) |
| `ui/theme` | Paletten der drei Welten, `Look`, `Anim`, Schriftsätze |
| `ui/board` | Spielbrett mit `BoardSkin` je Designwelt, `GestureConfig` (alle Schwellwerte), Overlays (Übergabe, heimliches Prüfen, Zweifel-Animation) |
| `ui/screens` | Splash, Hauptmenü, Assistent (8 Schritte), Spiel, Online-Lobby, Statistik, Einstellungen (`SettingsScreen.kt`, 5 Reiter), Regeln, Kategorien, Über |
| `audio` | prozedural erzeugte Effekte und zwei Musikstücke (Menü/Spiel) über `AudioTrack`, Audio-Fokus |

### server

`RoomManager` hält Räume im Speicher. Ablauf: `create`/`join` → Lobby-Einstellungen durch den
Host → `start` → der Server erzeugt das Spiel, prüft jeden `intent` mit `GameEngine.reduce`,
verteilt den neuen Zustand, spielt KI und Autopilot. `tick()` läuft jede Sekunde
(Host-Wechsel nach 10 s, Autopilot, Aufräumen nach 30 min).

## Datenfluss lokal

Geste → `GameAction` → `LocalSession.perform` → `GameEngine.reduce` → neuer `GameState`
(StateFlow) → Compose zeichnet neu → nach jeder Änderung wird gespeichert.

## Datenfluss online

Geste → `GameAction` → `OnlineClient.sendIntent(action, baseVersion, seq)` → Server prüft →
`state` an alle → `OnlineSession.state`.
