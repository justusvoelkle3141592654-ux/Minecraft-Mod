from qdata.common import *

S_ADW = src("Animal Diversity Web – Species accounts (Körpermaße, Fortpflanzung)", "University of Michigan, Museum of Zoology", 2024, "https://animaldiversity.org/")
S_SPEED = src("Fastest animals – Übersicht der Spitzengeschwindigkeiten", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/list/the-fastest-animals-on-earth")
S_GUINNESS = src("Guinness World Records – Oldest animals (Rekordalter)", "Guinness World Records", 2024, "https://www.guinnessworldrecords.com/")
S_SLEEP = src("Siegel, J. M.: Clues to the functions of mammalian sleep (Nature 437, Schlafzeiten von Säugetieren)", "Nature Publishing Group", 2005,
              "https://www.nature.com/articles/nature04285")
S_IUCN = src("The IUCN Red List of Threatened Species", "International Union for Conservation of Nature (IUCN)", 2024, "https://www.iucnredlist.org/")
S_SPECIES = src("Catalogue of Life – Artenzahlen", "Catalogue of Life (Species 2000 & ITIS)", 2024, "https://www.catalogueoflife.org/")
S_VET = src("Physiologische Normwerte bei Tieren (Herzfrequenz)", "Merck Veterinary Manual / MSD", 2024, "https://www.msdvetmanual.com/")

AVG = ("ausgewachsen, Durchschnitt", "adult, average")
A = lambda de, en, w, g: {"de": de, "en": en, "w": w, "g": g}
ANIMALS = [
    A("Blauwal", "Blue whale", 100000, "sea"), A("Pottwal", "Sperm whale", 40000, "sea"), A("Walhai", "Whale shark", 15000, "sea"),
    A("Schwertwal (Orca)", "Orca", 5000, "sea"), A("See-Elefant (Männchen)", "Elephant seal (male)", 3000, "sea"), A("Walross", "Walrus", 1200, "sea"),
    A("Weißer Hai", "Great white shark", 900, "sea"), A("Großer Tümmler", "Bottlenose dolphin", 200, "sea"), A("Seehund", "Harbour seal", 100, "sea"),
    A("Roter Thun", "Atlantic bluefin tuna", 250, "sea"), A("Kaiserpinguin", "Emperor penguin", 30, "bird"), A("Mondfisch", "Ocean sunfish", 1000, "sea"),
    A("Afrikanischer Elefant", "African elephant", 6000, "land"), A("Asiatischer Elefant", "Asian elephant", 4000, "land"),
    A("Breitmaulnashorn", "White rhinoceros", 2300, "land"), A("Flusspferd", "Hippopotamus", 1500, "land"), A("Giraffe", "Giraffe", 1000, "land"),
    A("Kaffernbüffel", "African buffalo", 600, "land"), A("Elch", "Moose", 450, "land"), A("Eisbär", "Polar bear", 450, "land"),
    A("Braunbär", "Brown bear", 300, "land"), A("Tiger", "Tiger", 220, "land"), A("Löwe", "Lion", 190, "land"), A("Gorilla (Männchen)", "Gorilla (male)", 160, "land"),
    A("Rothirsch", "Red deer", 160, "land"), A("Großer Panda", "Giant panda", 100, "land"), A("Wildschwein", "Wild boar", 80, "land"),
    A("Rotes Riesenkänguru", "Red kangaroo", 70, "land"), A("Schimpanse", "Chimpanzee", 50, "land"), A("Gepard", "Cheetah", 50, "land"),
    A("Wolf", "Wolf", 40, "land"), A("Reh", "Roe deer", 20, "land"), A("Biber", "Beaver", 20, "land"), A("Dachs", "Badger", 12, "land"),
    A("Koala", "Koala", 10, "land"), A("Rotfuchs", "Red fox", 7, "land"), A("Igel", "Hedgehog", 1, "land"), A("Eichhörnchen", "Red squirrel", 0.3, "land"),
    A("Hausmaus", "House mouse", 0.02, "land"), A("Etruskerspitzmaus", "Etruscan shrew", 0.002, "land"),
    A("Pferd", "Horse", 500, "farm"), A("Milchkuh", "Dairy cow", 650, "farm"), A("Hausschwein (Mastschwein)", "Domestic pig (fattened)", 120, "farm"),
    A("Schaf", "Sheep", 70, "farm"), A("Hausziege", "Domestic goat", 50, "farm"), A("Gans", "Goose", 5, "farm"), A("Haushuhn", "Chicken", 2.5, "farm"),
    A("Esel", "Donkey", 250, "farm"), A("Kaninchen", "Rabbit", 2, "farm"), A("Hauskatze", "House cat", 4, "farm"), A("Labrador", "Labrador", 30, "farm"),
    A("Goldhamster", "Golden hamster", 0.13, "farm"), A("Wellensittich", "Budgerigar", 0.035, "farm"),
    A("Strauß", "Ostrich", 120, "bird"), A("Emu", "Emu", 40, "bird"), A("Andenkondor", "Andean condor", 12, "bird"), A("Höckerschwan", "Mute swan", 10.5, "bird"),
    A("Weißkopfseeadler", "Bald eagle", 5, "bird"), A("Uhu", "Eagle owl", 2.5, "bird"), A("Stadttaube", "Feral pigeon", 0.35, "bird"),
    A("Amsel", "Blackbird", 0.1, "bird"), A("Haussperling", "House sparrow", 0.03, "bird"), A("Blaumeise", "Blue tit", 0.011, "bird"),
    A("Rubinkehlkolibri", "Ruby-throated hummingbird", 0.003, "bird"), A("Weißstorch", "White stork", 3.5, "bird"),
    A("Leistenkrokodil", "Saltwater crocodile", 500, "reptile"), A("Galápagos-Riesenschildkröte", "Galápagos giant tortoise", 250, "reptile"),
    A("Komodowaran", "Komodo dragon", 70, "reptile"), A("Grüner Leguan", "Green iguana", 4, "reptile"), A("Honigbiene", "Honey bee", 0.0001, "insect"),
]
SPEED = [
    E("Wanderfalke (Sturzflug)", "Peregrine falcon (dive)", 320), E("Gepard", "Cheetah", 110), E("Gabelbock", "Pronghorn", 88),
    E("Löwe (Sprint)", "Lion (sprint)", 80), E("Strauß", "Ostrich", 70), E("Grizzlybär", "Grizzly bear", 55), E("Hauskatze", "House cat", 48),
    E("Afrikanischer Elefant", "African elephant", 40), E("Großer Tümmler", "Bottlenose dolphin", 35), E("Usain Bolt (Spitzentempo)", "Usain Bolt (top speed)", 44.7),
    E("Hausmaus", "House mouse", 13), E("Mensch (gehend)", "Human (walking)", 5), E("Riesenschildkröte", "Giant tortoise", 0.3),
    E("Weinbergschnecke", "Roman snail", 0.005), E("Rennpferd (Galopp)", "Racehorse (gallop)", 65), E("Libelle (ca.)", "Dragonfly (approx.)", 50),
    E("Haushuhn", "Chicken", 14), E("Faultier (am Boden)", "Sloth (on the ground)", 0.24),
]
GESTATION = [
    E("Afrikanischer Elefant", "African elephant", 645), E("Breitmaulnashorn", "White rhinoceros", 490), E("Giraffe", "Giraffe", 450),
    E("Pferd", "Horse", 340), E("Mensch", "Human", 280), E("Schaf", "Sheep", 150), E("Hausschwein", "Domestic pig", 114), E("Tiger", "Tiger", 105),
    E("Hund", "Dog", 63), E("Kaninchen", "Rabbit", 31), E("Hausmaus", "House mouse", 20), E("Goldhamster", "Golden hamster", 16),
    E("Nordopossum", "Virginia opossum", 13), E("Gorilla", "Gorilla", 257), E("Eisbär (inkl. Keimruhe)", "Polar bear (incl. delayed implantation)", 240),
    E("Wolf", "Wolf", 63.5, ), E("Löwe", "Lion", 110),
]
RECORD_AGE = [
    E("Islandmuschel „Ming“", "Ocean quahog \"Ming\"", 507), E("Grönlandwal", "Bowhead whale", 211, ("Schätzung", "estimate")),
    E("Seychellen-Riesenschildkröte „Jonathan“ (ca.)", "Seychelles giant tortoise \"Jonathan\" (approx.)", 190), E("Mensch (Jeanne Calment)", "Human (Jeanne Calment)", 122),
    E("Asiatischer Elefant „Lin Wang“", "Asian elephant \"Lin Wang\"", 86), E("Kakadu „Cookie“", "Cockatoo \"Cookie\"", 83),
    E("Pferd „Old Billy“", "Horse \"Old Billy\"", 62), E("Goldfisch „Tish“", "Goldfish \"Tish\"", 43), E("Hauskatze „Creme Puff“", "House cat \"Creme Puff\"", 38),
    E("Hund „Bluey“", "Dog \"Bluey\"", 29), E("Hausmaus (Labor-Rekord)", "House mouse (lab record)", 4), E("Kaninchen „Flopsy“", "Rabbit \"Flopsy\"", 18.8),
]
LENGTH = [
    E("Blauwal", "Blue whale", 25), E("Pottwal (Männchen)", "Sperm whale (male)", 16), E("Walhai", "Whale shark", 10), E("Schwertwal (Orca)", "Orca", 7.5),
    E("Netzpython", "Reticulated python", 6), E("Leistenkrokodil (Männchen)", "Saltwater crocodile (male)", 5), E("Weißer Hai", "Great white shark", 4.5),
    E("Großer Tümmler", "Bottlenose dolphin", 3), E("Eisbär", "Polar bear", 2.4), E("Kaiserpinguin (Größe)", "Emperor penguin (height)", 1.15),
    E("Hauskatze (ohne Schwanz)", "House cat (without tail)", 0.46), E("Hausmaus (ohne Schwanz)", "House mouse (without tail)", 0.08),
    E("Honigbiene", "Honey bee", 0.013), E("Riesenkalmar (mit Fangarmen)", "Giant squid (incl. tentacles)", 12.5, ("Größenordnung", "order of magnitude")),
]
EGGS = [
    E("Strauß", "Ostrich", 1400), E("Emu", "Emu", 600), E("Kiwi", "Kiwi", 450), E("Gans", "Goose", 160), E("Truthahn", "Turkey", 80),
    E("Haushuhn", "Chicken", 58), E("Stadttaube", "Pigeon", 17), E("Wachtel", "Quail", 10), E("Amsel", "Blackbird", 7), E("Kolibri", "Hummingbird", 0.5),
    E("Kaiserpinguin", "Emperor penguin", 460), E("Ente", "Duck", 70),
]
SLEEP = [
    E("Kleine Braune Fledermaus", "Little brown bat", 19.9), E("Riesengürteltier", "Giant armadillo", 18.1), E("Nordopossum", "Virginia opossum", 18.0),
    E("Tiger", "Tiger", 15.8), E("Eichhörnchen", "Squirrel", 14.9), E("Löwe", "Lion", 13.5), E("Hauskatze", "House cat", 12.1),
    E("Hund", "Dog", 10.1), E("Mensch (Erwachsener)", "Human (adult)", 8.0), E("Kuh", "Cow", 4.0), E("Asiatischer Elefant", "Asian elephant", 3.5),
    E("Pferd", "Horse", 2.9), E("Giraffe", "Giraffe", 1.9), E("Kaninchen", "Rabbit", 8.4), E("Schwein", "Pig", 7.8), E("Jaguar", "Jaguar", 10.8),
]
HEART = [
    E("Blauwal", "Blue whale", 8), E("Afrikanischer Elefant", "African elephant", 30), E("Pferd", "Horse", 38), E("Mensch", "Human", 70),
    E("Hund (mittelgroß)", "Dog (medium-sized)", 100), E("Hauskatze", "House cat", 150), E("Kaninchen", "Rabbit", 200), E("Haushuhn", "Chicken", 300),
    E("Hausmaus", "House mouse", 600), E("Kolibri", "Hummingbird", 1200), E("Giraffe", "Giraffe", 65),
]
BRAIN = [
    E("Pottwal", "Sperm whale", 7800), E("Afrikanischer Elefant", "African elephant", 4800), E("Großer Tümmler", "Bottlenose dolphin", 1600),
    E("Mensch", "Human", 1350), E("Pferd", "Horse", 530), E("Löwe", "Lion", 240), E("Hund (mittelgroß)", "Dog (medium-sized)", 72),
    E("Hauskatze", "House cat", 30), E("Kaninchen", "Rabbit", 10), E("Ratte", "Rat", 2), E("Hausmaus", "House mouse", 0.4), E("Schimpanse", "Chimpanzee", 390),
]
WINGSPAN = [
    E("Wanderalbatros", "Wandering albatross", 3.4), E("Andenkondor", "Andean condor", 3.1), E("Steinadler", "Golden eagle", 2.1),
    E("Uhu", "Eagle owl", 1.7), E("Mäusebussard", "Common buzzard", 1.2), E("Wanderfalke", "Peregrine falcon", 1.0), E("Stadttaube", "Pigeon", 0.65),
    E("Amsel", "Blackbird", 0.37), E("Haussperling", "House sparrow", 0.23), E("Rubinkehlkolibri", "Ruby-throated hummingbird", 0.1),
    E("Höckerschwan", "Mute swan", 2.3, ), E("Flughund (Kalong)", "Large flying fox", 1.5), E("Zwergfledermaus", "Common pipistrelle", 0.21),
]
EXTINCT = [
    E("Wollhaarmammut (letzte, Wrangel-Insel)", "Woolly mammoth (last, Wrangel Island)", -2000, ("ca.", "approx.")),
    E("Auerochse", "Aurochs", 1627), E("Dodo (letzte Sichtung)", "Dodo (last sighting)", 1662), E("Stellersche Seekuh", "Steller's sea cow", 1768),
    E("Riesenalk", "Great auk", 1844), E("Quagga", "Quagga", 1883), E("Wandertaube („Martha“)", "Passenger pigeon (\"Martha\")", 1914),
    E("Beutelwolf", "Thylacine", 1936), E("Pyrenäen-Steinbock", "Pyrenean ibex", 2000), E("Westliches Spitzmaulnashorn (für ausgestorben erklärt)", "Western black rhinoceros (declared extinct)", 2011),
    E("Karolinasittich", "Carolina parakeet", 1918), E("Kaspischer Tiger", "Caspian tiger", 1970, ("letzte gesicherte Nachweise", "last confirmed records")),
]
SPECIES = [
    E("Käfer", "Beetles", 400000), E("Fische", "Fish", 36000), E("Vögel", "Birds", 11000), E("Amphibien", "Amphibians", 8700),
    E("Säugetiere", "Mammals", 6500), E("Haie", "Sharks", 540), E("Pinguine", "Penguins", 18), E("Bären", "Bears", 8), E("Elefanten", "Elephants", 3),
    E("Schmetterlinge", "Butterflies and moths", 160000), E("Ameisen", "Ants", 14000), E("Primaten", "Primates", 500), E("Großkatzen (Gattung Panthera)", "Big cats (genus Panthera)", 5),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"ani-{p}-{n:03d}"

    wq = L("Wie viel wiegt ein ausgewachsenes Tier durchschnittlich?", "How much does an adult animal weigh on average?")
    allw = attr(ANIMALS, "w")
    for k, d in enumerate((1, 1, 1, 1, 2, 2, 2, 3)):
        b.card(f, nid("w"), "ANIMALS", d, wq, LIGHT_HEAVY, "asc", L("kg"), allw, S_ADW, seed=f"w{k}")
    for g, label, diffs in [("land", ("Landsäugetiere", "land mammals"), (1, 2, 2, 3)), ("sea", ("Meerestiere", "sea creatures"), (2, 3)),
                            ("bird", ("Vögel", "birds"), (2, 3)), ("farm", ("Haus- und Nutztiere", "pets and farm animals"), (1, 2))]:
        for k, d in enumerate(diffs):
            b.card(f, nid("w"), "ANIMALS", d, L(f"Wie viel wiegt das Tier ({label[0]})?", f"How much does the animal weigh ({label[1]})?"),
                   LIGHT_HEAVY, "asc", L("kg"), attr(ANIMALS, "w", g=g), S_ADW, seed=f"w{g}{k}")
    for k, d in enumerate((1, 1, 2, 2, 3)):
        b.card(f, nid("speed"), "ANIMALS", d, L("Wie schnell kann das Tier höchstens sein?", "What is the animal's top speed?"), SLOW_FAST, "asc",
               L("km/h"), SPEED, S_SPEED, seed=f"sp{k}")
    for k, d in enumerate((1, 1, 2, 3)):
        b.card(f, nid("gest"), "ANIMALS", d, L("Wie lange dauert die Tragzeit bzw. Schwangerschaft?", "How long is the pregnancy (gestation period)?"),
               SHORT_LONG, "asc", L("Tage", "days"), GESTATION, S_ADW, seed=f"ge{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("age"), "ANIMALS", d, L("Welches Höchstalter wurde nachgewiesen?", "What maximum age has been recorded?"), YOUNG_OLD, "asc",
               L("Jahre", "years"), RECORD_AGE, S_GUINNESS, seed=f"ag{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("len"), "ANIMALS", d, L("Wie lang wird das Tier (Körperlänge)?", "How long does the animal grow (body length)?"), SHORT_LONG, "asc",
               L("m"), LENGTH, S_ADW, seed=f"len{k}")
    for k, d in enumerate((1, 2)):
        b.card(f, nid("egg"), "ANIMALS", d, L("Wie schwer ist ein Ei des Vogels?", "How heavy is one of the bird's eggs?"), LIGHT_HEAVY, "asc", L("g"), EGGS, S_ADW, seed=f"egg{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("sleep"), "ANIMALS", d, L("Wie viele Stunden schläft das Tier pro Tag?", "How many hours a day does the animal sleep?"), FEW_MANY, "asc",
               L("Stunden", "hours"), SLEEP, S_SLEEP, seed=f"sl{k}")
    b.card(f, nid("heart"), "ANIMALS", 3, L("Wie oft schlägt das Herz in Ruhe pro Minute?", "How many times per minute does the heart beat at rest?"),
           SLOW_FAST, "asc", L("Schläge/min", "beats/min"), HEART, S_VET)
    b.card(f, nid("brain"), "ANIMALS", 3, L("Wie schwer ist das Gehirn?", "How heavy is the brain?"), LIGHT_HEAVY, "asc", L("g"), BRAIN, S_ADW)
    for k, d in enumerate((2, 3)):
        b.card(f, nid("wing"), "ANIMALS", d, L("Wie groß ist die Flügelspannweite?", "How large is the wingspan?"), SMALL_BIG, "asc", L("m"), WINGSPAN, S_ADW, seed=f"wing{k}")
    b.card(f, nid("ext"), "ANIMALS", 3, L("Wann starb die Tierart aus?", "When did the species become extinct?"), EARLY_LATE, "asc", YEAR, EXTINCT, S_IUCN, years=True)
    b.card(f, nid("species"), "ANIMALS", 2, L("Wie viele Arten sind ungefähr bekannt?", "Roughly how many species are known?"), FEW_MANY, "asc",
           L("Arten", "species"), SPECIES, S_SPECIES)
