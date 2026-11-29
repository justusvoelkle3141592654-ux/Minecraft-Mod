from qdata.common import *

S_CTBUH = src("The Skyscraper Center – Höhen und Stockwerke", "Council on Tall Buildings and Urban Habitat (CTBUH)", 2024, "https://www.skyscrapercenter.com/")
S_STRUCT = src("Structurae – Internationale Datenbank für Ingenieurbauwerke", "Structurae (Wiley)", 2024, "https://structurae.net/")
S_DAMS = src("Talsperren der Welt – Höhen (ICOLD World Register of Dams)", "International Commission on Large Dams (ICOLD)", 2024, "https://www.icold-cigb.org/")
S_SIGHT = src("Angaben der Betreiber und Bauherren zu Sehenswürdigkeiten", "Betreiber/Bauherren, zusammengestellt", 2024, "https://www.britannica.com/technology/architecture")
S_HIST = src("Baugeschichte bekannter Bauwerke (Baubeginn und Fertigstellung)", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/")

HEIGHT = [
    E("Brandenburger Tor", "Brandenburg Gate", 26), E("Christus-Statue in Rio (mit Sockel)", "Christ the Redeemer (with pedestal)", 38),
    E("Hermannsdenkmal", "Hermann Monument", 53), E("Schiefer Turm von Pisa", "Leaning Tower of Pisa", 56), E("Freiheitsstatue (mit Sockel)", "Statue of Liberty (with pedestal)", 93),
    E("Atomium", "Atomium", 102), E("Cheops-Pyramide (heute)", "Great Pyramid (today)", 139), E("Kölner Dom", "Cologne Cathedral", 157),
    E("30 St Mary Axe („Gherkin“)", "30 St Mary Axe (\"Gherkin\")", 180), E("Commerzbank-Tower (Dach)", "Commerzbank Tower (roof)", 259),
    E("Eiffelturm", "Eiffel Tower", 330), E("Berliner Fernsehturm", "Berlin TV Tower", 368), E("Empire State Building (mit Antenne)", "Empire State Building (with antenna)", 443),
    E("Petronas Towers", "Petronas Towers", 452), E("Taipei 101", "Taipei 101", 508), E("One World Trade Center", "One World Trade Center", 541),
    E("CN Tower (Toronto)", "CN Tower (Toronto)", 553), E("Abraj Al-Bait (Mekka)", "Abraj Al-Bait (Mecca)", 601), E("Tokyo Skytree", "Tokyo Skytree", 634),
    E("Merdeka 118 (Kuala Lumpur)", "Merdeka 118 (Kuala Lumpur)", 679), E("Burj Khalifa", "Burj Khalifa", 828), E("Elizabeth Tower (Big Ben)", "Elizabeth Tower (Big Ben)", 96),
    E("Ulmer Münster", "Ulm Minster", 161.5),
    E("Space Needle (Seattle)", "Space Needle (Seattle)", 184), E("Olympiaturm München", "Munich Olympic Tower", 291), E("Fernsehturm Stuttgart", "Stuttgart TV Tower", 217), E("Rheinturm Düsseldorf", "Rheinturm Düsseldorf", 240), E("Hauptkirche St. Michaelis (Hamburg)", "St. Michael's Church (Hamburg)", 132), E("Washington Monument", "Washington Monument", 169), E("St Paul's Cathedral (London)", "St Paul's Cathedral (London)", 111), E("Arc de Triomphe", "Arc de Triomphe", 50), E("Größter Stein von Stonehenge (ca.)", "Tallest stone of Stonehenge (approx.)", 7.3)
]
FLOORS = [
    E("Flatiron Building", "Flatiron Building", 22), E("30 St Mary Axe („Gherkin“)", "30 St Mary Axe (\"Gherkin\")", 41), E("Commerzbank-Tower", "Commerzbank Tower", 56),
    E("Messeturm Frankfurt", "Messeturm Frankfurt", 63), E("Chrysler Building", "Chrysler Building", 77), E("Petronas Towers", "Petronas Towers", 88),
    E("One World Trade Center", "One World Trade Center", 94), E("Empire State Building", "Empire State Building", 102), E("Shanghai Tower", "Shanghai Tower", 128),
    E("Burj Khalifa", "Burj Khalifa", 163), E("Merdeka 118", "Merdeka 118", 118), E("The Shard (London)", "The Shard (London)", 72),
    E("Willis Tower (Chicago)", "Willis Tower (Chicago)", 108), E("Main Tower Frankfurt", "Main Tower Frankfurt", 56), E("Hochhaus „Uptown München“", "\"Uptown München\" high-rise", 38),
    E("Lotte World Tower (Seoul)", "Lotte World Tower (Seoul)", 123), E("Turning Torso (Malmö)", "Turning Torso (Malmö)", 54)
]
STEPS = [
    E("Berliner Dom (bis zur Kuppel-Galerie)", "Berlin Cathedral (to the dome gallery)", 270), E("Schiefer Turm von Pisa (ca.)", "Leaning Tower of Pisa (approx.)", 294),
    E("Elizabeth Tower (Big Ben)", "Elizabeth Tower (Big Ben)", 334), E("Freiheitsstatue (bis zur Krone)", "Statue of Liberty (to the crown)", 354),
    E("Kölner Dom (Südturm)", "Cologne Cathedral (south tower)", 533), E("Petersdom (bis zur Kuppelspitze)", "St Peter's Basilica (to the top of the dome)", 551),
    E("Eiffelturm (bis zur 2. Etage)", "Eiffel Tower (to the 2nd floor)", 674), E("Ulmer Münster (Hauptturm)", "Ulm Minster (main tower)", 768),
    E("Empire State Building (Treppenlauf)", "Empire State Building (stair race)", 1576), E("CN Tower (Treppenlauf)", "CN Tower (stair climb)", 1776),
    E("Treppe auf den Montmartre (Sacré-Cœur, ca.)", "Steps up to Sacré-Cœur (approx.)", 222), 
    E("Wendeltreppe im Glockenturm von Florenz", "Spiral stairs of Giotto's Campanile", 414),
    E("Stephansdom Wien (Südturm)", "St Stephen's Cathedral Vienna (south tower)", 343), E("Notre-Dame de Paris (Türme)", "Notre-Dame de Paris (towers)", 387), E("Arc de Triomphe", "Arc de Triomphe", 284), E("Völkerschlachtdenkmal (Leipzig)", "Monument to the Battle of the Nations (Leipzig)", 500), E("Dom von Florenz (Kuppel)", "Florence Cathedral (dome)", 463), E("The Monument (London)", "The Monument (London)", 311)
]
BRIDGE_TOTAL = [
    E("Rialtobrücke (Venedig)", "Rialto Bridge (Venice)", 48), E("Ponte Vecchio (Florenz)", "Ponte Vecchio (Florence)", 84), E("Tower Bridge", "Tower Bridge", 244),
    E("Karlsbrücke (Prag)", "Charles Bridge (Prague)", 516), E("Fehmarnsundbrücke", "Fehmarn Sound Bridge", 963), E("Sydney Harbour Bridge", "Sydney Harbour Bridge", 1149),
    E("Brooklyn Bridge", "Brooklyn Bridge", 1834), E("Viadukt von Millau", "Millau Viaduct", 2460), E("Golden Gate Bridge", "Golden Gate Bridge", 2737),
    E("Köhlbrandbrücke (Hamburg)", "Köhlbrand Bridge (Hamburg)", 3618), E("Großer-Belt-Ostbrücke", "Great Belt East Bridge", 6790), E("Øresundbrücke", "Øresund Bridge", 7845),
    E("Hongkong-Zhuhai-Macau-Brücke (gesamt, ca.)", "Hong Kong–Zhuhai–Macau Bridge (total, approx.)", 55000), E("Danyang-Kunshan-Viadukt", "Danyang–Kunshan Grand Bridge", 164800),
    E("Seebrücke Sellin (Rügen)", "Sellin pier (Rügen)", 394), E("Ponte 25 de Abril (Lissabon)", "25 de Abril Bridge (Lisbon)", 2277),
    E("Hohenzollernbrücke (Köln)", "Hohenzollern Bridge (Cologne)", 409), E("Akashi-Kaikyō-Brücke", "Akashi Kaikyō Bridge", 3911), E("Lake Pontchartrain Causeway", "Lake Pontchartrain Causeway", 38400), E("Kapellbrücke (Luzern)", "Chapel Bridge (Lucerne)", 204), E("Rügenbrücke", "Rügen Bridge", 2831)
]
DAMS = [
    E("Möhnetalsperre", "Möhne Dam", 40), E("Edertalsperre", "Eder Dam", 47), E("Rappbodetalsperre", "Rappbode Dam", 106), E("Kariba-Staudamm", "Kariba Dam", 128),
    E("Drei-Schluchten-Damm", "Three Gorges Dam", 181), E("Itaipú-Staudamm", "Itaipu Dam", 196), E("Hoover-Damm", "Hoover Dam", 221),
    E("Vajont-Staumauer", "Vajont Dam", 262), E("Grande Dixence", "Grande Dixence Dam", 285), E("Nurek-Staudamm", "Nurek Dam", 300),
    E("Jinping-I-Staumauer", "Jinping-I Dam", 305), E("Assuan-Hochdamm", "Aswan High Dam", 111), E("Talsperre Kölnbrein", "Kölnbrein Dam", 200),
    E("Sorpetalsperre", "Sorpe Dam", 69), E("Kops-Staumauer (Vorarlberg)", "Kops Dam (Vorarlberg)", 122),
    E("Mauvoisin-Staumauer", "Mauvoisin Dam", 250), E("Inguri-Staumauer", "Enguri Dam", 271), E("Oroville-Damm", "Oroville Dam", 235), E("Okertalsperre", "Oker Dam", 75), E("Bleilochtalsperre", "Bleiloch Dam", 65), E("Glen-Canyon-Damm", "Glen Canyon Dam", 216)
]
DURATION = [
    E("Empire State Building", "Empire State Building", 1.1), E("Eiffelturm", "Eiffel Tower", 2.2), E("Golden Gate Bridge", "Golden Gate Bridge", 4.3),
    E("Hoover-Damm", "Hoover Dam", 5), E("Burj Khalifa", "Burj Khalifa", 6), E("Panamakanal (US-Bauphase)", "Panama Canal (US construction phase)", 10),
    E("Elbphilharmonie", "Elbphilharmonie", 10), E("Brooklyn Bridge", "Brooklyn Bridge", 14), E("BER-Flughafen", "BER airport", 14),
    E("Gotthard-Basistunnel", "Gotthard Base Tunnel", 17), E("Taj Mahal (ca.)", "Taj Mahal (approx.)", 22), E("Schloss Neuschwanstein (bis zum Tod Ludwigs II., ca.)", "Neuschwanstein (until Ludwig II's death, approx.)", 17),
    E("Notre-Dame de Paris (ca.)", "Notre-Dame de Paris (approx.)", 182), E("Ulmer Münster", "Ulm Minster", 513), E("Kölner Dom", "Cologne Cathedral", 632),
    E("Petersdom (Neubau)", "St Peter's Basilica (new building)", 120), E("Atomium (ca.)", "Atomium (approx.)", 1.5),
    E("Hagia Sophia (ca.)", "Hagia Sophia (approx.)", 5.8), E("Kolosseum (ca.)", "Colosseum (approx.)", 8), E("Brandenburger Tor", "Brandenburg Gate", 3), E("Elizabeth Tower (Big Ben)", "Elizabeth Tower (Big Ben)", 16), E("Tower Bridge", "Tower Bridge", 8), E("Reichstagsgebäude (Wallot-Bau)", "Reichstag building (Wallot)", 10), E("Berliner Fernsehturm", "Berlin TV Tower", 4)
]

STATUES = [
    E("Manneken Pis (Figur)", "Manneken Pis (figure)", 0.61), E("Kleine Meerjungfrau (Kopenhagen)", "Little Mermaid (Copenhagen)", 1.25),
    E("Moai der Osterinsel (typisch, ca.)", "Easter Island moai (typical, approx.)", 4), E("David von Michelangelo", "Michelangelo's David", 5.17),
    E("Viktoria auf der Berliner Siegessäule", "Victoria on the Berlin Victory Column", 8.3), E("Bavaria (München)", "Bavaria statue (Munich)", 18.5),
    E("Sphinx von Gizeh", "Great Sphinx of Giza", 20), E("Hermann (Figur des Hermannsdenkmals)", "Hermann (figure of the monument)", 26.6),
    E("Christus-Statue in Rio (Figur)", "Christ the Redeemer (figure)", 30), E("Freiheitsstatue (Figur)", "Statue of Liberty (figure)", 46),
    E("Mutter Heimat (Wolgograd)", "The Motherland Calls (Volgograd)", 85), E("Buddha vom Frühlingstempel (Figur)", "Spring Temple Buddha (figure)", 128),
    E("Statue der Einheit (Indien)", "Statue of Unity (India)", 182), E("Roland (Bremen)", "Roland (Bremen)", 5.5), E("Angel of the North", "Angel of the North", 20),
    E("Gartenzwerg (typisch, ca.)", "Garden gnome (typical, approx.)", 0.3),
]

STARTED = [
    E("Kolosseum", "Colosseum", 72), E("Hagia Sophia", "Hagia Sophia", 532), E("Notre-Dame de Paris", "Notre-Dame de Paris", 1163),
    E("Westminster Abbey (gotischer Neubau)", "Westminster Abbey (Gothic rebuilding)", 1245), E("Kölner Dom", "Cologne Cathedral", 1248),
    E("Ulmer Münster", "Ulm Minster", 1377), E("Petersdom (Neubau)", "St Peter's Basilica (new building)", 1506), E("Taj Mahal (ca.)", "Taj Mahal (approx.)", 1632),
    E("Elizabeth Tower (Big Ben)", "Elizabeth Tower (Big Ben)", 1843), E("Suezkanal", "Suez Canal", 1859), E("Schloss Neuschwanstein", "Neuschwanstein Castle", 1869),
    E("Brooklyn Bridge", "Brooklyn Bridge", 1869), E("Sagrada Família", "Sagrada Família", 1882), E("Reichstagsgebäude", "Reichstag building", 1884),
    E("Tower Bridge", "Tower Bridge", 1886), E("Eiffelturm", "Eiffel Tower", 1887), E("Panamakanal (US-Bauphase)", "Panama Canal (US phase)", 1904),
    E("Empire State Building", "Empire State Building", 1930), E("Golden Gate Bridge", "Golden Gate Bridge", 1933), E("Oper von Sydney", "Sydney Opera House", 1959),
    E("Berliner Fernsehturm", "Berlin TV Tower", 1965), E("Wiederaufbau der Frauenkirche Dresden", "Rebuilding of the Dresden Frauenkirche", 1994),
    E("Gotthard-Basistunnel", "Gotthard Base Tunnel", 1999), E("Burj Khalifa", "Burj Khalifa", 2004), E("BER-Flughafen", "BER airport", 2006),
    E("Elbphilharmonie", "Elbphilharmonie", 2007),
]
CANALS = [
    E("Kanal von Korinth", "Corinth Canal", 6.3), E("Teltowkanal", "Teltow Canal", 38), E("Rhein-Herne-Kanal", "Rhine–Herne Canal", 45),
    E("Elbe-Lübeck-Kanal", "Elbe–Lübeck Canal", 62), E("Panamakanal", "Panama Canal", 82), E("Nord-Ostsee-Kanal", "Kiel Canal", 98.6),
    E("Main-Donau-Kanal", "Rhine–Main–Danube Canal", 171), E("Suezkanal", "Suez Canal", 193), E("Canal du Midi", "Canal du Midi", 240),
    E("Dortmund-Ems-Kanal", "Dortmund–Ems Canal", 269), E("Mittellandkanal", "Mittelland Canal", 325), E("Eriekanal (ursprünglich)", "Erie Canal (original)", 584),
    E("Kaiserkanal (China)", "Grand Canal (China)", 1794), E("Göta-Kanal", "Göta Canal", 190), E("Wolga-Don-Kanal", "Volga–Don Canal", 101),
]


def build(b, f):
    ids = Ids("bau")
    C = "BUILDINGS"
    series(b, f, ids, "height", C, L("Wie hoch ist das Bauwerk?", "How tall is the structure?"), LOW_HIGH, "asc", L("m"), HEIGHT, S_CTBUH, (1, 1, 2, 2))
    series(b, f, ids, "floors", C, L("Wie viele Stockwerke hat das Gebäude?", "How many floors does the building have?"), FEW_MANY, "asc", L("Stockwerke", "floors"),
           FLOORS, S_CTBUH, (2, 3))
    series(b, f, ids, "steps", C, L("Wie viele Stufen führen hinauf?", "How many steps lead up?"), FEW_MANY, "asc", L("Stufen", "steps"), STEPS, S_SIGHT, (2, 3))
    series(b, f, ids, "bridge", C, L("Wie lang ist die Brücke insgesamt?", "How long is the bridge in total?"), SHORT_LONG, "asc", L("m"), BRIDGE_TOTAL, S_STRUCT, (1, 2, 3))
    series(b, f, ids, "dam", C, L("Wie hoch ist die Staumauer bzw. der Damm?", "How high is the dam?"), LOW_HIGH, "asc", L("m"), DAMS, S_DAMS, (2, 3, 3))
    series(b, f, ids, "dur", C, L("Wie lange wurde daran gebaut?", "How long did construction take?"), SHORT_LONG, "asc", L("Jahre", "years"), DURATION, S_HIST, (1, 2, 3))
    series(b, f, ids, "statue", C, L("Wie hoch ist die Statue bzw. Figur?", "How tall is the statue or figure?"), LOW_HIGH, "asc", L("m"), STATUES, S_SIGHT, (1, 2, 2))
    series(b, f, ids, "start", C, L("In welchem Jahr begann der Bau?", "In which year did construction begin?"), EARLY_LATE, "asc", YEAR, STARTED, S_HIST, (1, 2, 3), years=True)
    series(b, f, ids, "canal", C, L("Wie lang ist der Kanal?", "How long is the canal?"), SHORT_LONG, "asc", L("km"), CANALS, S_STRUCT, (2, 3))
