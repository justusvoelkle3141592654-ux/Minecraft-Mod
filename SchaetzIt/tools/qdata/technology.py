from qdata.common import *

S_INV = src("Encyclopaedia Britannica – Artikel zu Erfindungen und Erfindern", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/technology")
S_DM = src("Deutsches Museum – Objekt- und Technikgeschichte", "Deutsches Museum München", 2024, "https://www.deutsches-museum.de/")
S_CONSOLE = src("Videospielkonsolen – Erstveröffentlichung (Japan/USA)", "Computerspielemuseum Berlin", 2024, "https://www.computerspielemuseum.de/")
S_TALL = src("The Skyscraper Center – Tall Building Database", "Council on Tall Buildings and Urban Habitat (CTBUH)", 2024, "https://www.skyscrapercenter.com/")
S_BRIDGE = src("Structurae – Internationale Datenbank für Ingenieurbauwerke", "Structurae (Wiley)", 2024, "https://structurae.net/")
S_VEH = src("Herstellerangaben und Fahrzeugdaten (Übersicht)", "ADAC / Deutsche Bahn / Herstellerdatenblätter", 2024, "https://www.adac.de/")
S_STORE = src("Speichermedien – technische Spezifikationen", "Heise Medien (c't)", 2024, "https://www.heise.de/ct/")
S_VOLT = src("Elektrische Spannungen im Alltag und in der Natur", "LEIFIphysik (Joachim Herz Stiftung)", 2024, "https://www.leifiphysik.de/")
S_NET = src("Übertragungsraten von Schnittstellen und Netzen", "Bundesnetzagentur / USB-IF / IEEE", 2024, "https://www.bundesnetzagentur.de/")
S_SHIP = src("Schiffs- und Flugzeugdaten (Länge, Spannweite)", "Encyclopaedia Britannica / Herstellerangaben", 2024, "https://www.britannica.com/technology")
S_ROCKET = src("Launch vehicles – fact sheets", "NASA / ESA / SpaceX", 2024, "https://www.nasa.gov/")
S_LANG = src("History of programming languages", "IEEE Computer Society", 2024, "https://www.computer.org/")
S_WEB = src("Gründungs- und Startdaten von Internetdiensten (Unternehmensangaben)", "Encyclopaedia Britannica / Unternehmensangaben", 2024, "https://www.britannica.com/")
S_CHIP = src("Microprocessor transistor counts", "Computer History Museum", 2024, "https://www.computerhistory.org/")

INVENTIONS = [
    E("Gutenbergs Buchdruck mit beweglichen Lettern", "Gutenberg's movable-type printing press", 1450, ("ca.", "approx.")),
    E("Erstes Fernrohr (Lippershey)", "First telescope (Lippershey)", 1608), E("Newcomens Dampfmaschine", "Newcomen's steam engine", 1712),
    E("Watts verbesserte Dampfmaschine (Patent)", "Watt's improved steam engine (patent)", 1769), E("Heißluftballon der Brüder Montgolfier", "Montgolfier brothers' hot-air balloon", 1783),
    E("Voltasche Säule (erste Batterie)", "Voltaic pile (first battery)", 1800), E("Erste Dampflokomotive (Trevithick)", "First steam locomotive (Trevithick)", 1804),
    E("Draisine (Laufmaschine)", "Draisine (running machine)", 1817), E("Erstes Foto (Niépce)", "First photograph (Niépce)", 1826),
    E("Morse-Telegraf", "Morse telegraph", 1837), E("Sicherheitsaufzug (Otis)", "Safety elevator (Otis)", 1853), E("Dynamit (Nobel)", "Dynamite (Nobel)", 1867),
    E("Telefon (Bells Patent)", "Telephone (Bell's patent)", 1876), E("Phonograph (Edison)", "Phonograph (Edison)", 1877),
    E("Kohlefaden-Glühlampe (Edison)", "Carbon filament light bulb (Edison)", 1879), E("Benz Patent-Motorwagen", "Benz Patent-Motorwagen", 1886),
    E("Dieselmotor (Patent)", "Diesel engine (patent)", 1893), E("Erste öffentliche Filmvorführung", "First public film screening", 1895),
    E("Erstes Zeppelin-Luftschiff (LZ 1)", "First Zeppelin airship (LZ 1)", 1900), E("Erster Motorflug (Gebrüder Wright)", "First powered flight (Wright brothers)", 1903),
    E("Fließband bei Ford", "Ford's assembly line", 1913), E("Erste Fernsehvorführung (Baird)", "First television demonstration (Baird)", 1926),
    E("Erster Hubschrauber (Focke-Wulf Fw 61)", "First practical helicopter (Focke-Wulf Fw 61)", 1936), E("Erstes Düsenflugzeug (Heinkel He 178)", "First jet aircraft (Heinkel He 178)", 1939),
    E("Zuse Z3 (erster programmierbarer Computer)", "Zuse Z3 (first programmable computer)", 1941), E("Transistor", "Transistor", 1947),
    E("Erster Satellit (Sputnik 1)", "First satellite (Sputnik 1)", 1957), E("Implantierbarer Herzschrittmacher", "Implantable pacemaker", 1958),
    E("Laser", "Laser", 1960), E("Computermaus (Engelbart, Vorführung)", "Computer mouse (Engelbart demo)", 1968), E("ARPANET", "ARPANET", 1969),
    E("Mikroprozessor Intel 4004", "Intel 4004 microprocessor", 1971), E("Erstes Mobiltelefonat (Motorola)", "First mobile phone call (Motorola)", 1973),
    E("Audio-CD", "Audio CD", 1982), E("World Wide Web wird öffentlich", "World Wide Web goes public", 1991), E("Erste SMS", "First text message (SMS)", 1992),
    E("USB-Standard 1.0", "USB 1.0 standard", 1996), E("Erstes iPhone", "First iPhone", 2007), E("Bitcoin", "Bitcoin", 2009),
    E("ChatGPT", "ChatGPT", 2022),
]
CONSOLES = [
    E("Atari 2600", "Atari 2600", 1977), E("Nintendo Entertainment System (Famicom)", "Nintendo Entertainment System (Famicom)", 1983),
    E("Sega Mega Drive", "Sega Mega Drive", 1988), E("Game Boy", "Game Boy", 1989), E("PlayStation", "PlayStation", 1994),
    E("Nintendo 64", "Nintendo 64", 1996), E("PlayStation 2", "PlayStation 2", 2000), E("Xbox", "Xbox", 2001), E("Nintendo DS", "Nintendo DS", 2004),
    E("Wii", "Wii", 2006), E("PlayStation 4", "PlayStation 4", 2013), E("Nintendo Switch", "Nintendo Switch", 2017), E("PlayStation 5", "PlayStation 5", 2020),
    E("Xbox 360", "Xbox 360", 2005), E("Walkman", "Walkman", 1979), E("iPod", "iPod", 2001),
]
TALL = [
    E("Burj Khalifa (Dubai)", "Burj Khalifa (Dubai)", 828), E("Merdeka 118 (Kuala Lumpur)", "Merdeka 118 (Kuala Lumpur)", 679),
    E("Tokyo Skytree", "Tokyo Skytree", 634), E("Lotte World Tower (Seoul)", "Lotte World Tower (Seoul)", 555), E("CN Tower (Toronto)", "CN Tower (Toronto)", 553),
    E("Taipei 101", "Taipei 101", 508), E("Petronas Towers", "Petronas Towers", 452), E("Empire State Building (mit Antenne)", "Empire State Building (with antenna)", 443),
    E("Berliner Fernsehturm", "Berlin TV Tower", 368), E("Eiffelturm", "Eiffel Tower", 330), E("The Shard (London)", "The Shard (London)", 310),
    E("Commerzbank Tower (ohne Antenne)", "Commerzbank Tower (without antenna)", 259), E("Space Needle (Seattle)", "Space Needle (Seattle)", 184),
    E("Ulmer Münster", "Ulm Minster", 161.5), E("Cheops-Pyramide (heute)", "Great Pyramid of Giza (today)", 139), E("Hamburger Michel", "St. Michael's Church, Hamburg", 132),
    E("Elbphilharmonie", "Elbphilharmonie", 110), E("Atomium", "Atomium", 102), E("Freiheitsstatue (mit Sockel)", "Statue of Liberty (with pedestal)", 93),
    E("Schiefer Turm von Pisa", "Leaning Tower of Pisa", 56), E("Brandenburger Tor", "Brandenburg Gate", 26), E("Kölner Dom", "Cologne Cathedral", 157.4),
]
BRIDGES = [
    E("1915-Çanakkale-Brücke", "1915 Çanakkale Bridge", 2023), E("Akashi-Kaikyō-Brücke", "Akashi Kaikyō Bridge", 1991),
    E("Große-Belt-Brücke (Ostbrücke)", "Great Belt Bridge (East Bridge)", 1624), E("Humber Bridge", "Humber Bridge", 1410),
    E("Golden Gate Bridge", "Golden Gate Bridge", 1280), E("Brooklyn Bridge", "Brooklyn Bridge", 486), E("Köhlbrandbrücke", "Köhlbrand Bridge", 325),
    E("Fehmarnsundbrücke", "Fehmarn Sound Bridge", 248), E("Tower Bridge", "Tower Bridge", 61), E("Forth Bridge (Hauptöffnung)", "Forth Bridge (main span)", 521),
    E("Pont de Normandie", "Pont de Normandie", 856), E("Rheinbrücke Emmerich", "Emmerich Rhine Bridge", 500),
]
TUNNELS = [
    E("Gotthard-Basistunnel", "Gotthard Base Tunnel", 57.1), E("Eurotunnel", "Channel Tunnel", 50.5), E("Lötschberg-Basistunnel", "Lötschberg Base Tunnel", 34.6),
    E("Lærdalstunnel (Straße)", "Lærdal Tunnel (road)", 24.5), E("Simplontunnel", "Simplon Tunnel", 19.8), E("Gotthard-Straßentunnel", "Gotthard Road Tunnel", 16.9),
    E("Arlberg-Straßentunnel", "Arlberg Road Tunnel", 14.0), E("Mont-Blanc-Tunnel", "Mont Blanc Tunnel", 11.6), E("Rennsteigtunnel", "Rennsteig Tunnel", 7.9),
    E("Kaiser-Wilhelm-Tunnel", "Kaiser Wilhelm Tunnel", 4.2), E("Neuer Elbtunnel (Hamburg)", "New Elbe Tunnel (Hamburg)", 3.3), E("Seikan-Tunnel", "Seikan Tunnel", 53.9),
]
VEH_SPEED = [
    E("Raumstation ISS", "International Space Station", 27600), E("Concorde (Reisegeschwindigkeit)", "Concorde (cruising speed)", 2180),
    E("Boeing 747 (Reisegeschwindigkeit)", "Boeing 747 (cruising speed)", 900), E("TGV (Rekordfahrt 2007)", "TGV (2007 record run)", 574.8),
    E("Transrapid Shanghai (Betrieb)", "Shanghai Maglev (in service)", 431), E("Formel-1-Wagen (Spitzentempo)", "Formula 1 car (top speed)", 370),
    E("ICE 3 (im Linienbetrieb)", "ICE 3 train (in service)", 300), E("Hubschrauber (Reisegeschwindigkeit, typisch)", "Helicopter (typical cruising speed)", 250),
    E("Richtgeschwindigkeit Autobahn", "Recommended speed on German motorways", 130), E("Containerschiff (Reisegeschwindigkeit)", "Container ship (cruising speed)", 45),
    E("E-Scooter (in Deutschland erlaubt)", "E-scooter (legal limit in Germany)", 20), E("Fußgänger", "Pedestrian", 5),
    E("Pedelec (Unterstützung bis)", "Pedelec (assisted up to)", 25), E("Space Shuttle (Wiedereintritt, Beginn)", "Space Shuttle (start of re-entry)", 28000),
]
VEH_WEIGHT = [
    E("Rennrad", "Racing bicycle", 8), E("E-Bike (typisch)", "E-bike (typical)", 25), E("Motorroller (125 cm³)", "Scooter (125 cc)", 130),
    E("Kleinwagen (z. B. Smart)", "Small car (e.g. Smart)", 900), E("Kompaktwagen (z. B. VW Golf)", "Compact car (e.g. VW Golf)", 1300),
    E("Elektro-Limousine (z. B. Tesla Model S)", "Electric saloon (e.g. Tesla Model S)", 2100), E("Linienbus (leer)", "City bus (empty)", 12000),
    E("Kampfpanzer Leopard 2", "Leopard 2 tank", 62000), E("Lkw-Zug (zulässig in DE)", "Lorry (legal max. in Germany)", 40000),
    E("ICE 3 (Zug)", "ICE 3 train", 409000), E("Airbus A380 (max. Startgewicht)", "Airbus A380 (max. take-off weight)", 575000),
    E("Space Shuttle (beim Start, gesamt)", "Space Shuttle stack (at launch)", 2030000), E("Eiffelturm", "Eiffel Tower", 10100000),
    E("Titanic (Verdrängung)", "Titanic (displacement)", 52310000),
]
STORAGE = [
    E("Ein Textzeichen (ASCII)", "One text character (ASCII)", 1), E("Arbeitsspeicher Apollo-Bordcomputer", "Apollo Guidance Computer RAM", 4096),
    E("Arbeitsspeicher Commodore 64", "Commodore 64 RAM", 65536), E("3,5-Zoll-Diskette", "3.5-inch floppy disk", 1474560),
    E("CD-ROM", "CD-ROM", 700000000), E("DVD (einlagig)", "DVD (single layer)", 4700000000), E("Blu-ray (einlagig)", "Blu-ray (single layer)", 25000000000),
    E("Blu-ray (zweilagig)", "Blu-ray (dual layer)", 50000000000), E("1-Terabyte-Festplatte", "1 terabyte hard drive", 1000000000000),
    E("Game-Boy-Modul (Tetris)", "Game Boy cartridge (Tetris)", 32768), E("Zip-Diskette (frühe Version)", "Zip disk (early)", 100000000),
    E("Standard-Musikdatei (MP3, 4 Minuten, ca.)", "Typical MP3 song (4 minutes, approx.)", 4000000),
]
VOLTAGE = [
    E("Nervenzelle (Ruhepotenzial)", "Nerve cell (resting potential)", 0.07), E("AA-Batterie", "AA battery", 1.5), E("USB-Anschluss", "USB port", 5),
    E("Autobatterie", "Car battery", 12), E("Steckdose in Deutschland", "Mains socket in Germany", 230), E("Zitteraal (Stromstoß, bis zu)", "Electric eel (discharge, up to)", 860),
    E("Weidezaun (Impuls, typisch)", "Electric fence (pulse, typical)", 8000), E("Oberleitung der Deutschen Bahn", "Deutsche Bahn overhead line", 15000),
    E("Höchstspannungsleitung", "Extra-high-voltage line", 380000), E("Blitz (ca.)", "Lightning (approx.)", 100000000), E("Lithium-Ionen-Zelle", "Lithium-ion cell", 3.7),
    E("Straßenbahn-Fahrleitung (typisch)", "Tram overhead line (typical)", 600),
]
DATARATE = [
    E("GSM-Datenverbindung", "GSM data", 9600), E("Analogmodem", "Analogue modem", 56000), E("ISDN-Kanal", "ISDN channel", 64000),
    E("UMTS (3G, Anfang)", "UMTS (3G, early)", 384000), E("Bluetooth 5 (LE)", "Bluetooth 5 (LE)", 2000000), E("WLAN 802.11g", "Wi-Fi 802.11g", 54000000),
    E("DSL 16000", "DSL 16000", 16000000), E("USB 2.0", "USB 2.0", 480000000), E("Gigabit-Ethernet", "Gigabit Ethernet", 1000000000),
    E("USB 3.0", "USB 3.0", 5000000000), E("Thunderbolt 4", "Thunderbolt 4", 40000000000), E("VDSL 100", "VDSL 100", 100000000),
]
SHIPS = [
    E("Containerschiff der Megamax-Klasse", "Megamax container ship", 400), E("Icon of the Seas", "Icon of the Seas", 365), E("Queen Mary 2", "Queen Mary 2", 345),
    E("Titanic", "Titanic", 269), E("Schlachtschiff Bismarck", "Battleship Bismarck", 251), E("Gorch Fock", "Gorch Fock", 89),
    E("U-Boot Typ VII", "Type VII submarine", 67), E("Mayflower (ca.)", "Mayflower (approx.)", 30), E("Gokstad-Wikingerschiff", "Gokstad Viking ship", 23),
    E("Seenotrettungskreuzer (46-m-Klasse)", "Rescue cruiser (46 m class)", 46), E("Rheinfähre (typisch)", "Rhine ferry (typical)", 15, ("Größenordnung", "order of magnitude")),
]
WINGSPAN = [
    E("Stratolaunch", "Stratolaunch", 117), E("Hughes H-4 „Spruce Goose“", "Hughes H-4 Spruce Goose", 97.5), E("Antonow An-225", "Antonov An-225", 88.4),
    E("Airbus A380", "Airbus A380", 79.8), E("Boeing 747-8", "Boeing 747-8", 68.4), E("Airbus A320", "Airbus A320", 35.8),
    E("Concorde", "Concorde", 25.6), E("Wright Flyer (1903)", "Wright Flyer (1903)", 12.3), E("Eurofighter Typhoon", "Eurofighter Typhoon", 10.95),
    E("Cessna 172", "Cessna 172", 11.0), E("Lilienthal-Normalsegelapparat", "Lilienthal's glider", 6.7), E("Albatros (Vogel, Wanderalbatros)", "Wandering albatross (bird)", 3.4),
]
ROCKETS = [
    E("Starship mit Super Heavy", "Starship with Super Heavy", 121), E("Saturn V", "Saturn V", 110.6), E("Falcon 9", "Falcon 9", 70),
    E("Ariane 6", "Ariane 6", 62), E("Space Shuttle (gesamt)", "Space Shuttle (stack)", 56), E("Sojus-Rakete", "Soyuz rocket", 46),
    E("Aggregat 4 (V2)", "Aggregat 4 (V-2)", 14), E("Vega-Rakete", "Vega rocket", 30), E("Atlas V", "Atlas V", 58),
    E("SLS (Block 1)", "SLS (Block 1)", 98), E("Electron (Rocket Lab)", "Electron (Rocket Lab)", 18),
]
LANGS = [
    E("Fortran", "Fortran", 1957), E("COBOL", "COBOL", 1959), E("BASIC", "BASIC", 1964), E("Pascal", "Pascal", 1970), E("C", "C", 1972),
    E("C++", "C++", 1985), E("Python", "Python", 1991), E("Java", "Java", 1995), E("C#", "C#", 2000), E("Go", "Go", 2009),
    E("Swift", "Swift", 2014), E("Kotlin (Version 1.0)", "Kotlin (version 1.0)", 2016), E("Scratch", "Scratch", 2007), E("Lisp", "Lisp", 1958),
]
WEB = [
    E("Amazon (Gründung)", "Amazon (founded)", 1994), E("Google", "Google", 1998), E("Skype", "Skype", 2003), E("Facebook", "Facebook", 2004),
    E("YouTube", "YouTube", 2005), E("Twitter", "Twitter", 2006), E("Spotify (Start)", "Spotify (launch)", 2008), E("WhatsApp", "WhatsApp", 2009),
    E("Instagram", "Instagram", 2010), E("Snapchat", "Snapchat", 2011), E("Zoom (Start)", "Zoom (launch)", 2013), E("TikTok (international)", "TikTok (international)", 2017),
    E("eBay", "eBay", 1995), E("Netflix-Streaming", "Netflix streaming", 2007), E("ChatGPT", "ChatGPT", 2022),
]
CHIPS = [
    E("Intel 4004 (1971)", "Intel 4004 (1971)", 2300), E("Intel 8086 (1978)", "Intel 8086 (1978)", 29000), E("Intel 80386 (1985)", "Intel 80386 (1985)", 275000),
    E("Intel Pentium (1993)", "Intel Pentium (1993)", 3100000), E("Intel Pentium 4 (2000)", "Intel Pentium 4 (2000)", 42000000),
    E("Intel Core 2 Duo (2006)", "Intel Core 2 Duo (2006)", 291000000), E("Apple A14 (2020)", "Apple A14 (2020)", 11800000000),
    E("Apple M1 (2020)", "Apple M1 (2020)", 16000000000), E("NVIDIA H100 (2022)", "NVIDIA H100 (2022)", 80000000000),
    E("MOS 6502 (1975)", "MOS 6502 (1975)", 3510), E("Motorola 68000 (1979)", "Motorola 68000 (1979)", 68000),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"tec-{p}-{n:03d}"

    for k, d in enumerate((1, 1, 1, 2, 2, 2, 2, 3, 3, 3)):
        b.card(f, nid("inv"), "TECHNOLOGY", d, L("Wann wurde es erfunden bzw. erstmals vorgestellt?", "When was it invented or first presented?"),
               EARLY_LATE, "asc", YEAR, INVENTIONS, S_INV if k % 2 == 0 else S_DM, years=True, seed=f"inv{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("console"), "TECHNOLOGY", d, L("Wann kam das Gerät auf den Markt?", "When was the device released?"), EARLY_LATE, "asc", YEAR,
               CONSOLES, S_CONSOLE, years=True, seed=f"con{k}")
    for k, d in enumerate((1, 1, 2, 2, 3)):
        b.card(f, nid("tall"), "TECHNOLOGY", d, L("Wie hoch ist das Bauwerk?", "How tall is the structure?"), LOW_HIGH, "asc", L("m"), TALL, S_TALL, seed=f"tall{k}")
    b.card(f, nid("bridge"), "TECHNOLOGY", 3, L("Wie weit spannt sich die Hauptöffnung der Brücke?", "How long is the bridge's main span?"), SHORT_LONG, "asc", L("m"), BRIDGES, S_BRIDGE)
    b.card(f, nid("tunnel"), "TECHNOLOGY", 2, L("Wie lang ist der Tunnel?", "How long is the tunnel?"), SHORT_LONG, "asc", L("km"), TUNNELS, S_BRIDGE)
    for k, d in enumerate((1, 1, 2, 3)):
        b.card(f, nid("speed"), "TECHNOLOGY", d, L("Wie schnell ist es unterwegs?", "How fast does it travel?"), SLOW_FAST, "asc", L("km/h"), VEH_SPEED, S_VEH, seed=f"vs{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("weight"), "TECHNOLOGY", d, L("Wie schwer ist es?", "How heavy is it?"), LIGHT_HEAVY, "asc", L("kg"), VEH_WEIGHT, S_VEH, seed=f"vw{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("storage"), "TECHNOLOGY", d, L("Wie viele Daten passen darauf?", "How much data does it hold?"), FEW_MANY, "asc", L("Byte", "bytes"),
               STORAGE, S_STORE, seed=f"st{k}")
    b.card(f, nid("volt"), "TECHNOLOGY", 2, L("Wie hoch ist die elektrische Spannung?", "How high is the voltage?"), LOW_HIGH, "asc", L("Volt", "volts"), VOLTAGE, S_VOLT)
    for k, d in enumerate((2, 3)):
        b.card(f, nid("data"), "TECHNOLOGY", d, L("Wie schnell überträgt es Daten (maximal)?", "How fast does it transfer data (maximum)?"), SLOW_FAST, "asc",
               L("Bit/s", "bit/s"), DATARATE, S_NET, seed=f"dr{k}")
    b.card(f, nid("ship"), "TECHNOLOGY", 2, L("Wie lang ist das Schiff?", "How long is the ship?"), SHORT_LONG, "asc", L("m"), SHIPS, S_SHIP)
    b.card(f, nid("wing"), "TECHNOLOGY", 3, L("Wie groß ist die Spannweite?", "How large is the wingspan?"), SMALL_BIG, "asc", L("m"), WINGSPAN, S_SHIP)
    b.card(f, nid("rocket"), "TECHNOLOGY", 3, L("Wie hoch ist die Rakete?", "How tall is the rocket?"), LOW_HIGH, "asc", L("m"), ROCKETS, S_ROCKET)
    for k, d in enumerate((2, 3)):
        b.card(f, nid("lang"), "TECHNOLOGY", d, L("Wann erschien die Programmiersprache?", "When did the programming language appear?"), EARLY_LATE, "asc", YEAR,
               LANGS, S_LANG, years=True, seed=f"lang{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("web"), "TECHNOLOGY", d, L("Wann ging der Dienst an den Start?", "When did the service launch?"), EARLY_LATE, "asc", YEAR, WEB, S_WEB,
               years=True, seed=f"web{k}")
    b.card(f, nid("chip"), "TECHNOLOGY", 3, L("Wie viele Transistoren hat der Chip?", "How many transistors does the chip have?"), FEW_MANY, "asc",
           L("Transistoren", "transistors"), CHIPS, S_CHIP)
