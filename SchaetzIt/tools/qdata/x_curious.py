"""Additional curiosities (V3)."""
from qdata.common import *

S_HIST = src("Dauer historischer Ereignisse (Beginn und Ende laut Nachschlagewerken)", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/")
S_LIGHT = src("Entfernungen im Sonnensystem und darüber hinaus; Lichtgeschwindigkeit 299 792 km/s", "NASA / ESA", 2024, "https://science.nasa.gov/solar-system/")


def build(b, f):
    ids = Ids("cur-x")
    durations = [
        E("Anglo-Sansibarischer Krieg (kürzester Krieg)", "Anglo-Zanzibar War (shortest war)", 0.03), E("Kürzestes Pontifikat (Urban VII.)", "Shortest pontificate (Urban VII)", 13),
        E("Kolumbus' erste Überfahrt (Palos–Bahamas)", "Columbus' first crossing (Palos–Bahamas)", 70), E("Napoleons Herrschaft der Hundert Tage", "Napoleon's Hundred Days", 111),
        E("Berliner Luftbrücke (Blockade)", "Berlin Blockade", 322), E("Belagerung von Leningrad", "Siege of Leningrad", 872),
        E("Magellans Weltumsegelung (bis zur Rückkehr)", "Magellan's circumnavigation (until return)", 1080), E("Erster Weltkrieg", "First World War", 1567),
        E("Zweiter Weltkrieg (in Europa)", "Second World War (in Europe)", 2075), E("Dreißigjähriger Krieg", "Thirty Years' War", 10950),
        E("Hundertjähriger Krieg", "Hundred Years' War", 42370), E("„In 80 Tagen um die Welt“ (Roman)", "\"Around the World in 80 Days\" (novel)", 80),
    ]
    series(b, f, ids, "dur", "CURIOUS", L("Wie viele Tage dauerte es?", "How many days did it last?"), SHORT_LONG, "asc", L("Tage", "days"), durations, S_HIST, (2, 3))
    light = [
        E("Raumstation ISS (senkrecht über uns)", "ISS (directly overhead)", 0.0014), E("Geostationärer Satellit", "Geostationary satellite", 0.12),
        E("Mond", "Moon", 1.28), E("Sonne", "Sun", 499), E("Mars (mittlere Entfernung, ca.)", "Mars (mean distance, approx.)", 760),
        E("Jupiter (ca.)", "Jupiter (approx.)", 2600), E("Neptun (ca.)", "Neptune (approx.)", 14900), E("Pluto (ca.)", "Pluto (approx.)", 19700),
        E("Voyager 1 (2024, ca.)", "Voyager 1 (2024, approx.)", 81000), E("Proxima Centauri", "Proxima Centauri", 133800000),
        E("Zentrum der Milchstraße (ca.)", "Centre of the Milky Way (approx.)", 820000000000), E("Andromedagalaxie (ca.)", "Andromeda Galaxy (approx.)", 79000000000000),
    ]
    series(b, f, ids, "light", "CURIOUS", L("Wie lange braucht das Licht von dort zu uns?", "How long does light take from there to us?"), SHORT_LONG, "asc",
           L("Sekunden", "seconds"), light, S_LIGHT, (2, 3))
