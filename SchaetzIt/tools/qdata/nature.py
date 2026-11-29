from qdata.common import *

S_TEMP = src("Wetter- und Klimaextreme / Temperaturangaben", "World Meteorological Organization (WMO) – Weather and Climate Extremes Archive", 2024, "https://wmo.asu.edu/")
S_FALLS = src("World Waterfall Database", "World Waterfall Database", 2024, "https://www.worldwaterfalldatabase.com/")
S_VOLC = src("Global Volcanism Program – Volcanoes of the World", "Smithsonian Institution", 2024, "https://volcano.si.edu/")
S_OCEAN = src("Ocean facts (Fläche und Tiefe der Ozeane und Meere)", "NOAA – National Ocean Service", 2024, "https://oceanservice.noaa.gov/facts/")
S_DESERT = src("Desert – größte Wüsten der Erde", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/science/desert")
S_RAIN = src("Klimadaten (Jahresniederschlag)", "Deutscher Wetterdienst (DWD) / WMO Climate Normals", 2024, "https://www.dwd.de/")
S_SEED = src("Seed Information Database (Samengewichte)", "Royal Botanic Gardens, Kew", 2024, "https://ser-sid.org/")
S_GEO = src("International Chronostratigraphic Chart", "International Commission on Stratigraphy (ICS)", 2023, "https://stratigraphy.org/chart")
S_FLOW = src("Global Runoff Data Centre – Abflussdaten großer Flüsse", "Bundesanstalt für Gewässerkunde (GRDC)", 2024, "https://grdc.bafg.de/")
S_LAKEDEPTH = src("World Lake Database", "International Lake Environment Committee Foundation (ILEC)", 2024, "https://wldb.ilec.or.jp/")
S_EARTH = src("Aufbau der Erde (Schalenbau)", "Deutsches GeoForschungsZentrum (GFZ)", 2024, "https://www.gfz-potsdam.de/")
S_PARKS = src("Protected Planet – World Database on Protected Areas", "UNEP-WCMC / IUCN", 2024, "https://www.protectedplanet.net/")
S_WATER = src("The Water Cycle – Where is Earth's water?", "U.S. Geological Survey (USGS)", 2024, "https://www.usgs.gov/special-topics/water-science-school")

TEMPS = [
    E("Kern der Sonne", "Core of the Sun", 15000000), E("Blitzkanal", "Lightning channel", 30000, ("ca.", "approx.")),
    E("Oberfläche der Sonne", "Surface of the Sun", 5500), E("Kerzenflamme (heißeste Stelle, ca.)", "Candle flame (hottest part, approx.)", 1400),
    E("Flüssige Lava (ca.)", "Liquid lava (approx.)", 1100), E("Siedendes Wasser (Meereshöhe)", "Boiling water (sea level)", 100),
    E("Hitzerekord der Erde (Death Valley)", "Earth's heat record (Death Valley)", 56.7), E("Menschliche Körpertemperatur", "Human body temperature", 37),
    E("Gefrierendes Wasser", "Freezing water", 0), E("Trockeneis (Sublimation)", "Dry ice (sublimation)", -78.5),
    E("Kälterekord der Erde (Wostok)", "Earth's cold record (Vostok)", -89.2), E("Flüssiger Stickstoff (Siedepunkt)", "Liquid nitrogen (boiling point)", -196),
    E("Absoluter Nullpunkt", "Absolute zero", -273.15), E("Hitzerekord in Deutschland (2019)", "Germany's heat record (2019)", 41.2),
    E("Erdkern (ca.)", "Earth's core (approx.)", 5200), E("Mittlere Temperatur der Erdoberfläche", "Mean temperature of Earth's surface", 15),
]
FALLS = [
    E("Salto Ángel (Venezuela)", "Angel Falls (Venezuela)", 979), E("Tres Hermanas (Peru)", "Tres Hermanas (Peru)", 914), E("Vinnufossen (Norwegen)", "Vinnufossen (Norway)", 860),
    E("Gocta (Peru)", "Gocta (Peru)", 771), E("Yosemite Falls (USA)", "Yosemite Falls (USA)", 739), E("Seerenbachfälle (Schweiz)", "Seerenbach Falls (Switzerland)", 585),
    E("Röthbachfall (Deutschland)", "Röthbach Falls (Germany)", 470), E("Krimmler Wasserfälle (Österreich)", "Krimml Falls (Austria)", 380),
    E("Staubbachfall (Schweiz)", "Staubbach Falls (Switzerland)", 297), E("Kaieteur-Fall (Guyana)", "Kaieteur Falls (Guyana)", 226),
    E("Triberger Wasserfälle (Deutschland)", "Triberg Falls (Germany)", 163), E("Victoriafälle", "Victoria Falls", 108),
    E("Todtnauer Wasserfall (Deutschland)", "Todtnau Falls (Germany)", 97), E("Iguaçu-Fälle", "Iguazu Falls", 82),
    E("Niagarafälle (Horseshoe Falls)", "Niagara Falls (Horseshoe Falls)", 51), E("Dettifoss (Island)", "Dettifoss (Iceland)", 44),
    E("Gullfoss (Island)", "Gullfoss (Iceland)", 32), E("Rheinfall (Schweiz)", "Rhine Falls (Switzerland)", 23), E("Reichenbachfall (Schweiz)", "Reichenbach Falls (Switzerland)", 110),
]
VOLCANOES = [
    E("Ojos del Salado", "Ojos del Salado", 6893), E("Chimborazo", "Chimborazo", 6263), E("Kilimandscharo", "Kilimanjaro", 5895),
    E("Elbrus", "Elbrus", 5642), E("Popocatépetl", "Popocatépetl", 5426), E("Mount Rainier", "Mount Rainier", 4392), E("Mauna Kea", "Mauna Kea", 4207),
    E("Fuji", "Mount Fuji", 3776), E("Ätna", "Mount Etna", 3357), E("Mount St. Helens", "Mount St. Helens", 2549), E("Eyjafjallajökull", "Eyjafjallajökull", 1651),
    E("Hekla", "Hekla", 1491), E("Vesuv", "Mount Vesuvius", 1281), E("Stromboli", "Stromboli", 924), E("Vogelsberg (Taufstein)", "Vogelsberg (Taufstein)", 773),
    E("Llullaillaco", "Llullaillaco", 6739), E("Teide", "Teide", 3715), E("Kilauea", "Kīlauea", 1247),
]
OCEAN_AREA = [
    E("Pazifischer Ozean", "Pacific Ocean", 165000000), E("Atlantischer Ozean", "Atlantic Ocean", 106000000), E("Indischer Ozean", "Indian Ocean", 70500000),
    E("Südlicher Ozean", "Southern Ocean", 21960000), E("Arktischer Ozean", "Arctic Ocean", 14060000), E("Mittelmeer", "Mediterranean Sea", 2500000),
    E("Karibisches Meer", "Caribbean Sea", 2750000), E("Nordsee", "North Sea", 575000), E("Schwarzes Meer", "Black Sea", 436000),
    E("Ostsee", "Baltic Sea", 377000), E("Rotes Meer", "Red Sea", 438000), E("Adriatisches Meer", "Adriatic Sea", 138000),
    E("Kaspisches Meer", "Caspian Sea", 371000), E("Japanisches Meer", "Sea of Japan", 978000), E("Beringmeer", "Bering Sea", 2000000),
]
SEA_DEPTH = [
    E("Pazifik (Marianengraben)", "Pacific (Mariana Trench)", 10935), E("Atlantik (Puerto-Rico-Graben)", "Atlantic (Puerto Rico Trench)", 8376),
    E("Indischer Ozean (Sundagraben)", "Indian Ocean (Sunda Trench)", 7290), E("Arktischer Ozean", "Arctic Ocean", 5527),
    E("Rotes Meer", "Red Sea", 3040), E("Schwarzes Meer", "Black Sea", 2212), E("Kaspisches Meer", "Caspian Sea", 1025),
    E("Nordsee (Norwegische Rinne)", "North Sea (Norwegian Trench)", 725), E("Ostsee (Landsorttief)", "Baltic Sea (Landsort Deep)", 459),
    E("Mittelmeer (Calypsotief)", "Mediterranean (Calypso Deep)", 5267), E("Adriatisches Meer", "Adriatic Sea", 1233), E("Bodensee", "Lake Constance", 251),
    E("Karibisches Meer (Caymangraben)", "Caribbean Sea (Cayman Trench)", 7686),
]
DESERTS = [
    E("Antarktis (Kältewüste)", "Antarctica (cold desert)", 14000000), E("Sahara", "Sahara", 9200000), E("Arabische Wüste", "Arabian Desert", 2330000),
    E("Gobi", "Gobi", 1300000), E("Kalahari", "Kalahari", 900000), E("Patagonische Wüste", "Patagonian Desert", 670000),
    E("Great Victoria Desert", "Great Victoria Desert", 348000), E("Thar", "Thar Desert", 200000), E("Mojave", "Mojave Desert", 124000),
    E("Atacama", "Atacama Desert", 105000), E("Namib", "Namib Desert", 81000), E("Lüneburger Heide (Naturpark, keine Wüste)", "Lüneburg Heath nature park (not a desert)", 1130),
    E("Syrische Wüste", "Syrian Desert", 520000), E("Taklamakan", "Taklamakan", 337000),
]
RAIN = [
    E("Mawsynram (Indien)", "Mawsynram (India)", 11870), E("Singapur", "Singapore", 2340), E("Mumbai", "Mumbai", 2200), E("Tokio", "Tokyo", 1530),
    E("München", "Munich", 940), E("Hamburg", "Hamburg", 770), E("Berlin", "Berlin", 570), E("Madrid", "Madrid", 420), E("Kairo", "Cairo", 25),
    E("Death Valley", "Death Valley", 60), E("Arica (Atacama)", "Arica (Atacama)", 0.8), E("Bergen (Norwegen)", "Bergen (Norway)", 2500),
    E("Las Vegas", "Las Vegas", 110), E("Rom", "Rome", 830),
]
SEEDS = [
    E("Seychellennuss (Coco de Mer)", "Coco de mer", 18000, ("bis über 20 kg möglich", "can exceed 20 kg")), E("Kokosnuss (ganze Frucht)", "Coconut (whole fruit)", 1400),
    E("Avocadokern", "Avocado pit", 30), E("Rosskastanie", "Horse chestnut", 15), E("Eichel", "Acorn", 4), E("Kirschkern", "Cherry stone", 0.3),
    E("Sonnenblumenkern", "Sunflower seed", 0.06), E("Senfkorn", "Mustard seed", 0.002), E("Orchideensamen", "Orchid seed", 0.000001),
    E("Walnuss (mit Schale)", "Walnut (in shell)", 11), E("Bohne (getrocknet)", "Bean (dried)", 0.5), E("Mohnsamen", "Poppy seed", 0.0005),
]
GEO_TIME = [
    E("Urknall", "Big Bang", 13800), E("Entstehung der Erde", "Formation of the Earth", 4540), E("Älteste Lebensspuren", "Oldest traces of life", 3700),
    E("Große Sauerstoffkatastrophe", "Great Oxygenation Event", 2400), E("Kambrische Explosion", "Cambrian explosion", 538),
    E("Erste Landpflanzen", "First land plants", 470), E("Erste Dinosaurier", "First dinosaurs", 233), E("Aussterben der Dinosaurier", "Extinction of the dinosaurs", 66),
    E("Beginn der Auffaltung des Himalaya (ca.)", "Himalayas begin to rise (approx.)", 50), E("Erste Vertreter der Gattung Homo", "First members of the genus Homo", 2.8),
    E("Erste Homo sapiens", "First Homo sapiens", 0.3), E("Ende der letzten Eiszeit", "End of the last ice age", 0.0117),
    E("Pangäa zerbricht (Beginn)", "Pangaea begins to break up", 200), E("Erste Säugetiere", "First mammals", 225),
]
FLOW = [
    E("Amazonas", "Amazon", 209000), E("Kongo", "Congo", 41000), E("Jangtse", "Yangtze", 30000), E("Jenissei", "Yenisei", 19600),
    E("Mississippi", "Mississippi", 16800), E("Donau", "Danube", 6500), E("Rhein", "Rhine", 2300), E("Elbe", "Elbe", 860), E("Weser", "Weser", 330),
    E("Themse", "Thames", 65), E("Wolga", "Volga", 8000), E("Nil", "Nile", 2800), E("Main", "Main", 200), E("Spree", "Spree", 36),
]
LAKE_DEPTH = [
    E("Baikalsee", "Lake Baikal", 1642), E("Tanganjikasee", "Lake Tanganyika", 1470), E("Kaspisches Meer", "Caspian Sea", 1025),
    E("Malawisee", "Lake Malawi", 706), E("Comer See", "Lake Como", 410), E("Gardasee", "Lake Garda", 346), E("Genfersee", "Lake Geneva", 310),
    E("Bodensee", "Lake Constance", 251), E("Loch Ness", "Loch Ness", 230), E("Chiemsee", "Chiemsee", 73), E("Müritz", "Müritz", 31),
    E("Titicacasee", "Lake Titicaca", 281), E("Oberer See", "Lake Superior", 406), E("Steinhuder Meer", "Steinhuder Meer", 2.9), E("Königssee", "Königssee", 190),
]
EARTH_DEPTH = [
    E("Tiefstes Bergwerk (Mponeng, Südafrika)", "Deepest mine (Mponeng, South Africa)", 4), E("Ozeanische Erdkruste (Dicke)", "Oceanic crust (thickness)", 7),
    E("Marianengraben (unter dem Meeresspiegel)", "Mariana Trench (below sea level)", 11), E("Kola-Bohrung", "Kola Superdeep Borehole", 12.3),
    E("Kontinentale Erdkruste (mittlere Dicke)", "Continental crust (average thickness)", 35), E("Obergrenze der Asthenosphäre (ca.)", "Top of the asthenosphere (approx.)", 100),
    E("Grenze Erdmantel–Erdkern", "Core–mantle boundary", 2890), E("Grenze zum inneren Erdkern", "Boundary of the inner core", 5150),
    E("Erdmittelpunkt", "Centre of the Earth", 6371), E("Übergangszone im Erdmantel (Beginn)", "Mantle transition zone (start)", 410),
    E("Tiefste Höhle (Werjowkina)", "Deepest cave (Veryovkina)", 2.2),
]
PARKS = [
    E("Nordost-Grönland-Nationalpark", "Northeast Greenland National Park", 972000), E("Krüger-Nationalpark", "Kruger National Park", 19485),
    E("Serengeti-Nationalpark", "Serengeti National Park", 14763), E("Yellowstone-Nationalpark", "Yellowstone National Park", 8991),
    E("Banff-Nationalpark", "Banff National Park", 6641), E("Grand-Canyon-Nationalpark", "Grand Canyon National Park", 4926),
    E("Nationalpark Niedersächsisches Wattenmeer", "Lower Saxony Wadden Sea National Park", 3450), E("Yosemite-Nationalpark", "Yosemite National Park", 3081),
    E("Nationalpark Bayerischer Wald", "Bavarian Forest National Park", 243), E("Nationalpark Sächsische Schweiz", "Saxon Switzerland National Park", 93.5),
    E("Nationalpark Jasmund", "Jasmund National Park", 31), E("Nationalpark Berchtesgaden", "Berchtesgaden National Park", 210),
    E("Nationalpark Eifel", "Eifel National Park", 110),
]
WATER = [
    E("Weltmeere", "World oceans", 1335000000), E("Eis der Antarktis", "Antarctic ice", 26500000), E("Grundwasser", "Groundwater", 23400000),
    E("Eis Grönlands", "Greenland ice", 2900000), E("Kaspisches Meer", "Caspian Sea", 78200), E("Baikalsee", "Lake Baikal", 23615),
    E("Wasserdampf in der Atmosphäre", "Water vapour in the atmosphere", 12900), E("Alle Flüsse zusammen", "All rivers combined", 2120),
    E("Victoriasee", "Lake Victoria", 2760), E("Bodensee", "Lake Constance", 48), E("Genfersee", "Lake Geneva", 89), E("Chiemsee", "Chiemsee", 2.05),
]



def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"nat-{p}-{n:03d}"

    for k, d in enumerate((1, 1, 2, 2, 3)):
        b.card(f, nid("temp"), "NATURE", d, L("Wie heiß bzw. kalt ist es?", "How hot or cold is it?"), COLD_HOT, "asc", L("°C"), TEMPS, S_TEMP, seed=f"t{k}")
    for k, d in enumerate((2, 2, 3, 3)):
        b.card(f, nid("fall"), "NATURE", d, L("Wie hoch ist der Wasserfall (Gesamtfallhöhe)?", "How tall is the waterfall (total height)?"), LOW_HIGH, "asc", L("m"),
               FALLS, S_FALLS, seed=f"fa{k}")
    for k, d in enumerate((1, 1, 2, 3, 3)):
        b.card(f, nid("volc"), "NATURE", d, L("Wie hoch ist der Vulkan über dem Meeresspiegel?", "How high is the volcano above sea level?"), LOW_HIGH, "asc", L("m"),
               VOLCANOES, S_VOLC, seed=f"vo{k}")
    for k, d in enumerate((1, 1, 2, 3)):
        b.card(f, nid("ocean"), "NATURE", d, L("Wie groß ist die Fläche des Meeres?", "How large is the area of the sea?"), SMALL_BIG, "asc", L("km²"),
               OCEAN_AREA, S_OCEAN, seed=f"oc{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("depth"), "NATURE", d, L("Wie tief ist das Gewässer an der tiefsten Stelle?", "How deep is the water at its deepest point?"), SHALLOW_DEEP, "asc",
               L("m"), SEA_DEPTH, S_OCEAN, seed=f"de{k}")
    for k, d in enumerate((1, 1, 2, 3)):
        b.card(f, nid("desert"), "NATURE", d, L("Wie groß ist die Fläche?", "How large is the area?"), SMALL_BIG, "asc", L("km²"), DESERTS, S_DESERT, seed=f"ds{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("rain"), "NATURE", d, L("Wie viel Regen fällt dort im Jahr (Mittel)?", "How much rain falls there per year (average)?"), SMALL_LARGE_NUM, "asc",
               L("mm"), RAIN, S_RAIN, seed=f"ra{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("seed"), "NATURE", d, L("Wie schwer ist der Samen bzw. die Frucht?", "How heavy is the seed or fruit?"), LIGHT_HEAVY, "asc", L("g"),
               SEEDS, S_SEED, seed=f"se{k}")
    for k, d in enumerate((2, 3, 3)):
        b.card(f, nid("geo"), "NATURE", d, L("Vor wie vielen Millionen Jahren geschah es?", "How many million years ago did it happen?"),
               (L("lange her", "long ago"), L("kürzlich", "recently")), "desc", L("Mio. Jahre", "million years"), GEO_TIME, S_GEO, seed=f"gt{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("flow"), "NATURE", d, L("Wie viel Wasser führt der Fluss an der Mündung (Mittel)?", "How much water does the river carry at its mouth (average)?"),
               SMALL_LARGE_NUM, "asc", L("m³/s"), FLOW, S_FLOW, seed=f"fl{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("lake"), "NATURE", d, L("Wie tief ist der See an seiner tiefsten Stelle?", "How deep is the lake at its deepest point?"), SHALLOW_DEEP, "asc",
               L("m"), LAKE_DEPTH, S_LAKEDEPTH, seed=f"lk{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("earth"), "NATURE", d, L("Wie tief unter der Erdoberfläche liegt es?", "How deep below the Earth's surface is it?"), SHALLOW_DEEP, "asc",
               L("km"), EARTH_DEPTH, S_EARTH, seed=f"ea{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("park"), "NATURE", d, L("Wie groß ist das Schutzgebiet?", "How large is the protected area?"), SMALL_BIG, "asc", L("km²"), PARKS, S_PARKS, seed=f"pa{k}")
    b.card(f, nid("water"), "NATURE", 3, L("Wie viel Wasser ist darin gespeichert?", "How much water is stored there?"), SMALL_LARGE_NUM, "asc", L("km³"), WATER, S_WATER)
