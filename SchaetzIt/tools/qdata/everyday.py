from qdata.common import *

S_TIME = src("Zeiteinheiten (SI) und typische Dauern", "Physikalisch-Technische Bundesanstalt (PTB)", 2024, "https://www.ptb.de/")
S_EURO = src("Euro-Banknoten und -Münzen – technische Merkmale", "Europäische Zentralbank (EZB)", 2024, "https://www.ecb.europa.eu/euro/")
S_DIN = src("DIN EN ISO 216 (Papierformate) und ISO/IEC 7810 (Kartenformate)", "DIN Deutsches Institut für Normung", 2024, "https://www.din.de/")
S_HOUSE = src("Produktdaten und Normgrößen (Herstellerangaben, typische Werte)", "Verbraucherzentrale / Herstellerangaben", 2024, "https://www.verbraucherzentrale.de/")
S_INV = src("Erfindungen des Alltags", "Deutsches Patent- und Markenamt (DPMA) – Erfindergeschichten", 2024, "https://www.dpma.de/")
S_DE = src("Chronik: Einführung von Regelungen in Deutschland", "Bundesregierung / Bundesgesetzblatt", 2024, "https://www.bundesregierung.de/")
S_STVO = src("Straßenverkehrs-Ordnung (StVO) und Elektrokleinstfahrzeuge-Verordnung", "Bundesministerium für Digitales und Verkehr / gesetze-im-internet.de", 2024,
             "https://www.gesetze-im-internet.de/stvo_2013/")
S_DIST = src("Luftlinienentfernungen (Großkreisberechnung)", "GeoNames / Großkreisformel", 2024, "https://www.geonames.org/")
S_NOISE = src("Lärm – Geräuschpegel im Vergleich", "Umweltbundesamt (UBA)", 2024, "https://www.umweltbundesamt.de/themen/verkehr-laerm")
S_POWER = src("Stromverbrauch von Haushaltsgeräten (typische Leistung)", "co2online / Verbraucherzentrale", 2024, "https://www.co2online.de/")

DURATIONS = [
    E("Ein Wimpernschlag", "A blink of an eye", 0.3), E("Ein Herzschlag in Ruhe", "A heartbeat at rest", 0.8), E("Grünphase einer Fußgängerampel (typisch)", "Pedestrian green phase (typical)", 15),
    E("Zähneputzen (empfohlen)", "Brushing teeth (recommended)", 120), E("Ein Ei weich kochen", "Soft-boiling an egg", 300), E("Halbzeitpause beim Fußball", "Football half-time break", 900),
    E("Eine Schulstunde", "One school lesson", 2700), E("Ein Fußballspiel (ohne Pause)", "A football match (without break)", 5400), E("Ein Tag", "One day", 86400),
    E("Eine Woche", "One week", 604800), E("Eine Million Sekunden", "One million seconds", 1000000), E("Ein Monat (30 Tage)", "One month (30 days)", 2592000),
    E("Ein Jahr", "One year", 31536000), E("Eine Milliarde Sekunden", "One billion seconds", 1000000000), E("80 Lebensjahre", "80 years of life", 2524608000),
    E("Ein Kinofilm (typisch)", "A feature film (typical)", 6600),
]
SIZES = [
    E("1-Cent-Münze", "1 cent coin", 1.625), E("2-Cent-Münze", "2 cent coin", 1.875), E("5-Cent-Münze", "5 cent coin", 2.125), E("50-Cent-Münze", "50 cent coin", 2.425),
    E("2-Euro-Münze", "2 euro coin", 2.575), E("Kreditkarte (lange Seite)", "Credit card (long side)", 8.56), E("5-Euro-Schein (Länge)", "5 euro note (length)", 12.0),
    E("50-Euro-Schein (Länge)", "50 euro note (length)", 14.0), E("Postkarte DIN A6 (lange Seite)", "A6 postcard (long side)", 14.8),
    E("500-Euro-Schein (Länge)", "500 euro note (length)", 16.0), E("DIN-A4-Blatt (lange Seite)", "A4 sheet (long side)", 29.7),
    E("DIN-A3-Blatt (lange Seite)", "A3 sheet (long side)", 42.0), E("DIN-A0-Bogen (lange Seite)", "A0 sheet (long side)", 118.9),
    E("Normtür (Höhe)", "Standard door (height)", 201), E("Fußballtor (Höhe)", "Football goal (height)", 244), E("Fußballtor (Breite)", "Football goal (width)", 732),
    E("1-Euro-Münze", "1 euro coin", 2.325), E("CD (Durchmesser)", "CD (diameter)", 12.1),
]
WEIGHTS = [
    E("1-Cent-Münze", "1 cent coin", 2.3), E("Tischtennisball", "Table tennis ball", 2.7), E("DIN-A4-Blatt (80 g/m²)", "A4 sheet (80 g/m²)", 5),
    E("1-Euro-Münze", "1 euro coin", 7.5), E("2-Euro-Münze", "2 euro coin", 8.5), E("Golfball", "Golf ball", 45.9), E("Hühnerei (Größe M)", "Chicken egg (medium)", 58),
    E("Smartphone (typisch)", "Smartphone (typical)", 190), E("Fußball", "Football (soccer)", 430), E("Ein Liter Wasser", "One litre of water", 1000),
    E("Laptop (13 Zoll, typisch)", "Laptop (13 inch, typical)", 1300), E("Ziegelstein (typisch)", "Brick (typical)", 2500), E("Voller Getränkekasten (20 × 0,5 l Glas)", "Full crate (20 × 0.5 l glass)", 17000),
    E("Waschmaschine (typisch)", "Washing machine (typical)", 70000), E("Briefumschlag DIN lang mit Blatt", "DL envelope with one sheet", 10),
]
VOLUMES = [
    E("Teelöffel", "Teaspoon", 0.005), E("Esslöffel", "Tablespoon", 0.015), E("Schnapsglas (2 cl)", "Shot glass (2 cl)", 0.02), E("Espressotasse (typisch)", "Espresso cup (typical)", 0.05),
    E("Kaffeetasse (typisch)", "Coffee cup (typical)", 0.2), E("Getränkedose", "Drink can", 0.33), E("Weinflasche", "Wine bottle", 0.75), E("Maßkrug", "Beer stein (Maß)", 1.0),
    E("Toilettenspülung (große Taste, modern)", "Toilet flush (large button, modern)", 6), E("Putzeimer (typisch)", "Cleaning bucket (typical)", 10), E("Bierfass (Standard)", "Beer keg (standard)", 50),
    E("Badewanne (gefüllt)", "Bathtub (filled)", 150), E("Regentonne (typisch)", "Rain barrel (typical)", 300), E("Olympisches Schwimmbecken", "Olympic swimming pool", 2500000),
    E("Heizöltank (Einfamilienhaus, typisch)", "Heating oil tank (family home, typical)", 5000),
]
INVENTIONS = [
    E("Sicherheitsnadel", "Safety pin", 1849), E("Dosenöffner", "Can opener", 1858), E("Jeans mit Nieten (Patent)", "Riveted jeans (patent)", 1873),
    E("Glühlampe (Edison)", "Light bulb (Edison)", 1879), E("Aspirin", "Aspirin", 1897), E("Büroklammer (Patent)", "Paper clip (patent)", 1899),
    E("Motorbetriebener Staubsauger", "Motorised vacuum cleaner", 1901), E("Kaffeefilter (Melitta)", "Coffee filter (Melitta)", 1908),
    E("Reißverschluss (moderne Form)", "Zip (modern form)", 1913), E("Tesafilm", "Sticky tape (tesa)", 1936), E("Kugelschreiber (Bíró-Patent)", "Ballpoint pen (Bíró patent)", 1938),
    E("Mikrowellenherd", "Microwave oven", 1947), E("Kreditkarte (Diners Club)", "Credit card (Diners Club)", 1950), E("Klettverschluss (Patent)", "Hook-and-loop fastener (patent)", 1955),
    E("Geldautomat", "Cash machine", 1967), E("Strichcode (erster Scan an einer Kasse)", "Barcode (first checkout scan)", 1974), E("Post-it-Zettel", "Post-it notes", 1980),
    E("QR-Code", "QR code", 1994), E("Kabellose Fernbedienung", "Wireless remote control", 1955), E("Teebeutel (Überlieferung)", "Tea bag (tradition)", 1908),
    E("Elektrische Waschmaschine", "Electric washing machine", 1908),
]
GERMANY = [
    E("Einführung der D-Mark", "Introduction of the Deutsche Mark", 1948), E("Erste Bundestagswahl", "First Bundestag election", 1949),
    E("Start des Farbfernsehens in Deutschland", "Colour TV starts in Germany", 1967), E("Gurtanlegepflicht vorne", "Seat belt requirement (front)", 1976),
    E("Sommerzeit wird (wieder) eingeführt", "Daylight saving time (re)introduced", 1980), E("Führerschein auf Probe", "Probationary driving licence", 1986),
    E("ICE-Linienbetrieb startet", "ICE service starts", 1991), E("Fünfstellige Postleitzahlen", "Five-digit postcodes", 1993),
    E("Rechtschreibreform beschlossen", "Spelling reform adopted", 1996), E("Euro-Bargeld", "Euro cash", 2002), E("Pfand auf Einwegdosen", "Deposit on single-use cans", 2003),
    E("Elektronischer Personalausweis", "Electronic ID card", 2010), E("Gesetzlicher Mindestlohn", "Statutory minimum wage", 2015), E("Deutschlandticket", "Deutschlandticket", 2023),
]
SPEED_LIMITS = [
    E("Schrittgeschwindigkeit (ca.)", "Walking pace (approx.)", 7), E("E-Scooter (bauartbedingt)", "E-scooter (design limit)", 20),
    E("Tempo-30-Zone", "30 km/h zone", 30), E("Kleinkraftrad/Moped (bauartbedingt)", "Moped (design limit)", 45), E("Innerorts", "Built-up area", 50),
    E("Lkw über 7,5 t außerorts", "Lorry over 7.5 t outside towns", 60), E("Lkw auf der Autobahn", "Lorry on the motorway", 80),
    E("Pkw außerorts (Landstraße)", "Car outside towns (rural road)", 100), E("Richtgeschwindigkeit Autobahn", "Recommended motorway speed", 130),
    E("Pedelec (Motorunterstützung bis)", "Pedelec (assistance up to)", 25),
]
FROM_BERLIN = [
    E("Hamburg", "Hamburg", 255), E("München", "Munich", 504), E("Paris", "Paris", 878), E("London", "London", 932), E("Rom", "Rome", 1184),
    E("Moskau", "Moscow", 1608), E("Madrid", "Madrid", 1869), E("Istanbul", "Istanbul", 1735), E("New York", "New York", 6385),
    E("Tokio", "Tokyo", 8918), E("Kapstadt", "Cape Town", 9580), E("Sydney", "Sydney", 16091), E("Köln", "Cologne", 477), E("Kopenhagen", "Copenhagen", 355),
    E("Leipzig", "Leipzig", 149), E("Potsdam", "Potsdam", 27),
]
NOISE = [
    E("Normales Atmen", "Normal breathing", 10), E("Blätterrauschen", "Rustling leaves", 20), E("Flüstern", "Whispering", 30), E("Leiser Kühlschrank", "Quiet fridge", 40),
    E("Normales Gespräch", "Normal conversation", 60), E("Staubsauger", "Vacuum cleaner", 70), E("Starker Straßenverkehr", "Heavy traffic", 80),
    E("Rasenmäher (Benzin)", "Petrol lawnmower", 90), E("Presslufthammer", "Jackhammer", 100), E("Rockkonzert", "Rock concert", 110),
    E("Schmerzgrenze", "Threshold of pain", 120), E("Düsenflugzeug beim Start (in 50 m)", "Jet taking off (at 50 m)", 130),
]
POWER = [
    E("Smartphone-Ladegerät (typisch)", "Smartphone charger (typical)", 20), E("LED-Lampe (typisch)", "LED bulb (typical)", 8), E("Laptop (typisch)", "Laptop (typical)", 50),
    E("Fernseher (LED, typisch)", "LED television (typical)", 100), E("Kühlschrank (Kompressor läuft)", "Fridge (compressor running)", 150),
    E("Staubsauger (EU-Höchstwert)", "Vacuum cleaner (EU maximum)", 900), E("Föhn", "Hair dryer", 2000), E("Backofen (typisch)", "Oven (typical)", 3500),
    E("Wallbox für Elektroautos", "Wall box for electric cars", 11000), E("WLAN-Router", "Wi-Fi router", 10), E("Elektrische Zahnbürste (Laden)", "Electric toothbrush (charging)", 1.5),
    E("Durchlauferhitzer", "Instantaneous water heater", 21000),
]
LENGTHS = [
    E("Streichholz", "Matchstick", 4.5), E("Neuer Bleistift", "New pencil", 17.5), E("Schullineal", "School ruler", 30), E("Baguette", "Baguette", 65),
    E("Fahrrad (Länge)", "Bicycle (length)", 180), E("Pkw (Kompaktklasse)", "Car (compact class)", 430), E("Linienbus", "City bus", 1200),
    E("Blauwal", "Blue whale", 2500), E("Airbus A380", "Airbus A380", 7300), E("Fußballfeld", "Football pitch", 10500),
    E("ICE 4 (zwölfteilig)", "ICE 4 (12 cars)", 34600), E("Kreditkarte", "Credit card", 8.56), E("Bett (Standardlänge)", "Bed (standard length)", 200),
]
HEIGHTS = [
    E("Bordstein (typisch)", "Kerb (typical)", 0.12), E("Esstisch", "Dining table", 0.75), E("Türklinke", "Door handle", 1.05), E("Normtür", "Standard door", 2.01),
    E("Zimmerdecke (Altbau, typisch)", "Ceiling (old building, typical)", 3.5), E("Doppeldeckerbus", "Double-decker bus", 4.4),
    E("Straßenlaterne (typisch)", "Street lamp (typical)", 8), E("Einfamilienhaus (First, typisch)", "Family house (ridge, typical)", 9.5),
    E("Sprungturm (höchster)", "Diving tower (highest)", 10.5), E("Basketballkorb", "Basketball hoop", 3.05), E("Ampel (Signalgeber, ca.)", "Traffic light (signal head, approx.)", 2.5),
    E("Kölner Dom", "Cologne Cathedral", 157), E("Berliner Fernsehturm", "Berlin TV Tower", 368), E("Gartenzaun (typisch)", "Garden fence (typical)", 1.2),
]
COUNTS = [
    E("Tasten eines Klaviers", "Keys on a piano", 88), E("Karten im Pokerblatt (ohne Joker)", "Cards in a poker deck (no jokers)", 52),
    E("Felder beim Monopoly", "Spaces on a Monopoly board", 40), E("Karten beim Skat", "Cards in a Skat deck", 32), E("Steine im Domino (Doppel-Sechs)", "Tiles in double-six dominoes", 28),
    E("Augen auf einem Würfel (zusammen)", "Pips on a die (total)", 21), E("Schachfiguren pro Spieler", "Chess pieces per player", 16),
    E("Tierkreiszeichen", "Signs of the zodiac", 12), E("Seiten eines Würfels", "Faces of a die", 6), E("Felder auf dem Schachbrett", "Squares on a chessboard", 64),
    E("Buchstaben im deutschen Alphabet (ohne Umlaute und ß)", "Letters in the German alphabet (without umlauts and ß)", 26),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"eve-{p}-{n:03d}"

    def multi(key, q, labels, unit, table, s, diffs, years=False):
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "EVERYDAY", d, q, labels, "asc", unit, table, s, years=years, seed=f"{key}{k}")

    multi("dur", L("Wie lange dauert es?", "How long does it take?"), SHORT_LONG, L("Sekunden", "seconds"), DURATIONS, S_TIME, (1, 1, 2, 3))
    multi("size", L("Wie groß ist es (längste Seite bzw. Durchmesser)?", "How big is it (longest side or diameter)?"), SMALL_BIG, L("cm"), SIZES, S_EURO, (1, 2, 2, 3))
    multi("weight", L("Wie schwer ist es?", "How heavy is it?"), LIGHT_HEAVY, L("g"), WEIGHTS, S_HOUSE, (1, 1, 2, 3))
    multi("vol", L("Wie viel passt hinein?", "How much does it hold?"), SMALL_LARGE_NUM, L("Liter", "litres"), VOLUMES, S_HOUSE, (1, 2, 2, 3))
    multi("inv", L("Wann wurde es erfunden bzw. eingeführt?", "When was it invented or introduced?"), EARLY_LATE, YEAR, INVENTIONS, S_INV, (1, 2, 2, 3, 3, 3), years=True)
    multi("de", L("Wann wurde es in Deutschland eingeführt?", "When was it introduced in Germany?"), EARLY_LATE, YEAR, GERMANY, S_DE, (2, 3), years=True)
    multi("speed", L("Wie schnell darf bzw. kann man hier in Deutschland höchstens fahren?", "What is the maximum speed here in Germany?"), SLOW_FAST,
          L("km/h"), SPEED_LIMITS, S_STVO, (2,))
    multi("dist", L("Wie weit ist es Luftlinie von Berlin entfernt?", "How far is it from Berlin as the crow flies?"), NEAR_FAR, L("km"), FROM_BERLIN, S_DIST, (1, 2, 3))
    multi("noise", L("Wie laut ist es (typisch)?", "How loud is it (typically)?"), (L("leise", "quiet"), L("laut", "loud")), L("dB"), NOISE, S_NOISE, (1, 2, 3))
    multi("power", L("Wie viel elektrische Leistung braucht das Gerät?", "How much electrical power does the device draw?"), SMALL_LARGE_NUM, L("Watt", "watts"),
          POWER, S_POWER, (1, 2, 3))
    multi("len", L("Wie lang ist es?", "How long is it?"), SHORT_LONG, L("cm"), LENGTHS, S_HOUSE, (1, 2, 3))
    multi("height", L("Wie hoch ist es?", "How high is it?"), LOW_HIGH, L("m"), HEIGHTS, S_HOUSE, (1, 2))
    multi("count", L("Wie viele sind es?", "How many are there?"), FEW_MANY, L("Stück", "pieces"), COUNTS, S_HOUSE, (1, 2))
