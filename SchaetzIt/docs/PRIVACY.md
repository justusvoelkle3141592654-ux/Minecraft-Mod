# Datenschutz

- Keine Werbung, kein Tracking, keine Analyse-Bibliotheken, keine Konten.
- Gespeichert wird nur im privaten App-Speicher: Einstellungen, Statistik/Verlauf,
  ein laufendes Spiel, eine zufällige Geräte-ID (für das Wiederverbinden online).
- Berechtigungen: `INTERNET` und `ACCESS_NETWORK_STATE` (Online-Modus), `VIBRATE` (Haptik).
- Online-Modus: Spielername, Farbe, Geräte-ID und Spielzüge gehen an den Server, den du selbst
  einträgst. Der mitgelieferte Server speichert nichts auf Datenträgern; Räume werden nach
  30 Minuten ohne Aktivität aus dem Speicher gelöscht. Vor dem ersten Online-Spiel zeigt die
  App einen Hinweis, der bestätigt werden muss.
- Beim Übergabe-Bildschirm und beim heimlichen Prüfen ist `FLAG_SECURE` gesetzt
  (keine Screenshots, verdeckte Vorschau im App-Wechsler).
- Export/Import (Einstellungen → Daten) schreibt bzw. liest eine JSON-Datei an einem Ort, den du wählst.
- Löschen: Einstellungen → Daten (Spielstand, Statistik, Einstellungen) oder App-Daten in Android löschen.
