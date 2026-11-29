"""Additional record facts (V3): extends existing tables and adds new ones."""
from qdata.common import *
from qdata import records as R

S_OLY = src("Olympedia – Medaillenspiegel einzelner Athletinnen und Athleten", "OlyMADMen / Olympedia", 2024, "https://www.olympedia.org/")
S_WR = src("World Records (Stand 2024)", "World Athletics", 2024, "https://worldathletics.org/records/by-category/world-records")


def build(b, f):
    R.HEAVY.extend([
        E("Space Shuttle (beim Start, gesamt)", "Space Shuttle (at launch, total)", 2030000), E("Titanic (Verdrängung)", "Titanic (displacement)", 52310000),
        E("Seawise Giant (größtes Schiff, beladen)", "Seawise Giant (largest ship, loaded)", 657000000), E("Argentinosaurus (geschätzt)", "Argentinosaurus (estimated)", 70000),
        E("Große Glocke von Big Ben", "Great Bell of Big Ben", 13760), E("Petersglocke im Kölner Dom", "St Peter's Bell, Cologne Cathedral", 24000),
        E("Schaufelradbagger 288", "Bucket-wheel excavator 288", 13500000),
    ])
    R.FAST.extend([
        E("Voyager 1 (relativ zur Sonne)", "Voyager 1 (relative to the Sun)", 61000), E("Schall in Luft (20 °C)", "Sound in air (20 °C)", 1235),
        E("Erde auf ihrer Bahn um die Sonne", "Earth on its orbit around the Sun", 107000), E("Schnellster Hubschrauber (Westland Lynx)", "Fastest helicopter (Westland Lynx)", 400.9),
        E("Freier Fall von Felix Baumgartner", "Felix Baumgartner's free fall", 1357.6), E("Segelrekord (Vestas Sailrocket 2)", "Sailing record (Vestas Sailrocket 2)", 121),
    ])
    R.OLD.extend([
        E("Erde", "Earth", 4540000000), E("Älteste Homo-sapiens-Funde (Jebel Irhoud)", "Oldest Homo sapiens fossils (Jebel Irhoud)", 300000),
        E("Älteste Brotreste (Jordanien)", "Oldest bread remains (Jordan)", 14400), E("Jericho (frühe Besiedlung, ca.)", "Jericho (early settlement, approx.)", 11000),
        E("Ältester Wein (Georgien, ca.)", "Oldest wine (Georgia, approx.)", 8000), E("Chinchorro-Mumien (älteste, ca.)", "Chinchorro mummies (oldest, approx.)", 7000),
    ])
    R.HUMAN_LIMITS.extend([
        E("Kola-Bohrung (tiefstes Bohrloch)", "Kola borehole (deepest hole)", -12262), E("Tiefstes Bergwerk (Mponeng, ca.)", "Deepest mine (Mponeng, approx.)", -4000),
        E("Höchster Verkehrsflughafen (Daocheng Yading)", "Highest airport (Daocheng Yading)", 4411), E("Höchste befahrbare Passstraße (Umling La)", "Highest motorable pass (Umling La)", 5799),
        E("Grund des Baikalsees", "Bottom of Lake Baikal", -1186), E("Reiseflughöhe der Concorde", "Concorde cruising altitude", 18300),
    ])
    R.NATURE_LEN.extend([
        E("Küstenmammutbaum „Hyperion“ (Höhe)", "Coast redwood \"Hyperion\" (height)", 116), E("Giraffe (Höhe)", "Giraffe (height)", 5.5),
        E("Afrikanischer Elefant (Schulterhöhe, Rekord)", "African elephant (shoulder height, record)", 4), E("Riesenbambus (Höhe, ca.)", "Giant bamboo (height, approx.)", 40),
        E("Titanwurz (Blütenstand, Rekord)", "Titan arum (inflorescence, record)", 3.1), E("Rafflesia (Blütendurchmesser)", "Rafflesia (flower diameter)", 1),
    ])
    R.TEMP_REC.extend([
        E("Hitzerekord Australien (Oodnadatta)", "Heat record Australia (Oodnadatta)", 50.7), E("Kälterekord Kanada (Snag)", "Cold record Canada (Snag)", -63),
        E("Kälterekord Afrika (Ifrane)", "Cold record Africa (Ifrane)", -23.9), E("Hitzerekord Großbritannien (2022)", "Heat record UK (2022)", 40.3),
        E("Kälterekord Schweiz (La Brévine)", "Cold record Switzerland (La Brévine)", -41.8),
    ])
    R.DURATION_REC.extend([
        E("Aufenthalt von Apollo 11 auf dem Mond", "Apollo 11's stay on the Moon", 21.6), E("Lindberghs Atlantikflug (1927)", "Lindbergh's Atlantic flight (1927)", 33.5),
        E("Nonstop-Weltumrundung ohne Tanken (GlobalFlyer, 2005)", "Non-stop round-the-world flight without refuelling (GlobalFlyer, 2005)", 67),
        E("Siegerzeit Tour de France 2023 (gesamt)", "Winning time Tour de France 2023 (total)", 82.1), E("Längste Rede im US-Senat (1957)", "Longest speech in the US Senate (1957)", 24.3),
    ])
    ids = Ids("rec-x")
    medals = [
        E("Michael Phelps", "Michael Phelps", 28), E("Larissa Latynina", "Larisa Latynina", 18), E("Marit Bjørgen", "Marit Bjørgen", 15),
        E("Ole Einar Bjørndalen", "Ole Einar Bjørndalen", 13), E("Birgit Fischer", "Birgit Fischer", 12), E("Mark Spitz", "Mark Spitz", 11),
        E("Carl Lewis", "Carl Lewis", 10), E("Claudia Pechstein", "Claudia Pechstein", 9), E("Usain Bolt", "Usain Bolt", 8),
        E("Paavo Nurmi", "Paavo Nurmi", 12), E("Jesse Owens", "Jesse Owens", 4), E("Steffi Graf", "Steffi Graf", 2), E("Katarina Witt", "Katarina Witt", 2),
    ]
    series(b, f, ids, "medals", "RECORDS", L("Wie viele olympische Medaillen gewann die Person insgesamt?", "How many Olympic medals did the person win in total?"),
           FEW_MANY, "asc", L("Medaillen", "medals"), medals, S_OLY, (2,))
    wr_year = [
        E("800 m Frauen (Kratochvílová)", "800 m women (Kratochvílová)", 1983), E("400 m Frauen (Koch)", "400 m women (Koch)", 1985),
        E("Kugelstoßen Frauen (Lissowskaja)", "Shot put women (Lisovskaya)", 1987), E("Weitsprung Männer (Powell)", "Long jump men (Powell)", 1991),
        E("Hochsprung Männer (Sotomayor)", "High jump men (Sotomayor)", 1993), E("1500 m Männer (El Guerrouj)", "1500 m men (El Guerrouj)", 1998),
        E("100 m Männer (Bolt)", "100 m men (Bolt)", 2009), E("800 m Männer (Rudisha)", "800 m men (Rudisha)", 2012), E("Marathon Männer (Kiptum)", "Marathon men (Kiptum)", 2023),
        E("Hammerwurf Männer (Sedych)", "Hammer throw men (Sedykh)", 1986), E("100 m Frauen (Griffith-Joyner)", "100 m women (Griffith-Joyner)", 1988),
    ]
    series(b, f, ids, "wryear", "RECORDS", L("In welchem Jahr wurde der Weltrekord aufgestellt (gültig Stand 2024)?", "In which year was the world record set (valid as of 2024)?"),
           EARLY_LATE, "asc", YEAR, wr_year, S_WR, (3,), years=True)
