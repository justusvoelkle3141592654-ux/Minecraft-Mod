# Wie ändere ich …?

| Was | Wo |
|---|---|
| Punktwerte, Standard-Regeln, Spielerzahl | `core/.../model/GameModel.kt` → `RuleConfig` (Standardwerte), Assistent Schritt 6 |
| Spielablauf / Phasen | `core/.../engine/GameEngine.kt` (`reduce`); danach `./gradlew :core:test` |
| KI-Stärke, Denkzeit, Persönlichkeiten | `core/.../ai/Ai.kt` (`AiPersonas`, Rauschwerte je Stufe, `thinkMillis`); Kontrolle: `./gradlew :core:simulate` |
| Fragen | `tools/qdata/*.py` → `python3 tools/build_questions.py` (siehe QUESTIONS_GUIDE.md) |
| Gesten-Schwellwerte | `app/.../ui/board/GestureConfig.kt` |
| Farben, Schriften, Größen | `app/.../ui/theme/Theme.kt` (`LightPalette`, `DarkPalette`, `Type`) |
| Texte (DE/EN) | direkt im Code über `tr("Deutsch", "English")`; Kategorienamen in `ui/board/Format.kt` |
| Sounds und Musik | `app/.../audio/SoundEngine.kt` (prozedural erzeugt) |
| Server-Zeiten (Host-Wechsel, Aufräumen) | `server/.../RoomManager.kt` (Konstruktor), Autopilot-Zeit pro Raum in `LobbySettings` |
| Server-Port | Umgebungsvariable `PORT` |
| Wiederverbindungs-Wartezeiten | `app/.../online/OnlineClient.kt` (`backoffMillis`) |
| Online-Protokoll | `core/.../protocol/Protocol.kt` – bei inkompatiblen Änderungen `Protocol.VERSION` erhöhen |
| Speicherformat Spielstand | `app/.../data/Storage.kt` – bei Änderungen `SavedGame.SCHEMA_VERSION` erhöhen |
| Version der App | `app/build.gradle.kts` (`versionCode`, `versionName`) |
| Bibliotheksversionen | `gradle/libs.versions.toml` |
