# Neue Funktionen in Version 3.0.0

## 1. Drei Designwelten (Einstellungen → Design)

| Designwelt | Merkmale |
|---|---|
| **Premium Glas** | Schwarz/Anthrazit, durchscheinende Glasflächen mit hellem Rand und Lichtreflex, weich verschwommene Hintergrundlichter (Unschärfe ab Android 12), Systemschrift (meist Roboto) mit enger Laufweite, Kartenhalter aus Rauchglas, Balken aus gebürstetem Metall, Glas-Klötzchen |
| **Bunte Party** | Das bisherige Design: kräftige Farben, plastische 3D-Tasten und -Klötzchen, Holzbalken, Glanz, Filzstruktur |
| **Minimal** | Schwarz/Weiß, ein roter Akzent, Punktraster, Monospace-Überschriften in Großbuchstaben, feine Linien, Kontur-Klötzchen, Balken mit Punktreihe |

Alle drei Welten nutzen dieselben Bildschirme und Funktionen; nur Farben, Materialien, Schrift
und Bewegungen unterscheiden sich. Jede Welt gibt es hell und dunkel.

Hinweis zur Umsetzung: Android bietet in Compose keinen echten „Hintergrund-Weichzeichner“ für
Flächen. Der Glaseffekt wird durch Transparenz, Verläufe, Lichtkanten und weichgezeichnete
Hintergrundlichter nachgebildet.

## 2. Personalisierung (Einstellungen → Design)

Live-Vorschau oben im Reiter. Einstellbar und dauerhaft gespeichert:
Designwelt · Hell/Dunkel/System · Akzentfarbe (12 Farben) · Hintergrundfarbe (12 Farben; eine
eigene Hintergrundfarbe bestimmt dann selbst, ob die helle oder dunkle Variante genutzt wird) ·
Hintergrundgestaltung (passend, einfarbig, Verlauf, Lichter, Punktraster, Linienraster) ·
Partikel im Hintergrund · Kartenaussehen (passend, plastisch, Glas, flach, Kontur) ·
Deckkraft/Transparenz · Glas-Effekte · Schattenstärke · Rundungen · Helligkeit ·
„Design-Einstellungen zurücksetzen“.

## 3. Einstellungen in fünf Reitern

**Allgemein** (Sprache, Profil, Standard-Kategorien, Bedienung & Barrierefreiheit, Online-Server,
Datenverwaltung, Info) · **Design** · **Animationen** · **Spiel** (Sortierung, Hilfen,
Spielverhalten) · **Audio & Haptik** (Musik, Effekte, Gesamtlautstärke, Vibration).

## 4. Animationen

Stufen: **Reduziert** (nur kurze Überblendungen, keine Partikel) · **Normal** · **Ausführlich**
(Überschwingen, Lichtstreifen beim Aufdecken, Einrast-Wellen, Funken bei Punkten, Kippen des
Spielerwechsel-Banners) · **Maximum** (doppelte Partikel, stärkere Tiefe/Parallaxe im Menü,
Intro mit Drehung und Partikelkranz). Dazu Geschwindigkeit (50–200 %) und unabhängige Schalter:
Karten, Spielbrett, Intro, Seitenübergänge, Partikel, Siegereffekte, Sortieranimationen,
haptisches Feedback.

Neu bzw. überarbeitet: überlappende Seitenübergänge (Tiefe + Seitwärts, Richtung je nach vor/zurück),
Reiterwechsel in den Einstellungen, Kartenhalter weicht beim Drehen zurück (Tiefe), Lichtstreifen
über dem neu aufgedeckten Begriff, Federn mit Überschwingen beim Hochschieben, Stauchen/Strecken
beim Einsetzen der Klötzchen, Einrast-Welle, Punkte fliegen im Bogen mit Funken, Konfetti je
Designwelt (Party: bunte Streifen, Glas: aufsteigende Lichtkugeln, Minimal: schwarz-weiße Punkte
und Quadrate), Niederlagen-Animation (fallende graue Tropfen), animierte Statistik (Zahlen zählen
hoch, Balken/Linien/Ringe wachsen), Intro mit Partikelkranz, Hauptmenü mit gestaffeltem Einflug.

## 5. Sortierung (Einstellungen → Spiel)

- **Automatische Sortierung** – nur dort, wo die Reihenfolge nach den Regeln bereits feststeht:
  1. nach einem **berechtigten Zweifel** (Kontrollfenster offen, alle sehen die Lösung) gleiten die
     Klötzchen von selbst an ihren Platz; den Balken legt der Spieler weiterhin selbst zurück;
  2. in der **Auflösung** nach dem Herausziehen der Karte gleitet die gelegte Reihe in die richtige
     Reihenfolge (verschobene Klötzchen heben sich kurz an).
  Nie automatisch: die eigene Schätzung (PLACE) und das heimliche Neu-Sortieren beim letzten Zweifel.
  Grundlage ist `SortPlanner` im Core (bewegt nur die nötigen Klötzchen, jedes höchstens einmal).
- **Sortieranimation** an/aus, **Sortiergeschwindigkeit**, **Bestätigung automatischer Aktionen**
  (statt sofort erscheint die Taste „Automatisch sortieren“).
- **Automatisches Einrasten** (die Reihe macht beim Ziehen Platz), **Hilfslinien** (gestrichelt
  zwischen den Plätzen), **Positionshinweise** (Markierung und Punkte an allen möglichen Plätzen).

## 6. Fragen-Datenbank

1065 Karten in 16 Kategorien (neu: Fahrzeuge, Weltraum, Bauwerke, Körper & Gesundheit),
Schwierigkeit 29/40/29 %. Strengere Duplikatregel: zwei Karten mit gleicher Einheit teilen
höchstens 6 Begriffe (datenbankweit geprüft). Details: QUESTIONS_GUIDE.md.

## 7. KI

11 Persönlichkeiten mit den Merkmalen vorsichtig, risikofreudig, selbstbewusst, strategisch,
unberechenbar (und ausgeglichen). Neu: Gedächtnis für öffentlich aufgedeckte Reihenfolgen,
Gegnermodell aus dem Zweifel-Protokoll (wessen Reihen oft falsch waren, wird eher angezweifelt;
wer oft grundlos zweifelt, macht das Durchwinken weniger riskant), Spielstand-Strategie, mehr
Sprechblasen. Die KI nutzt nur Informationen, die nach den Regeln öffentlich sind.
Messung (SIMULATION.md): V3 gegen V2 auf gleicher Stufe – „Schwer“ 55,6 : 37,9 %, „Experte“
56,2 : 35,4 %, „Normal“ 49,6 : 44,9 %, „Einfach“ 42,9 : 50,2 % (Anfänger spielen bewusst
unbeholfener).

## 8. Spielfeld

Größere Klötzchen (bis 62 statt 56 dp, Höhenanteil 9,2 statt 8,5 %), schmalere Ränder (5 statt
10 dp), höhere Kartenzeilen, kompaktere Kopfzeile, kleinere Hinweiszeile (max. 2 Zeilen),
flachere Tasten auf dem Brett.

## 9. Statistik

Neu: Gewinnquote, Gesamtpunkte, Bestwert als hochzählende Kennzahlen; „Persönliche Entwicklung“
(Punkte je Spiel + gleitender Durchschnitt über 5 Spiele, Trend gegenüber den ersten Spielen);
„Häufig gespielte Kategorien“; alle Diagramme animiert. Alles wird aus den gespeicherten
Spielverläufen berechnet.
