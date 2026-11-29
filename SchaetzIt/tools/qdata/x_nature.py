"""Additional nature facts (V3)."""
from qdata.common import *
from qdata import nature as N

S_TREES = src("Bäume – Höchstalter heimischer und bekannter Arten", "Schutzgemeinschaft Deutscher Wald / Rocky Mountain Tree-Ring Research", 2024, "https://www.sdw.de/")
S_NOAA = src("Marine Debris Timeline (Abbauzeiten im Meer)", "NOAA Marine Debris Program / Woods Hole Sea Grant", 2024, "https://marinedebris.noaa.gov/")


def build(b, f):
    N.SEA_DEPTH.extend([
        E("Japanisches Meer", "Sea of Japan", 3742), E("Golf von Mexiko", "Gulf of Mexico", 4384), E("Tasmansee", "Tasman Sea", 5943),
        E("Weißes Meer", "White Sea", 340), E("Persischer Golf (ca.)", "Persian Gulf (approx.)", 90),
    ])
    N.GEO_TIME.extend([
        E("Erste Vögel (Archaeopteryx)", "First birds (Archaeopteryx)", 150), E("Massenaussterben am Ende des Perm", "End-Permian mass extinction", 252),
        E("Erste Blütenpflanzen (ca.)", "First flowering plants (approx.)", 130), E("Erste Reptilien (ca.)", "First reptiles (approx.)", 312),
    ])
    N.PARKS.extend([
        E("Nationalpark Hainich", "Hainich National Park", 75), E("Galápagos-Nationalpark", "Galápagos National Park", 7995),
        E("Great-Barrier-Reef-Meerespark", "Great Barrier Reef Marine Park", 344400), E("Nationalpark Hohe Tauern", "Hohe Tauern National Park", 1856),
        E("Nationalpark Plitvicer Seen", "Plitvice Lakes National Park", 297), E("Nationalpark Kellerwald-Edersee", "Kellerwald-Edersee National Park", 57),
    ])
    N.WATER.extend([
        E("Ladogasee", "Lake Ladoga", 838), E("Tanganjikasee", "Lake Tanganyika", 18900), E("Michigansee", "Lake Michigan", 4918),
    ])
    ids = Ids("nat-x")
    trees = [
        E("Grannenkiefer (älteste bekannte)", "Bristlecone pine (oldest known)", 4850), E("Riesenmammutbaum", "Giant sequoia", 3200),
        E("Eibe", "Yew", 2000), E("Eiche", "Oak", 1000), E("Fichte", "Spruce", 600), E("Ahorn", "Maple", 500), E("Ulme", "Elm", 400),
        E("Rotbuche", "Beech", 300), E("Esche", "Ash", 250), E("Birke", "Birch", 120), E("Apfelbaum (ca.)", "Apple tree (approx.)", 80),
    ]
    series(b, f, ids, "trees", "NATURE", L("Wie alt kann der Baum höchstens werden (ca.)?", "How old can the tree become at most (approx.)?"), YOUNG_OLD, "asc",
           L("Jahre", "years"), trees, S_TREES, (2,))
    decay = [
        E("Papierhandtuch", "Paper towel", 0.05), E("Zeitung", "Newspaper", 0.12), E("Apfelgehäuse", "Apple core", 0.17), E("Milchkarton (beschichtet)", "Waxed milk carton", 0.25),
        E("Wollhandschuh", "Wool glove", 1), E("Sperrholz", "Plywood", 2), E("Lackiertes Holzbrett", "Painted wooden board", 13), E("Plastiktüte", "Plastic bag", 20),
        E("Blechdose", "Tin can", 50), E("Aluminiumdose", "Aluminium can", 200), E("Sixpack-Plastikring", "Six-pack plastic ring", 400),
        E("Einwegwindel", "Disposable nappy", 450), E("Angelschnur", "Fishing line", 600),
    ]
    series(b, f, ids, "decay", "NATURE", L("Wie lange dauert es, bis es sich im Meer zersetzt (ca.)?", "How long does it take to break down in the sea (approx.)?"), SHORT_LONG, "asc",
           L("Jahre", "years"), decay, S_NOAA, (1, 2))
