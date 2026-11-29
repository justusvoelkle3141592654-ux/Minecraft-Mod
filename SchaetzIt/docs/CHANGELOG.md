# Changelog

## 3.0.0

- Drei Designwelten (Premium Glas, Bunte Party, Minimal), jeweils hell/dunkel; Personalisierung mit Live-Vorschau (Akzent, Hintergrundfarbe und -gestaltung, Transparenz, Glas, Schatten, Kartenaussehen, Rundungen, Partikel, Helligkeit).
- Einstellungen in fünf Reitern (Allgemein, Design, Animationen, Spiel, Audio & Haptik).
- Animationsstufen Reduziert/Normal/Ausführlich/Maximum, Geschwindigkeit, acht einzeln schaltbare Effekte; viele neue Animationen (siehe FEATURES_V3.md).
- Sortieroptionen: automatische Sortierung (nur regelneutral: nach berechtigtem Zweifel und in der Auflösung), Sortieranimation und -geschwindigkeit, Bestätigung, Einrasten, Hilfslinien, Positionshinweise.
- 1065 Karten in 16 Kategorien (neu: Fahrzeuge, Weltraum, Bauwerke, Körper & Gesundheit); datenbankweite Duplikatprüfung.
- KI V3: 11 Persönlichkeiten mit Merkmalen, Gedächtnis für öffentlich aufgedeckte Reihenfolgen, Gegnermodell, Spielstand-Strategie; Vergleich mit V2 in SIMULATION.md.
- Größeres Spielfeld, kompaktere Leisten.
- Statistik: Gewinnquote, Gesamtpunkte, persönliche Entwicklung, häufig gespielte Kategorien, animierte Diagramme.
- Behoben (durch neue Tests gefunden): Sortierplaner bildete Indizes auf die falsche Liste ab.
- Spielstand-Schema 3 und Online-Protokoll 3 (ältere Spielstände werden verworfen; Server mitaktualisieren).

## 2.0.0

Grundlage: Audit von 1.0.0 mit 21 Befunden (AUDIT_V1.md); alle Punkte unten beziehen sich darauf.
Entfernt: Karten mit Kennzahlen statt Schätzwerten (Telefonvorwahl, Ordnungszahl).

**Spiellogik und KI**
- Core in Pakete `model`, `engine`, `ai`, `protocol`, `questions`, `stats` aufgeteilt; Engine als reine Reducer-Funktion mit Seed.
- Pro Runde werden 9 von 9–12 Begriffen einer Karte gezogen (mehr Abwechslung).
- KI: 8 Persönlichkeiten, Rauschen 3,0 / 1,8 / 1,35 / 1,15 je Stufe, Denkzeit 0,8–2,5 s; Simulation mit 10.000 Partien (SIMULATION.md).

**Fragen**
- 498 statt 62 Karten, ≥ 40 pro Kategorie, Validator (8 % Mindestabstand, Quellenpflicht, Einheiten), Prüfliste.

**Online**
- Server ist jetzt autoritativ (prüft Züge, spielt KI und Autopilot), Sequenznummern, Zustandsversionen,
  Heartbeat, Backoff 1–15 s, Autopilot nach 60 s, Aufräumen nach 30 min, `/health`, Start-Skripte, Docker-Compose.
- Datenschutzhinweis vor dem ersten Online-Spiel, Verbindungstest, Fehlerbildschirm mit „Erneut versuchen“ / „Offline gegen KI“.

**Bedienung und Oberfläche**
- Gesten mit Fling, Neigung, Einrasten, Zielzonen-Leuchten, Wackeln; zentrale `GestureConfig`; alternative Tastensteuerung.
- Querformat-Layout, Splash-Animation, neues Hauptmenü, Assistent in 8 Schritten mit gemerkten Eingaben.
- Übergabe-Bildschirm mit 0,6 s Halten, heimliches Prüfen „gedrückt halten“, FLAG_SECURE.
- Statistik mit Filtern (Zeitraum, Modus), Balken-, Linien- und Ringdiagrammen, Rundenverlauf, Top 10, Spieldetails mit Dauer.
- Einstellungen: getrennte Lautstärken, Barrierefreiheit (Textgröße, große Bedienelemente), Profil, Standard-Kategorien,
  Server-Test, Export/Import, Zurücksetzen. Regeln als Seiten mit kleinen Animationen. Kategorien mit Beispielreihe.
- Zwei Musikstücke (Menü/Spiel), Audio-Fokus.
- Spielstand mit Schema-Version; inkompatible Stände werden verworfen und gemeldet.

## 1.0.0
- Erste Version; Nachbesserung: Taste ohne Größe, veraltete Gesten-Handler, Autopilot-Auslösung.
