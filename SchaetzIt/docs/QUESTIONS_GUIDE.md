# Fragen-Datenbank: Aufbau und Pflege

## Stand

498 Karten in 12 Kategorien (je 41–43), Schwierigkeit 1/2/3: 135 / 196 / 167 Karten
(27 % / 39 % / 34 %; Vorgabe „ca. 30/40/30“). Jede Karte hat 9–12 Begriffe; pro Runde werden
9 davon gezogen. Dateien: `questions/<kategorie>.json` (Schema-Version 2).

**Alle Karten tragen `"verification": "needs-review"`.** Die Werte stammen aus Faktentabellen
in `tools/qdata/*.py`, die aus allgemeinem Wissen erstellt wurden. Zu jeder Karte ist eine
konkrete Quelle angegeben, gegen die geprüft werden kann – die Werte wurden aber **nicht einzeln
gegen diese Quellen abgeglichen**. Liste: `docs/QUESTIONS_REVIEW.md`.

## Regeln (automatisch geprüft durch `QuestionValidator`, Test `QuestionDatabaseTest`)

- Benachbarte Werte (in Sortierreihenfolge) liegen mindestens 8 % auseinander, bei Jahreszahlen
  mindestens 2 Jahre – damit kleine Abweichungen zwischen Quellen die Reihenfolge nicht ändern.
- Keine doppelten Begriffe auf einer Karte, keine doppelten IDs.
- Einheit steht im Feld `unit`, nicht im Begriff; Begriffsnamen ohne Zahlen-Einheiten.
- Quelle mit Titel und Herausgeber, keine generischen Angaben wie „Wikipedia“ allein.
- ≥ 40 Karten pro Kategorie, ≥ 480 insgesamt.

## Neue Karten hinzufügen

1. Faktentabelle in `tools/qdata/<kategorie>.py` ergänzen (Name DE/EN, Wert, Quelle).
2. `python3 tools/build_questions.py` → schreibt `questions/*.json` und `docs/QUESTIONS_REVIEW.md`.
3. `./gradlew :core:test` → der Validator meldet Verstöße mit Karten-ID.

Direktes Bearbeiten der JSON-Dateien ist möglich, wird aber beim nächsten Generatorlauf überschrieben.

## Karte als geprüft markieren

Wert gegen die angegebene Quelle prüfen, ggf. korrigieren, dann `"verification": "verified"`
setzen lassen: Karten-ID in `tools/verified_ids.txt` eintragen und `python3 tools/build_questions.py`
erneut ausführen.
