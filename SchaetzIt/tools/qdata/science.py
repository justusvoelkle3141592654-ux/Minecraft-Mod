from qdata.common import *

S_NASA = src("Planetary Fact Sheet – Metric", "NASA Goddard Space Flight Center (NSSDCA)", 2024, "https://nssdc.gsfc.nasa.gov/planetary/factsheet/")
S_MOONS = src("Planetary Satellite Physical Parameters", "NASA Jet Propulsion Laboratory (JPL Solar System Dynamics)", 2024, "https://ssd.jpl.nasa.gov/sats/phys_par/")
S_ELEM = src("PubChem Periodic Table of Elements", "National Center for Biotechnology Information (NCBI/NIH)", 2024, "https://pubchem.ncbi.nlm.nih.gov/periodic-table/")
S_DENS = src("CRC Handbook of Chemistry and Physics (Dichtewerte)", "CRC Press", 2023, "https://hbcp.chemnetbase.com/")
S_DISC = src("Encyclopaedia Britannica – Artikel zu den Entdeckungen", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/science")
S_SPEED = src("NASA Science / ESA – Missions- und Bahndaten", "NASA / ESA", 2024, "https://science.nasa.gov/")
S_UNITS = src("Das Internationale Einheitensystem (SI) und Umrechnungen", "Physikalisch-Technische Bundesanstalt (PTB)", 2024, "https://www.ptb.de/cms/de/presseaktuelles/zeitschriften-magazine/ptb-info.html")
S_HALF = src("NUBASE2020 Evaluation of Nuclear Physics Properties", "International Atomic Energy Agency (IAEA) – Nuclear Data Services", 2021, "https://www-nds.iaea.org/")
S_CHROM = src("Chromosome numbers of selected organisms (Lehrbuch-Übersichten)", "Encyclopaedia Britannica – Chromosome", 2024, "https://www.britannica.com/science/chromosome")
S_PH = src("pH-Werte alltäglicher Stoffe", "U.S. Geological Survey (USGS) – pH and Water", 2024, "https://www.usgs.gov/special-topics/water-science-school/science/ph-and-water")
S_MICRO = src("Größenordnungen in der Biologie (Zell- und Virusgrößen)", "Spektrum der Wissenschaft – Lexikon der Biologie", 2024, "https://www.spektrum.de/lexikon/biologie/")
S_SOUND = src("Schallgeschwindigkeit in verschiedenen Medien", "The Engineering ToolBox", 2024, "https://www.engineeringtoolbox.com/sound-speed-solids-d_713.html")
S_BODY = src("Anatomie des Menschen (Gray's Anatomy, Übersichten)", "Elsevier", 2020, "https://www.elsevier.com/books/grays-anatomy/")

B = lambda de, en, diam=None, dist=None, period=None, grav=None, rot=None, temp=None, kind="planet": {
    "de": de, "en": en, "diam": diam, "dist": dist, "period": period, "grav": grav, "rot": rot, "temp": temp, "kind": kind}
BODIES = [
    B("Sonne", "Sun", diam=1392700, grav=274, kind="star"),
    B("Merkur", "Mercury", 4879, 57.9, 88.0, 3.7, 1407.6, 167), B("Venus", "Venus", 12104, 108.2, 224.7, 8.87, 5832.5, 464),
    B("Erde", "Earth", 12756, 149.6, 365.2, 9.81, 23.9, 15), B("Mars", "Mars", 6792, 227.9, 687.0, 3.71, 24.6, -65),
    B("Jupiter", "Jupiter", 142984, 778.5, 4331, 24.79, 9.9, -110), B("Saturn", "Saturn", 120536, 1432.0, 10747, 10.44, 10.7, -140),
    B("Uranus", "Uranus", 51118, 2867.0, 30589, 8.69, 17.2, -195), B("Neptun", "Neptune", 49528, 4515.0, 59800, 11.15, 16.1, -200),
    B("Pluto", "Pluto", 2376, 5906.4, 90560, 0.62, 153.3, -225, kind="dwarf"), B("Mond", "Moon", 3475, None, 27.3, 1.62, 655.7, -20, kind="moon"),
    B("Ceres", "Ceres", 939, 413.7, 1682, 0.28, 9.1, kind="dwarf"), B("Eris", "Eris", 2326, 10125, 203830, 0.82, kind="dwarf"),
]
MOONS = [
    E("Ganymed (Jupiter)", "Ganymede (Jupiter)", 5268), E("Titan (Saturn)", "Titan (Saturn)", 5150), E("Kallisto (Jupiter)", "Callisto (Jupiter)", 4821),
    E("Io (Jupiter)", "Io (Jupiter)", 3643), E("Erdmond", "Earth's Moon", 3475), E("Europa (Jupiter)", "Europa (Jupiter)", 3122),
    E("Triton (Neptun)", "Triton (Neptune)", 2707), E("Titania (Uranus)", "Titania (Uranus)", 1578), E("Rhea (Saturn)", "Rhea (Saturn)", 1528),
    E("Iapetus (Saturn)", "Iapetus (Saturn)", 1470), E("Charon (Pluto)", "Charon (Pluto)", 1212), E("Dione (Saturn)", "Dione (Saturn)", 1123),
    E("Enceladus (Saturn)", "Enceladus (Saturn)", 504), E("Mimas (Saturn)", "Mimas (Saturn)", 396), E("Phobos (Mars)", "Phobos (Mars)", 22.5),
    E("Deimos (Mars)", "Deimos (Mars)", 12.4), E("Miranda (Uranus)", "Miranda (Uranus)", 472),
]

El = lambda de, en, mp=None, bp=None, dens=None, mass=None, disc=None: {"de": de, "en": en, "mp": mp, "bp": bp, "dens": dens, "mass": mass, "disc": disc}
ELEMENTS = [
    El("Wasserstoff", "Hydrogen", -259.1, -252.9, 0.00009, 1.008, 1766), El("Helium", "Helium", None, -268.9, 0.000179, 4.003, 1868),
    El("Lithium", "Lithium", 180.5, 1342, 0.534, 6.94, 1817), El("Stickstoff", "Nitrogen", -210.0, -195.8, 0.00125, 14.007, 1772),
    El("Sauerstoff", "Oxygen", -218.8, -183.0, 0.00143, 15.999, 1774), El("Natrium", "Sodium", 97.8, 883, 0.97, 22.99, 1807),
    El("Magnesium", "Magnesium", 650, 1090, 1.74, 24.305), El("Aluminium", "Aluminium", 660.3, 2470, 2.70, 26.98, 1825),
    El("Silicium", "Silicon", 1414, 3265, 2.33, 28.085, 1824), El("Schwefel", "Sulfur", 115.2, 444.6, 2.07, 32.06),
    El("Chlor", "Chlorine", -101.5, -34.0, 0.0032, 35.45, 1774), El("Kalium", "Potassium", 63.5, 759, 0.89, 39.10, 1807),
    El("Calcium", "Calcium", 842, 1484, 1.55, 40.08, 1808), El("Titan", "Titanium", 1668, 3287, 4.51, 47.87, 1791),
    El("Chrom", "Chromium", 1907, 2671, 7.19, 52.00, 1797), El("Eisen", "Iron", 1538, 2862, 7.87, 55.85),
    El("Nickel", "Nickel", 1455, 2913, 8.91, 58.69, 1751), El("Kupfer", "Copper", 1085, 2562, 8.96, 63.55),
    El("Zink", "Zinc", 419.5, 907, 7.13, 65.38), El("Silber", "Silver", 961.8, 2162, 10.49, 107.87),
    El("Zinn", "Tin", 231.9, 2602, 7.29, 118.71), El("Wolfram", "Tungsten", 3422, 5555, 19.25, 183.84, 1783),
    El("Osmium", "Osmium", 3033, 5012, 22.59, 190.23, 1803), El("Platin", "Platinum", 1768, 3825, 21.45, 195.08),
    El("Gold", "Gold", 1064, 2856, 19.32, 196.97), El("Quecksilber", "Mercury", -38.8, 356.7, 13.53, 200.59),
    El("Blei", "Lead", 327.5, 1749, 11.34, 207.2), El("Uran", "Uranium", 1132, 4131, 19.1, 238.03, 1789),
    El("Neon", "Neon", -248.6, -246.0, 0.0009, 20.18, 1898), El("Argon", "Argon", -189.3, -185.8, 0.00178, 39.95, 1894),
    El("Gallium", "Gallium", 29.8, 2400, 5.91, 69.72, 1875), El("Germanium", "Germanium", 938, 2833, 5.32, 72.63, 1886),
    El("Plutonium", "Plutonium", 640, 3228, 19.8, 244, 1940), El("Phosphor (weiß)", "Phosphorus (white)", 44.2, 280.5, 1.82, 30.97, 1669),
    El("Jod", "Iodine", 113.7, 184.3, 4.93, 126.9, 1811), El("Brom", "Bromine", -7.2, 58.8, 3.10, 79.90, 1826),
    El("Radium", "Radium", 700, 1737, 5.5, 226, 1898), El("Fluor", "Fluorine", -219.7, -188.1, 0.0017, 19.0, 1886),
]

MATERIALS = [
    E("Luft", "Air", 0.0012), E("Styropor", "Polystyrene foam", 0.02, ("typischer Wert", "typical value")), E("Kork", "Cork", 0.24),
    E("Fichtenholz", "Spruce wood", 0.47, ("lufttrocken", "air-dry")), E("Benzin", "Petrol", 0.75), E("Eis", "Ice", 0.917),
    E("Wasser", "Water", 1.0), E("Beton", "Concrete", 2.4), E("Granit", "Granite", 2.7), E("Titan", "Titanium", 4.51),
    E("Eisen", "Iron", 7.87), E("Kupfer", "Copper", 8.96), E("Blei", "Lead", 11.34), E("Quecksilber", "Mercury", 13.53),
    E("Gold", "Gold", 19.32), E("Osmium", "Osmium", 22.59), E("Helium", "Helium", 0.000179), E("Menschlicher Knochen", "Human bone", 1.9, ("Mittelwert", "average")),
    E("Diamant", "Diamond", 3.51), E("Silber", "Silver", 10.49), E("Glas (Fensterglas)", "Window glass", 2.5),
]

DISCOVERIES = [
    E("Galilei entdeckt die vier großen Jupitermonde", "Galileo discovers Jupiter's four large moons", 1610),
    E("Harvey beschreibt den Blutkreislauf", "Harvey describes blood circulation", 1628), E("Hooke beschreibt Zellen", "Hooke describes cells", 1665),
    E("Newtons Gravitationsgesetz", "Newton's law of gravitation", 1687), E("Entdeckung des Planeten Uranus", "Discovery of Uranus", 1781),
    E("Jenner führt die Pockenimpfung ein", "Jenner introduces smallpox vaccination", 1796), E("Entdeckung des Planeten Neptun", "Discovery of Neptune", 1846),
    E("Darwins Evolutionstheorie veröffentlicht", "Darwin's theory of evolution published", 1859), E("Mendelejews Periodensystem", "Mendeleev's periodic table", 1869),
    E("Röntgenstrahlen entdeckt", "X-rays discovered", 1895), E("Entdeckung des Elektrons", "Discovery of the electron", 1897),
    E("Spezielle Relativitätstheorie", "Special relativity", 1905), E("Supraleitung entdeckt", "Superconductivity discovered", 1911),
    E("Wegeners Kontinentaldrift", "Wegener's continental drift", 1912), E("Insulin entdeckt", "Insulin discovered", 1921),
    E("Penicillin entdeckt", "Penicillin discovered", 1928), E("Entdeckung des Zwergplaneten Pluto", "Discovery of Pluto", 1930),
    E("Entdeckung des Neutrons", "Discovery of the neutron", 1932), E("Entdeckung der Kernspaltung", "Discovery of nuclear fission", 1938),
    E("Struktur der DNA-Doppelhelix", "Structure of the DNA double helix", 1953), E("Erste Herztransplantation", "First heart transplant", 1967),
    E("Klonschaf Dolly geboren", "Dolly the cloned sheep born", 1996), E("Humangenom vollständig entschlüsselt", "Human genome completed", 2003),
    E("Nachweis des Higgs-Teilchens", "Higgs boson detected", 2012), E("Erste direkte Messung von Gravitationswellen", "First direct detection of gravitational waves", 2015),
    E("Hubble belegt die Ausdehnung des Universums", "Hubble shows the expansion of the universe", 1929), E("Entdeckung des Sauerstoffs", "Discovery of oxygen", 1774),
    E("Entdeckung der Radioaktivität", "Discovery of radioactivity", 1896), E("Erste Impfung gegen Tollwut (Pasteur)", "First rabies vaccination (Pasteur)", 1885),
]

SPEEDS = [
    E("Lichtgeschwindigkeit im Vakuum", "Speed of light in vacuum", 299792458), E("Parker Solar Probe (Rekord)", "Parker Solar Probe (record)", 191000),
    E("Erde auf ihrer Bahn um die Sonne", "Earth on its orbit around the Sun", 29780), E("Raumsonde Voyager 1", "Voyager 1 probe", 17000),
    E("Fluchtgeschwindigkeit der Erde", "Earth's escape velocity", 11186), E("Internationale Raumstation ISS", "International Space Station", 7660),
    E("Gewehrkugel (typisch)", "Rifle bullet (typical)", 900), E("Erdoberfläche am Äquator durch Erdrotation", "Earth's surface at the equator due to rotation", 465),
    E("Schall in Luft (20 °C)", "Sound in air (20 °C)", 343), E("Verkehrsflugzeug (Reiseflug)", "Airliner (cruising)", 250),
    E("Schnellster Nervenimpuls", "Fastest nerve impulse", 120), E("Gepard (Spitze)", "Cheetah (top speed)", 30), E("Usain Bolt (Spitze)", "Usain Bolt (top speed)", 12.4),
    E("Mensch beim Gehen", "Human walking", 1.4), E("Weinbergschnecke", "Roman snail", 0.0014),
]

ALTITUDES = [
    E("Passagierflugzeug (Reiseflughöhe)", "Airliner (cruising altitude)", 11), E("Mount Everest (Gipfel)", "Mount Everest (summit)", 8.8),
    E("Wetterballon (Platzen)", "Weather balloon (bursts)", 35), E("Kármán-Linie (Grenze zum Weltraum)", "Kármán line (edge of space)", 100),
    E("Internationale Raumstation ISS", "International Space Station", 410), E("Hubble-Weltraumteleskop", "Hubble Space Telescope", 540),
    E("GPS-Satelliten", "GPS satellites", 20200), E("Geostationäre Satelliten", "Geostationary satellites", 35786),
    E("Mond", "Moon", 384400), E("James-Webb-Teleskop (Lagrange-Punkt L2)", "James Webb Telescope (Lagrange point L2)", 1500000),
    E("Höchste Wolken (Cirrus, ca.)", "Highest clouds (cirrus, approx.)", 13.5), E("Rekordsprung Felix Baumgartner (Absprung)", "Felix Baumgartner's record jump (exit)", 39),
    E("Polarlicht (unterer Rand, ca.)", "Aurora (lower edge, approx.)", 90),
]

LENGTH_UNITS = [
    E("1 Zoll", "1 inch", 0.0254), E("1 Fuß", "1 foot", 0.3048), E("1 Yard", "1 yard", 0.9144), E("1 Meile", "1 mile", 1609.344),
    E("1 Seemeile", "1 nautical mile", 1852), E("1 Lichtsekunde", "1 light-second", 299792458), E("1 Astronomische Einheit", "1 astronomical unit", 149597870700),
    E("1 Lichtjahr", "1 light-year", 9.4607e15), E("1 Parsec", "1 parsec", 3.0857e16), E("1 Ångström", "1 ångström", 1e-10),
    E("1 Mikrometer", "1 micrometre", 1e-6), E("1 Kilometer", "1 kilometre", 1000), E("1 Faden (Seefahrt)", "1 fathom", 1.8288),
    E("1 Zentimeter", "1 centimetre", 0.01), E("1 Marathon", "1 marathon", 42195),
]
MASS_UNITS = [
    E("1 Karat", "1 carat", 0.0002), E("1 Gramm", "1 gram", 0.001), E("1 Unze", "1 ounce", 0.02835), E("1 Pfund (engl.)", "1 pound", 0.4536),
    E("1 Stone", "1 stone", 6.35), E("1 Zentner (dt.)", "1 German Zentner", 50), E("1 Doppelzentner", "1 quintal", 100),
    E("1 Short Ton (USA)", "1 short ton (US)", 907.2), E("1 Tonne", "1 tonne", 1000), E("1 Feinunze (Troy)", "1 troy ounce", 0.0311),
    E("1 Milligramm", "1 milligram", 0.000001),
]
HALF_LIVES = [
    E("Radon-222", "Radon-222", 0.0105), E("Iod-131", "Iodine-131", 0.022), E("Polonium-210", "Polonium-210", 0.379),
    E("Cobalt-60", "Cobalt-60", 5.27), E("Tritium", "Tritium", 12.3), E("Caesium-137", "Caesium-137", 30.1),
    E("Radium-226", "Radium-226", 1600), E("Kohlenstoff-14", "Carbon-14", 5730), E("Plutonium-239", "Plutonium-239", 24110),
    E("Kalium-40", "Potassium-40", 1.25e9), E("Uran-238", "Uranium-238", 4.47e9), E("Technetium-99m", "Technetium-99m", 0.000686),
    E("Uran-235", "Uranium-235", 7.04e8),
]
CHROMOSOMES = [
    E("Ameise (Myrmecia pilosula, Männchen)", "Ant (Myrmecia pilosula, male)", 1), E("Fruchtfliege", "Fruit fly", 8), E("Erbse", "Pea", 14),
    E("Reis", "Rice", 24), E("Katze", "Cat", 38), E("Weizen (Brotweizen)", "Bread wheat", 42), E("Mensch", "Human", 46),
    E("Rind", "Cattle", 60), E("Pferd", "Horse", 64), E("Hund", "Dog", 78), E("Goldfisch (ca.)", "Goldfish (approx.)", 100),
    E("Natternzunge (Farn)", "Adder's-tongue fern", 1260), E("Kartoffel", "Potato", 48),
]
PH = [
    E("Magensäure", "Stomach acid", 1.5), E("Zitronensaft", "Lemon juice", 2.2), E("Cola", "Cola", 2.5), E("Kaffee", "Coffee", 5.0),
    E("Milch", "Milk", 6.6), E("Menschliches Blut", "Human blood", 7.4), E("Meerwasser", "Seawater", 8.1),
    E("Salmiakgeist (Ammoniaklösung)", "Household ammonia", 11.5), E("Natronlauge (1 mol/l)", "Sodium hydroxide solution (1 mol/l)", 14.0),
    E("Saurer Regen (typisch)", "Acid rain (typical)", 4.3), E("Seifenlauge", "Soapy water", 10.0), E("Haushaltsbleiche", "Household bleach", 12.6),
]
MICRO = [
    E("Wasserstoffatom", "Hydrogen atom", 0.0001), E("DNA-Doppelhelix (Breite)", "DNA double helix (width)", 0.002), E("Grippevirus", "Influenza virus", 0.1),
    E("Darmbakterium E. coli (Länge)", "E. coli bacterium (length)", 2), E("Rotes Blutkörperchen", "Red blood cell", 7.5),
    E("Menschliches Haar (Dicke)", "Human hair (thickness)", 70), E("Menschliche Eizelle", "Human egg cell", 120), E("Staubmilbe", "Dust mite", 300),
    E("Stecknadelkopf", "Pinhead", 1500), E("Rote Waldameise", "Red wood ant", 6000), E("Pockenvirus", "Poxvirus", 0.3), E("Ribosom", "Ribosome", 0.025),
    E("Mitochondrium (Länge)", "Mitochondrion (length)", 1.0, ("typisch 0,5–1 µm", "typically 0.5–1 µm")),
]
SOUND = [
    E("Kohlendioxid", "Carbon dioxide", 259), E("Luft (20 °C)", "Air (20 °C)", 343), E("Helium", "Helium", 1007), E("Wasserstoff", "Hydrogen", 1270),
    E("Wasser", "Water", 1480), E("Eis", "Ice", 3800, ("ca.", "approx.")), E("Kupfer", "Copper", 4760), E("Stahl", "Steel", 5900),
    E("Diamant", "Diamond", 12000), E("Blei", "Lead", 2160), E("Gummi (ca.)", "Rubber (approx.)", 60),
]
BODY_COUNTS = [
    E("Knochen", "Bones", 206), E("Chromosomen", "Chromosomes", 46), E("Zähne (mit Weisheitszähnen)", "Teeth (incl. wisdom teeth)", 32),
    E("Rippen", "Ribs", 24), E("Milchzähne (als Kind)", "Milk teeth (as a child)", 20), E("Fingerknochen einer Hand", "Finger bones in one hand", 14),
    E("Halswirbel", "Neck vertebrae", 7), E("Gehörknöchelchen pro Ohr", "Ossicles per ear", 3), E("Lungenflügel", "Lungs", 2),
    E("Knochen einer Hand (mit Handwurzel)", "Bones in one hand (incl. wrist)", 27), E("Brustwirbel", "Thoracic vertebrae", 12),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"sci-{p}-{n:03d}"

    diam = attr(BODIES, "diam") + MOONS
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("diam"), "SCIENCE", d, L("Wie groß ist der Durchmesser des Himmelskörpers?", "How large is the diameter of the celestial body?"),
               SMALL_BIG, "asc", L("km"), diam, S_NASA, seed=f"diam{k}")
    b.card(f, nid("moon"), "SCIENCE", 3, L("Wie groß ist der Durchmesser des Mondes?", "How large is the moon's diameter?"), SMALL_BIG, "asc", L("km"), MOONS, S_MOONS)
    b.card(f, nid("dist"), "SCIENCE", 1, L("Wie weit ist der Himmelskörper im Mittel von der Sonne entfernt?", "What is its average distance from the Sun?"),
           NEAR_FAR, "asc", L("Mio. km", "million km"), attr(BODIES, "dist"), S_NASA)
    b.card(f, nid("period"), "SCIENCE", 2, L("Wie lange braucht der Himmelskörper für einen Umlauf (Jahr)?", "How long does one orbit (year) take?"),
           SHORT_LONG, "asc", L("Erdtage", "Earth days"), attr(BODIES, "period"), S_NASA)
    b.card(f, nid("grav"), "SCIENCE", 3, L("Wie stark ist die Schwerkraft an der Oberfläche?", "How strong is surface gravity?"),
           (L("schwach", "weak"), L("stark", "strong")), "asc", L("m/s²"), attr(BODIES, "grav"), S_NASA)
    b.card(f, nid("temp"), "SCIENCE", 2, L("Wie hoch ist die mittlere Oberflächentemperatur?", "What is the mean surface temperature?"),
           COLD_HOT, "asc", L("°C"), attr(BODIES, "temp"), S_NASA)
    for key, q, unit, labels, diffs, s in [
        ("mp", L("Bei welcher Temperatur schmilzt das Element?", "At what temperature does the element melt?"), L("°C"), LOW_HIGH, (1, 2, 2, 3), S_ELEM),
        ("bp", L("Bei welcher Temperatur siedet das Element?", "At what temperature does the element boil?"), L("°C"), LOW_HIGH, (2, 3, 3), S_ELEM),
        ("mass", L("Wie schwer ist ein Atom des Elements (Atommasse)?", "How heavy is one atom of the element (atomic mass)?"), L("u"), LIGHT_HEAVY, (2,), S_ELEM),
    ]:
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "SCIENCE", d, q, labels, "asc", unit, attr(ELEMENTS, key), s, seed=f"{key}{k}")
    b.card(f, nid("disc"), "SCIENCE", 3, L("Wann wurde das Element entdeckt bzw. erstmals dargestellt?", "When was the element discovered or first isolated?"),
           EARLY_LATE, "asc", YEAR, attr(ELEMENTS, "disc"), S_ELEM, years=True)
    dq = L("Wie groß ist die Dichte des Stoffes?", "How high is the density of the substance?")
    for k, d in enumerate((1, 2, 2)):
        b.card(f, nid("dens"), "SCIENCE", d, dq, LIGHT_HEAVY, "asc", L("g/cm³"), MATERIALS, S_DENS, seed=f"dens{k}")
    for k, d in enumerate((1, 1, 2, 2, 3, 3)):
        b.card(f, nid("discov"), "SCIENCE", d, L("Wann gelang die Entdeckung bzw. Erkenntnis?", "When was the discovery made?"),
               EARLY_LATE, "asc", YEAR, DISCOVERIES, S_DISC, years=True, seed=f"discov{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("speed"), "SCIENCE", d, L("Wie schnell ist es?", "How fast is it?"), SLOW_FAST, "asc", L("m/s"), SPEEDS, S_SPEED, seed=f"speed{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("alt"), "SCIENCE", d, L("Wie hoch über der Erdoberfläche befindet es sich?", "How high above the Earth's surface is it?"),
               LOW_HIGH, "asc", L("km"), ALTITUDES, S_SPEED, seed=f"alt{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("len"), "SCIENCE", d, L("Wie lang ist die Längeneinheit?", "How long is the unit of length?"), SHORT_LONG, "asc", L("Meter", "metres"),
               LENGTH_UNITS, S_UNITS, seed=f"len{k}")
    b.card(f, nid("mass"), "SCIENCE", 2, L("Wie schwer ist die Gewichtseinheit?", "How heavy is the unit of weight?"), LIGHT_HEAVY, "asc", L("kg"), MASS_UNITS, S_UNITS)
    b.card(f, nid("half"), "SCIENCE", 3, L("Wie lang ist die Halbwertszeit?", "How long is the half-life?"), SHORT_LONG, "asc", L("Jahre", "years"), HALF_LIVES, S_HALF)
    b.card(f, nid("chrom"), "SCIENCE", 3, L("Wie viele Chromosomen hat eine Körperzelle?", "How many chromosomes does a body cell have?"),
           FEW_MANY, "asc", L("Chromosomen", "chromosomes"), CHROMOSOMES, S_CHROM)
    b.card(f, nid("ph"), "SCIENCE", 3, L("Welchen pH-Wert hat der Stoff (sauer bis basisch)?", "What is the substance's pH (acidic to alkaline)?"),
           (L("sauer", "acidic"), L("basisch", "alkaline")), "asc", L("pH"), PH, S_PH)
    b.card(f, nid("micro"), "SCIENCE", 2, L("Winzig klein: Wie groß ist es?", "Tiny things: how big is it?"), SMALL_BIG, "asc", L("µm"), MICRO, S_MICRO)
    b.card(f, nid("sound"), "SCIENCE", 2, L("Wie schnell breitet sich Schall in dem Stoff aus?", "How fast does sound travel in the substance?"),
           SLOW_FAST, "asc", L("m/s"), SOUND, S_SOUND)
    b.card(f, nid("body"), "SCIENCE", 1, L("Wie viele davon hat ein erwachsener Mensch normalerweise?", "How many of these does an adult human normally have?"),
           FEW_MANY, "asc", L("Stück", "pieces"), BODY_COUNTS, S_BODY)
