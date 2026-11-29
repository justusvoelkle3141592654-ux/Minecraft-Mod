from qdata.common import *

S_SPEED = src("Höchst- und Reisegeschwindigkeiten von Verkehrsmitteln (Hersteller- und Betreiberangaben)", "Hersteller/Betreiber, zusammengestellt", 2024, "https://www.britannica.com/technology/transportation-technology")
S_RAIL = src("Hochgeschwindigkeitsverkehr – Fahrzeuge und Rekorde", "Internationaler Eisenbahnverband (UIC)", 2024, "https://uic.org/passenger/highspeed/")
S_AIR = src("Flugzeugtypen – technische Daten (Airport Planning Documents)", "Airbus / Boeing", 2024, "https://www.airbus.com/en/airport-operations-and-technical-data/aircraft-characteristics")
S_CARS = src("Fahrzeugdaten und Modellgeschichte (Herstellerangaben)", "Automobilhersteller, zusammengestellt", 2024, "https://www.adac.de/rund-ums-fahrzeug/autokatalog/")
S_SHIP = src("Schiffsdaten (Länge, Passagiere, Verdrängung)", "Reedereien / Encyclopaedia Britannica", 2024, "https://www.britannica.com/technology/ship")
S_HIST = src("Geschichte der Verkehrsmittel – Erfindungen und Erstfahrten", "Deutsches Museum", 2024, "https://www.deutsches-museum.de/")
S_KBA = src("Fahrzeugzulassungen und Maße (StVZO, Fahrzeugklassen)", "Kraftfahrt-Bundesamt / StVZO", 2024, "https://www.kba.de/")

SPEED = [
    E("Mofa (zulässig)", "Moped (limit, Germany)", 25), E("Kleinkraftrad 50 ccm (zulässig)", "50 cc scooter (limit)", 45),
    E("Titanic (Höchstgeschwindigkeit)", "Titanic (top speed)", 43), E("Großes Containerschiff (Reise, ca.)", "Large container ship (cruising, approx.)", 37),
    E("Cessna 172 (Reise)", "Cessna 172 (cruising)", 226), E("Hubschrauber Airbus H135 (Reise)", "Airbus H135 helicopter (cruising)", 254),
    E("ICE 3 (Höchstgeschwindigkeit im Betrieb)", "ICE 3 (top operating speed)", 300), E("Formel-1-Wagen (Spitze, ca.)", "Formula 1 car (top, approx.)", 360),
    E("Transrapid Shanghai (Betrieb)", "Shanghai Maglev (operating)", 431), E("TGV-Weltrekord 2007", "TGV world record 2007", 574.8),
    E("Boeing 747 (Reise)", "Boeing 747 (cruising)", 910), E("Concorde (Reise)", "Concorde (cruising)", 2180),
    E("SR-71 Blackbird (Rekord)", "SR-71 Blackbird (record)", 3530), E("Raumstation ISS (Bahn)", "ISS (orbital speed)", 27600),
    E("Apollo 10 (Rückkehr, Rekord)", "Apollo 10 (return, record)", 39897), E("Rennrad-Profi im Flachen (ca.)", "Pro road cyclist on the flat (approx.)", 45),
    E("Tretboot (ca.)", "Pedal boat (approx.)", 6), E("Pferdekutsche im Trab (ca.)", "Horse carriage at a trot (approx.)", 15),
    E("Bugatti Chiron Super Sport 300+ (Rekordfahrt)", "Bugatti Chiron Super Sport 300+ (record run)", 490),
    E("Segelflugzeug (Reise, ca.)", "Glider (cruising, approx.)", 100), E("Zeppelin Hindenburg (Reise)", "Hindenburg airship (cruising)", 125),
    E("Rolltreppe (ca.)", "Escalator (approx.)", 1.8),
]
WEIGHT = [
    E("Rennrad (leicht)", "Road bike (light)", 7), E("City-Fahrrad", "City bike", 18), E("Pedelec (E-Bike)", "E-bike", 25),
    E("Motorroller 50 ccm", "50 cc scooter", 95), E("Motorrad (Mittelklasse)", "Motorcycle (mid-size)", 200),
    E("Smart Fortwo", "Smart Fortwo", 900), E("VW Golf", "VW Golf", 1300), E("Tesla Model S", "Tesla Model S", 2100),
    E("Linienbus (leer, 12 m)", "City bus (empty, 12 m)", 11500), E("Sattelzug (zulässig, Deutschland)", "Articulated lorry (permitted, Germany)", 40000),
    E("Kampfpanzer Leopard 2", "Leopard 2 tank", 62000), E("E-Lok Baureihe 101", "Class 101 electric locomotive", 87000),
    E("Space-Shuttle-Orbiter (leer)", "Space Shuttle orbiter (empty)", 78000), E("Airbus A380 (max. Startgewicht)", "Airbus A380 (max. take-off weight)", 575000),
    E("Boeing 737-800 (leer)", "Boeing 737-800 (empty)", 41400), E("Saturn-V-Rakete (beim Start)", "Saturn V rocket (at launch)", 2900000),
    E("Kinderwagen", "Pram", 12), E("Skateboard", "Skateboard", 3.5), E("Kanu (Kunststoff)", "Canoe (plastic)", 30),
    E("Traktor (mittel)", "Tractor (medium)", 5000), E("Muldenkipper Caterpillar 797", "Caterpillar 797 dump truck", 260000),
]
LENGTH = [
    E("Fahrrad", "Bicycle", 1.8), E("Smart Fortwo", "Smart Fortwo", 2.7), E("VW Golf", "VW Golf", 4.3), E("Mercedes S-Klasse", "Mercedes S-Class", 5.2),
    E("Linienbus", "City bus", 12), E("Gelenkbus", "Articulated bus", 18), E("Sattelzug (max. EU)", "Articulated lorry (EU max.)", 16.5),
    E("Space-Shuttle-Orbiter", "Space Shuttle orbiter", 37), E("Airbus A380", "Airbus A380", 72.7), E("Saturn-V-Rakete", "Saturn V rocket", 110.6),
    E("Luftschiff Hindenburg", "Hindenburg airship", 245), E("Titanic", "Titanic", 269), E("Queen Mary 2", "Queen Mary 2", 345),
    E("Größte Containerschiffe (ca.)", "Largest container ships (approx.)", 400), E("ICE 4 (13 Wagen)", "ICE 4 (13 cars)", 374),
    E("Cessna 172", "Cessna 172", 8.3), E("Kanu (Zweier)", "Canoe (two-seater)", 5), E("Skateboard", "Skateboard", 0.8),
    E("Straßenbahn (typisch, ca.)", "Tram (typical, approx.)", 30), E("Flugzeugträger USS Gerald R. Ford", "USS Gerald R. Ford aircraft carrier", 337),
    E("Gondel (Venedig)", "Gondola (Venice)", 11),
]
PASSENGERS = [
    E("Tandem", "Tandem bicycle", 2), E("Sojus-Kapsel", "Soyuz capsule", 3), E("Cessna 172", "Cessna 172", 4), E("Pkw (typisch)", "Car (typical)", 5),
    E("Space Shuttle (max.)", "Space Shuttle (max.)", 8), E("Luftschiff Hindenburg (Passagiere)", "Hindenburg airship (passengers)", 72),
    E("Concorde", "Concorde", 100), E("Airbus A320 (typisch)", "Airbus A320 (typical)", 180), E("Boeing 747-400 (typisch)", "Boeing 747-400 (typical)", 416),
    E("Airbus A380 (max. zugelassen)", "Airbus A380 (max. certified)", 853), E("ICE 4 (13 Wagen, Sitzplätze)", "ICE 4 (13 cars, seats)", 918),
    E("Titanic (Passagiere bei der Jungfernfahrt, ca.)", "Titanic (passengers on maiden voyage, approx.)", 1317),
    E("Queen Mary 2 (Passagiere)", "Queen Mary 2 (passengers)", 2691), E("Symphony of the Seas (max. Passagiere)", "Symphony of the Seas (max. passengers)", 6680),
    E("Gondel (Venedig, Fahrgäste)", "Venice gondola (passengers)", 6), E("Kleinbus (z. B. VW Bus)", "Minibus (e.g. VW van)", 9),
    E("Gelenkbus (inkl. Stehplätze, ca.)", "Articulated bus (incl. standing, approx.)", 150), E("Mondlandefähre", "Lunar module", 2),
    E("Doppeldecker-Bus London (Sitzplätze, ca.)", "London double-decker (seats, approx.)", 62), E("Fähre (große Ostseefähre, ca.)", "Large Baltic ferry (approx.)", 2800),
]
INVENT = [
    E("Erste Montgolfière mit Menschen", "First manned Montgolfier balloon", 1783), E("Laufmaschine (Draisine)", "Running machine (draisine)", 1817),
    E("Lokomotive „Rocket“", "Locomotive \"Rocket\"", 1829), E("Erste deutsche Eisenbahn Nürnberg–Fürth", "First German railway Nuremberg–Fürth", 1835),
    E("Erste U-Bahn (London)", "First underground railway (London)", 1863), E("Daimlers Reitwagen (Motorrad)", "Daimler's Reitwagen (motorcycle)", 1885),
    E("Benz Patent-Motorwagen", "Benz Patent-Motorwagen", 1886), E("Erster Zeppelin-Aufstieg", "First Zeppelin ascent", 1900),
    E("Motorflug der Brüder Wright", "Wright brothers' powered flight", 1903), E("Ford Modell T", "Ford Model T", 1908),
    E("Erstes Düsenflugzeug (He 178)", "First jet aircraft (He 178)", 1939), E("Shinkansen-Eröffnung", "Shinkansen opening", 1964),
    E("Erstflug der Concorde", "Concorde first flight", 1969), E("TGV-Linienbetrieb", "TGV service start", 1981), E("ICE-Linienbetrieb", "ICE service start", 1991),
    E("Toyota Prius (Serienhybrid)", "Toyota Prius (production hybrid)", 1997), E("Segway", "Segway", 2001),
    E("Transrapid Shanghai", "Shanghai Maglev", 2004), E("Tesla Roadster", "Tesla Roadster", 2008), E("Untergang der Titanic", "Sinking of the Titanic", 1912),
    E("Erster Flug eines Serienhubschraubers (Sikorsky R-4)", "First flight of a production helicopter (Sikorsky R-4)", 1942),
    E("Erster Flug des Airbus A380", "First flight of the Airbus A380", 2005),
]
CAR_MODELS = [
    E("Citroën 2CV", "Citroën 2CV", 1948), E("VW Bus T1", "VW Bus T1", 1950), E("BMW Isetta", "BMW Isetta", 1955), E("Fiat 500 (Nuova)", "Fiat 500 (Nuova)", 1957),
    E("Mini (Original)", "Mini (original)", 1959), E("Porsche 911", "Porsche 911", 1964), E("Toyota Corolla", "Toyota Corolla", 1966),
    E("Range Rover", "Range Rover", 1970), E("Mercedes S-Klasse (Name)", "Mercedes S-Class (name)", 1972), E("VW Golf", "VW Golf", 1974),
    E("Audi quattro", "Audi quattro", 1980), E("Renault Twingo", "Renault Twingo", 1993), E("Smart Fortwo", "Smart Fortwo", 1998),
    E("Tesla Model S", "Tesla Model S", 2012), E("VW Käfer (Serienfertigung)", "VW Beetle (series production)", 1945),
    E("Trabant P 50", "Trabant P 50", 1957), E("Ford Mustang", "Ford Mustang", 1964), E("Lamborghini Countach", "Lamborghini Countach", 1974),
    E("VW Polo", "VW Polo", 1975), E("Mercedes G-Klasse", "Mercedes G-Class", 1979), E("Mazda MX-5", "Mazda MX-5", 1989), E("Tesla Model 3", "Tesla Model 3", 2017),
]
POWER = [
    E("Rennrad-Profi (Dauerleistung, ca.)", "Pro cyclist (sustained, approx.)", 0.5), E("Mofa (ca.)", "Moped (approx.)", 1.5),
    E("Motorroller 50 ccm (ca.)", "50 cc scooter (approx.)", 4), E("VW Käfer 1200", "VW Beetle 1200", 34), E("Fiat 500 (Nuova)", "Fiat 500 (Nuova)", 13),
    E("VW Golf (typisch, ca.)", "VW Golf (typical, approx.)", 115), E("Porsche 911 Carrera (aktuell, ca.)", "Porsche 911 Carrera (current, approx.)", 385),
    E("Lkw-Sattelzugmaschine (ca.)", "Lorry tractor unit (approx.)", 480), E("Formel-1-Wagen (ca.)", "Formula 1 car (approx.)", 1000),
    E("Bugatti Chiron", "Bugatti Chiron", 1500), E("Kampfpanzer Leopard 2", "Leopard 2 tank", 1500), E("Pferd (Spitzenleistung, ca.)", "Horse (peak, approx.)", 15),
    E("Traktor (mittel, ca.)", "Tractor (medium, approx.)", 150), E("Trabant P 601", "Trabant P 601", 26), E("Smart Fortwo (Benziner, ca.)", "Smart Fortwo (petrol, approx.)", 71),
    E("Rasenmäher (Benzin, ca.)", "Lawn mower (petrol, approx.)", 4.5), E("Tesla Model S Plaid (ca.)", "Tesla Model S Plaid (approx.)", 1020),
    E("E-Lok Baureihe 101 (ca.)", "Class 101 electric locomotive (approx.)", 8600), E("Muldenkipper Caterpillar 797F (ca.)", "Caterpillar 797F dump truck (approx.)", 4000),
]
ALTITUDE = [
    E("Gleitschirm (typisch, ca.)", "Paraglider (typical, approx.)", 1500), E("Cessna 172 (Dienstgipfelhöhe)", "Cessna 172 (service ceiling)", 4100),
    E("Passagierjet (Reiseflughöhe, ca.)", "Airliner (cruising altitude, approx.)", 11000), E("Concorde (Reiseflughöhe)", "Concorde (cruising altitude)", 18000),
    E("Höhenaufklärer U-2 (ca.)", "U-2 spy plane (approx.)", 21000), E("SR-71 Blackbird (Rekord)", "SR-71 Blackbird (record)", 25929),
    E("Wetterballon (typisch, ca.)", "Weather balloon (typical, approx.)", 33000), E("Kármán-Linie (Grenze zum Weltraum)", "Kármán line (edge of space)", 100000),
    E("Raumstation ISS (ca.)", "ISS (approx.)", 410000), E("Weltraumteleskop Hubble (ca.)", "Hubble Space Telescope (approx.)", 540000),
    E("Zugspitze (zum Vergleich)", "Zugspitze (for comparison)", 2962), E("Mount Everest (zum Vergleich)", "Mount Everest (for comparison)", 8849),
    E("Hubschrauber (typische Einsatzhöhe, ca.)", "Helicopter (typical operating height, approx.)", 600), 
    E("Fallschirmsprung Felix Baumgartner (Absprung)", "Felix Baumgartner's jump (exit altitude)", 38969), 
    E("Heißluftballon-Höhenrekord (ca.)", "Hot-air balloon altitude record (approx.)", 21000), E("GPS-Satelliten (ca.)", "GPS satellites (approx.)", 20200000),
]
RANGE = [
    E("Pedelec (Akku, typisch)", "E-bike (battery, typical)", 70), E("Elektroroller (typisch)", "E-scooter (typical)", 25),
    E("Smart EQ Fortwo (WLTP, ca.)", "Smart EQ Fortwo (WLTP, approx.)", 130), E("Tesla Model S (WLTP, ca.)", "Tesla Model S (WLTP, approx.)", 630),
    E("Diesel-Pkw mit vollem Tank (ca.)", "Diesel car on a full tank (approx.)", 1000), E("Cessna 172 (ca.)", "Cessna 172 (approx.)", 1200),
    E("Airbus A320 (ca.)", "Airbus A320 (approx.)", 6100), E("Airbus A380 (ca.)", "Airbus A380 (approx.)", 15000),
    E("Boeing 787-9 (ca.)", "Boeing 787-9 (approx.)", 14000), E("Concorde (ca.)", "Concorde (approx.)", 7200), E("Hubschrauber H135 (ca.)", "H135 helicopter (approx.)", 630),
    E("Sattelzug mit vollem Tank (ca.)", "Articulated lorry on a full tank (approx.)", 3000), 
    E("Motorroller 50 ccm (Tank, ca.)", "50 cc scooter (tank, approx.)", 200),
    E("Segelflugzeug (Rekordstrecke, ca.)", "Glider (record distance, approx.)", 3000), E("Elektro-Lkw (typisch, ca.)", "Electric lorry (typical, approx.)", 300),
]
SHIP_TONS = [
    E("Segeljacht (10 m, ca.)", "Sailing yacht (10 m, approx.)", 5), E("Rheinschiff (Europaschiff, Tragfähigkeit)", "Rhine barge (Europa type, capacity)", 1350),
    E("Titanic (Verdrängung)", "Titanic (displacement)", 52300),
    E("Queen Mary 2 (BRZ)", "Queen Mary 2 (gross tonnage)", 149215), E("Symphony of the Seas (BRZ)", "Symphony of the Seas (gross tonnage)", 228081),
    E("USS Gerald R. Ford (Verdrängung, ca.)", "USS Gerald R. Ford (displacement, approx.)", 100000), E("Fregatte (Klasse F125, ca.)", "Frigate (F125 class, approx.)", 7200),
    E("Ruderboot (ca.)", "Rowing boat (approx.)", 0.15), 
    E("Großes Containerschiff (Tragfähigkeit, ca.)", "Large container ship (deadweight, approx.)", 240000), E("Mayflower (ca.)", "Mayflower (approx.)", 180),
    E("U-Boot Klasse 212 A (getaucht, ca.)", "Type 212A submarine (submerged, approx.)", 1830), E("Santa María (Kolumbus, ca.)", "Santa María (Columbus, approx.)", 100),
    E("Tretboot (ca.)", "Pedal boat (approx.)", 0.25),
]


def build(b, f):
    ids = Ids("veh")
    C = "VEHICLES"
    series(b, f, ids, "speed", C, L("Wie schnell ist das Fahrzeug?", "How fast is the vehicle?"), SLOW_FAST, "asc", L("km/h"), SPEED, S_SPEED, (1, 2, 3))
    series(b, f, ids, "weight", C, L("Wie schwer ist das Fahrzeug?", "How heavy is the vehicle?"), LIGHT_HEAVY, "asc", L("kg"), WEIGHT, S_CARS, (1, 2, 2))
    series(b, f, ids, "length", C, L("Wie lang ist das Fahrzeug?", "How long is the vehicle?"), SHORT_LONG, "asc", L("m"), LENGTH, S_SHIP, (1, 1, 2))
    series(b, f, ids, "pax", C, L("Wie viele Menschen passen hinein?", "How many people fit in?"), FEW_MANY, "asc", L("Personen", "people"), PASSENGERS, S_AIR, (1, 2, 3))
    series(b, f, ids, "invent", C, L("In welchem Jahr war das?", "In which year was that?"), EARLY_LATE, "asc", YEAR, INVENT, S_HIST, (2, 2, 3), years=True)
    series(b, f, ids, "model", C, L("Wann kam das Automodell auf den Markt?", "When was the car model launched?"), EARLY_LATE, "asc", YEAR, CAR_MODELS, S_CARS, (2, 3, 3), years=True)
    series(b, f, ids, "power", C, L("Wie viel Leistung hat es?", "How much power does it have?"), LOW_HIGH, "asc", L("PS", "hp"), POWER, S_CARS, (2, 2, 3))
    series(b, f, ids, "alt", C, L("Wie hoch fliegt bzw. liegt es?", "How high does it fly or lie?"), LOW_HIGH, "asc", L("m"), ALTITUDE, S_AIR, (1, 2, 3))
    series(b, f, ids, "range", C, L("Wie weit kommt es ohne Nachtanken bzw. Laden?", "How far does it get without refuelling or recharging?"), NEAR_FAR, "asc",
           L("km"), RANGE, S_AIR, (2, 3, 3))
    series(b, f, ids, "ship", C, L("Wie groß bzw. schwer ist das Schiff?", "How big or heavy is the ship?"), SMALL_BIG, "asc", L("t"), SHIP_TONS, S_SHIP, (2, 3))
