from qdata.common import *
from qdata.history import PERSONS, S_PERSONS
from qdata.science import BODIES, S_NASA

S_MATH = src("Kombinatorik – exakte Berechnung (Binomialkoeffizienten, Fakultäten)", "Eigene Berechnung nach Standardformeln (vgl. Bronstein, Taschenbuch der Mathematik)", 2024,
             "https://mathworld.wolfram.com/")
S_LANG = src("Ethnologue: Languages of the World – Sprecherzahlen (L1+L2)", "SIL International", 2023, "https://www.ethnologue.com/")
S_BODY = src("Der menschliche Körper in Zahlen", "Max-Planck-Gesellschaft / Spektrum der Wissenschaft (Übersichtsartikel)", 2024, "https://www.mpg.de/")
S_STAIRS = src("Stufenzahlen bekannter Bauwerke (Betreiberangaben)", "Betreiberangaben, zusammengestellt", 2024, "https://www.guinnessworldrecords.com/")
S_CALC = src("Eigene Berechnung aus Strecken- bzw. Flächenangaben (CIA World Factbook, GeoNames)", "Eigene Berechnung", 2024, "https://www.cia.gov/the-world-factbook/")
S_ALPHA = src("Omniglot – Writing systems and languages of the world", "Omniglot", 2024, "https://www.omniglot.com/")

AGE_NOTE = ("Todesjahr minus Geburtsjahr (±1 Jahr)", "year of death minus year of birth (±1 year)")


def ages(group=None):
    out = []
    for p in PERSONS:
        if group and p["group"] not in group:
            continue
        out.append(E(p["de"], p["en"], p["died"] - p["born"], AGE_NOTE))
    return out


MOMENTS = [
    E("Mozart bei seiner ersten Komposition (ca.)", "Mozart at his first composition (approx.)", 5), E("Boris Becker beim ersten Wimbledon-Sieg", "Boris Becker at his first Wimbledon win", 17),
    E("Bill Gates bei der Gründung von Microsoft", "Bill Gates when founding Microsoft", 19), E("Greta Thunberg beim ersten Schulstreik", "Greta Thunberg at her first school strike", 15),
    E("Albert Einstein bei der Relativitätstheorie (1905)", "Albert Einstein at special relativity (1905)", 26), E("Juri Gagarin beim ersten Raumflug", "Yuri Gagarin on the first spaceflight", 27),
    E("Alexander der Große bei seinem Tod", "Alexander the Great at his death", 32), E("Napoleon bei der Kaiserkrönung", "Napoleon at his coronation as emperor", 35),
    E("Neil Armstrong bei der Mondlandung", "Neil Armstrong at the Moon landing", 38), E("Kolumbus bei der Ankunft in Amerika (ca.)", "Columbus on reaching the Americas (approx.)", 41),
    E("Konrad Adenauer bei der Wahl zum Bundeskanzler", "Konrad Adenauer when elected chancellor", 73), E("John Glenn bei seinem zweiten Raumflug", "John Glenn on his second spaceflight", 77),
    E("Marie Curie beim ersten Nobelpreis", "Marie Curie at her first Nobel Prize", 36), E("Steffi Graf beim „Golden Slam“", "Steffi Graf at her \"Golden Slam\"", 19),
    E("Queen Elizabeth II. bei der Krönung", "Queen Elizabeth II at her coronation", 27), E("Charles Lindbergh beim Atlantikflug", "Charles Lindbergh on his Atlantic flight", 25),
]
CELLS = [
    E("Darmschleimhautzellen", "Intestinal lining cells", 4), E("Geschmacksknospen", "Taste buds", 10), E("Hautzellen (Oberhaut)", "Skin cells (epidermis)", 28),
    E("Rote Blutkörperchen", "Red blood cells", 120), E("Leberzellen (ca.)", "Liver cells (approx.)", 400), E("Kopfhaar (Wachstumsphase, ca.)", "Scalp hair (growth phase, approx.)", 1800),
    E("Fettzellen (ca.)", "Fat cells (approx.)", 3000), E("Augenlinsenzellen (lebenslang)", "Eye lens cells (lifelong)", 29000), E("Weiße Blutkörperchen (Neutrophile, ca.)", "White blood cells (neutrophils, approx.)", 1),
    E("Blutplättchen", "Platelets", 9),
]
BODY_NUMBERS = [
    E("Haarausfall pro Tag (normal)", "Hair lost per day (normal)", 80), E("Knochen", "Bones", 206), E("Muskeln (ca.)", "Muscles (approx.)", 650),
    E("Geschmacksknospen (ca.)", "Taste buds (approx.)", 8000), E("Atemzüge pro Tag (ca.)", "Breaths per day (approx.)", 20000),
    E("Herzschläge pro Tag (ca.)", "Heartbeats per day (approx.)", 100000), E("Schweißdrüsen (ca.)", "Sweat glands (approx.)", 3000000),
    E("Nervenzellen im Gehirn (ca.)", "Neurons in the brain (approx.)", 86000000000), E("Rote Blutkörperchen (ca.)", "Red blood cells (approx.)", 25000000000000),
    E("Bakterien im Darm (ca.)", "Bacteria in the gut (approx.)", 38000000000000), E("Zähne (Erwachsene)", "Teeth (adults)", 32), E("Lidschläge pro Tag (ca.)", "Blinks per day (approx.)", 14400),
]
LANGS = [
    E("Englisch", "English", 1456), E("Mandarin-Chinesisch", "Mandarin Chinese", 1138), E("Hindi", "Hindi", 610), E("Spanisch", "Spanish", 559),
    E("Französisch", "French", 310), E("Hocharabisch", "Standard Arabic", 274), E("Portugiesisch", "Portuguese", 264), E("Russisch", "Russian", 255),
    E("Urdu", "Urdu", 232), E("Indonesisch", "Indonesian", 199), E("Deutsch", "German", 133), E("Japanisch", "Japanese", 123), E("Türkisch", "Turkish", 90),
    E("Koreanisch", "Korean", 82), E("Italienisch", "Italian", 68), E("Polnisch", "Polish", 40), E("Niederländisch", "Dutch", 25), E("Griechisch", "Greek", 13.5),
    E("Dänisch", "Danish", 6), E("Isländisch", "Icelandic", 0.35),
]
ALPHABETS = [
    E("Rotokas (Papua-Neuguinea)", "Rotokas (Papua New Guinea)", 12), E("Italienisch", "Italian", 21), E("Griechisch", "Greek", 24), E("Englisch", "English", 26),
    E("Russisch", "Russian", 33), E("Armenisch", "Armenian", 38), E("Japanische Hiragana", "Japanese hiragana", 46), E("Khmer (Konsonanten und Vokale)", "Khmer (consonants and vowels)", 74),
    E("Hawaiianisch", "Hawaiian", 13), E("Finnisch", "Finnish", 29), E("Deutsch (mit ä, ö, ü, ß)", "German (incl. ä, ö, ü, ß)", 30),
]
STAIRS = [
    E("Niesenbahn-Treppe (Schweiz)", "Niesenbahn stairway (Switzerland)", 11674), E("Burj Khalifa (Treppenhaus)", "Burj Khalifa (stairwell)", 2909),
    E("CN Tower (Toronto)", "CN Tower (Toronto)", 1776), E("Empire State Building (bis 86. Etage)", "Empire State Building (to 86th floor)", 1576),
    E("Berliner Fernsehturm", "Berlin TV Tower", 986), E("Ulmer Münster", "Ulm Minster", 768), E("Eiffelturm (bis zur 2. Etage)", "Eiffel Tower (to 2nd floor)", 674),
    E("Kölner Dom (Südturm)", "Cologne Cathedral (south tower)", 533), E("Völkerschlachtdenkmal (Leipzig)", "Monument to the Battle of the Nations (Leipzig)", 500),
    E("Freiheitsstatue (bis zur Krone)", "Statue of Liberty (to the crown)", 354), E("Schiefer Turm von Pisa", "Leaning Tower of Pisa", 294),
    E("Spanische Treppe (Rom)", "Spanish Steps (Rome)", 135), E("Petersdom (zur Kuppel)", "St. Peter's Basilica (to the dome)", 551),
]
WALK_DIST = [("ein Fußballfeld entlang", "along a football pitch", 0.105), ("Berlin – Potsdam", "Berlin – Potsdam", 27), ("einen Marathon", "a marathon", 42.195),
             ("Berlin – Hamburg (Luftlinie)", "Berlin – Hamburg (straight line)", 255), ("Berlin – München (Luftlinie)", "Berlin – Munich (straight line)", 504),
             ("Berlin – Paris (Luftlinie)", "Berlin – Paris (straight line)", 878), ("Berlin – Rom (Luftlinie)", "Berlin – Rome (straight line)", 1184),
             ("die Länge des Nils", "the length of the Nile", 6650), ("einmal um den Äquator", "once around the equator", 40075),
             ("bis zum Mond", "to the Moon", 384400), ("bis zur Sonne", "to the Sun", 149600000), ("Berlin – Madrid (Luftlinie)", "Berlin – Madrid (straight line)", 1869),
             ("die Chinesische Mauer entlang", "along the Great Wall of China", 21196), ("eine Stadionrunde", "one lap of a stadium", 0.4)]
WALK = [E(de[0].upper() + de[1:], en[0].upper() + en[1:], round(km / 5.0, 3), ("bei 5 km/h ohne Pause, berechnet", "at 5 km/h without breaks, calculated")) for de, en, km in WALK_DIST]
AREA_KM2 = [("Kölner Dom (Grundfläche, ca.)", "Cologne Cathedral (footprint, approx.)", 0.0079), ("Vatikanstadt", "Vatican City", 0.44), ("Helgoland", "Heligoland", 1.7),
            ("Monaco", "Monaco", 2.02), ("Tempelhofer Feld (Berlin)", "Tempelhofer Feld (Berlin)", 3.03), ("Sylt", "Sylt", 99), ("Fehmarn", "Fehmarn", 185),
            ("Bodensee", "Lake Constance", 536), ("Berlin", "Berlin", 891.1), ("Saarland", "Saarland", 2570), ("Mallorca", "Majorca", 3640),
            ("Deutschland", "Germany", 357588), ("Russland", "Russia", 17098246), ("Central Park (New York)", "Central Park (New York)", 3.41)]
FIELDS = [E(de, en, round(a * 1_000_000 / 7140, 1), ("Fußballfeld = 105 × 68 m; berechnet", "football pitch = 105 × 68 m; calculated")) for de, en, a in AREA_KM2]
PLANET_WEIGHT = [E(f'Auf {b["de"]}' if b["de"] not in ("Sonne", "Erde", "Mond") else {"Sonne": "Auf der Sonne (Oberfläche)", "Erde": "Auf der Erde", "Mond": "Auf dem Mond"}[b["de"]],
                   f'On {b["en"]}' if b["en"] not in ("Sun", "Moon") else {"Sun": "On the Sun (surface)", "Moon": "On the Moon"}[b["en"]],
                   round(70 * b["grav"] / 9.81, 1), ("berechnet aus der Oberflächenschwerkraft", "calculated from surface gravity"))
                 for b in BODIES if b.get("grav")]
EARTH_VOL = [
    E("Sonne", "Sun", 1300000), E("Jupiter", "Jupiter", 1321), E("Saturn", "Saturn", 764), E("Uranus", "Uranus", 63.1), E("Neptun", "Neptune", 57.7),
    E("Venus", "Venus", 0.857), E("Mars", "Mars", 0.151), E("Merkur", "Mercury", 0.056), E("Erdmond", "Earth's Moon", 0.0203), E("Pluto", "Pluto", 0.0059),
]
POSSIBILITIES = [
    E("Münzwurf", "Coin toss", 2), E("Ein Würfel", "One die", 6), E("Zwei Würfel (unterscheidbar)", "Two dice (distinguishable)", 36),
    E("Dreistelliges Zahlenschloss", "Three-digit combination lock", 1000), E("Vierstellige PIN", "Four-digit PIN", 10000),
    E("Drei Buchstaben (A–Z) hintereinander", "Three letters (A–Z) in a row", 17576), E("Reihenfolgen von 9 Klötzchen", "Orders of 9 blocks", 362880),
    E("Pokerhände (5 aus 52 Karten)", "Poker hands (5 of 52 cards)", 2598960), E("Lotto 6 aus 49", "Lotto 6 of 49", 13983816),
    E("Eurojackpot (5 aus 50 und 2 aus 12)", "Eurojackpot (5 of 50 and 2 of 12)", 139838160), E("Stellungen eines Zauberwürfels", "Rubik's Cube positions", 4.3252003274489856e19),
    E("Gültige Sudoku-Lösungen", "Valid Sudoku grids", 6.67e21), E("Reihenfolgen eines Kartenspiels (52 Karten)", "Orders of a 52-card deck", 8.0658e67),
    E("Skatblätter für einen Spieler (10 aus 32)", "Skat hands for one player (10 of 32)", 64512240),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"cur-{p}-{n:03d}"

    def multi(key, q, labels, unit, table, s, diffs):
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "CURIOUS", d, q, labels, "asc", unit, table, s, seed=f"{key}{k}")

    aq = L("Wie alt wurde die Person?", "How old did the person become?")
    multi("age", aq, YOUNG_OLD, L("Jahre", "years"), ages(), S_PERSONS, (1, 1, 1, 2, 2, 3, 3))
    for g, label, diffs in [(["music", "pop", "art", "lit", "film"], ("Kultur", "culture"), (2, 3)),
                            (["sci", "tech", "phil", "pol"], ("Wissenschaft, Technik, Politik", "science, technology, politics"), (2, 3))]:
        for k, d in enumerate(diffs):
            b.card(f, nid("age"), "CURIOUS", d, L(f"Wie alt wurde die Person ({label[0]})?", f"How old did the person become ({label[1]})?"), YOUNG_OLD, "asc",
                   L("Jahre", "years"), ages(g), S_PERSONS, seed=f"age{label[0]}{k}")
    multi("moment", L("Wie alt war die Person in diesem Moment?", "How old was the person at that moment?"), YOUNG_OLD, L("Jahre", "years"), MOMENTS, S_PERSONS, (1, 1, 2, 2, 3))
    multi("cell", L("Wie lange lebt die Zelle bzw. das Haar ungefähr?", "Roughly how long does the cell or hair live?"), SHORT_LONG, L("Tage", "days"), CELLS, S_BODY, (3,))
    multi("body", L("Wie viele sind es beim Menschen ungefähr?", "Roughly how many are there in a human?"), FEW_MANY, L("Anzahl", "count"), BODY_NUMBERS, S_BODY, (1, 2, 2, 3))
    multi("lang", L("Wie viele Menschen sprechen die Sprache (Mutter- und Zweitsprache)?", "How many people speak the language (native and second language)?"),
          FEW_MANY, L("Mio. Sprecher", "million speakers"), LANGS, S_LANG, (1, 1, 2, 3))
    multi("stairs", L("Wie viele Stufen muss man steigen?", "How many steps do you have to climb?"), FEW_MANY, L("Stufen", "steps"), STAIRS, S_STAIRS, (2, 3))
    multi("walk", L("Wie lange bräuchte man zu Fuß (5 km/h, ohne Pause)?", "How long would it take on foot (5 km/h, without breaks)?"), SHORT_LONG,
          L("Stunden", "hours"), WALK, S_CALC, (1, 2, 2, 3))
    multi("fields", L("Wie viele Fußballfelder groß ist die Fläche?", "How many football pitches would fit on the area?"), SMALL_BIG,
          L("Fußballfelder", "football pitches"), FIELDS, S_CALC, (1, 2, 3))
    multi("planet", L("Wie viel würde eine 70 kg schwere Person dort auf der Waage anzeigen?", "What would scales show there for a person weighing 70 kg?"),
          LIGHT_HEAVY, L("kg"), PLANET_WEIGHT, S_NASA, (1, 2))
    multi("vol", L("Wie oft passt die Erde von ihrem Volumen her hinein?", "How many Earths would fit into it by volume?"), FEW_MANY, L("× Erde", "× Earth"),
          EARTH_VOL, S_NASA, (3,))
    multi("comb", L("Wie viele verschiedene Möglichkeiten gibt es?", "How many different possibilities are there?"), FEW_MANY, L("Möglichkeiten", "possibilities"),
          POSSIBILITIES, S_MATH, (1, 2, 2, 3))
