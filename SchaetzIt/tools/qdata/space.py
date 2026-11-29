from qdata.common import *

S_NASA = src("Planetary Fact Sheet", "NASA Goddard Space Flight Center", 2024, "https://nssdc.gsfc.nasa.gov/planetary/factsheet/")
S_MOONS = src("Solar System Exploration – Moons", "NASA", 2024, "https://science.nasa.gov/solar-system/moons/")
S_MISS = src("Chronologie der Raumfahrt", "Deutsches Zentrum für Luft- und Raumfahrt (DLR) / NASA", 2024, "https://www.dlr.de/de/forschung-und-transfer/themen/raumfahrt")
S_STARS = src("Entfernungen naher und heller Sterne (Hipparcos/Gaia)", "ESA", 2024, "https://www.esa.int/Science_Exploration/Space_Science/Gaia")
S_ASTRO = src("Human Spaceflight Records", "NASA / Roskosmos / Encyclopaedia Britannica", 2024, "https://www.nasa.gov/humans-in-space/")

DIAMETER = [
    E("Phobos (Marsmond)", "Phobos (Martian moon)", 22), E("Ceres", "Ceres", 940), E("Pluto", "Pluto", 2377), E("Triton", "Triton", 2707),
    E("Europa", "Europa", 3122), E("Mond (Erdmond)", "Moon (Earth's)", 3474), E("Io", "Io", 3643), E("Kallisto", "Callisto", 4821),
    E("Merkur", "Mercury", 4879), E("Titan", "Titan", 5150), E("Ganymed", "Ganymede", 5268), E("Mars", "Mars", 6779),
    E("Venus", "Venus", 12104), E("Erde", "Earth", 12742), E("Neptun", "Neptune", 49244), E("Uranus", "Uranus", 50724),
    E("Saturn", "Saturn", 116460), E("Jupiter", "Jupiter", 139820), E("Sonne", "Sun", 1392700), E("Vesta", "Vesta", 525),
    E("Enceladus", "Enceladus", 504), E("Charon", "Charon", 1212),
]
SUN_DIST = [
    E("Merkur", "Mercury", 57.9), E("Venus", "Venus", 108.2), E("Erde", "Earth", 149.6), E("Mars", "Mars", 227.9), E("Ceres", "Ceres", 414),
    E("Jupiter", "Jupiter", 778.5), E("Saturn", "Saturn", 1432), E("Uranus", "Uranus", 2867), E("Neptun", "Neptune", 4515),
    E("Pluto", "Pluto", 5906), E("Eris (mittlere Entfernung)", "Eris (mean distance)", 10120), E("Voyager 1 (2024, ca.)", "Voyager 1 (2024, approx.)", 24400),
    E("Vesta", "Vesta", 353), E("Halleyscher Komet (sonnenfernster Punkt, ca.)", "Halley's Comet (aphelion, approx.)", 5250),
    E("Sedna (sonnennächster Punkt, ca.)", "Sedna (perihelion, approx.)", 11400),
]
ORBIT = [
    E("ISS (Erdumlauf, ca. 92 Minuten)", "ISS (orbit, about 92 minutes)", 0.064), E("Phobos um den Mars", "Phobos around Mars", 0.32),
    E("Io um Jupiter", "Io around Jupiter", 1.77), E("Europa um Jupiter", "Europa around Jupiter", 3.55), E("Ganymed um Jupiter", "Ganymede around Jupiter", 7.15),
    E("Titan um Saturn", "Titan around Saturn", 15.9), E("Mond um die Erde", "Moon around Earth", 27.3), E("Merkur um die Sonne", "Mercury around the Sun", 88),
    E("Venus um die Sonne", "Venus around the Sun", 225), E("Erde um die Sonne", "Earth around the Sun", 365.25), E("Mars um die Sonne", "Mars around the Sun", 687),
    E("Ceres um die Sonne", "Ceres around the Sun", 1682), E("Jupiter um die Sonne", "Jupiter around the Sun", 4333), E("Saturn um die Sonne", "Saturn around the Sun", 10759),
    E("Uranus um die Sonne", "Uranus around the Sun", 30687), E("Neptun um die Sonne", "Neptune around the Sun", 60190),
    E("Pluto um die Sonne", "Pluto around the Sun", 90560), E("Halleyscher Komet (ca. 76 Jahre)", "Halley's Comet (about 76 years)", 27700),
    E("Kallisto um Jupiter", "Callisto around Jupiter", 16.7),
]
DAY = [
    E("Ceres", "Ceres", 9.07), E("Jupiter", "Jupiter", 9.9), E("Saturn", "Saturn", 10.7), E("Neptun", "Neptune", 16.1), E("Uranus", "Uranus", 17.2),
    E("Erde", "Earth", 23.9), E("Mars", "Mars", 24.6), E("Pluto", "Pluto", 153.3), E("Sonne (am Äquator)", "Sun (at the equator)", 609),
    E("Mond", "Moon", 655.7), E("Merkur", "Mercury", 1407.6), E("Venus", "Venus", 5832.5), E("Vesta", "Vesta", 5.34),
]
TEMP = [
    E("Sonnenoberfläche", "Surface of the Sun", 5500), E("Venus (Oberfläche)", "Venus (surface)", 464), E("Merkur (Mittel)", "Mercury (mean)", 167),
    E("Erde (Mittel)", "Earth (mean)", 15), E("Mars (Mittel)", "Mars (mean)", -63), E("Jupiter (Wolkenobergrenze)", "Jupiter (cloud tops)", -110),
    E("Saturn (Wolkenobergrenze)", "Saturn (cloud tops)", -140), E("Titan (Oberfläche)", "Titan (surface)", -179), E("Uranus (Wolkenobergrenze)", "Uranus (cloud tops)", -195),
    E("Pluto (Oberfläche)", "Pluto (surface)", -230), E("Mond (Tagseite, max.)", "Moon (day side, max.)", 120), E("Kosmische Hintergrundstrahlung", "Cosmic background radiation", -270),
]
MISSIONS = [
    E("Sputnik 1", "Sputnik 1", 1957), E("Juri Gagarin im All", "Yuri Gagarin in space", 1961), E("Erste Mondlandung (Apollo 11)", "First Moon landing (Apollo 11)", 1969),
    E("Pioneer 10 startet", "Pioneer 10 launched", 1972), E("Raumstation Skylab", "Skylab space station", 1973), E("Voyager 1 und 2 starten", "Voyager 1 and 2 launched", 1977),
    E("Erster Space-Shuttle-Flug", "First Space Shuttle flight", 1981), E("Raumstation Mir (erstes Modul)", "Mir space station (first module)", 1986),
    E("Hubble-Teleskop startet", "Hubble Telescope launched", 1990), E("Cassini-Huygens startet", "Cassini–Huygens launched", 1997),
    E("Erstes ISS-Modul", "First ISS module", 1998), E("Erster chinesischer Raumfahrer", "First Chinese astronaut", 2003),
    E("New Horizons startet", "New Horizons launched", 2006), E("Rover Curiosity landet auf dem Mars", "Curiosity rover lands on Mars", 2012),
    E("Rosetta-Lander Philae auf einem Kometen", "Rosetta's Philae lands on a comet", 2014), E("Erste Landung einer Falcon-9-Erststufe", "First Falcon 9 first-stage landing", 2015),
    E("James-Webb-Teleskop startet", "James Webb Telescope launched", 2021), E("Sigmund Jähn als erster Deutscher im All", "Sigmund Jähn, first German in space", 1978),
    E("Letzter Space-Shuttle-Flug", "Last Space Shuttle flight", 2011), E("Erster Weltraumtourist (Dennis Tito)", "First space tourist (Dennis Tito)", 2001),
    E("Erster Weltraumausstieg (Leonow)", "First spacewalk (Leonov)", 1965),
]
STARS = [
    E("Proxima Centauri", "Proxima Centauri", 4.24), E("Barnards Pfeilstern", "Barnard's Star", 5.96), E("Sirius", "Sirius", 8.6), E("Prokyon", "Procyon", 11.5),
    E("Altair", "Altair", 16.7), E("Wega", "Vega", 25), E("Arktur", "Arcturus", 36.7), E("Kapella", "Capella", 42.9), E("Aldebaran", "Aldebaran", 65),
    E("Regulus", "Regulus", 79), E("Polarstern (ca.)", "Polaris (approx.)", 430), E("Rigel (ca.)", "Rigel (approx.)", 860),
    E("Zentrum der Milchstraße (ca.)", "Centre of the Milky Way (approx.)", 26000), E("Große Magellansche Wolke (ca.)", "Large Magellanic Cloud (approx.)", 160000),
    E("Andromedagalaxie (ca.)", "Andromeda Galaxy (approx.)", 2500000), E("Spica (ca.)", "Spica (approx.)", 250), E("Epsilon Eridani", "Epsilon Eridani", 10.5),
    E("Tau Ceti", "Tau Ceti", 11.9),
]
MASS = [
    E("Ceres", "Ceres", 0.00016), E("Pluto", "Pluto", 0.0022), E("Mond", "Moon", 0.0123), E("Titan", "Titan", 0.0225), E("Ganymed", "Ganymede", 0.025),
    E("Merkur", "Mercury", 0.055), E("Mars", "Mars", 0.107), E("Venus", "Venus", 0.815), E("Erde", "Earth", 1), E("Uranus", "Uranus", 14.5),
    E("Neptun", "Neptune", 17.1), E("Saturn", "Saturn", 95.2), E("Jupiter", "Jupiter", 317.8), E("Sonne", "Sun", 333000), E("Europa", "Europa", 0.008),
    E("Io", "Io", 0.015),
]
SPACEFLIGHT = [
    E("Alan Shepard (erster US-Raumflug)", "Alan Shepard (first US spaceflight)", 0.01), E("Juri Gagarin (Wostok 1)", "Yuri Gagarin (Vostok 1)", 0.075),
    E("Valentina Tereschkowa (Wostok 6)", "Valentina Tereshkova (Vostok 6)", 2.95), E("Apollo 11", "Apollo 11", 8.1), E("Apollo 17", "Apollo 17", 12.6),
    E("Gemini 7", "Gemini 7", 13.8), E("Längste Space-Shuttle-Mission (STS-80)", "Longest Space Shuttle mission (STS-80)", 17.7),
    E("Skylab 4", "Skylab 4", 84), E("ISS-Langzeitmission (typisch)", "ISS long-duration mission (typical)", 180),
    E("Scott Kelly (Jahr im All)", "Scott Kelly (year in space)", 340), E("Frank Rubio (US-Rekord)", "Frank Rubio (US record)", 371),
    E("Waleri Poljakow (Rekord, Mir)", "Valeri Polyakov (record, Mir)", 437), E("Alexander Gerst (Mission „Horizons“)", "Alexander Gerst (\"Horizons\" mission)", 197),
    E("Sigmund Jähn (Sojus 31)", "Sigmund Jähn (Soyuz 31)", 7.9),
]

S_TEL = src("Teleskope – Spiegeldurchmesser (Betreiberangaben)", "ESO / NASA / ESA / Max-Planck-Institut für Radioastronomie", 2024, "https://www.eso.org/public/teles-instr/")
S_CRAFT = src("Raumfahrzeuge – Startmassen (Missionsseiten)", "NASA / ESA / Roskosmos", 2024, "https://nssdc.gsfc.nasa.gov/nmc/")
S_DISC = src("Entdeckungsgeschichte der Planeten, Monde und Zwergplaneten", "IAU / NASA", 2024, "https://www.iau.org/public/")

ESCAPE = [
    E("Ceres", "Ceres", 0.51), E("Pluto", "Pluto", 1.21), E("Mond", "Moon", 2.38), E("Titan", "Titan", 2.64), E("Merkur", "Mercury", 4.25),
    E("Mars", "Mars", 5.03), E("Venus", "Venus", 10.36), E("Erde", "Earth", 11.19), E("Uranus", "Uranus", 21.3), E("Neptun", "Neptune", 23.5),
    E("Saturn", "Saturn", 36.1), E("Jupiter", "Jupiter", 59.5), E("Sonne", "Sun", 617.7), E("Io", "Io", 2.56), E("Europa", "Europa", 2.03),
]
TELESCOPE = [
    E("Galileis Fernrohr (1609, ca.)", "Galileo's telescope (1609, approx.)", 0.037), E("Weltraumteleskop Spitzer", "Spitzer Space Telescope", 0.85),
    E("Yerkes-Refraktor", "Yerkes refractor", 1.02), E("Weltraumteleskop Kepler", "Kepler space telescope", 1.4), E("Hubble", "Hubble", 2.4),
    E("Herschel-Weltraumteleskop", "Herschel Space Observatory", 3.5), E("Hale-Teleskop (Palomar)", "Hale Telescope (Palomar)", 5.1),
    E("James-Webb-Teleskop", "James Webb Telescope", 6.5), E("Very Large Telescope (ein Spiegel)", "Very Large Telescope (one mirror)", 8.2),
    E("Keck-Teleskop", "Keck Telescope", 10), E("Extremely Large Telescope (im Bau)", "Extremely Large Telescope (under construction)", 39),
    E("Radioteleskop Effelsberg", "Effelsberg radio telescope", 100), E("Arecibo-Radioteleskop (bis 2020)", "Arecibo radio telescope (until 2020)", 305),
    E("Radioteleskop FAST (China)", "FAST radio telescope (China)", 500), E("Fernglas-Objektiv (typisch 50 mm)", "Binocular objective (typical 50 mm)", 0.05),
]
CRAFT = [
    E("Hubschrauber Ingenuity (Mars)", "Ingenuity helicopter (Mars)", 1.8), E("Rover Sojourner", "Sojourner rover", 10.6), E("Sputnik 1", "Sputnik 1", 83.6),
    E("Lander Philae", "Philae lander", 100), E("New Horizons", "New Horizons", 478), E("Sputnik 2 (mit Laika)", "Sputnik 2 (with Laika)", 508),
    E("Voyager 1", "Voyager 1", 825), E("Rover Curiosity", "Curiosity rover", 899), E("Rosetta (beim Start)", "Rosetta (at launch)", 3000),
    E("Cassini-Huygens (beim Start)", "Cassini–Huygens (at launch)", 5712), E("James-Webb-Teleskop", "James Webb Telescope", 6161),
    E("Sojus-Raumschiff (ca.)", "Soyuz spacecraft (approx.)", 7100), E("Hubble", "Hubble", 11110), E("Apollo-Mondlandefähre (ca.)", "Apollo lunar module (approx.)", 15100),
    E("Raumstation ISS (ca.)", "ISS (approx.)", 420000), E("Rover Perseverance", "Perseverance rover", 1025),
]
ASTEROIDS = [
    E("Tunguska-Objekt (geschätzt)", "Tunguska object (estimated)", 0.05), E("Itokawa", "Itokawa", 0.33), E("Bennu", "Bennu", 0.49), E("Ryugu", "Ryugu", 0.9),
    E("Chicxulub-Asteroid (geschätzt)", "Chicxulub asteroid (estimated)", 10), E("Gaspra", "Gaspra", 12), E("Eros", "Eros", 16.8), E("Ida", "Ida", 31),
    E("Mathilde", "Mathilde", 53), E("Lutetia", "Lutetia", 100), E("Psyche", "Psyche", 220), E("Hygiea", "Hygiea", 434), E("Vesta", "Vesta", 525),
    E("Ceres", "Ceres", 940), E("Apophis", "Apophis", 0.37), E("Phobos (zum Vergleich)", "Phobos (for comparison)", 22),
]
DISCOVERY = [
    E("Galileische Jupitermonde", "Galilean moons of Jupiter", 1610), E("Saturnmond Titan", "Saturn's moon Titan", 1655), E("Saturnmond Iapetus", "Saturn's moon Iapetus", 1671),
    E("Uranus", "Uranus", 1781), E("Uranusmonde Titania und Oberon", "Uranus' moons Titania and Oberon", 1787), E("Saturnmond Enceladus", "Saturn's moon Enceladus", 1789),
    E("Ceres", "Ceres", 1801), E("Vesta", "Vesta", 1807), E("Neptun", "Neptune", 1846), E("Saturnmond Hyperion", "Saturn's moon Hyperion", 1848),
    E("Marsmonde Phobos und Deimos", "Martian moons Phobos and Deimos", 1877), E("Pluto", "Pluto", 1930), E("Uranusmond Miranda", "Uranus' moon Miranda", 1948),
    E("Plutomond Charon", "Pluto's moon Charon", 1978), E("Sedna", "Sedna", 2003), E("Eris", "Eris", 2005), E("Erster Exoplanet um einen sonnenähnlichen Stern", "First exoplanet around a Sun-like star", 1995),
]


def build(b, f):
    ids = Ids("spa")
    C = "SPACE"
    series(b, f, ids, "diam", C, L("Wie groß ist der Durchmesser des Himmelskörpers?", "How large is the diameter of the celestial body?"), SMALL_BIG, "asc", L("km"), DIAMETER, S_NASA, (1, 2, 2))
    series(b, f, ids, "sun", C, L("Wie weit ist es von der Sonne entfernt?", "How far is it from the Sun?"), NEAR_FAR, "asc", L("Mio. km", "million km"), SUN_DIST, S_NASA, (1, 2))
    series(b, f, ids, "orbit", C, L("Wie lange dauert ein Umlauf?", "How long does one orbit take?"), SHORT_LONG, "asc", L("Tage", "days"), ORBIT, S_MOONS, (2, 2, 3))
    series(b, f, ids, "day", C, L("Wie lange dauert eine Umdrehung um die eigene Achse?", "How long does one rotation take?"), SHORT_LONG, "asc", L("Stunden", "hours"), DAY, S_NASA, (2, 3))
    series(b, f, ids, "temp", C, L("Wie warm ist es dort?", "How warm is it there?"), COLD_HOT, "asc", L("°C"), TEMP, S_NASA, (1, 2))
    series(b, f, ids, "miss", C, L("In welchem Jahr geschah es?", "In which year did it happen?"), EARLY_LATE, "asc", YEAR, MISSIONS, S_MISS, (1, 2, 3), years=True)
    series(b, f, ids, "stars", C, L("Wie weit ist es von uns entfernt?", "How far away from us is it?"), NEAR_FAR, "asc", L("Lichtjahre", "light years"), STARS, S_STARS, (2, 3, 3))
    series(b, f, ids, "mass", C, L("Wie viel Masse hat es im Vergleich zur Erde?", "How much mass does it have compared with Earth?"), LIGHT_HEAVY, "asc",
           L("Erdmassen", "Earth masses"), MASS, S_NASA, (2, 3))
    series(b, f, ids, "flight", C, L("Wie lange dauerte der Raumflug?", "How long did the spaceflight last?"), SHORT_LONG, "asc", L("Tage", "days"), SPACEFLIGHT, S_ASTRO, (2, 3))
    series(b, f, ids, "escape", C, L("Wie hoch ist die Fluchtgeschwindigkeit?", "How high is the escape velocity?"), LOW_HIGH, "asc", L("km/s"), ESCAPE, S_NASA, (2, 3))
    series(b, f, ids, "tel", C, L("Wie groß ist der Spiegel bzw. die Schüssel des Teleskops?", "How large is the telescope's mirror or dish?"), SMALL_BIG, "asc", L("m"), TELESCOPE, S_TEL, (1, 2, 3))
    series(b, f, ids, "craft", C, L("Wie schwer war bzw. ist das Raumfahrzeug?", "How heavy was or is the spacecraft?"), LIGHT_HEAVY, "asc", L("kg"), CRAFT, S_CRAFT, (1, 2, 3))
    series(b, f, ids, "ast", C, L("Wie groß ist der Durchmesser des Asteroiden?", "How large is the asteroid's diameter?"), SMALL_BIG, "asc", L("km"), ASTEROIDS, S_NASA, (2, 3, 3))
    series(b, f, ids, "disc", C, L("In welchem Jahr wurde es entdeckt?", "In which year was it discovered?"), EARLY_LATE, "asc", YEAR, DISCOVERY, S_DISC, (2, 3, 3), years=True)
