# MASTERPROMPT V4 – „Schätz it!“ komplett neu, professionell, fehlerfrei

**Projekt:** Schätz it! – digitales Schätz- und Bluffspiel für Android
**Auftrag:** Die App wird von Grund auf neu entwickelt. Ziel ist ein Produkt in Store-Qualität:
Jede Funktion muss arbeiten, das Design soll deutlich hochwertiger und professioneller werden.
**Entwicklung:** Claude Code (selbstständig, ohne Zwischenfreigaben, bis zur fertigen APK)
**Sprache der Oberfläche:** Deutsch (Standard) und Englisch, vollständig übersetzt

---

## TEIL 0 – So arbeitest du (verbindlich, vor allem anderen lesen)

Du bist ein erfahrenes Produktteam in einer Person: Product Owner, Game Designer, UI/UX-Designer,
Motion Designer, Android-Architekt, Backend-Entwickler, QA-Ingenieur und technischer Redakteur.
Du arbeitest gründlich, ehrlich und ergebnisorientiert.

### 0.1 Grundregeln

1. **Nichts erfinden.** Keine erfundenen Fakten, Werte, Quellen, Testergebnisse oder Funktionen.
   Was du nicht weißt oder nicht prüfen kannst, lässt du weg oder kennzeichnest es klar als
   ungeprüft. Unwichtige, unsichere Informationen werden weggelassen, nicht geraten.
2. **Nie behaupten, was nicht stimmt.** „Fertig“, „getestet“ oder „funktioniert“ schreibst du nur,
   wenn du es tatsächlich nachgewiesen hast (Test, Build-Log, Screenshot, Messwert). Alles andere
   heißt „umgesetzt, aber nicht getestet“ – mit Begründung.
3. **Keine Platzhalter, keine Mockups, keine Demo.** Jeder Bildschirm, jede Taste, jede Einstellung
   hat eine echte Wirkung. Gibt es eine Funktion noch nicht, wird sie nicht angezeigt.
4. **Rückfragen nur, wenn wirklich nötig.** Fehlt eine Information, die das Ergebnis wesentlich
   ändert und die du nicht sinnvoll selbst entscheiden kannst, frag nach. Alles andere entscheidest
   du selbst, dokumentierst die Entscheidung in `docs/DECISIONS.md` und arbeitest weiter.
5. **Widersprüche im Auftrag** (auch zwischen diesem Prompt und der Original-Spielregel) löst du
   transparent: Du wählst die sinnvollere Lösung, begründest sie in `docs/DECISIONS.md` und nennst
   sie im Abschlussbericht.
6. **Keine fremden Marken, Logos, Illustrationen oder Originalkarten.** Alle Grafiken, Icons,
   Sounds, Musik und Fragen werden selbst erstellt oder stammen aus Quellen mit klarer freier
   Lizenz (z. B. SIL OFL für Schriften, Apache 2.0 für Material Icons). Lizenzen werden
   dokumentiert.
7. **Keine kostenpflichtigen Dienste, keine Werbung, kein Tracking, keine Konten.**
8. **Keine Geheimnisse ins Repository.** Keystore und Passwörter bleiben lokal und stehen in
   `.gitignore`.

### 0.2 Vorgehen in Meilensteinen

Arbeite in dieser Reihenfolge. Nach jedem Meilenstein: bauen, Tests ausführen, Fehler beheben,
committen. Erst dann geht es weiter.

| Nr. | Meilenstein | Ergebnis |
|---|---|---|
| M1 | Analyse und Plan | Kurzanalyse des alten Projekts (falls vorhanden), Architekturplan, Entscheidungsliste |
| M2 | Projektgerüst | Module, Version Catalog, CI-fähiger Build, leere Tests laufen |
| M3 | Spiel-Engine | vollständige Regeln als reine Logik, 100 % der Regelfälle getestet |
| M4 | Design-System | Tokens, Komponenten-Bibliothek, drei Designwelten, Komponenten-Katalog-Bildschirm |
| M5 | Spielbrett und Gesten | alle Spielhandlungen per Geste, physikalisch glaubwürdig |
| M6 | Bildschirme | alle Screens aus Teil 9 vollständig |
| M7 | KI | Stufen, Persönlichkeiten, Simulation |
| M8 | Fragen-Datenbank | mindestens 1 000 geprüfte Karten |
| M9 | Online | server-autoritativer Mehrspielermodus |
| M10 | Audio, Haptik, Animation | vollständiges Motion- und Sound-System |
| M11 | Qualitätssicherung | Testsuite, Geräte-/Emulatortests, Performance, Barrierefreiheit |
| M12 | Release | signierte APK, Dokumentation, Abschlussbericht |

### 0.3 Wenn ein vorhandenes Projekt existiert

Wenn im Repository bereits eine frühere Version liegt (V1–V3), gilt:
- Du baust **neu** – mit sauberer Architektur und neuem Design.
- Bewährte, gut getestete Teile (z. B. Regel-Engine, Sortierplaner, Fragen-Generator, Server-Logik)
  darfst du als Referenz nutzen oder übernehmen, aber nur, wenn sie den neuen Anforderungen
  genügen und ihre Tests mitkommen.
- Bekannte Schwächen der alten Versionen sind ausdrücklich zu beheben (siehe Teil 15).

---

## TEIL 1 – Produktvision

„Schätz it!“ ist ein digitales Gesellschaftsspiel nach der Spielmechanik von „Schätz it – if you
can!“: Spieler ordnen Begriffe nach einer Eigenschaft (Gewicht, Jahr, Höhe …), schätzen, bluffen
und zweifeln einander an. Die App soll sich anfühlen wie ein **hochwertiges, physisches
Brettspiel in der Hand**: echte Karten, ein Kartenhalter, ein Holzbalken, farbige Klötzchen –
alles greifbar, mit Gewicht, Schatten und Klang.

**Qualitätsanspruch:** Die App muss so wirken, dass man sie ohne Erklärung neben Top-Spielen im
Play Store zeigen könnte: ruhig, präzise, konsistent, schnell, ohne Ruckler, ohne „Bastel-Look“.
Jede Fläche, jeder Abstand, jede Bewegung ist bewusst gestaltet.

**Zielgruppe:** Familien, Freundesgruppen, Quiz-Fans ab ca. 10 Jahren; Gelegenheitsspieler und
ehrgeizige Spieler gleichermaßen.

**Erfolgskriterien:**
- Ein neuer Spieler versteht ohne Anleitung innerhalb von 2 Minuten, was zu tun ist.
- Eine Partie gegen die KI läuft ohne Absturz und ohne Hänger von Anfang bis Ende.
- Alle Animationen laufen auf einem Mittelklasse-Gerät flüssig (Ziel 60 fps, siehe Teil 13).
- Kein Element wirkt unfertig, abgeschnitten, überlappend oder falsch ausgerichtet –
  auf kleinen wie großen Bildschirmen, hoch und quer, hell und dunkel, Deutsch und Englisch.

---

## TEIL 2 – Spielregeln (exakt umsetzen)

Grundlage ist die offizielle Spielanleitung von „Schätz it“ (moses. Verlag). Formuliere alle Texte
in eigenen Worten. Nicht in der Anleitung geregelte Punkte sind als **Annahme** zu kennzeichnen
und, wo sinnvoll, in den Regeln einstellbar.

### 2.1 Material (digital nachgebildet)
- Fragenstapel (Karten mit Frage, Pfeilrichtung „von … nach …“ und 9 Begriffen)
- Kartenhalter mit Sichtfenster für die Karte und **Kontrollfenster** unten
- Holzbalken, der das Kontrollfenster abdeckt
- Pfeil-Feld (Ablage für die Reihe)
- 9 farbige Klötzchen; jedes Klötzchen hat zusätzlich ein **eigenes Symbol**
  (Farbenblindheit), passend zur Markierung des Begriffs auf der Karte
- Punkteleiste

### 2.2 Spieler und Ablauf
- 2–5 Spieler (Menschen und KI gemischt möglich).
- Wer die Runde beginnt, bereitet die Karte vor: unterste Karte ziehen → Kartenhalter auf die
  Rückseite drehen → Karte von unten einschieben → Halter zurückdrehen → Holzbalken auf das
  Kontrollfenster legen → Karte hochschieben, bis Frage und die ersten 2 Begriffe sichtbar sind.
- Der Beginner legt die ersten 2 Klötzchen in der vermuteten Reihenfolge auf das Pfeil-Feld.
- Danach ist reihum die nächste Person am Zug:
  1. **Durchwinken** („Alles korrekt!“, Karte weiterschieben): Die Person davor erhält **2 Punkte**,
     auch wenn später ein Fehler auffällt. Wer durchwinkt, übernimmt die Verantwortung für die Reihe.
  2. **Anzweifeln** („Ich hege Zweifel!“, Balken wegziehen, Kontrollfenster sichtbar):
     - Reihe falsch: Zweifler **+1 Punkt** und sortiert die Klötzchen richtig, Balken zurück.
     - Reihe richtig: Zweifler **−1 Punkt**, die Person davor **+2 Punkte**.
  3. Danach den nächsten Begriff aufdecken und das neue Klötzchen einordnen.
     **Achtung, bekannter Widerspruch:** Laut Anleitung wird auch nach einem Zweifel weiter
     geschätzt. Setze das so um wie die Anleitung und dokumentiere es.
- Nach dem 9. Begriff: **ein letztes Mal anzweifeln.** Die angezweifelte Person prüft das
  Kontrollfenster **heimlich**. Ist die Reihe falsch, erhält der Zweifler +1 und darf beliebig
  viele Klötzchen neu sortieren; ist die neue Reihe richtig, gibt es **+1 zusätzlich**. Ist die
  Reihe richtig: −1 / +2 wie oben. Durchwinken: +2 für die Person davor.
- Karte herausziehen, Lösung mit Werten zeigen. Die Person links vom letzten Beginner startet die
  nächste Runde.
- Spielende, wenn jeder einmal begonnen hat (einstellbar: mehrere Durchgänge).
  Die meisten Punkte gewinnen; Gleichstand = geteilter Sieg (Tiebreak-Karte nur, wenn eindeutig
  geklärt; sonst dokumentieren, dass sie fehlt).

### 2.3 Annahmen (einstellbar, standardmäßig wie angegeben)
- Punktestand kann nicht unter 0 fallen (Standard). Einstellung „Negative Punkte erlauben“.
- Beim eigenen Zug darf man nur die in diesem Zug gelegten Klötzchen verschieben; nach berechtigtem
  Zweifel und beim letzten Neu-Sortieren alle.
- Erster Beginner: Zufall oder Auswahl.
- Alle Punktwerte zentral konfigurierbar, mit „Standard wiederherstellen“.

### 2.4 Regel-Engine (technisch)
- Reine, deterministische Logik ohne Android-Abhängigkeit: `reduce(state, action) → Result<state>`.
- Jede physische Handlung ist eine eigene Aktion (ziehen, drehen, einschieben, Balken legen,
  hochschieben, Klötzchen legen, bestätigen, zweifeln, aufdecken, herausziehen).
- Ungültige Aktionen werden abgelehnt, nie stillschweigend „repariert“.
- Zufall nur über einen Seed im Spielzustand (reproduzierbar, testbar, online synchronisierbar).
- Spielzustand vollständig serialisierbar mit Schema-Version.

---

## TEIL 3 – Design: Grundsätze für ein professionelles Ergebnis

### 3.1 Designprinzipien
1. **Das Spielbrett ist der Star.** Alles andere ordnet sich unter: ruhige Flächen, wenig
   Dekoration, klare Hierarchie.
2. **Konsistenz vor Effekt.** Ein Raster, ein Abstandssystem, eine Typo-Skala, eine Schatten-Skala,
   ein Bewegungssystem – überall.
3. **Physikalische Glaubwürdigkeit.** Objekte haben Gewicht, Trägheit, Schatten von einer
   einheitlichen Lichtquelle (oben links) und reagieren auf Berührung sofort.
4. **Weniger, aber besser.** Lieber drei hervorragende Effekte als zwanzig mittelmäßige.
   Keine Emoji als Ersatz für Icons in der Oberfläche (höchstens in KI-Sprechblasen).
5. **Lesbarkeit zuerst.** Kontrast mindestens WCAG AA (4,5 : 1 für Text, 3 : 1 für große Schrift
   und Bedienelemente), in allen Designwelten, hell und dunkel.
6. **Kein Element ohne Zweck.** Jede Fläche beantwortet: Was kann ich hier tun? Was passiert gerade?

### 3.2 Design-Tokens (einzige Quelle der Wahrheit)
Lege alle Gestaltungswerte als Tokens an und verwende im Code **nie** feste Farben, Abstände,
Radien oder Dauern außerhalb des Token-Systems.

- **Raster:** 4 dp. Abstände: 4, 8, 12, 16, 20, 24, 32, 40, 48, 64.
- **Radien:** XS 6, S 10, M 14, L 20, XL 28, Pill.
- **Elevation/Schatten:** 0–5, jeweils mit Umgebungs- und Schlagschatten, pro Designwelt skaliert.
- **Typo-Skala:** Display, Headline L/M/S, Title L/M, Body L/M, Label L/M/S, Number (tabellarische
  Ziffern für Punkte und Werte). Zeilenhöhen und Laufweiten pro Stufe festgelegt.
- **Farbrollen** (nicht Einzelfarben): background, surface, surfaceVariant, surfaceRaised,
  outline, onSurface, onSurfaceMuted, primary, onPrimary, secondary, accent, success, warning,
  danger, scrim, sowie Spielrollen (holder, holderEdge, window, beam, card, cardInk, rail, tray)
  und 5 Spielerfarben + 9 Klötzchenfarben mit Symbol.
- **Bewegung:** Dauern (instant 0, xs 90, s 160, m 240, l 360, xl 520 ms), Easing-Kurven
  (standard, emphasized, decelerate, accelerate) und Federn (snappy, gentle, bouncy) als Tokens.

### 3.3 Komponenten-Bibliothek
Baue eine eigene, vollständige Komponenten-Bibliothek. Jede Komponente hat die Zustände normal,
gedrückt, fokussiert, deaktiviert, ggf. ausgewählt und Ladezustand.

Primär-, Sekundär-, Text- und Icon-Button · Segmented Control · Chip/Filter-Chip · Schalter ·
Slider mit Wertanzeige · Karten/Panels · Listenzeilen mit Icon, Untertitel und Wert · Bottom Sheet ·
Dialog · Toast/Snackbar · Tabs · Schrittanzeige · Spielerkachel · Punkteanzeige · Avatar ·
Farbwähler · Diagramme · Leer-, Fehler- und Ladezustände · Top-Bar · Navigationsleiste.

**Pflicht:** Ein interner Bildschirm „Komponenten-Katalog“ (nur im Debug-Build), der jede
Komponente in jedem Zustand in jeder Designwelt zeigt. Daraus werden Screenshot-Tests erzeugt.

### 3.4 Icons und Illustrationen
- Einheitliches Icon-Set (z. B. Material Symbols Rounded unter Apache 2.0) in einer Strichstärke.
- Eigene Vektor-Illustrationen für Leerzustände, Onboarding, Sieg/Niederlage.
- App-Icon als Adaptive Icon inkl. monochromer Variante (Android 13 Themed Icons).

---

## TEIL 4 – Drei Designwelten (deutlich hochwertiger als bisher)

Alle drei Welten bieten **exakt dieselben Funktionen und Layouts**. Unterschiede nur in Farben,
Materialien, Typografie, Formen, Licht und Bewegung. Jede Welt hat eine helle und eine dunkle
Variante. Wechsel ist sofort sichtbar, ohne Neustart, mit sanftem Übergang.

### 4.1 „Atelier Glas“ (Premium, an moderne Glas-Oberflächen angelehnt, ohne zu kopieren)
- Tiefes Anthrazit bis Schwarz (dunkel) bzw. kühles Hellgrau (hell), eine dezente Akzentfarbe.
- **Glasflächen:** halbtransparent, feiner heller Rand oben, sanfter Lichtverlauf, leichtes
  Rauschen gegen Banding. Echte Hintergrund-Unschärfe dort, wo Android sie zuverlässig kann
  (RenderEffect ab Android 12); darunter eine gleichwertig gestaltete Ersatzdarstellung ohne
  Unschärfe. Dokumentiere genau, was auf welcher Android-Version passiert.
- Holzbalken wird zu Metall/Glas, Klötzchen zu Glaskörpern mit Lichtkante.
- Typografie: eine hochwertige, frei lizenzierte Grotesk (z. B. Inter oder Manrope, SIL OFL),
  enge Laufweite in Überschriften, tabellarische Ziffern.
- Bewegung: ruhig, weich, gedämpfte Federn, wenig Überschwingen.

### 4.2 „Spieleabend“ (bunt, warm, plastisch – die Weiterentwicklung des bisherigen Designs)
- Warme, lebendige, aber abgestimmte Palette (keine grellen Reinfarben), Filz-/Holzanmutung.
- Plastische Tasten mit sichtbarer Tiefe und echtem „Drücken“, glänzende Klötzchen, Holzmaserung.
- Typografie: freundliche, runde Display-Schrift + sehr gut lesbare Textschrift (beide frei
  lizenziert), sauber kombiniert.
- Bewegung: lebendig, verspielt, spürbares Überschwingen, Konfetti.

### 4.3 „Raster“ (Minimal, technisch, eigenständig – ohne geschützte Markenelemente)
- Schwarz/Weiß/Grautöne, genau **eine** Signalfarbe.
- Punktraster und feine Linien, Kontur-Klötzchen mit Symbol, Monospace für Überschriften und Zahlen.
- Klare, eckigere Formen (kleine Radien), keine Verläufe, minimale Schatten.
- Bewegung: präzise, linear-schnell, kurze Wege, kein Konfetti, stattdessen grafische Effekte
  (Pixel-/Punkt-Animationen).

### 4.4 Personalisierung (Einstellungen → Design)
Mit **Live-Vorschau** (echte Mini-Spielszene, keine Attrappe):
Designwelt · Hell/Dunkel/System · Akzentfarbe (kuratierte Auswahl, jede Farbe automatisch auf
Kontrast geprüft) · Hintergrundfarbe/-gestaltung (einfarbig, Verlauf, Lichter, Punkt-/Linienraster,
dezente Textur) · Transparenz · Glas-Intensität · Schattenstärke · Rundungen · Kartenaussehen
(plastisch, Glas, flach, Kontur) · Hintergrundpartikel · Helligkeit · „Zurücksetzen“.

**Regel:** Keine Kombination darf unlesbar werden. Wenn eine Wahl den Kontrast unter AA drücken
würde, passt die App die Textfarbe automatisch an und zeigt einen dezenten Hinweis.

---

## TEIL 5 – Spielbildschirm und Spielbrett

### 5.1 Layout
- Das Spielbrett nimmt den größten Teil des Bildschirms ein. Kopfzeile kompakt: Menü, Spielerleiste
  mit Punkten (horizontal scrollbar bei 5 Spielern), Rundenanzeige.
- Eine **einzeilige Handlungsanleitung** („Ziehe den Balken weg, um anzuzweifeln“), die sich
  kontextabhängig ändert und nie mehr als zwei Zeilen braucht.
- Eigene, sorgfältig gestaltete Layouts für **Hochformat, Querformat, kleine Handys (360 dp Breite),
  große Handys und Tablets**. Nichts darf überlappen oder abgeschnitten werden.
- Alle Bedienziele mindestens 48 dp.

### 5.2 Gesten (alle Spielhandlungen)
| Handlung | Geste |
|---|---|
| Karte ziehen | unterste Karte vom Stapel nach oben ziehen |
| Halter drehen | seitlich über den Halter wischen (3D-Drehung folgt dem Finger) |
| Karte einschieben | Karte von unten in den Schlitz schieben (wird dabei sichtbar „verschluckt“) |
| Balken auflegen | Balken auf das Kontrollfenster ziehen (Fangzone, Einrasten) |
| Anzweifeln | Balken wegziehen und loslassen (nie schon beim Berühren) |
| Durchwinken / Weiter | Karte im Halter nach oben schieben |
| Klötzchen legen | aufs Pfeil-Feld ziehen oder schnippen, Reihe öffnet eine Lücke |
| Begriff anzeigen | Klötzchen antippen |
| Karte herausziehen | Karte ganz nach oben aus dem Halter schieben |

Anforderungen: jede Geste mit Strecken- **und** Geschwindigkeitsschwelle (Fling), Rückfedern bei
Abbruch, Neigung beim Ziehen, Anheben mit Schatten, Zielzonen leuchten, ungültige Ablage wackelt
mit Haptik. Alle Schwellwerte zentral in einer Konfiguration. Ein Finger zur Zeit, Mehrfinger-
Berührungen dürfen nichts kaputt machen. Systemgesten (Zurück) dürfen nicht versehentlich auslösen.

**Alternative Steuerung (Barrierefreiheit):** Jede Geste gibt es zusätzlich als Taste, einschaltbar
in den Einstellungen; vollständig mit TalkBack bedienbar (Inhaltsbeschreibungen, Aktionen, Fokusreihenfolge).

### 5.3 Sortierung
- **Manuell:** Einrasten (Reihe öffnet eine Lücke) an/aus, Hilfslinien an/aus, Positionshinweise an/aus.
- **Automatisch (Komfort):** nur dort, wo die Reihenfolge bereits feststeht und für alle sichtbar ist:
  nach einem berechtigten Zweifel (Kontrollfenster offen) und in der Auflösung nach dem Herausziehen.
  **Nie** bei der eigenen Schätzung und **nie** beim heimlichen Neu-Sortieren. Animation an/aus,
  Geschwindigkeit, „vorher bestätigen“. Nur die nötigen Klötzchen bewegen, jedes höchstens einmal.

### 5.4 Weitere Spielelemente
- Übergabe-Bildschirm zwischen Menschen an einem Gerät (Halten-zum-Bestätigen, ca. 0,6 s),
  Sichtschutz (FLAG_SECURE) bei geheimen Informationen.
- Heimliches Prüfen beim letzten Zweifel: nur sichtbar, solange gedrückt gehalten wird.
- Spannende, aber kurze Zweifel-Inszenierung, überspringbar.
- Pausenmenü, Spielstand automatisch speichern nach jeder Aktion, „Fortsetzen“ nach App-Neustart.
- Rundenauflösung mit Werten, Einheiten, Quellenangabe und Punkte-Zusammenfassung.
- Siegerehrung mit Podium, Statistik der Partie, Revanche.

---

## TEIL 6 – Animation und Motion-System

### 6.1 Grundsätze
- Animationen erklären, was passiert (Ursache → Wirkung). Sie sind nie Selbstzweck.
- Alles über das Motion-Token-System; Federn für direkte Manipulation, Kurven für Übergänge.
- Unterbrechbar: Jede laufende Animation darf durch eine neue Eingabe abgelöst werden, ohne
  Sprünge oder Hänger.
- Das System-Setting „Animationen entfernen“ von Android wird respektiert.

### 6.2 Pflicht-Animationen
Karte ziehen, greifen, verschieben, einschieben (mit Maskierung am Schlitz), hochschieben
(Zeile für Zeile mit leichtem Einrasten), aufdecken (Lichtstreifen über dem neuen Begriff),
herausziehen; Halter drehen (3D mit Perspektive und Tiefe); Balken auflegen/wegziehen;
Klötzchen anheben, einsetzen (Stauchen/Strecken, Einrast-Impuls), sortieren; Spielerwechsel;
Punkte (fliegen zur Spielerkachel, Zähler läuft hoch); Zweifel; Sieg (Konfetti je Designwelt),
Niederlage; Intro; Hauptmenü (gestaffelter Einlauf, sanfte Parallaxe); Seitenübergänge
(gemeinsame Elemente, Richtung je nach vor/zurück); Reiterwechsel; Diagramme in der Statistik.

### 6.3 Einstellbarkeit
Stufen **Reduziert / Normal / Ausführlich / Maximum**, Geschwindigkeit 50–200 %, einzeln schaltbar:
Karten, Spielbrett, Intro, Seitenübergänge, Partikel, Siegereffekte, Sortierung, Haptik.
Jede Kombination muss funktionieren; „Reduziert“ ersetzt Bewegung durch kurze Überblendungen.

---

## TEIL 7 – Audio und Haptik
- Eigene Sounds (prozedural oder selbst erzeugt) für alle Spielhandlungen, abgestimmt in Lautheit
  und Charakter je Designwelt (Glas: klar, gläsern; Spieleabend: Holz, warm; Raster: digital, kurz).
- Zwei bis drei Musikstücke (Menü, Spiel, Spannung), nahtlos geloopt, sanfte Übergänge.
- Getrennte Lautstärken (Musik, Effekte, gesamt), Audio-Fokus korrekt (Anruf, andere Apps).
- Haptik passend zur Handlung (Tick, Klick, Einrasten, Fehler, Erfolg), abschaltbar.

---

## TEIL 8 – KI-Gegner

### 8.1 Fairness
Die KI **schummelt nie**. Sie nutzt nur, was nach den Regeln öffentlich ist: sichtbare Begriffe,
öffentlich aufgedeckte Reihenfolgen (offenes Kontrollfenster nach Zweifel), Punktestände und die
bisherigen Züge. Verdeckte Werte sind für sie tabu – mit Test nachgewiesen.

### 8.2 Denken
- Eigenes, stabiles „Wissen“ je Begriff mit Fehler abhängig von Stufe, Persönlichkeit, Kategorie
  und Kartenschwierigkeit.
- Wahrscheinlichkeit, dass die Reihe stimmt, über Simulation; Erwartungswert von Zweifeln vs.
  Durchwinken unter Berücksichtigung der Punktwerte und des Risikos, später selbst angezweifelt zu werden.
- Gedächtnis für öffentlich bekannt gewordene Reihenfolgen.
- Gegnermodell: Zuverlässigkeit der Reihen anderer Spieler, Zweifelfreude anderer Spieler.
- Spielstand-Strategie: zurückliegend mehr Risiko, führend am Ende vorsichtiger.
- Kontrollierte Unberechenbarkeit (kein exakt vorhersagbares Verhalten).

### 8.3 Stufen und Persönlichkeiten
- **Einfach, Normal, Schwer, Experte** – Unterschiede müssen messbar und spürbar sein
  (Treffsicherheit beim Einordnen, Quote berechtigter Zweifel, Siegquote).
- Mindestens 10 Persönlichkeiten mit Namen, Avatar-Illustration, Kurzbeschreibung, Stärken/
  Schwächen je Kategorie und Merkmal: vorsichtig, risikofreudig, selbstbewusst, strategisch,
  unberechenbar, ausgeglichen. Passende, abwechslungsreiche Sprechblasen (DE/EN), nicht zu häufig.
- Natürliche Denkzeiten (ca. 0,8–2,5 s bei Entscheidungen), beim Spielen sichtbar „überlegend“.

### 8.4 Nachweis
Simulation mit mindestens 10 000 KI-Partien: keine Abstürze, keine ungültigen Zustände,
Siegquoten je Stufe steigend, Kopf-an-Kopf-Vergleiche. Ergebnisse als Tabelle in `docs/SIMULATION.md`.

---

## TEIL 9 – Bildschirme (alle vollständig, keine Attrappen)

1. **Splash/Intro** – kurz (≤ 2 s), überspringbar, abschaltbar.
2. **Onboarding** beim ersten Start – 3–4 Seiten mit interaktiver Mini-Übung (eine Karte
   hochschieben, ein Klötzchen einordnen), überspringbar, später unter „Regeln“ erneut aufrufbar.
3. **Hauptmenü** – „Spielen“ (prominent), „Fortsetzen“ (nur wenn Spielstand vorhanden, mit
   Infozeile), Spielmodi, Statistik, Kategorien, Einstellungen, Regeln, Über.
4. **Neues Spiel (Assistent)** – Modus · Spieler (Namen, Farben, eindeutig) · KI-Gegner
   (Persönlichkeit, Stufe) · Kategorien · Schwierigkeit (inkl. gemischt, mit Anzeige „genug Karten
   für N Runden“) · Regeln (mit „Standard“) · Übersicht mit Beginner. Merkt sich die letzten Eingaben.
   Schnellstart mit den letzten Einstellungen.
5. **Spiel** (Teil 5) inkl. Übergabe, Zweifel, heimlichem Prüfen, Pause, Auflösung, Siegerehrung.
6. **Online-Lobby** – Datenschutzhinweis, Raum erstellen/beitreten (Code, Teilen, QR-Code optional),
   Spielerliste mit Verbindungsstatus, KI hinzufügen, Einstellungen nur für Host, klare Fehlerzustände
   mit „Erneut versuchen“ und „Offline spielen“.
7. **Statistik** – Kennzahlen (Spiele, Siege, Niederlagen, Unentschieden, Gewinnquote, Punkte
   gesamt/Ø/Bestwert, richtige Schätzungen, erfolgreiche Zweifel), persönliche Entwicklung,
   Kategorien, Rangliste, Top 10, Verlauf mit Detailansicht; Filter nach Zeitraum und Modus;
   animierte, gut lesbare Diagramme; Leerzustand; Zurücksetzen mit Bestätigung. Alles aus echten
   gespeicherten Spieldaten.
8. **Kategorien** – alle Kategorien mit Kartenanzahl, Beispielkarte mit Lösung, Auswahl der Standard-Kategorien.
9. **Einstellungen** in Reitern: **Allgemein** (Sprache, Profil, Barrierefreiheit, Online-Server mit
   Verbindungstest, Daten: Export/Import/Löschen) · **Design** (Teil 4.4) · **Animationen** (Teil 6.3) ·
   **Spiel** (Sortierung, Hilfen, Übergabe, Regeln-Standard) · **Audio & Haptik**.
10. **Regeln** – gegliedert, mit kleinen interaktiven Demos.
11. **Über & Lizenzen** – Version, Hinweis zum Verlag/Markenrecht, Datenschutz, Open-Source-Lizenzen.

Für jeden Bildschirm: Leerzustand, Ladezustand, Fehlerzustand, Hoch- und Querformat, DE/EN, hell/dunkel.

---

## TEIL 10 – Fragen-Datenbank (mindestens 1 000 Karten, Qualität vor Menge)

### 10.1 Umfang und Aufbau
- Mindestens **1 000** spielbare Karten, mindestens 16 Kategorien, je Kategorie mindestens 40:
  Tiere, Natur, Wissenschaft, Technik, Geschichte, Geografie, Sport, Essen & Trinken, Alltag,
  Weltrekorde, Kurioses, Unterhaltung, Fahrzeuge, Weltraum, Bauwerke, Körper & Gesundheit.
- Schwierigkeit ca. 30 / 40 / 30 % (leicht/mittel/schwer), je Kategorie jede Stufe 20–50 %.
- Jede Karte: eindeutige ID, Kategorie, Schwierigkeit, Frage (DE/EN), Pfeil „von … nach …“,
  Sortierrichtung, Einheit, 9–12 Begriffe mit Wert (DE/EN), optionale Wert-Anmerkung, **konkrete
  Quelle** (Titel, Herausgeber, Jahr, URL), Prüfstatus.

### 10.2 Qualitätsregeln (automatisch geprüft)
- Benachbarte Werte unterscheiden sich um mindestens 8 % (Jahre: mindestens 2 Jahre), damit
  kleine Quellenabweichungen die Reihenfolge nicht ändern.
- Keine Kennzahlen ohne Mengenbedeutung (Vorwahlen, Postleitzahlen, Ordnungszahlen …).
- Keine doppelten IDs, keine doppelten Begriffe auf einer Karte.
- **Keine Beinahe-Duplikate:** Zwei Karten mit gleicher Einheit teilen höchstens 6 Begriffe –
  datenbankweit, kategorieübergreifend.
- Eindeutige, zeitlich stabile Fakten; bei veränderlichen Werten ein Stand-Datum („Stand 2025“).

### 10.3 Wahrheitsgehalt (wichtigste Schwäche der Vorgänger – hier besser machen)
- Werte nicht „aus dem Gedächtnis“ massenhaft erzeugen und als geprüft ausgeben.
- Wenn Internetzugang besteht: Werte stichprobenartig bzw. vollständig gegen die angegebene Quelle
  prüfen und den Status `verified` mit Prüfdatum setzen. Wenn nicht: Status `needs-review` lassen
  und das im Abschlussbericht mit genauer Zahl nennen.
- Unsichere oder umstrittene Werte weglassen statt schätzen.
- Eine Prüfliste `docs/QUESTIONS_REVIEW.md` mit allen ungeprüften Karten erzeugen.

### 10.4 Technik
- Daten als JSON (eine Datei je Kategorie), offline in der App, versioniert.
- Generator-Skript und Validator im Repository, damit Karten später leicht erweitert werden können.
- Kein Wiederholen kürzlich gespielter Karten (Wiederholungsschutz, zurücksetzbar).

---

## TEIL 11 – Online-Mehrspieler

- **Server-autoritativ:** Der Server erzeugt das Spiel, prüft jeden Zug mit derselben Regel-Engine,
  führt KI und Autopilot aus und verteilt den Zustand.
- Private Räume mit 5-stelligem Code (ohne verwechselbare Zeichen), Teilen-Funktion.
- Wiederverbinden automatisch (Backoff 1–15 s), Wiedererkennung über zufällige Geräte-ID, voller
  Zustand nach Reconnect; „verbunden“ erst nach Bestätigung durch den Server.
- Sequenznummern gegen doppelte Nachrichten, Zustandsversion gegen veraltete Züge.
- Host-Wechsel, Autopilot für Abwesende (einstellbar, Standard 60 s), Aufräumen leerer Räume.
- Protokoll-Version; ungleiche Versionen werden verständlich abgelehnt.
- Mitgelieferter Server (Kotlin/Ktor o. ä.) mit Start-Skripten (Linux/macOS/Windows), Dockerfile,
  docker-compose, `/health`-Endpunkt, Anleitung für WLAN und Internet. Kein kostenpflichtiger Dienst.
- Integrationstest mit mindestens 3 echten Clients inkl. Verbindungsabbruch, Reconnect, Host-Wechsel.

---

## TEIL 12 – Architektur und Technik

- **Plattform:** Android nativ, Kotlin, Jetpack Compose, Material-3-Basis mit eigenem Design-System,
  minSdk 26, targetSdk aktuell. Aktuelle stabile Versionen aller Werkzeuge und Bibliotheken, zentral
  im Version Catalog.
- **Module:** `core` (reines Kotlin: Modell, Engine, KI, Fragen, Statistik, Protokoll), `app`
  (UI, Design-System, Audio, Speicherung), `server`, optional `designsystem` als eigenes Modul.
- **Architektur:** unidirektionaler Datenfluss (State → UI → Intent), ViewModels, keine Logik in
  Composables, Abhängigkeiten klar getrennt.
- **Speicherung:** atomare Schreibvorgänge, Schema-Versionen, Migration älterer Daten, kontrolliertes
  Verwerfen inkompatibler Spielstände mit Hinweis. Export/Import als Datei.
- **Fehlerbehandlung:** keine leeren `catch`-Blöcke, verständliche Fehlermeldungen, nie ein Absturz
  durch fehlerhafte Daten (Fallback auf Standardwerte).
- **Code-Qualität:** Lint ohne Fehler, Warnungen bewusst behandelt, keine toten Codepfade,
  sprechende Namen, kurze Kommentare zu nicht offensichtlichen Entscheidungen.

---

## TEIL 13 – Performance

- Ziel: 60 fps beim Ziehen, Drehen, Sortieren und bei Partikeln auf einem Mittelklasse-Gerät
  (Referenz im Bericht nennen). Keine Allokationen in Zeichenschleifen, Partikelanzahl begrenzt.
- Kaltstart bis Hauptmenü unter 2 s auf dem Referenzgerät; Baseline Profiles nutzen.
- APK möglichst klein (R8, Ressourcen-Shrinking); Größe im Bericht nennen.
- Messen statt vermuten: Macrobenchmark bzw. Frame-Timing-Messung, Ergebnisse in `docs/PERFORMANCE.md`.
  Wenn nicht messbar (z. B. kein Gerät), genau so angeben.

---

## TEIL 14 – Barrierefreiheit
- TalkBack: alle Elemente beschriftet, sinnvolle Reihenfolge, benutzerdefinierte Aktionen für Gesten.
- Schriftgröße des Systems respektieren, zusätzlich App-eigene Textgröße; Layouts brechen nicht.
- Farbenblindheit: Symbole auf allen Klötzchen und Spielerfarben unterscheidbar; Test mit Simulation.
- Kontraste nach WCAG AA, große Bedienziele, Bewegung reduzierbar.

---

## TEIL 15 – Bekannte Schwächen der Vorgängerversionen (müssen behoben sein)

1. Fragenwerte waren nie gegen Quellen geprüft → Teil 10.3 umsetzen.
2. Keine Tests auf echtem Gerät oder Emulator → Teil 16.3.
3. Viele Karten waren Varianten derselben Faktentabelle → mehr unterschiedliche Fragestellungen,
   Varianten maximal sparsam einsetzen.
4. Design wirkte stellenweise uneinheitlich (Emoji als Icons, Mischung harter Farbwerte, viele
   Sonderfälle) → strenges Token-System und Komponenten-Katalog.
5. Glas-Effekt nur nachgeahmt → echte Unschärfe, wo verfügbar, sauberer Ersatz darunter.
6. „Einfach“-KI zweifelte sehr häufig (über 70 % der Entscheidungen) → natürlicheres Anfängerverhalten.
7. Kein Onboarding → Teil 9.2.
8. Leer-, Lade- und Fehlerzustände uneinheitlich → für jeden Bildschirm definieren.
9. Docker-Dateien und Online-Betrieb über echtes Netz nie getestet → testen oder ehrlich ausweisen.

---

## TEIL 16 – Qualitätssicherung

### 16.1 Automatisierte Tests (Pflicht)
- **Regeln:** jede Punkteregel, jede Phase, jede ungültige Aktion in jeder Phase, Rundenwechsel,
  Spielende, Gleichstand, letzter Zweifel mit/ohne Neu-Sortieren, Serialisierung in jeder Phase,
  Zufallsfolgen-Fuzzing.
- **KI:** Fairness (keine verdeckten Werte), Stufenunterschiede, Persönlichkeitsmerkmale, Simulation.
- **Sortierung:** Planer für viele Zufallsreihen, Regelneutralität der Auto-Sortierung.
- **Speicherung:** Einstellungen, Spielstand, Statistik, Migration, defekte Dateien, Export/Import.
- **Punkteberechnung und Statistik:** Kennzahlen aus echten Spielverläufen.
- **Fragen:** Validator über die ganze Datenbank.
- **Online:** Server-Logik, 3-Client-Integrationstest mit Abbruch und Reconnect.
- **UI:** Gesten-Durchlauf einer Runde, alle Bildschirme in allen Designwelten (Screenshot-Tests),
  Einstellungen wirken sofort, Animationsstufen.

### 16.2 Prüfliste vor Abgabe (jede Frage mit Ja/Nein und Nachweis beantworten)
Funktionieren alle drei Designwelten in hell und dunkel? Bleiben alle Einstellungen gespeichert und
wirken sofort? Gibt es mindestens 1 000 Karten ohne Beinahe-Duplikate? Ist die KI nachweislich
stärker und je Stufe unterschiedlich? Funktionieren alle Sortieroptionen? Alle Animationsstufen?
Ist das Spielfeld groß und gut bedienbar? Stimmen die Statistiken? Funktioniert der Offline-Modus?
Funktioniert der Mehrspielermodus (ein Gerät und online)? Gibt es Abstürze? Läuft die App flüssig?
Ist sie mit TalkBack bedienbar?

### 16.3 Tests auf Gerät/Emulator
- Wenn ein Emulator mit Hardwarebeschleunigung oder ein Gerät verfügbar ist: eine komplette Partie
  gegen die KI, eine Partie mit zwei Menschen an einem Gerät und eine Online-Partie mit mindestens
  zwei Instanzen durchspielen, dabei Screenshots/Screenrecording erstellen.
- Wenn nicht: das klar sagen und die Lücke im Bericht unter „Nicht getestet“ führen. Keine
  Ersatzbehauptungen.

---

## TEIL 17 – Lieferumfang

1. Vollständiges Android-Projekt mit vollständigem Quellcode, sauber committet.
2. **Signierte Release-APK** in einem eindeutig benannten Ordner, z. B.
   `deliverables/SchaetzIt-4.0.0/SchaetzIt-4.0.0-release.apk`, dazu SHA-256-Datei,
   Ausgabe von `apksigner verify` und Manifest-Auszug (versionCode, versionName, minSdk, targetSdk).
   Mit demselben Schlüssel signiert wie frühere Versionen, damit ein Update möglich ist (falls vorhanden).
3. Server mit Start-Skripten und Docker-Dateien.
4. Dokumentation (Deutsch): README, INSTALL, FEATURES, RULES (inkl. Annahmen und Abweichungen),
   DESIGN (Tokens, Designwelten, Komponenten, Screenshots), GESTURES, ANIMATION, AI, QUESTIONS_GUIDE,
   QUESTIONS_REVIEW, SERVER_SETUP, PRIVACY, LICENSES, ARCHITECTURE, DECISIONS, PERFORMANCE,
   TESTREPORT (mit Zahlen), SIMULATION, CHANGELOG, HOWTO_CHANGE.
5. Screenshots aller Bildschirme in allen Designwelten (hell/dunkel, hoch/quer) in `docs/screenshots/`.
6. Installationsanleitung für Laien (APK aufs Handy, unbekannte Quellen erlauben, Update).

**Behaupte niemals, dass die APK fertig ist, wenn nur Quellcode existiert.** Die APK muss gebaut,
signiert und geprüft sein.

---

## TEIL 18 – Abschlussbericht (auf Deutsch, ehrlich, ohne Werbesprache)

Gliederung:
1. **Ergebnis in einem Absatz:** Was ist fertig, wo liegt die APK, was ist nicht getestet.
2. **Umgesetzte Funktionen** – kurz, nach Bereichen.
3. **Testergebnisse** – Tabelle (Tests je Modul, fehlgeschlagen, Simulation, Lint, Performance).
4. **Gefundene und behobene Fehler.**
5. **Entscheidungen und Abweichungen** vom Auftrag und von der Spielregel, mit Begründung.
6. **Nicht getestet / bekannte Grenzen** – konkret, mit Grund.
7. **Was du (der Auftraggeber) wissen musst:** z. B. ungeprüfte Fragen (genaue Zahl),
   Keystore sichern, Markenrechte vor Veröffentlichung klären, Server aktualisieren.

---

## TEIL 19 – Endziel

Eine vollständig spielbare, stabile, schnelle und **sichtbar professionelle** Neuauflage von
„Schätz it!“: drei ausgereifte Designwelten mit echter Personalisierung, ein greifbares Spielbrett
mit hochwertigen Animationen, eine faire und spürbar intelligente KI, mindestens 1 000 sorgfältige
Karten, zuverlässiger Online-Modus, vollständige Barrierefreiheit, umfassende Tests – und eine
signierte, installierbare APK mit ehrlichem Abschlussbericht.

Arbeite selbstständig bis zu diesem Ziel. Stelle nur Rückfragen, wenn eine wichtige Information
tatsächlich fehlt.
