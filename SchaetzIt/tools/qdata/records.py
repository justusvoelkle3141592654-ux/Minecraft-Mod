from qdata.common import *

S_GWR = src("Guinness World Records – Rekorddatenbank", "Guinness World Records", 2024, "https://www.guinnessworldrecords.com/records")
S_WMO = src("WMO Weather and Climate Extremes Archive", "World Meteorological Organization (WMO)", 2024, "https://wmo.asu.edu/")
S_BRIT = src("Encyclopaedia Britannica – Artikel zu den Rekordhaltern", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/")
S_NASA = src("NASA – Mission facts (Parker Solar Probe, Apollo 10, X-15)", "NASA", 2024, "https://www.nasa.gov/")

TALL = [
    E("Mount Everest", "Mount Everest", 8849), E("Salto Ángel (höchster Wasserfall)", "Angel Falls (tallest waterfall)", 979),
    E("Burj Khalifa (höchstes Gebäude)", "Burj Khalifa (tallest building)", 828), E("KVLY-Sendemast (USA)", "KVLY-TV mast (USA)", 629),
    E("Schornstein des Kraftwerks Ekibastus", "Ekibastuz power station chimney", 420), E("Viaduc de Millau (höchster Brückenpfeiler)", "Millau Viaduct (tallest bridge pier)", 343),
    E("Fontäne König Fahd (Dschidda)", "King Fahd's Fountain (Jeddah)", 312), E("Staumauer Jinping I (China)", "Jinping-I Dam (China)", 305),
    E("Ain Dubai (größtes Riesenrad)", "Ain Dubai (largest Ferris wheel)", 250), E("Statue of Unity (höchste Statue)", "Statue of Unity (tallest statue)", 182),
    E("Ulmer Münster (höchster Kirchturm)", "Ulm Minster (tallest church steeple)", 161.5), E("Leuchtturm von Dschidda (höchster Leuchtturm)", "Jeddah Light (tallest lighthouse)", 133),
    E("Hyperion (höchster Baum)", "Hyperion (tallest tree)", 116), E("Robert Wadlow (größter Mensch)", "Robert Wadlow (tallest person)", 2.72),
    E("Giraffe (Rekord)", "Giraffe (record)", 5.88), E("Riesenbambus (Rekord, ca.)", "Giant bamboo (record, approx.)", 30), E("Cheops-Pyramide (ursprünglich)", "Great Pyramid (original)", 146.6),
]
DEEP = [
    E("Kola-Bohrung (tiefstes Bohrloch)", "Kola Superdeep Borehole", 12262), E("Marianengraben", "Mariana Trench", 10935),
    E("Wrack der Titanic", "Wreck of the Titanic", 3800), E("Tiefstes Bergwerk (Mponeng)", "Deepest mine (Mponeng)", 4000),
    E("Werjowkina (tiefste Höhle)", "Veryovkina (deepest cave)", 2212), E("Grand Canyon", "Grand Canyon", 1857), E("Baikalsee", "Lake Baikal", 1642),
    E("Ostsee (tiefste Stelle)", "Baltic Sea (deepest point)", 459), E("Tiefster Gerätetauchgang (Ahmed Gabr)", "Deepest scuba dive (Ahmed Gabr)", 332),
    E("Bodensee", "Lake Constance", 251), E("Freitauchen ohne Limit (Herbert Nitsch)", "No-limits freediving (Herbert Nitsch)", 214),
    E("U-Bahnhof Arsenalna (Kiew)", "Arsenalna metro station (Kyiv)", 105), E("Eurotunnel (tiefster Punkt)", "Channel Tunnel (deepest point)", 75),
    E("Tiefster Pool der Welt (Deep Dive Dubai)", "Deepest pool (Deep Dive Dubai)", 60), E("Totes Meer (Uferlinie unter dem Meeresspiegel)", "Dead Sea (shoreline below sea level)", 430),
]
LONG = [
    E("Erdäquator", "Earth's equator", 40075), E("Chinesische Mauer (alle Abschnitte)", "Great Wall of China (all sections)", 21196),
    E("Transsibirische Eisenbahn", "Trans-Siberian Railway", 9288), E("Anden (längstes Gebirge an Land)", "Andes (longest mountain range on land)", 7000),
    E("Nil", "Nile", 6650), E("Great Barrier Reef", "Great Barrier Reef", 2300), E("Rhein", "Rhine", 1233),
    E("Danyang–Kunshan-Brücke (längste Brücke)", "Danyang–Kunshan Bridge (longest bridge)", 164.8), E("Gotthard-Basistunnel", "Gotthard Base Tunnel", 57.1),
    E("Eurotunnel", "Channel Tunnel", 50.5), E("Marathon", "Marathon", 42.195), E("Golden Gate Bridge", "Golden Gate Bridge", 2.737),
    E("Längster Fußgänger-Hängebrücke (Arouca 516, Länge)", "Pedestrian suspension bridge (Arouca 516, length)", 0.516),
    E("Panamakanal", "Panama Canal", 82), E("Suezkanal", "Suez Canal", 193), E("Elbe", "Elbe", 1094), E("Hadrianswall", "Hadrian's Wall", 117.5),
]
HEAVY = [
    E("Cheops-Pyramide", "Great Pyramid of Giza", 5900000000), E("Eiffelturm", "Eiffel Tower", 10100000), E("Riesenmammutbaum „General Sherman“", "Giant sequoia \"General Sherman\"", 1900000),
    E("Antonow An-225 (max. Startgewicht)", "Antonov An-225 (max. take-off weight)", 640000), E("Zar-Glocke (Moskau)", "Tsar Bell (Moscow)", 202000),
    E("Blauwal (Rekord, ca.)", "Blue whale (record, approx.)", 190000), E("Hoba-Meteorit (größter bekannter)", "Hoba meteorite (largest known)", 60000),
    E("Afrikanischer Elefant (Rekord)", "African elephant (record)", 10900), E("Riesenkürbis (Rekord 2023)", "Giant pumpkin (2023 record)", 1247),
    E("Goliathfrosch", "Goliath frog", 3.3), E("Cullinan-Diamant (roh)", "Cullinan diamond (rough)", 0.621), E("Straußenei", "Ostrich egg", 1.4),
    E("Pottwal (Männchen)", "Sperm whale (male)", 45000), E("Freiheitsstatue (Kupferhülle)", "Statue of Liberty (copper skin)", 27000),
]
FAST = [
    E("Parker Solar Probe (Rekord)", "Parker Solar Probe (record)", 692000), E("Apollo 10 (schnellste Menschen)", "Apollo 10 (fastest humans)", 39897),
    E("X-15 (schnellstes Raketenflugzeug)", "X-15 (fastest rocket plane)", 7274), E("SR-71 Blackbird", "SR-71 Blackbird", 3530),
    E("Thrust SSC (Landgeschwindigkeitsrekord)", "Thrust SSC (land speed record)", 1228), E("Magnetschwebebahn L0 (Rekord)", "L0 maglev (record)", 603),
    E("Spirit of Australia (Wassergeschwindigkeitsrekord)", "Spirit of Australia (water speed record)", 511), E("Bugatti Chiron Super Sport (Rekord)", "Bugatti Chiron Super Sport (record)", 490.5),
    E("Wanderfalke (gemessener Sturzflug)", "Peregrine falcon (measured dive)", 389), E("Fahrrad im Windschatten (Rekord)", "Bicycle with pacing (record)", 296),
    E("TGV (Rekord 2007)", "TGV (2007 record)", 574.8), E("Gepard", "Cheetah", 110), E("Usain Bolt (Spitzentempo)", "Usain Bolt (top speed)", 44.7),
    E("Schnellster Aufzug (Shanghai Tower)", "Fastest elevator (Shanghai Tower)", 73.8), E("Schnellste Achterbahn (Formula Rossa)", "Fastest roller coaster (Formula Rossa)", 240),
]
TEMP_REC = [
    E("Kälterekord der Erde (Wostok)", "Earth's cold record (Vostok)", -89.2), E("Kälterekord Nordhalbkugel (Werchojansk)", "Northern hemisphere cold record (Verkhoyansk)", -67.8),
    E("Kälterekord Deutschland (offiziell, 1929)", "Germany's official cold record (1929)", -37.8), E("Wärmster Wert in der Antarktis (2020)", "Warmest Antarctic reading (2020)", 18.3),
    E("Hitzerekord Sibirien (Werchojansk, 2020)", "Siberia heat record (Verkhoyansk, 2020)", 38.0), E("Hitzerekord Deutschland (2019)", "Germany's heat record (2019)", 41.2),
    E("Hitzerekord der Erde (Death Valley)", "Earth's heat record (Death Valley)", 56.7), E("Heißeste gemessene Bodentemperatur (Lut-Wüste)", "Hottest measured ground temperature (Lut Desert)", 70.7),
    E("Höchste Jahresmitteltemperatur (Dallol, ca.)", "Highest annual mean temperature (Dallol, approx.)", 34.4), E("Kälterekord Europa (Ust-Schtschugor)", "European cold record (Ust-Shchugor)", -58.1),
    E("Hitzerekord Europa (Sizilien, 2021)", "European heat record (Sicily, 2021)", 48.8), E("Kälterekord Alpen (Funtensee, inoffiziell)", "Alpine cold record (Funtensee, unofficial)", -45.9),
]
OLD = [
    E("Älteste Gesteine (Acasta-Gneis)", "Oldest rocks (Acasta Gneiss)", 4030000000), E("Älteste Lebensspuren (Stromatolithen)", "Oldest traces of life (stromatolites)", 3480000000),
    E("Älteste Höhlenmalerei (Sulawesi)", "Oldest cave painting (Sulawesi)", 51200), E("Ältestes Musikinstrument (Flöte vom Geißenklösterle)", "Oldest musical instrument (Geißenklösterle flute)", 42000),
    E("Ältester Klonbaum „Old Tjikko“ (Wurzelsystem)", "Oldest clonal tree \"Old Tjikko\" (root system)", 9550), E("Methusalem-Kiefer", "Methuselah pine", 4850),
    E("Älteste Universität (al-Qarawiyyin, Gründung 859)", "Oldest university (al-Qarawiyyin, founded 859)", 1165), E("Ältester Mensch (Jeanne Calment)", "Oldest person (Jeanne Calment)", 122),
    E("Islandmuschel „Ming“", "Ocean quahog \"Ming\"", 507), E("Grönlandwal (geschätzt)", "Bowhead whale (estimated)", 211), E("Älteste Pyramide (Djoser, ca.)", "Oldest pyramid (Djoser, approx.)", 4650),
    E("Ötzi (Gletschermumie, ca.)", "Ötzi the Iceman (approx.)", 5300),
]
HUMAN_LIMITS = [
    E("Höchster Fallschirmsprung (Alan Eustace)", "Highest parachute jump (Alan Eustace)", 41419), E("Mount Everest (Gipfel)", "Mount Everest (summit)", 8849),
    E("Höchste dauerhaft bewohnte Stadt (La Rinconada)", "Highest permanent settlement (La Rinconada)", 5100), E("Höchster Bahnhof (Tanggula)", "Highest railway station (Tanggula)", 5068),
    E("Höchste Hauptstadt (La Paz, Regierungssitz)", "Highest capital (La Paz, seat of government)", 3640), E("Titicacasee (höchster schiffbarer See)", "Lake Titicaca (highest navigable lake)", 3812),
    E("Zugspitze", "Zugspitze", 2962), E("Totes Meer (tiefster Punkt an Land)", "Dead Sea (lowest point on land)", -430),
    E("Tiefster Gerätetauchgang", "Deepest scuba dive", -332), E("Marianengraben (Tauchboot)", "Mariana Trench (submersible)", -10935),
    E("Internationale Raumstation (Bahnhöhe)", "International Space Station (orbit)", 410000), E("Wrack der Titanic", "Wreck of the Titanic", -3800),
]
NATURE_LEN = [
    E("Löwenmähnenqualle (Rekord mit Tentakeln)", "Lion's mane jellyfish (record incl. tentacles)", 37), E("Blauwal (Rekord)", "Blue whale (record)", 30),
    E("Riesentang (ca.)", "Giant kelp (approx.)", 45), E("Netzpython (Rekord)", "Reticulated python (record)", 10), E("Riesenkalmar (Rekord, ca.)", "Giant squid (record, approx.)", 13),
    E("Walhai (Rekord, ca.)", "Whale shark (record, approx.)", 18.8), E("Leistenkrokodil (Rekord, ca.)", "Saltwater crocodile (record, approx.)", 6.2),
    E("Robert Wadlow (größter Mensch)", "Robert Wadlow (tallest person)", 2.72), E("Strauß (größter Vogel, Höhe)", "Ostrich (tallest bird, height)", 2.7),
    E("Stabheuschrecke (längstes Insekt)", "Stick insect (longest insect)", 0.64), E("Goliathkäfer", "Goliath beetle", 0.11), E("Bienenelfe (kleinster Vogel)", "Bee hummingbird (smallest bird)", 0.057),
    E("Paedophryne amauensis (kleinster Frosch)", "Paedophryne amauensis (smallest frog)", 0.0077),
]
DURATION_REC = [
    E("Längstes Tennismatch (Isner–Mahut 2010)", "Longest tennis match (Isner–Mahut 2010)", 11.1), E("Längster Linienflug (Singapur–New York, ca.)", "Longest scheduled flight (Singapore–New York, approx.)", 18.7),
    E("Längster Weltraumflug am Stück (Poljakow)", "Longest single spaceflight (Polyakov)", 10488), E("Längste Regentschaft eines Monarchen (Ludwig XIV.)", "Longest reign of a monarch (Louis XIV)", 630720),
    E("Längster Schlafentzug (Randy Gardner, 1964)", "Longest sleep deprivation (Randy Gardner, 1964)", 264), E("Längste totale Sonnenfinsternis (Maximum, ca.)", "Longest total solar eclipse (maximum, approx.)", 0.125),
    E("Erste Weltumrundung im Ballon ohne Halt (1999)", "First non-stop balloon circumnavigation (1999)", 477), E("Längste Olympische Spiele (London 1908)", "Longest Olympic Games (London 1908)", 4440),
    E("Längster Marathon-Lauf auf dem Laufband (Rekord, ca.)", "Longest treadmill run record (approx.)", 168), E("Längste Mondfinsternis des 21. Jahrhunderts (2018, Totalität)", "Longest lunar eclipse of the 21st century (2018, totality)", 1.72),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"rec-{p}-{n:03d}"

    def multi(key, q, labels, unit, table, s, diffs, order="asc", years=False):
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "RECORDS", d, q, labels, order, unit, table, s, years=years, seed=f"{key}{k}")

    multi("tall", L("Wie hoch ist der Rekordhalter?", "How tall is the record holder?"), LOW_HIGH, L("m"), TALL, S_GWR, (1, 1, 2, 2, 3))
    multi("deep", L("Wie tief reicht es hinab?", "How deep does it go?"), SHALLOW_DEEP, L("m"), DEEP, S_GWR, (1, 1, 2, 3, 3))
    multi("long", L("Wie lang ist es?", "How long is it?"), SHORT_LONG, L("km"), LONG, S_BRIT, (1, 1, 2, 2, 3))
    multi("heavy", L("Wie schwer ist der Rekordhalter?", "How heavy is the record holder?"), LIGHT_HEAVY, L("kg"), HEAVY, S_GWR, (1, 1, 2, 2, 3))
    multi("fast", L("Wie schnell war bzw. ist der Rekord?", "How fast was or is the record?"), SLOW_FAST, L("km/h"), FAST, S_GWR, (1, 1, 2, 3, 3))
    multi("temp", L("Wie hoch bzw. niedrig ist der Temperaturrekord?", "How high or low is the temperature record?"), COLD_HOT, L("°C"), TEMP_REC, S_WMO, (2, 2, 3))
    multi("old", L("Wie alt ist es bzw. wurde es?", "How old is it or did it become?"), YOUNG_OLD, L("Jahre", "years"), OLD, S_GWR, (2, 3, 3))
    multi("place", L("Auf welcher Höhe bzw. Tiefe (über/unter dem Meeresspiegel)?", "At which height or depth (above/below sea level)?"), LOW_HIGH, L("m"),
          HUMAN_LIMITS, S_GWR, (1, 2, 2, 3))
    multi("nature", L("Wie lang bzw. groß wird der Rekordhalter in der Natur?", "How long or large is the record holder in nature?"), SMALL_BIG, L("m"),
          NATURE_LEN, S_GWR, (1, 2, 2, 3))
    multi("dur", L("Wie lange dauerte der Rekord?", "How long did the record last?"), SHORT_LONG, L("Stunden", "hours"), DURATION_REC, S_GWR, (2, 3))
