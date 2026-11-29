# Testbericht Version 3.0.0

Stand: 29.11.2026. Letzter vollständiger Lauf:
`./gradlew clean :core:test :server:test :app:testDebugUnitTest :app:lintRelease :app:assembleRelease`
sowie `./gradlew :core:simulate`.

## Ergebnis

| Modul | Tests | Fehlgeschlagen |
|---|---|---|
| core | 57 | 0 |
| server | 13 | 0 |
| app (JVM + Robolectric) | 27 | 0 |
| **Summe** | **97** | **0** |
| KI-Simulation | 10.000 Partien + 4 000 V3-gegen-V2-Partien + 1 000 Experte-gegen-Einfach | 0 Abstürze, 0 ungültige Zustände |

Android Lint (Release): 0 Fehler, 6 Warnungen (Kleinigkeiten wie ein unnötiger SDK-Check und ein
fehlendes monochromes Launcher-Icon).

## Neu in 3.0.0 getestet

- **Sortierung (core, `V3Test`):** Der Sortierplaner sortiert 2 000 zufällige Reihen korrekt und
  bewegt jedes Klötzchen höchstens einmal; automatische Sortierung ist nur bei offenem Fenster
  nach berechtigtem Zweifel erlaubt, nicht beim Schätzen; die geplanten Züge werden von der
  Engine akzeptiert.
- **Sortierung (UI, Robolectric):** Auto-Sortierung ordnet nach einem berechtigten Zweifel die
  Reihe von selbst, den Balken legt weiterhin der Spieler zurück; mit „Bestätigung“ passiert
  nichts, bis „Automatisch sortieren“ getippt wird; ohne Auto-Sortierung bleibt die Reihe unverändert.
- **Öffentliches Gedächtnis:** Ein Zweifel macht die Reihenfolge öffentlich (`knownOrder`) und wird
  protokolliert (`doubtLog`); in der nächsten Runde wird das Gedächtnis geleert.
- **KI:** alle fünf geforderten Merkmale vorhanden; die KI behandelt öffentlich aufgedeckte Paare als
  sicher (V2 nicht); das Gegnermodell schätzt Reihen unzuverlässiger Spieler häufiger als falsch
  ein (Einfach nutzt es nicht); höhere Stufen beurteilen Reihen besser.
- **Speicherung:** Design-, Animations- und Spieleinstellungen bleiben nach Neustart erhalten;
  „Animationen reduzieren“ aus 2.0.0 wird zur Stufe „Reduziert“.
- **Design:** die drei Welten liefern unterschiedliche Farben und Materialien; Akzent, Hintergrund
  und Helligkeit werden angewendet.
- **Animationen:** Stufen und Einzelschalter wirken unabhängig (z. B. Partikel aus, Siegereffekte an);
  Intro abschaltbar (App geht direkt ins Menü).
- **Fragen:** 1065 Karten bestehen den Validator inkl. der datenbankweiten Duplikatprüfung.

## Simulation (Auszug, siehe SIMULATION.md)

| Stufe | KI V3 gewinnt | KI V2 gewinnt |
|---|---|---|
| Einfach | 42,9 % | 50,2 % |
| Normal | 49,6 % | 44,9 % |
| Schwer | 55,6 % | 37,9 % |
| Experte | 56,2 % | 35,4 % |

Experte schlägt Einfach in 97,5 % der Partien. Zweifel berechtigt: Einfach 36 %, Experte 65 %.

## Während der Arbeit gefundene und behobene Fehler

- Sortierplaner: Indizes der längsten aufsteigenden Teilfolge auf die falsche Liste abgebildet
  (hätte bei der automatischen Sortierung zu einem Absturz geführt) – durch den Permutationstest gefunden.
- Generator: doppelte Karten-IDs bei Erweiterungsvarianten; Ähnlichkeitsgruppen über Kategorien hinweg.

## Manuell geprüft

- Release-APK: `apksigner verify` gültig (Schema v2), Zertifikat identisch mit 1.0.0/2.0.0;
  `apkanalyzer`: versionCode 3, versionName 3.0.0, minSdk 26, targetSdk 35.
- Screenshots der drei Designwelten (hell/dunkel), Einstellungsreiter, Auto-Sortierung durchgesehen.

## Nicht getestet

- **Kein echtes Gerät, kein Emulator** – alle UI-Tests mit Robolectric (simulierte Berührungen und
  Darstellung). Ungeprüft: echtes Gestengefühl, Flüssigkeit/Bildrate auf schwachen Geräten
  (insbesondere „Maximum“ mit vielen Partikeln und die Glas-Unschärfe ab Android 12), Audio, Haptik.
- Online über echtes Netz mit mehreren Geräten (nur localhost), Docker.
- Update einer installierten 2.0.0 mit echten Daten.
- TalkBack/Screenreader.
- Inhaltliche Richtigkeit der Kartenwerte: alle 1065 Karten sind „needs-review“.
