# Design

Seit 3.0.0 gibt es drei Designwelten (Premium Glas, Bunte Party, Minimal) mit Personalisierung –
Beschreibung in FEATURES_V3.md. Technisch: `buildPalette()` (Farben je Welt, hell/dunkel,
Akzent, Hintergrund, Helligkeit), `resolveLook()` (Material, Muster, Rundungen, Schatten,
Transparenz, Glas, Partikel) und je Welt ein eigener Schriftsatz (`TypeSet`). Alle Komponenten
lesen diese Werte über `LocalPalette`, `LocalLook`, `LocalTypeSet`; das Spielbrett zusätzlich
`BoardSkin`. Die folgenden Tabellen beschreiben die Party-Welt.

## Farben (Design-Tokens, `ui/theme/Theme.kt`)

| Token | Hell | Dunkel |
|---|---|---|
| Hintergrund oben/unten | #FFF6E5 / #FBE7C6 | #0F3D4C / #082733 |
| Fläche | #FFFFFF | #15485A |
| Text | #2B2B3A | #F5F1E8 |
| Text gedämpft | #6B6577 | #B4C8CC |
| Akzent (Sonnengelb) | #FFC93C | #FFC93C |
| Akzent 2 (Koralle) | #FF5A5F | #FF6B70 |
| Akzent 3 (Himmelblau) | #3FA7FF | #5DB6FF |
| Positiv / Negativ | #1FA67A / #E5484D | #39D3A0 / #FF6B70 |
| Kartenhalter | #0F3D4C | #0A2E3A |
| Holz | #D9A15B | #D9A15B |

Spielerfarben (fest, eindeutig): Koralle #FF5A5F, Gelb #FFC93C, Minze #2EC4A6, Blau #3FA7FF,
Violett #8E6CFF. Neun Klötzchenfarben, jede zusätzlich mit eigenem Symbol (Herz, Stern,
Tropfen, Mond, Blitz, Dreieck, Raute, Blatt, Kreis), damit sie nicht nur über die Farbe
unterscheidbar sind.

## Schrift

Fredoka SemiBold (Überschriften, Tasten), Nunito Medium/ExtraBold (Text). Beide SIL OFL 1.1,
im APK eingebettet. Größen: Titel 32 sp, Überschrift 20–24 sp, Text 16 sp, klein 14 sp.

## Formen und Bewegung

4-dp-Raster, Tasten 16 dp Eckradius mit plastischer Tiefe und Drück-Animation, Karten 16–20 dp.
Mindest-Touchfläche 48 dp. „Animationen reduzieren“ ersetzt Bewegungen durch kurze Überblendungen.

## Layout

Hochformat: Brett untereinander. Querformat: Kartenhalter links, Pfeil-Feld, Klötzchen und
Stapel rechts (siehe `docs/screenshots/land_10_game.png`).

## Screenshots

`v3_<welt>_<hell|dunkel>_1_menu/2_design_tab/3_game.png` zeigen die drei Designwelten.

`docs/screenshots/` – erzeugt von `UiFlowTest` (Robolectric-Rendering, nicht vom echten Gerät):
`de_light_*` (Deutsch, hell), `en_dark_*` (Englisch, dunkel), `land_*` (Querformat),
`00_splash`, `10_*`–`17_*` (Spielablauf mit Gesten).
