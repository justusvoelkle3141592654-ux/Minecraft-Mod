#!/usr/bin/env python3
"""Generates the bundled question database (core/src/main/resources/questions/*.json).

Each card: id, category, difficulty (1-3), question, arrow labels, sort order, unit,
exactly 9 items (name DE/EN, value) and a source hint where the values can be checked.

Values are rounded reference values. Items were chosen so that neighbouring values are
clearly apart; the order stays valid even if sources differ slightly. Before a public
release every card should be double-checked against the named source.

Usage: python3 tools/build_questions.py
"""
import json
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "core", "src", "main", "resources", "questions")

L = lambda de, en=None: {"de": de, "en": en if en is not None else de}

# Common arrow labels
SMALL_BIG = (L("klein", "small"), L("groß", "big"))
LIGHT_HEAVY = (L("leicht", "light"), L("schwer", "heavy"))
EARLY_LATE = (L("früh", "early"), L("spät", "late"))
LOW_HIGH = (L("niedrig", "low"), L("hoch", "high"))
FEW_MANY = (L("wenig", "few"), L("viel", "many"))
SHORT_LONG = (L("kurz", "short"), L("lang", "long"))
SLOW_FAST = (L("langsam", "slow"), L("schnell", "fast"))
NEAR_FAR = (L("nah", "near"), L("fern", "far"))
COLD_HOT = (L("kalt", "cold"), L("heiß", "hot"))
YOUNG_OLD = (L("jung", "young"), L("alt", "old"))
NORTH_SOUTH = (L("Norden", "north"), L("Süden", "south"))
MILD_HOT = (L("mild", "mild"), L("scharf", "hot"))
SHALLOW_DEEP = (L("flach", "shallow"), L("tief", "deep"))

UNIT_YEAR = L("Jahr", "year")

cards = {}


def card(file, cid, cat, diff, q, labels, items, unit, source, order="asc", years=False):
    assert len(items) == 9, cid
    entry = {
        "id": cid,
        "category": cat,
        "difficulty": diff,
        "question": q,
        "from": labels[0],
        "to": labels[1],
        "order": order,
        "unit": unit,
        "items": [{"name": L(*i[0]) if isinstance(i[0], tuple) else L(i[0]), "value": i[1]} for i in items],
        "source": source,
    }
    if years:
        entry["years"] = True
    cards.setdefault(file, []).append(entry)


# ---------------------------------------------------------------- ANIMALS
card("animals", "ani-weight", "ANIMALS", 1,
     L("Wie viel wiegt ein ausgewachsenes Tier durchschnittlich?", "How much does an adult animal weigh on average?"),
     LIGHT_HEAVY, [
         (("Blauwal", "Blue whale"), 100000), (("Afrikanischer Elefant", "African elephant"), 6000),
         (("Flusspferd", "Hippopotamus"), 1500), (("Eisbär", "Polar bear"), 450), (("Löwe", "Lion"), 190),
         (("Wolf", "Wolf"), 40), (("Hauskatze", "House cat"), 4),
         (("Eichhörnchen", "Red squirrel"), 0.3), (("Honigbiene", "Honey bee"), 0.0001)],
     L("kg"), "Wikipedia-Artikel der einzelnen Tierarten (typische Durchschnittswerte, gerundet)")

card("animals", "ani-speed", "ANIMALS", 2,
     L("Wie schnell kann das Tier höchstens sein?", "What is the animal's top speed?"),
     SLOW_FAST, [
         (("Wanderfalke (Sturzflug)", "Peregrine falcon (dive)"), 320), (("Gepard", "Cheetah"), 110),
         (("Strauß", "Ostrich"), 70), (("Grizzlybär", "Grizzly bear"), 55),
         (("Usain Bolt (Spitzentempo)", "Usain Bolt (top speed)"), 44.7), (("Hausmaus", "House mouse"), 13),
         (("Mensch (gehend)", "Human (walking)"), 5), (("Riesenschildkröte", "Giant tortoise"), 0.3),
         (("Weinbergschnecke", "Roman snail"), 0.005)],
     L("km/h"), "Wikipedia: Liste der schnellsten Tiere; Einzelartikel (gerundete Richtwerte)")

card("animals", "ani-gestation", "ANIMALS", 2,
     L("Wie lange dauert die Tragzeit bzw. Schwangerschaft?", "How long is the pregnancy (gestation period)?"),
     SHORT_LONG, [
         (("Afrikanischer Elefant", "African elephant"), 640), (("Giraffe", "Giraffe"), 450),
         (("Pferd", "Horse"), 340), (("Mensch", "Human"), 280), (("Hausschwein", "Domestic pig"), 114),
         (("Hund", "Dog"), 63), (("Kaninchen", "Rabbit"), 31), (("Goldhamster", "Golden hamster"), 16),
         (("Nordopossum", "Virginia opossum"), 13)],
     L("Tage", "days"), "Wikipedia: Tragzeit; Einzelartikel der Tierarten (Durchschnittswerte)")

card("animals", "ani-species", "ANIMALS", 3,
     L("Wie viele Arten sind ungefähr bekannt?", "Roughly how many species are known?"),
     FEW_MANY, [
         (("Käfer", "Beetles"), 400000), (("Fische", "Fish"), 36000), (("Vögel", "Birds"), 11000),
         (("Amphibien", "Amphibians"), 8700), (("Säugetiere", "Mammals"), 6500), (("Haie", "Sharks"), 540),
         (("Pinguine", "Penguins"), 18), (("Bären", "Bears"), 8), (("Elefanten", "Elephants"), 3)],
     L("Arten", "species"), "Wikipedia-Artikel der Tiergruppen (beschriebene Arten, gerundet)")

# ---------------------------------------------------------------- NATURE
card("nature", "nat-temperature", "NATURE", 2,
     L("Wie heiß bzw. kalt ist es?", "How hot or cold is it?"),
     COLD_HOT, [
         (("Kern der Sonne", "Core of the Sun"), 15000000), (("Oberfläche der Sonne", "Surface of the Sun"), 5500),
         (("Flüssige Lava", "Liquid lava"), 1100), (("Siedendes Wasser (Meereshöhe)", "Boiling water (sea level)"), 100),
         (("Hitzerekord der Erde (Death Valley)", "Earth's heat record (Death Valley)"), 56.7),
         (("Menschliche Körpertemperatur", "Human body temperature"), 37),
         (("Gefrierendes Wasser", "Freezing water"), 0),
         (("Kälterekord der Erde (Wostok)", "Earth's cold record (Vostok)"), -89.2),
         (("Absoluter Nullpunkt", "Absolute zero"), -273.15)],
     L("°C"), "Wikipedia: Sonne; Lava; Wetterextreme; Absoluter Nullpunkt")

card("nature", "nat-waterfalls", "NATURE", 3,
     L("Wie hoch ist der Wasserfall (Gesamtfallhöhe)?", "How tall is the waterfall (total height)?"),
     LOW_HIGH, [
         (("Salto Ángel (Venezuela)", "Angel Falls (Venezuela)"), 979), (("Röthbachfall (Deutschland)", "Röthbach Falls (Germany)"), 470),
         (("Krimmler Wasserfälle (Österreich)", "Krimml Falls (Austria)"), 380),
         (("Triberger Wasserfälle (Deutschland)", "Triberg Falls (Germany)"), 163),
         (("Victoriafälle", "Victoria Falls"), 108), (("Iguaçu-Fälle", "Iguazu Falls"), 82),
         (("Niagarafälle (Horseshoe Falls)", "Niagara Falls (Horseshoe Falls)"), 51),
         (("Gullfoss (Island)", "Gullfoss (Iceland)"), 32), (("Rheinfall (Schweiz)", "Rhine Falls (Switzerland)"), 23)],
     L("m"), "Wikipedia-Artikel der einzelnen Wasserfälle (gerundet)")

card("nature", "nat-volcanoes", "NATURE", 2,
     L("Wie hoch ist der Vulkan über dem Meeresspiegel?", "How high is the volcano above sea level?"),
     LOW_HIGH, [
         (("Ojos del Salado", "Ojos del Salado"), 6893), (("Kilimandscharo", "Kilimanjaro"), 5895),
         (("Mauna Kea", "Mauna Kea"), 4207), (("Fuji", "Mount Fuji"), 3776), (("Ätna", "Mount Etna"), 3350),
         (("Eyjafjallajökull", "Eyjafjallajökull"), 1651), (("Hekla", "Hekla"), 1491),
         (("Vesuv", "Mount Vesuvius"), 1281), (("Stromboli", "Stromboli"), 924)],
     L("m"), "Wikipedia-Artikel der einzelnen Vulkane (gerundet; Ätna-Höhe schwankt)")

card("nature", "nat-oceans", "NATURE", 2,
     L("Wie groß ist die Fläche des Meeres?", "How large is the area of the sea?"),
     SMALL_BIG, [
         (("Pazifischer Ozean", "Pacific Ocean"), 165000000), (("Atlantischer Ozean", "Atlantic Ocean"), 106000000),
         (("Indischer Ozean", "Indian Ocean"), 70500000), (("Südlicher Ozean", "Southern Ocean"), 21960000),
         (("Arktischer Ozean", "Arctic Ocean"), 14060000), (("Mittelmeer", "Mediterranean Sea"), 2500000),
         (("Nordsee", "North Sea"), 575000), (("Schwarzes Meer", "Black Sea"), 436000), (("Ostsee", "Baltic Sea"), 377000)],
     L("km²"), "Wikipedia: Ozean; Einzelartikel der Meere (gerundet)")

# ---------------------------------------------------------------- SCIENCE
card("science", "sci-planet-size", "SCIENCE", 1,
     L("Wie groß ist der Durchmesser des Himmelskörpers?", "How large is the diameter of the celestial body?"),
     SMALL_BIG, [
         (("Sonne", "Sun"), 1392700), (("Jupiter", "Jupiter"), 139820), (("Saturn", "Saturn"), 116460),
         (("Uranus", "Uranus"), 50724), (("Erde", "Earth"), 12742), (("Venus", "Venus"), 12104),
         (("Mars", "Mars"), 6779), (("Merkur", "Mercury"), 4879), (("Mond", "Moon"), 3474)],
     L("km"), "NASA Planetary Fact Sheet; Wikipedia-Artikel der Himmelskörper")

card("science", "sci-planet-distance", "SCIENCE", 1,
     L("Wie weit ist der Himmelskörper im Mittel von der Sonne entfernt?", "What is the average distance from the Sun?"),
     NEAR_FAR, [
         (("Merkur", "Mercury"), 57.9), (("Venus", "Venus"), 108.2), (("Erde", "Earth"), 149.6),
         (("Mars", "Mars"), 227.9), (("Jupiter", "Jupiter"), 778.5), (("Saturn", "Saturn"), 1432),
         (("Uranus", "Uranus"), 2867), (("Neptun", "Neptune"), 4515), (("Pluto", "Pluto"), 5906)],
     L("Mio. km", "million km"), "NASA Planetary Fact Sheet")

card("science", "sci-melting", "SCIENCE", 2,
     L("Bei welcher Temperatur schmilzt der Stoff?", "At what temperature does the substance melt?"),
     LOW_HIGH, [
         (("Wolfram", "Tungsten"), 3422), (("Eisen", "Iron"), 1538), (("Gold", "Gold"), 1064),
         (("Aluminium", "Aluminium"), 660.3), (("Blei", "Lead"), 327.5), (("Zinn", "Tin"), 231.9),
         (("Wasser (Eis)", "Water (ice)"), 0), (("Quecksilber", "Mercury"), -38.8), (("Sauerstoff", "Oxygen"), -218.8)],
     L("°C"), "Wikipedia-Artikel der chemischen Elemente (Schmelzpunkt bei Normaldruck)")

card("science", "sci-atomic-number", "SCIENCE", 2,
     L("Welche Ordnungszahl hat das Element im Periodensystem?", "What is the element's atomic number?"),
     LOW_HIGH, [
         (("Wasserstoff", "Hydrogen"), 1), (("Helium", "Helium"), 2), (("Kohlenstoff", "Carbon"), 6),
         (("Sauerstoff", "Oxygen"), 8), (("Natrium", "Sodium"), 11), (("Eisen", "Iron"), 26),
         (("Silber", "Silver"), 47), (("Gold", "Gold"), 79), (("Uran", "Uranium"), 92)],
     L("Ordnungszahl", "atomic number"), "Periodensystem der Elemente (IUPAC)")

card("science", "sci-density", "SCIENCE", 2,
     L("Wie groß ist die Dichte des Stoffes?", "How high is the density of the substance?"),
     LIGHT_HEAVY, [
         (("Osmium", "Osmium"), 22.59), (("Gold", "Gold"), 19.32), (("Quecksilber", "Mercury"), 13.53),
         (("Blei", "Lead"), 11.34), (("Eisen", "Iron"), 7.87), (("Aluminium", "Aluminium"), 2.70),
         (("Wasser", "Water"), 1.0), (("Kork", "Cork"), 0.24), (("Luft", "Air"), 0.0012)],
     L("g/cm³"), "Wikipedia-Artikel der Stoffe (Dichte bei ca. 20 °C, gerundet)")

card("science", "sci-body", "SCIENCE", 1,
     L("Wie viele davon hat ein erwachsener Mensch normalerweise?", "How many of these does an adult human normally have?"),
     FEW_MANY, [
         (("Knochen", "Bones"), 206), (("Chromosomen", "Chromosomes"), 46),
         (("Zähne (mit Weisheitszähnen)", "Teeth (incl. wisdom teeth)"), 32), (("Rippen", "Ribs"), 24),
         (("Milchzähne (als Kind)", "Milk teeth (as a child)"), 20),
         (("Fingerknochen einer Hand", "Finger bones in one hand"), 14), (("Halswirbel", "Neck vertebrae"), 7),
         (("Gehörknöchelchen pro Ohr", "Ossicles per ear"), 3), (("Lungenflügel", "Lungs"), 2)],
     L("Stück", "pieces"), "Wikipedia: Skelett des Menschen; Gebiss; Chromosom")

card("science", "sci-light", "SCIENCE", 3,
     L("Wie lange ist das Licht unterwegs?", "How long does the light travel?"),
     SHORT_LONG, [
         (("Einmal um den Erdäquator", "Once around the equator"), 0.134),
         (("Von der Erde zum Mond", "From Earth to the Moon"), 1.28),
         (("Von der Sonne zur Erde", "From the Sun to Earth"), 499),
         (("Von der Sonne zum Mars", "From the Sun to Mars"), 760),
         (("Von der Sonne zum Jupiter", "From the Sun to Jupiter"), 2600),
         (("Von der Sonne zum Neptun", "From the Sun to Neptune"), 15060),
         (("Von Proxima Centauri zu uns", "From Proxima Centauri to us"), 133800000),
         (("Von Sirius zu uns", "From Sirius to us"), 271400000),
         (("Von der Andromedagalaxie zu uns", "From the Andromeda Galaxy to us"), 79000000000000)],
     L("Sekunden", "seconds"), "Lichtgeschwindigkeit 299 792 km/s; mittlere Entfernungen (NASA, Wikipedia)")

card("science", "sci-tiny", "CURIOUS", 3,
     L("Winzig klein: Wie groß ist es?", "Tiny things: how big is it?"),
     SMALL_BIG, [
         (("Wasserstoffatom", "Hydrogen atom"), 0.0001), (("Grippevirus", "Influenza virus"), 0.1),
         (("Darmbakterium E. coli", "E. coli bacterium"), 2), (("Rotes Blutkörperchen", "Red blood cell"), 7.5),
         (("Menschliches Haar (Dicke)", "Human hair (thickness)"), 70),
         (("Menschliche Eizelle", "Human egg cell"), 120), (("Stecknadelkopf", "Pinhead"), 1500),
         (("Rote Waldameise", "Red wood ant"), 6000), (("1-Cent-Münze (Durchmesser)", "1 euro cent coin (diameter)"), 16250)],
     L("µm"), "Wikipedia-Artikel der Begriffe (typische Größen, gerundet)")

# ---------------------------------------------------------------- TECHNOLOGY
card("technology", "tec-milestones", "TECHNOLOGY", 1,
     L("Wann geschah es?", "When did it happen?"),
     EARLY_LATE, [
         (("Gutenberg-Bibel gedruckt", "Gutenberg Bible printed"), 1454),
         (("Bell meldet das Telefon zum Patent an", "Bell patents the telephone"), 1876),
         (("Benz Patent-Motorwagen", "Benz Patent-Motorwagen"), 1886),
         (("Erster Motorflug der Brüder Wright", "Wright brothers' first powered flight"), 1903),
         (("Erste Mondlandung", "First Moon landing"), 1969), (("IBM PC kommt auf den Markt", "IBM PC released"), 1981),
         (("World Wide Web wird öffentlich", "World Wide Web goes public"), 1991),
         (("Facebook startet", "Facebook launches"), 2004), (("Erstes iPhone wird vorgestellt", "First iPhone unveiled"), 2007)],
     UNIT_YEAR, "Wikipedia-Artikel der Ereignisse", years=True)

card("technology", "tec-gadgets", "TECHNOLOGY", 2,
     L("Wann kam es auf den Markt bzw. online?", "When was it released?"),
     EARLY_LATE, [
         (("Walkman", "Walkman"), 1979), (("Audio-CD", "Audio CD"), 1982), (("Game Boy", "Game Boy"), 1989),
         (("PlayStation", "PlayStation"), 1994), (("iPod", "iPod"), 2001), (("Nintendo Wii", "Nintendo Wii"), 2006),
         (("Instagram", "Instagram"), 2010), (("Nintendo Switch", "Nintendo Switch"), 2017), (("ChatGPT", "ChatGPT"), 2022)],
     UNIT_YEAR, "Wikipedia-Artikel der Produkte (Erstveröffentlichung weltweit)", years=True)

card("technology", "tec-buildings", "TECHNOLOGY", 1,
     L("Wie hoch ist das Bauwerk?", "How tall is the structure?"),
     LOW_HIGH, [
         (("Burj Khalifa", "Burj Khalifa"), 828), (("Tokyo Skytree", "Tokyo Skytree"), 634),
         (("Empire State Building (mit Antenne)", "Empire State Building (with antenna)"), 443),
         (("Berliner Fernsehturm", "Berlin TV Tower"), 368), (("Eiffelturm", "Eiffel Tower"), 330),
         (("Kölner Dom", "Cologne Cathedral"), 157), (("Cheops-Pyramide (heute)", "Great Pyramid of Giza (today)"), 139),
         (("Freiheitsstatue (mit Sockel)", "Statue of Liberty (with pedestal)"), 93),
         (("Brandenburger Tor", "Brandenburg Gate"), 26)],
     L("m"), "Wikipedia-Artikel der Bauwerke (gerundet)")

card("technology", "tec-speed", "TECHNOLOGY", 2,
     L("Wie schnell ist es unterwegs?", "How fast does it travel?"),
     SLOW_FAST, [
         (("Internationale Raumstation ISS", "International Space Station"), 27600),
         (("Concorde (Reisegeschwindigkeit)", "Concorde (cruising speed)"), 2180),
         (("Boeing 747 (Reisegeschwindigkeit)", "Boeing 747 (cruising speed)"), 900),
         (("Formel-1-Wagen (Spitzentempo)", "Formula 1 car (top speed)"), 370),
         (("ICE 3 (im Linienbetrieb)", "ICE 3 train (in service)"), 300),
         (("Richtgeschwindigkeit Autobahn", "Recommended speed on the Autobahn"), 130),
         (("Containerschiff (Reisegeschwindigkeit)", "Container ship (cruising speed)"), 45),
         (("E-Scooter (in Deutschland erlaubt)", "E-scooter (legal limit in Germany)"), 20),
         (("Fußgänger", "Pedestrian"), 5)],
     L("km/h"), "Wikipedia-Artikel der Fahrzeuge; StVO / eKFV (gerundete Richtwerte)")

card("technology", "tec-storage", "TECHNOLOGY", 3,
     L("Wie viel Speicher bzw. Daten passen darauf?", "How much data does it hold?"),
     FEW_MANY, [
         (("Ein Textzeichen (ASCII)", "One text character (ASCII)"), 1),
         (("Arbeitsspeicher des Apollo-Bordcomputers", "Apollo Guidance Computer RAM"), 4096),
         (("Arbeitsspeicher des Commodore 64", "Commodore 64 RAM"), 65536),
         (("3,5-Zoll-Diskette", "3.5-inch floppy disk"), 1474560), (("CD-ROM", "CD-ROM"), 700000000),
         (("DVD (einlagig)", "DVD (single layer)"), 4700000000),
         (("Blu-ray (einlagig)", "Blu-ray (single layer)"), 25000000000),
         (("Blu-ray (zweilagig)", "Blu-ray (dual layer)"), 50000000000),
         (("1-Terabyte-Festplatte", "1 terabyte hard drive"), 1000000000000)],
     L("Byte", "bytes"), "Wikipedia-Artikel der Datenträger und Computer")

# ---------------------------------------------------------------- HISTORY
card("history", "his-world", "HISTORY", 1,
     L("Wann geschah es?", "When did it happen?"),
     EARLY_LATE, [
         (("Bau der Cheops-Pyramide", "Construction of the Great Pyramid"), -2560),
         (("Sagenhafte Gründung Roms", "Legendary founding of Rome"), -753),
         (("Ermordung Julius Caesars", "Assassination of Julius Caesar"), -44),
         (("Kolumbus erreicht Amerika", "Columbus reaches the Americas"), 1492),
         (("Luthers 95 Thesen", "Luther's 95 Theses"), 1517), (("Französische Revolution", "French Revolution"), 1789),
         (("Beginn des Ersten Weltkriegs", "Start of World War I"), 1914), (("Fall der Berliner Mauer", "Fall of the Berlin Wall"), 1989),
         (("Euro-Bargeld wird eingeführt", "Euro cash introduced"), 2002)],
     UNIT_YEAR, "Wikipedia-Artikel der Ereignisse", years=True)

card("history", "his-germany", "HISTORY", 2,
     L("Wann geschah es in der deutschen Geschichte?", "When did it happen in German history?"),
     EARLY_LATE, [
         (("Kaiserkrönung Karls des Großen", "Coronation of Charlemagne"), 800),
         (("Westfälischer Frieden", "Peace of Westphalia"), 1648), (("Hambacher Fest", "Hambach Festival"), 1832),
         (("Märzrevolution", "March Revolution"), 1848), (("Gründung des Deutschen Reiches", "Founding of the German Empire"), 1871),
         (("Weimarer Verfassung", "Weimar Constitution"), 1919), (("Gründung der Bundesrepublik", "Founding of West Germany"), 1949),
         (("Bau der Berliner Mauer", "Construction of the Berlin Wall"), 1961),
         (("Deutsche Wiedervereinigung", "German reunification"), 1990)],
     UNIT_YEAR, "Wikipedia-Artikel der Ereignisse", years=True)

card("history", "his-ancient", "HISTORY", 3,
     L("Wann geschah es in Antike und Mittelalter?", "When did it happen in antiquity and the Middle Ages?"),
     EARLY_LATE, [
         (("Erste überlieferte Olympische Spiele", "First recorded Olympic Games"), -776),
         (("Tod Alexanders des Großen", "Death of Alexander the Great"), -323),
         (("Varusschlacht", "Battle of the Teutoburg Forest"), 9),
         (("Vesuv begräbt Pompeji", "Vesuvius buries Pompeii"), 79),
         (("Ende des Weströmischen Reiches", "End of the Western Roman Empire"), 476),
         (("Schlacht bei Hastings", "Battle of Hastings"), 1066), (("Magna Carta", "Magna Carta"), 1215),
         (("Die Pest erreicht Europa", "The Black Death reaches Europe"), 1347),
         (("Fall Konstantinopels", "Fall of Constantinople"), 1453)],
     UNIT_YEAR, "Wikipedia-Artikel der Ereignisse", years=True)

card("history", "his-modern", "HISTORY", 2,
     L("Wann geschah es in der Neuzeit?", "When did it happen in modern history?"),
     EARLY_LATE, [
         (("Unabhängigkeitserklärung der USA", "US Declaration of Independence"), 1776),
         (("Schlacht bei Waterloo", "Battle of Waterloo"), 1815),
         (("Abschaffung der Sklaverei in den USA", "Abolition of slavery in the USA"), 1865),
         (("Erste Olympische Spiele der Neuzeit", "First modern Olympic Games"), 1896),
         (("Untergang der Titanic", "Sinking of the Titanic"), 1912), (("Russische Oktoberrevolution", "Russian October Revolution"), 1917),
         (("Ende des Zweiten Weltkriegs", "End of World War II"), 1945), (("Juri Gagarin fliegt ins All", "Yuri Gagarin flies into space"), 1961),
         (("Reaktorunglück von Tschernobyl", "Chernobyl disaster"), 1986)],
     UNIT_YEAR, "Wikipedia-Artikel der Ereignisse", years=True)

card("history", "his-durations", "HISTORY", 3,
     L("Wie lange dauerte es?", "How long did it last?"),
     SHORT_LONG, [
         (("Heiliges Römisches Reich (962–1806)", "Holy Roman Empire (962–1806)"), 844),
         (("Hundertjähriger Krieg", "Hundred Years' War"), 116),
         (("Regentschaft von Elisabeth II.", "Reign of Elizabeth II"), 70), (("DDR", "East Germany (GDR)"), 41),
         (("Dreißigjähriger Krieg", "Thirty Years' War"), 30), (("Weimarer Republik", "Weimar Republic"), 14),
         (("Siebenjähriger Krieg", "Seven Years' War"), 7), (("Zweiter Weltkrieg", "World War II"), 6),
         (("Erster Weltkrieg", "World War I"), 4)],
     L("Jahre", "years"), "Wikipedia-Artikel der Epochen und Kriege (gerundet auf ganze Jahre)")

card("history", "his-buildings", "HISTORY", 2,
     L("Wann wurde das Bauwerk fertiggestellt?", "When was the structure completed?"),
     EARLY_LATE, [
         (("Cheops-Pyramide", "Great Pyramid of Giza"), -2560), (("Kolosseum in Rom", "Colosseum in Rome"), 80),
         (("Hagia Sophia", "Hagia Sophia"), 537), (("Brandenburger Tor", "Brandenburg Gate"), 1791),
         (("Kölner Dom", "Cologne Cathedral"), 1880), (("Eiffelturm", "Eiffel Tower"), 1889),
         (("Empire State Building", "Empire State Building"), 1931), (("Oper von Sydney", "Sydney Opera House"), 1973),
         (("Burj Khalifa", "Burj Khalifa"), 2010)],
     UNIT_YEAR, "Wikipedia-Artikel der Bauwerke", years=True)

# ---------------------------------------------------------------- GEOGRAPHY
card("geography", "geo-mountains", "GEOGRAPHY", 1,
     L("Wie hoch ist der Berg?", "How high is the mountain?"),
     LOW_HIGH, [
         (("Mount Everest", "Mount Everest"), 8849), (("Aconcagua", "Aconcagua"), 6961), (("Denali", "Denali"), 6190),
         (("Kilimandscharo", "Kilimanjaro"), 5895), (("Mont Blanc", "Mont Blanc"), 4806),
         (("Matterhorn", "Matterhorn"), 4478), (("Fuji", "Mount Fuji"), 3776), (("Zugspitze", "Zugspitze"), 2962),
         (("Brocken", "Brocken"), 1141)],
     L("m"), "Wikipedia-Artikel der Berge (gerundet)")

card("geography", "geo-area", "GEOGRAPHY", 1,
     L("Wie groß ist die Fläche des Landes?", "How large is the country's area?"),
     SMALL_BIG, [
         (("Russland", "Russia"), 17098246), (("Kanada", "Canada"), 9984670), (("Brasilien", "Brazil"), 8515767),
         (("Australien", "Australia"), 7692024), (("Indien", "India"), 3287263), (("Argentinien", "Argentina"), 2780400),
         (("Deutschland", "Germany"), 357588), (("Österreich", "Austria"), 83879), (("Schweiz", "Switzerland"), 41285)],
     L("km²"), "Wikipedia: Liste der Staaten der Erde (Fläche)")

card("geography", "geo-population", "GEOGRAPHY", 2,
     L("Wie viele Menschen leben in dem Land (ca. 2023)?", "How many people live in the country (approx. 2023)?"),
     FEW_MANY, [
         (("Indien", "India"), 1430), (("USA", "USA"), 335), (("Indonesien", "Indonesia"), 278),
         (("Brasilien", "Brazil"), 216), (("Japan", "Japan"), 124), (("Deutschland", "Germany"), 84),
         (("Frankreich", "France"), 68), (("Spanien", "Spain"), 48), (("Österreich", "Austria"), 9.1)],
     L("Mio. Einwohner", "million people"), "UN World Population Prospects (Schätzwerte 2023, gerundet)")

card("geography", "geo-rivers", "GEOGRAPHY", 2,
     L("Wie lang ist der Fluss?", "How long is the river?"),
     SHORT_LONG, [
         (("Nil", "Nile"), 6650), (("Wolga", "Volga"), 3530), (("Donau", "Danube"), 2850), (("Rhein", "Rhine"), 1233),
         (("Elbe", "Elbe"), 1094), (("Seine", "Seine"), 777), (("Main", "Main"), 527), (("Weser", "Weser"), 452),
         (("Themse", "Thames"), 346)],
     L("km"), "Wikipedia-Artikel der Flüsse (gerundet)")

card("geography", "geo-lakes", "GEOGRAPHY", 3,
     L("Wie tief ist der See an seiner tiefsten Stelle?", "How deep is the lake at its deepest point?"),
     SHALLOW_DEEP, [
         (("Baikalsee", "Lake Baikal"), 1642), (("Tanganjikasee", "Lake Tanganyika"), 1470),
         (("Kaspisches Meer", "Caspian Sea"), 1025), (("Comer See", "Lake Como"), 410), (("Gardasee", "Lake Garda"), 346),
         (("Genfersee", "Lake Geneva"), 310), (("Bodensee", "Lake Constance"), 251), (("Chiemsee", "Chiemsee"), 73),
         (("Müritz", "Müritz"), 31)],
     L("m"), "Wikipedia-Artikel der Seen (gerundet)")

card("geography", "geo-latitude", "GEOGRAPHY", 2,
     L("Wie weit nördlich bzw. südlich liegt die Hauptstadt?", "How far north or south is the capital?"),
     NORTH_SOUTH, [
         (("Reykjavík", "Reykjavík"), 64.15), (("Oslo", "Oslo"), 59.91), (("Berlin", "Berlin"), 52.52),
         (("Rom", "Rome"), 41.9), (("Kairo", "Cairo"), 30.04), (("Bangkok", "Bangkok"), 13.75),
         (("Nairobi", "Nairobi"), -1.29), (("Canberra", "Canberra"), -35.28), (("Wellington", "Wellington"), -41.29)],
     L("° Breite", "° latitude"), "Wikipedia-Artikel der Städte (geografische Breite)", order="desc")

card("geography", "geo-microstates", "GEOGRAPHY", 3,
     L("Wie viele Menschen leben in dem kleinen Staat?", "How many people live in this small country?"),
     FEW_MANY, [
         (("Vatikanstadt", "Vatican City"), 800), (("Tuvalu", "Tuvalu"), 11000), (("San Marino", "San Marino"), 33600),
         (("Liechtenstein", "Liechtenstein"), 39600), (("Andorra", "Andorra"), 80000), (("Island", "Iceland"), 390000),
         (("Malta", "Malta"), 530000), (("Luxemburg", "Luxembourg"), 660000), (("Estland", "Estonia"), 1370000)],
     L("Einwohner", "inhabitants"), "Wikipedia-Artikel der Staaten (Schätzwerte um 2023, gerundet)")

card("geography", "geo-altitude", "GEOGRAPHY", 3,
     L("Auf welcher Höhe liegt die Stadt?", "At what altitude is the city?"),
     LOW_HIGH, [
         (("La Paz", "La Paz"), 3640), (("Quito", "Quito"), 2850), (("Addis Abeba", "Addis Ababa"), 2355),
         (("Mexiko-Stadt", "Mexico City"), 2240), (("Denver", "Denver"), 1609), (("Madrid", "Madrid"), 657),
         (("Innsbruck", "Innsbruck"), 574), (("Berlin", "Berlin"), 34), (("Baku", "Baku"), -28)],
     L("m ü. NN", "m above sea level"), "Wikipedia-Artikel der Städte (mittlere Höhe, gerundet)")

# ---------------------------------------------------------------- SPORT
card("sport", "spo-balls", "SPORT", 1,
     L("Wie groß ist der Durchmesser des Balls?", "How large is the ball's diameter?"),
     SMALL_BIG, [
         (("Gymnastikball (Größe M)", "Exercise ball (size M)"), 65), (("Basketball", "Basketball"), 24.3),
         (("Fußball", "Football (soccer)"), 22), (("Handball (Herren)", "Handball (men)"), 18.8),
         (("Baseball", "Baseball"), 7.4), (("Tennisball", "Tennis ball"), 6.7), (("Billardkugel", "Pool ball"), 5.72),
         (("Golfball", "Golf ball"), 4.27), (("Tischtennisball", "Table tennis ball"), 4.0)],
     L("cm"), "Regelwerke der Sportverbände (FIFA, FIBA, IHF, ITF, ITTF u. a.), gerundet")

card("sport", "spo-olympics", "SPORT", 2,
     L("In welchem Jahr fanden dort Olympische Sommerspiele statt?", "In which year did the city host the Summer Olympics?"),
     EARLY_LATE, [
         (("Antwerpen", "Antwerp"), 1920), (("Amsterdam", "Amsterdam"), 1928), (("Berlin", "Berlin"), 1936),
         (("Helsinki", "Helsinki"), 1952), (("Rom", "Rome"), 1960), (("München", "Munich"), 1972),
         (("Moskau", "Moscow"), 1980), (("Barcelona", "Barcelona"), 1992), (("Rio de Janeiro", "Rio de Janeiro"), 2016)],
     UNIT_YEAR, "Wikipedia: Olympische Sommerspiele", years=True)

card("sport", "spo-distances", "SPORT", 1,
     L("Wie lang ist die Strecke bzw. das Spielfeld?", "How long is the distance or the playing field?"),
     SHORT_LONG, [
         (("Marathon", "Marathon"), 42195), (("Eine Runde auf der Laufbahn", "One lap on the running track"), 400),
         (("Fußballfeld (Länge)", "Football pitch (length)"), 105), (("Olympisches Schwimmbecken", "Olympic swimming pool"), 50),
         (("Basketballfeld (Länge)", "Basketball court (length)"), 28), (("Tennisplatz (Länge)", "Tennis court (length)"), 23.77),
         (("Volleyballfeld (Länge)", "Volleyball court (length)"), 18), (("Abstand Elfmeterpunkt–Tor", "Penalty spot to goal"), 11),
         (("Tischtennisplatte (Länge)", "Table tennis table (length)"), 2.74)],
     L("m"), "Regelwerke der Sportverbände (World Athletics, FIFA, FIBA, ITF, FIVB, ITTF)")

card("sport", "spo-team-size", "SPORT", 1,
     L("Wie viele Spieler einer Mannschaft stehen gleichzeitig auf dem Feld?", "How many players of one team are on the field at once?"),
     FEW_MANY, [
         (("Australian Football", "Australian rules football"), 18), (("Rugby Union", "Rugby union"), 15),
         (("Fußball", "Football (soccer)"), 11), (("Baseball", "Baseball"), 9), (("Handball", "Handball"), 7),
         (("Volleyball", "Volleyball"), 6), (("Basketball", "Basketball"), 5), (("Beachvolleyball", "Beach volleyball"), 2),
         (("Tennis (Einzel)", "Tennis (singles)"), 1)],
     L("Spieler", "players"), "Regelwerke der Sportarten")

card("sport", "spo-running", "SPORT", 1,
     L("Wie lange dauert der Weltrekord der Männer?", "How long is the men's world record?"),
     SHORT_LONG, [
         (("100 m", "100 m"), 9.58), (("110 m Hürden", "110 m hurdles"), 12.80), (("200 m", "200 m"), 19.19),
         (("400 m", "400 m"), 43.03), (("800 m", "800 m"), 100.91), (("1500 m", "1500 m"), 206.0),
         (("5000 m", "5000 m"), 755.36), (("10 000 m", "10,000 m"), 1571.0), (("Marathon", "Marathon"), 7235)],
     L("Sekunden", "seconds"), "World Athletics: Weltrekorde (Stand der Erstellung, gerundet)")

card("sport", "spo-numbers", "SPORT", 2,
     L("Wie groß ist die Zahl?", "How big is the number?"),
     LOW_HIGH, [
         (("Perfektes Spiel beim Bowling", "Perfect game in bowling"), 300),
         (("Höchstwurf mit drei Darts", "Highest score with three darts"), 180),
         (("Maximum Break beim Snooker", "Maximum break in snooker"), 147), (("Felder auf dem Schachbrett", "Squares on a chessboard"), 64),
         (("Punkte für das Bullseye beim Darts", "Points for a bullseye in darts"), 50),
         (("Löcher auf einem Golfplatz", "Holes on a golf course"), 18),
         (("Punkte für einen Satz im Tischtennis", "Points to win a table tennis game"), 11),
         (("Pins beim Bowling", "Pins in bowling"), 10), (("Punkte für einen Dreier im Basketball", "Points for a three-pointer"), 3)],
     L("Zahl", "number"), "Regelwerke der Sportarten")

card("sport", "spo-ball-weight", "SPORT", 2,
     L("Wie schwer ist das Sportgerät?", "How heavy is the sports equipment?"),
     LIGHT_HEAVY, [
         (("Tischtennisball", "Table tennis ball"), 2.7), (("Golfball", "Golf ball"), 45.9), (("Tennisball", "Tennis ball"), 58),
         (("Baseball", "Baseball"), 145), (("Fußball", "Football (soccer)"), 430), (("Basketball", "Basketball"), 600),
         (("Speer (Männer)", "Javelin (men)"), 800), (("Diskus (Männer)", "Discus (men)"), 2000),
         (("Kugel beim Kugelstoßen (Männer)", "Shot put (men)"), 7260)],
     L("g"), "Regelwerke der Sportverbände (gerundet)")

# ---------------------------------------------------------------- FOOD
card("food", "foo-brands", "FOOD", 2,
     L("Wann wurde es erfunden bzw. gegründet?", "When was it invented or founded?"),
     EARLY_LATE, [
         (("Heinz Tomatenketchup", "Heinz tomato ketchup"), 1876), (("Coca-Cola", "Coca-Cola"), 1886),
         (("Toblerone", "Toblerone"), 1908), (("Haribo", "Haribo"), 1920), (("Fanta", "Fanta"), 1940),
         (("Currywurst (Berlin)", "Currywurst (Berlin)"), 1949), (("Nutella", "Nutella"), 1964),
         (("Erster Starbucks (Seattle)", "First Starbucks (Seattle)"), 1971), (("Red Bull", "Red Bull"), 1987)],
     UNIT_YEAR, "Wikipedia-Artikel der Produkte und Unternehmen", years=True)

card("food", "foo-calories", "FOOD", 1,
     L("Wie viele Kilokalorien stecken in 100 Gramm?", "How many kilocalories are in 100 grams?"),
     FEW_MANY, [
         (("Speiseöl", "Cooking oil"), 884), (("Butter", "Butter"), 741), (("Vollmilchschokolade", "Milk chocolate"), 535),
         (("Zucker", "Sugar"), 400), (("Weißbrot", "White bread"), 265), (("Hühnerei", "Chicken egg"), 150),
         (("Banane", "Banana"), 89), (("Apfel", "Apple"), 52), (("Salatgurke", "Cucumber"), 15)],
     L("kcal"), "Nährwerttabellen (z. B. USDA FoodData Central), gerundete Durchschnittswerte")

card("food", "foo-scoville", "FOOD", 3,
     L("Wie scharf ist es (Scoville-Grad)?", "How hot is it (Scoville heat units)?"),
     MILD_HOT, [
         (("Reines Capsaicin", "Pure capsaicin"), 16000000), (("Carolina Reaper", "Carolina Reaper"), 1641000),
         (("Bhut Jolokia", "Bhut jolokia"), 1000000), (("Habanero", "Habanero"), 200000), (("Cayennepfeffer", "Cayenne pepper"), 40000),
         (("Jalapeño", "Jalapeño"), 5000), (("Poblano", "Poblano"), 1500), (("Peperoncini (Friggitelli)", "Pepperoncini"), 300),
         (("Gemüsepaprika", "Bell pepper"), 0)],
     L("Scoville"), "Wikipedia: Scoville-Skala (Mittelwerte der angegebenen Spannen)")

# ---------------------------------------------------------------- EVERYDAY
card("everyday", "eve-durations", "EVERYDAY", 1,
     L("Wie lange dauert es?", "How long does it take?"),
     SHORT_LONG, [
         (("Ein Wimpernschlag", "A blink of an eye"), 0.3), (("Ein Herzschlag in Ruhe", "A heartbeat at rest"), 0.8),
         (("Halbzeitpause beim Fußball", "Football half-time break"), 900), (("Ein Fußballspiel (ohne Pause)", "A football match (without break)"), 5400),
         (("Ein Tag", "One day"), 86400), (("Eine Woche", "One week"), 604800), (("Eine Million Sekunden", "One million seconds"), 1000000),
         (("Ein Jahr", "One year"), 31536000), (("Eine Milliarde Sekunden", "One billion seconds"), 1000000000)],
     L("Sekunden", "seconds"), "Umrechnung der Zeiteinheiten; Lidschlag/Herzschlag als Richtwerte")

card("everyday", "eve-sizes", "EVERYDAY", 2,
     L("Wie groß ist es (längste Seite bzw. Durchmesser)?", "How big is it (longest side or diameter)?"),
     SMALL_BIG, [
         (("1-Cent-Münze", "1 cent coin"), 1.625), (("1-Euro-Münze", "1 euro coin"), 2.325), (("2-Euro-Münze", "2 euro coin"), 2.575),
         (("Kreditkarte", "Credit card"), 8.56), (("5-Euro-Schein", "5 euro note"), 12.0), (("50-Euro-Schein", "50 euro note"), 14.0),
         (("500-Euro-Schein", "500 euro note"), 16.0), (("DIN-A4-Blatt", "A4 sheet of paper"), 29.7),
         (("Fußballtor (Höhe)", "Football goal (height)"), 244)],
     L("cm"), "EZB (Euro-Banknoten und -Münzen); ISO 216; ISO/IEC 7810; FIFA-Regeln")

card("everyday", "eve-counts", "EVERYDAY", 1,
     L("Wie viele sind es?", "How many are there?"),
     FEW_MANY, [
         (("Tasten eines Klaviers", "Keys on a piano"), 88), (("Karten im Pokerblatt (ohne Joker)", "Cards in a poker deck (no jokers)"), 52),
         (("Felder beim Monopoly", "Spaces on a Monopoly board"), 40), (("Karten beim Skat", "Cards in a Skat deck"), 32),
         (("Steine im Domino (Doppel-Sechs)", "Tiles in double-six dominoes"), 28),
         (("Augen auf einem Würfel (zusammen)", "Pips on a die (total)"), 21), (("Schachfiguren pro Spieler", "Chess pieces per player"), 16),
         (("Tierkreiszeichen", "Signs of the zodiac"), 12), (("Seiten eines Würfels", "Faces of a die"), 6)],
     L("Stück", "pieces"), "Allgemein bekannte Spielregeln und Normen")

card("everyday", "eve-weights", "EVERYDAY", 2,
     L("Wie schwer ist es?", "How heavy is it?"),
     LIGHT_HEAVY, [
         (("1-Cent-Münze", "1 cent coin"), 2.3), (("Tischtennisball", "Table tennis ball"), 2.7),
         (("DIN-A4-Blatt (80 g/m²)", "A4 sheet (80 g/m²)"), 5), (("1-Euro-Münze", "1 euro coin"), 7.5),
         (("2-Euro-Münze", "2 euro coin"), 8.5), (("Golfball", "Golf ball"), 45.9), (("Hühnerei (Größe M)", "Chicken egg (medium)"), 58),
         (("Fußball", "Football (soccer)"), 430), (("Ein Liter Wasser", "One litre of water"), 1000)],
     L("g"), "EZB (Euro-Münzen); ITTF; R&A; EU-Vermarktungsnormen für Eier; FIFA")

card("everyday", "eve-dialcodes", "EVERYDAY", 3,
     L("Wie lautet die internationale Telefonvorwahl?", "What is the international dialling code?"),
     LOW_HIGH, [
         (("USA", "USA"), 1), (("Frankreich", "France"), 33), (("Italien", "Italy"), 39), (("Schweiz", "Switzerland"), 41),
         (("Österreich", "Austria"), 43), (("Deutschland", "Germany"), 49), (("Japan", "Japan"), 81), (("China", "China"), 86),
         (("Indien", "India"), 91)],
     L("+"), "ITU-T E.164 Ländervorwahlen")

card("everyday", "eve-volumes", "CURIOUS", 2,
     L("Wie viel passt hinein?", "How much does it hold?"),
     FEW_MANY, [
         (("Teelöffel", "Teaspoon"), 0.005), (("Schnapsglas (2 cl)", "Shot glass (2 cl)"), 0.02), (("Getränkedose", "Drink can"), 0.33),
         (("Weinflasche", "Wine bottle"), 0.75), (("Maßkrug", "Beer stein (Maß)"), 1.0),
         (("Getränkekasten (20 × 0,5 l)", "Crate of drinks (20 × 0.5 l)"), 10), (("Bierfass (Standard)", "Beer keg (standard)"), 50),
         (("Badewanne (gefüllt)", "Bathtub (filled)"), 150), (("Olympisches Schwimmbecken", "Olympic swimming pool"), 2500000)],
     L("Liter", "litres"), "Übliche Normgrößen; Olympia-Becken 50 × 25 × 2 m")

# ---------------------------------------------------------------- RECORDS
card("records", "rec-depths", "RECORDS", 3,
     L("Wie tief reicht es hinab?", "How deep does it go?"),
     SHALLOW_DEEP, [
         (("Kola-Bohrung (tiefstes Bohrloch)", "Kola Superdeep Borehole"), 12262),
         (("Marianengraben", "Mariana Trench"), 10935), (("Wrack der Titanic", "Wreck of the Titanic"), 3800),
         (("Grand Canyon", "Grand Canyon"), 1857), (("Baikalsee", "Lake Baikal"), 1642), (("Ostsee (tiefste Stelle)", "Baltic Sea (deepest point)"), 459),
         (("Bodensee", "Lake Constance"), 251), (("U-Bahnhof Arsenalna (Kiew)", "Arsenalna metro station (Kyiv)"), 105),
         (("Eurotunnel (tiefster Punkt)", "Channel Tunnel (deepest point)"), 75)],
     L("m"), "Wikipedia-Artikel der Orte (gerundet)")

card("records", "rec-heights", "RECORDS", 2,
     L("Wie hoch ist der Rekordhalter?", "How tall is the record holder?"),
     LOW_HIGH, [
         (("Mount Everest", "Mount Everest"), 8849), (("Salto Ángel (höchster Wasserfall)", "Angel Falls (tallest waterfall)"), 979),
         (("Burj Khalifa (höchstes Gebäude)", "Burj Khalifa (tallest building)"), 828),
         (("Viaduc de Millau (höchster Brückenpfeiler)", "Millau Viaduct (tallest bridge pier)"), 343),
         (("Ain Dubai (größtes Riesenrad)", "Ain Dubai (largest Ferris wheel)"), 250),
         (("Statue of Unity (höchste Statue)", "Statue of Unity (tallest statue)"), 182),
         (("Ulmer Münster (höchster Kirchturm)", "Ulm Minster (tallest church steeple)"), 161.5),
         (("Hyperion (höchster Baum)", "Hyperion (tallest tree)"), 116),
         (("Robert Wadlow (größter Mensch)", "Robert Wadlow (tallest person)"), 2.72)],
     L("m"), "Wikipedia-Artikel der Rekordhalter (gerundet)")

card("records", "rec-lengths", "RECORDS", 2,
     L("Wie lang ist es?", "How long is it?"),
     SHORT_LONG, [
         (("Erdäquator", "Earth's equator"), 40075), (("Transsibirische Eisenbahn", "Trans-Siberian Railway"), 9288),
         (("Nil", "Nile"), 6650), (("Rhein", "Rhine"), 1233), (("Danyang–Kunshan-Brücke (längste Brücke)", "Danyang–Kunshan Bridge (longest bridge)"), 164.8),
         (("Gotthard-Basistunnel", "Gotthard Base Tunnel"), 57.1), (("Eurotunnel", "Channel Tunnel"), 50.5),
         (("Marathon", "Marathon"), 42.195), (("Golden Gate Bridge", "Golden Gate Bridge"), 2.737)],
     L("km"), "Wikipedia-Artikel (gerundet)")

card("records", "rec-islands", "RECORDS", 2,
     L("Wie groß ist die Insel?", "How large is the island?"),
     SMALL_BIG, [
         (("Grönland", "Greenland"), 2166000), (("Neuguinea", "New Guinea"), 786000), (("Borneo", "Borneo"), 743000),
         (("Madagaskar", "Madagascar"), 587000), (("Großbritannien", "Great Britain"), 209000), (("Island", "Iceland"), 103000),
         (("Sizilien", "Sicily"), 25700), (("Mallorca", "Majorca"), 3640), (("Rügen", "Rügen"), 926)],
     L("km²"), "Wikipedia: Liste der größten Inseln der Erde (gerundet)")

# ---------------------------------------------------------------- CURIOUS
card("curious", "cur-ages", "CURIOUS", 2,
     L("Wie alt wurde die Person?", "How old did the person become?"),
     YOUNG_OLD, [
         (("Wolfgang Amadeus Mozart", "Wolfgang Amadeus Mozart"), 35), (("Elvis Presley", "Elvis Presley"), 42),
         (("Ludwig van Beethoven", "Ludwig van Beethoven"), 56), (("Albert Einstein", "Albert Einstein"), 76),
         (("Johann Wolfgang von Goethe", "Johann Wolfgang von Goethe"), 82), (("Pablo Picasso", "Pablo Picasso"), 91),
         (("Elisabeth II.", "Elizabeth II"), 96), (("Johannes Heesters", "Johannes Heesters"), 108),
         (("Jeanne Calment (ältester Mensch)", "Jeanne Calment (oldest person)"), 122)],
     L("Jahre", "years"), "Wikipedia-Artikel der Personen (Lebensdaten)")

# ---------------------------------------------------------------- ENTERTAINMENT
card("entertainment", "ent-films", "ENTERTAINMENT", 1,
     L("Wann kam der Film heraus?", "When was the film released?"),
     EARLY_LATE, [
         (("Metropolis", "Metropolis"), 1927), (("Vom Winde verweht", "Gone with the Wind"), 1939), (("Psycho", "Psycho"), 1960),
         (("Der Pate", "The Godfather"), 1972), (("Krieg der Sterne", "Star Wars"), 1977), (("Titanic", "Titanic"), 1997),
         (("Der Herr der Ringe: Die Gefährten", "The Lord of the Rings: The Fellowship of the Ring"), 2001),
         (("Avatar", "Avatar"), 2009), (("Barbie", "Barbie"), 2023)],
     UNIT_YEAR, "Wikipedia-Artikel der Filme (Erstveröffentlichung)", years=True)

card("entertainment", "ent-music", "ENTERTAINMENT", 2,
     L("Wann wurde das Werk veröffentlicht bzw. uraufgeführt?", "When was the work released or premiered?"),
     EARLY_LATE, [
         (("Mozart: Die Zauberflöte", "Mozart: The Magic Flute"), 1791), (("Beethoven: 9. Sinfonie", "Beethoven: Symphony No. 9"), 1824),
         (("Elvis: Heartbreak Hotel", "Elvis: Heartbreak Hotel"), 1956), (("Beatles: Please Please Me (Album)", "Beatles: Please Please Me (album)"), 1963),
         (("Queen: Bohemian Rhapsody", "Queen: Bohemian Rhapsody"), 1975), (("Michael Jackson: Thriller", "Michael Jackson: Thriller"), 1982),
         (("Nirvana: Nevermind", "Nirvana: Nevermind"), 1991), (("Lena: Satellite (ESC-Sieg)", "Lena: Satellite (Eurovision win)"), 2010),
         (("Luis Fonsi: Despacito", "Luis Fonsi: Despacito"), 2017)],
     UNIT_YEAR, "Wikipedia-Artikel der Werke", years=True)

card("entertainment", "ent-books", "ENTERTAINMENT", 2,
     L("Wann erschien das Buch zum ersten Mal?", "When was the book first published?"),
     EARLY_LATE, [
         (("Goethe: Faust I", "Goethe: Faust, Part One"), 1808), (("Grimms Kinder- und Hausmärchen", "Grimms' Fairy Tales"), 1812),
         (("Alice im Wunderland", "Alice's Adventures in Wonderland"), 1865), (("Kafka: Die Verwandlung", "Kafka: The Metamorphosis"), 1915),
         (("Der kleine Prinz", "The Little Prince"), 1943), (("Orwell: 1984", "Orwell: Nineteen Eighty-Four"), 1949),
         (("Die unendliche Geschichte", "The Neverending Story"), 1979),
         (("Harry Potter und der Stein der Weisen", "Harry Potter and the Philosopher's Stone"), 1997),
         (("Die Tribute von Panem", "The Hunger Games"), 2008)],
     UNIT_YEAR, "Wikipedia-Artikel der Bücher (Erstausgabe)", years=True)

card("entertainment", "ent-games", "ENTERTAINMENT", 2,
     L("Wann erschien das Spiel?", "When was the game released?"),
     EARLY_LATE, [
         (("Mensch ärgere Dich nicht", "Mensch ärgere Dich nicht"), 1914), (("Monopoly", "Monopoly"), 1935), (("Pong", "Pong"), 1972),
         (("Pac-Man", "Pac-Man"), 1980), (("Tetris", "Tetris"), 1984), (("Die Siedler von Catan", "The Settlers of Catan"), 1995),
         (("Die Sims", "The Sims"), 2000), (("Minecraft (erste Version)", "Minecraft (first version)"), 2009),
         (("Fortnite", "Fortnite"), 2017)],
     UNIT_YEAR, "Wikipedia-Artikel der Spiele (Erstveröffentlichung)", years=True)

card("entertainment", "ent-tv", "ENTERTAINMENT", 2,
     L("Wann lief die erste Folge?", "When did the first episode air?"),
     EARLY_LATE, [
         (("Tagesschau", "Tagesschau"), 1952), (("Tatort", "Tatort"), 1970), (("Wetten, dass..?", "Wetten, dass..?"), 1981),
         (("Die Simpsons", "The Simpsons"), 1989), (("Friends", "Friends"), 1994), (("Big Brother (Deutschland)", "Big Brother (Germany)"), 2000),
         (("Breaking Bad", "Breaking Bad"), 2008), (("Game of Thrones", "Game of Thrones"), 2011), (("Squid Game", "Squid Game"), 2021)],
     UNIT_YEAR, "Wikipedia-Artikel der Sendungen (Erstausstrahlung)", years=True)

card("entertainment", "ent-animation", "ENTERTAINMENT", 3,
     L("Wann kam der Animationsfilm ins Kino?", "When was the animated film released?"),
     EARLY_LATE, [
         (("Schneewittchen und die sieben Zwerge", "Snow White and the Seven Dwarfs"), 1937), (("Bambi", "Bambi"), 1942),
         (("Cinderella", "Cinderella"), 1950), (("Das Dschungelbuch", "The Jungle Book"), 1967),
         (("Arielle, die Meerjungfrau", "The Little Mermaid"), 1989), (("Der König der Löwen", "The Lion King"), 1994),
         (("Findet Nemo", "Finding Nemo"), 2003), (("Die Eiskönigin", "Frozen"), 2013), (("Vaiana", "Moana"), 2016)],
     UNIT_YEAR, "Wikipedia-Artikel der Filme (US-Kinostart)", years=True)


def main():
    os.makedirs(OUT, exist_ok=True)
    import random
    total = 0
    for f, lst in cards.items():
        # Shuffle item order per card (reveal order) deterministically so that sorted lists don't give away the answer.
        for c in lst:
            rnd = random.Random(c["id"])
            rnd.shuffle(c["items"])
        with open(os.path.join(OUT, f + ".json"), "w", encoding="utf-8") as fh:
            json.dump({"version": 1, "questions": lst}, fh, ensure_ascii=False, indent=1)
        total += len(lst)
    print(f"{total} cards written to {os.path.abspath(OUT)}")


if __name__ == "__main__":
    main()
