from qdata.common import *

S_AREA = src("The World Factbook – Country Comparisons: Area", "Central Intelligence Agency (CIA)", 2024,
             "https://www.cia.gov/the-world-factbook/field/area/country-comparison/")
S_POP = src("World Population Prospects 2024 – Total population by country", "United Nations, DESA, Population Division", 2024,
            "https://population.un.org/wpp/")
S_LAT = src("GeoNames geographical database – capital coordinates", "GeoNames", 2024, "https://www.geonames.org/")
S_MOUNT = src("Liste der höchsten Berge der Erde / Höhenangaben der Einzelartikel", "Wikipedia (de), Wikimedia Foundation", 2024,
              "https://de.wikipedia.org/wiki/Liste_der_h%C3%B6chsten_Berge_der_Erde")
S_RIVER = src("Liste der längsten Flüsse der Erde", "Wikipedia (de), Wikimedia Foundation", 2024,
              "https://de.wikipedia.org/wiki/Liste_der_l%C3%A4ngsten_Fl%C3%BCsse_der_Erde")
S_LAKE = src("Liste der größten Seen der Erde", "Wikipedia (de), Wikimedia Foundation", 2024,
             "https://de.wikipedia.org/wiki/Liste_der_gr%C3%B6%C3%9Ften_Seen_der_Erde")
S_ISLAND = src("Liste der größten Inseln der Erde", "Wikipedia (de), Wikimedia Foundation", 2024,
               "https://de.wikipedia.org/wiki/Liste_der_gr%C3%B6%C3%9Ften_Inseln_der_Erde")
S_ELEV = src("Encyclopaedia Britannica – city articles (elevation)", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/")

# name de, name en, continent, area km², population (millions, approx. 2023)
C = lambda de, en, cont, area, pop: {"de": de, "en": en, "cont": cont, "area": area, "pop": pop}
COUNTRIES = [
    # Europe
    C("Ukraine", "Ukraine", "EU", 603550, None), C("Frankreich", "France", "EU", 551695, 68.2),
    C("Spanien", "Spain", "EU", 505990, 48.3), C("Schweden", "Sweden", "EU", 450295, 10.5),
    C("Norwegen", "Norway", "EU", 385207, 5.5), C("Deutschland", "Germany", "EU", 357588, 84.5),
    C("Finnland", "Finland", "EU", 338455, 5.6), C("Polen", "Poland", "EU", 312696, 37.6),
    C("Italien", "Italy", "EU", 302068, 58.9), C("Vereinigtes Königreich", "United Kingdom", "EU", 243610, 68.4),
    C("Rumänien", "Romania", "EU", 238397, 19.0), C("Griechenland", "Greece", "EU", 131957, 10.4),
    C("Bulgarien", "Bulgaria", "EU", 110994, 6.4), C("Island", "Iceland", "EU", 103000, 0.39),
    C("Ungarn", "Hungary", "EU", 93030, 9.6), C("Portugal", "Portugal", "EU", 92212, 10.4),
    C("Serbien", "Serbia", "EU", 88499, 6.6), C("Österreich", "Austria", "EU", 83879, 9.1),
    C("Tschechien", "Czechia", "EU", 78871, 10.9), C("Irland", "Ireland", "EU", 70273, 5.3),
    C("Litauen", "Lithuania", "EU", 65300, 2.9), C("Lettland", "Latvia", "EU", 64589, 1.9),
    C("Kroatien", "Croatia", "EU", 56594, 3.9), C("Slowakei", "Slovakia", "EU", 49035, 5.4),
    C("Estland", "Estonia", "EU", 45339, 1.37), C("Dänemark", "Denmark", "EU", 42933, 5.9),
    C("Niederlande", "Netherlands", "EU", 41850, 17.9), C("Schweiz", "Switzerland", "EU", 41285, 8.9),
    C("Belgien", "Belgium", "EU", 30689, 11.8), C("Albanien", "Albania", "EU", 28748, 2.8),
    C("Slowenien", "Slovenia", "EU", 20271, 2.1), C("Montenegro", "Montenegro", "EU", 13812, 0.62),
    C("Luxemburg", "Luxembourg", "EU", 2586, 0.67), C("Andorra", "Andorra", "EU", 468, 0.08),
    C("Malta", "Malta", "EU", 316, 0.54), C("Liechtenstein", "Liechtenstein", "EU", 160, 0.04),
    C("San Marino", "San Marino", "EU", 61, 0.034), C("Monaco", "Monaco", "EU", 2.02, 0.038),
    C("Vatikanstadt", "Vatican City", "EU", 0.44, 0.0008),
    # Asia
    C("Russland", "Russia", "AS", 17098246, 144.4), C("China", "China", "AS", 9596961, 1410),
    C("Indien", "India", "AS", 3287263, 1430), C("Kasachstan", "Kazakhstan", "AS", 2724900, 20.0),
    C("Saudi-Arabien", "Saudi Arabia", "AS", 2149690, 36.9), C("Indonesien", "Indonesia", "AS", 1904569, 278),
    C("Iran", "Iran", "AS", 1648195, 89.2), C("Mongolei", "Mongolia", "AS", 1564116, 3.4),
    C("Pakistan", "Pakistan", "AS", 881913, 240), C("Türkei", "Türkiye", "AS", 783562, 85.3),
    C("Myanmar", "Myanmar", "AS", 676578, 54.1), C("Afghanistan", "Afghanistan", "AS", 652230, 42.2),
    C("Thailand", "Thailand", "AS", 513120, 71.8), C("Usbekistan", "Uzbekistan", "AS", 448978, 35.2),
    C("Irak", "Iraq", "AS", 438317, 45.5), C("Japan", "Japan", "AS", 377975, 124),
    C("Vietnam", "Vietnam", "AS", 331212, 98.9), C("Malaysia", "Malaysia", "AS", 330803, 34.3),
    C("Philippinen", "Philippines", "AS", 300000, 117), C("Bangladesch", "Bangladesh", "AS", 147570, 173),
    C("Nepal", "Nepal", "AS", 147181, 30.9), C("Nordkorea", "North Korea", "AS", 120540, 26.2),
    C("Südkorea", "South Korea", "AS", 100210, 51.7), C("Jordanien", "Jordan", "AS", 89342, 11.3),
    C("Sri Lanka", "Sri Lanka", "AS", 65610, 22.0), C("Bhutan", "Bhutan", "AS", 38394, 0.78),
    C("Israel", "Israel", "AS", 22072, 9.7), C("Katar", "Qatar", "AS", 11586, 2.7),
    C("Singapur", "Singapore", "AS", 728, 5.9), C("Malediven", "Maldives", "AS", 298, 0.52),
    # Africa
    C("Algerien", "Algeria", "AF", 2381741, 45.6), C("DR Kongo", "DR Congo", "AF", 2344858, 102),
    C("Sudan", "Sudan", "AF", 1861484, 48.1), C("Libyen", "Libya", "AF", 1759540, 6.9),
    C("Tschad", "Chad", "AF", 1284000, 18.3), C("Niger", "Niger", "AF", 1267000, 27.2),
    C("Angola", "Angola", "AF", 1246700, 36.7), C("Mali", "Mali", "AF", 1240192, 23.3),
    C("Südafrika", "South Africa", "AF", 1221037, 60.4), C("Äthiopien", "Ethiopia", "AF", 1104300, 126),
    C("Ägypten", "Egypt", "AF", 1001450, 112), C("Tansania", "Tanzania", "AF", 945087, 67.4),
    C("Nigeria", "Nigeria", "AF", 923768, 224), C("Namibia", "Namibia", "AF", 825615, 2.6),
    C("Mosambik", "Mozambique", "AF", 801590, 33.9), C("Madagaskar", "Madagascar", "AF", 587041, 30.3),
    C("Kenia", "Kenya", "AF", 580367, 55.1), C("Kamerun", "Cameroon", "AF", 475442, 28.6),
    C("Marokko", "Morocco", "AF", 446550, 37.8), C("Uganda", "Uganda", "AF", 241550, 48.6),
    C("Ghana", "Ghana", "AF", 238533, 34.1), C("Senegal", "Senegal", "AF", 196722, 17.8),
    C("Tunesien", "Tunisia", "AF", 163610, 12.5), C("Liberia", "Liberia", "AF", 111369, 5.4),
    C("Ruanda", "Rwanda", "AF", 26338, 14.1), C("Gambia", "Gambia", "AF", 11295, 2.8),
    C("Kap Verde", "Cape Verde", "AF", 4033, 0.6), C("Seychellen", "Seychelles", "AF", 455, 0.12),
    # Americas
    C("Kanada", "Canada", "AM", 9984670, 39.3), C("USA", "United States", "AM", 9833517, 335),
    C("Brasilien", "Brazil", "AM", 8515767, 216), C("Argentinien", "Argentina", "AM", 2780400, 45.8),
    C("Mexiko", "Mexico", "AM", 1964375, 128), C("Peru", "Peru", "AM", 1285216, 34.4),
    C("Kolumbien", "Colombia", "AM", 1141748, 52.1), C("Bolivien", "Bolivia", "AM", 1098581, 12.4),
    C("Venezuela", "Venezuela", "AM", 916445, 28.8), C("Chile", "Chile", "AM", 756102, 19.6),
    C("Paraguay", "Paraguay", "AM", 406752, 6.9), C("Ecuador", "Ecuador", "AM", 283561, 18.2),
    C("Uruguay", "Uruguay", "AM", 176215, 3.4), C("Nicaragua", "Nicaragua", "AM", 130373, 7.0),
    C("Kuba", "Cuba", "AM", 109884, 11.1), C("Panama", "Panama", "AM", 75417, 4.5),
    C("Costa Rica", "Costa Rica", "AM", 51100, 5.2), C("Haiti", "Haiti", "AM", 27750, 11.7),
    C("Jamaika", "Jamaica", "AM", 10991, 2.8), C("Bahamas", "Bahamas", "AM", 13943, 0.41),
    C("Trinidad und Tobago", "Trinidad and Tobago", "AM", 5128, 1.5), C("Barbados", "Barbados", "AM", 430, 0.28),
    # Oceania
    C("Australien", "Australia", "OC", 7692024, 26.6), C("Papua-Neuguinea", "Papua New Guinea", "OC", 462840, 10.3),
    C("Neuseeland", "New Zealand", "OC", 268021, 5.2), C("Salomonen", "Solomon Islands", "OC", 28896, 0.74),
    C("Fidschi", "Fiji", "OC", 18274, 0.93), C("Vanuatu", "Vanuatu", "OC", 12189, 0.33),
    C("Samoa", "Samoa", "OC", 2842, 0.22), C("Kiribati", "Kiribati", "OC", 811, 0.13),
    C("Palau", "Palau", "OC", 459, 0.018), C("Tuvalu", "Tuvalu", "OC", 26, 0.011), C("Nauru", "Nauru", "OC", 21, 0.0126),
]

CAPITALS = [
    E("Reykjavík", "Reykjavík", 64.15), E("Helsinki", "Helsinki", 60.17), E("Stockholm", "Stockholm", 59.33),
    E("Moskau", "Moscow", 55.76), E("Berlin", "Berlin", 52.52), E("London", "London", 51.51),
    E("Paris", "Paris", 48.86), E("Wien", "Vienna", 48.21), E("Bern", "Bern", 46.95), E("Rom", "Rome", 41.90),
    E("Madrid", "Madrid", 40.42), E("Athen", "Athens", 37.98), E("Peking", "Beijing", 39.90),
    E("Tokio", "Tokyo", 35.68), E("Washington, D.C.", "Washington, D.C.", 38.90), E("Ottawa", "Ottawa", 45.42),
    E("Kairo", "Cairo", 30.04), E("Neu-Delhi", "New Delhi", 28.61), E("Mexiko-Stadt", "Mexico City", 19.43),
    E("Bangkok", "Bangkok", 13.75), E("Dakar", "Dakar", 14.69), E("Bogotá", "Bogotá", 4.71),
    E("Singapur", "Singapore", 1.35), E("Nairobi", "Nairobi", -1.29), E("Jakarta", "Jakarta", -6.21),
    E("Lima", "Lima", -12.05), E("Brasília", "Brasília", -15.79), E("Pretoria", "Pretoria", -25.75),
    E("Santiago de Chile", "Santiago", -33.45), E("Canberra", "Canberra", -35.28), E("Wellington", "Wellington", -41.29),
    E("Oslo", "Oslo", 59.91), E("Kopenhagen", "Copenhagen", 55.68), E("Warschau", "Warsaw", 52.23),
    E("Budapest", "Budapest", 47.50), E("Ankara", "Ankara", 39.93), E("Buenos Aires", "Buenos Aires", -34.60),
    E("Havanna", "Havana", 23.11), E("Riad", "Riyadh", 24.71), E("Abu Dhabi", "Abu Dhabi", 24.45),
    E("Kampala", "Kampala", 0.35), E("Windhoek", "Windhoek", -22.56), E("Antananarivo", "Antananarivo", -18.88),
]

M = lambda de, en, h, region: {"de": de, "en": en, "v": h, "region": region}
MOUNTAINS = [
    M("Mount Everest", "Mount Everest", 8849, "AS"), M("K2", "K2", 8611, "AS"), M("Annapurna I", "Annapurna I", 8091, "AS"),
    M("Aconcagua", "Aconcagua", 6961, "SA"), M("Huascarán", "Huascarán", 6768, "SA"), M("Chimborazo", "Chimborazo", 6263, "SA"),
    M("Denali", "Denali", 6190, "NA"), M("Mount Logan", "Mount Logan", 5959, "NA"), M("Pico de Orizaba", "Pico de Orizaba", 5636, "NA"),
    M("Mount Whitney", "Mount Whitney", 4421, "NA"), M("Kilimandscharo", "Kilimanjaro", 5895, "AF"), M("Mount Kenya", "Mount Kenya", 5199, "AF"),
    M("Elbrus", "Elbrus", 5642, "EU"), M("Mont Blanc", "Mont Blanc", 4806, "ALPS"), M("Dufourspitze", "Dufourspitze", 4634, "ALPS"),
    M("Matterhorn", "Matterhorn", 4478, "ALPS"), M("Jungfrau", "Jungfrau", 4158, "ALPS"), M("Piz Bernina", "Piz Bernina", 4049, "ALPS"),
    M("Eiger", "Eiger", 3967, "ALPS"), M("Ortler", "Ortler", 3905, "ALPS"), M("Großglockner", "Grossglockner", 3798, "ALPS"),
    M("Wildspitze", "Wildspitze", 3768, "ALPS"), M("Zugspitze", "Zugspitze", 2962, "ALPS"), M("Watzmann", "Watzmann", 2713, "ALPS"),
    M("Säntis", "Säntis", 2502, "ALPS"), M("Feldberg (Schwarzwald)", "Feldberg (Black Forest)", 1493, "DE"),
    M("Fichtelberg", "Fichtelberg", 1215, "DE"), M("Brocken", "Brocken", 1141, "DE"), M("Wasserkuppe", "Wasserkuppe", 950, "DE"),
    M("Großer Feldberg (Taunus)", "Großer Feldberg (Taunus)", 879, "DE"), M("Kahler Asten", "Kahler Asten", 842, "DE"),
    M("Mount Kosciuszko", "Mount Kosciuszko", 2228, "OC"), M("Aoraki/Mount Cook", "Aoraki/Mount Cook", 3724, "OC"),
    M("Puncak Jaya", "Puncak Jaya", 4884, "OC"), M("Fuji", "Mount Fuji", 3776, "AS"), M("Mount Vinson", "Mount Vinson", 4892, "AN"),
    M("Ben Nevis", "Ben Nevis", 1345, "EU"), M("Olymp", "Mount Olympus", 2918, "EU"), M("Teide", "Teide", 3715, "EU"),
    M("Mulhacén", "Mulhacén", 3479, "EU"), M("Ätna", "Mount Etna", 3357, "EU"), M("Vesuv", "Mount Vesuvius", 1281, "EU"),
    M("Schneekoppe", "Sněžka", 1603, "EU"), M("Hesselberg", "Hesselberg", 689, "DE"), M("Melibokus", "Melibokus", 517, "DE"),
    M("Großer Arber", "Großer Arber", 1456, "DE"), M("Hohe Acht", "Hohe Acht", 747, "DE"), M("Pilatus", "Mount Pilatus", 2128, "ALPS"), M("Triglav", "Triglav", 2864, "ALPS"),
]

RIVERS = [
    E("Nil", "Nile", 6650), E("Amazonas", "Amazon", 6400, note=("Länge je nach Quelle umstritten", "length disputed between sources")),
    E("Jangtse", "Yangtze", 6300), E("Kongo", "Congo", 4700), E("Lena", "Lena", 4400), E("Niger", "Niger", 4180),
    E("Mississippi", "Mississippi", 3730), E("Wolga", "Volga", 3530), E("Indus", "Indus", 3180),
    E("Rio Grande", "Rio Grande", 3051), E("Donau", "Danube", 2850), E("Sambesi", "Zambezi", 2574),
    E("Ganges", "Ganges", 2525), E("Colorado", "Colorado River", 2330), E("Dnepr", "Dnieper", 2201),
    E("Rhein", "Rhine", 1233), E("Elbe", "Elbe", 1094), E("Loire", "Loire", 1006), E("Weichsel", "Vistula", 1047),
    E("Oder", "Oder", 866), E("Seine", "Seine", 777), E("Po", "Po", 652), E("Mosel", "Moselle", 544),
    E("Main", "Main", 527), E("Weser", "Weser", 452), E("Themse", "Thames", 346), E("Neckar", "Neckar", 362),
    E("Isar", "Isar", 292), E("Spree", "Spree", 400), E("Ems", "Ems", 371),
]

LAKES = [
    E("Kaspisches Meer", "Caspian Sea", 371000), E("Oberer See", "Lake Superior", 82100), E("Victoriasee", "Lake Victoria", 68870),
    E("Huronsee", "Lake Huron", 59600), E("Tanganjikasee", "Lake Tanganyika", 32900), E("Baikalsee", "Lake Baikal", 31500),
    E("Malawisee", "Lake Malawi", 29600), E("Eriesee", "Lake Erie", 25700), E("Ontariosee", "Lake Ontario", 18960),
    E("Ladogasee", "Lake Ladoga", 17700), E("Titicacasee", "Lake Titicaca", 8372), E("Vänern", "Vänern", 5650),
    E("Genfersee", "Lake Geneva", 580), E("Bodensee", "Lake Constance", 536), E("Gardasee", "Lake Garda", 370),
    E("Neusiedler See", "Lake Neusiedl", 315), E("Lago Maggiore", "Lake Maggiore", 212), E("Müritz", "Müritz", 113),
    E("Chiemsee", "Chiemsee", 80), E("Starnberger See", "Lake Starnberg", 56), E("Loch Ness", "Loch Ness", 56.4, ),
    E("Comer See", "Lake Como", 146),
]

ISLANDS = [
    E("Grönland", "Greenland", 2166086), E("Neuguinea", "New Guinea", 785753), E("Borneo", "Borneo", 743330),
    E("Madagaskar", "Madagascar", 587041), E("Baffininsel", "Baffin Island", 507451), E("Sumatra", "Sumatra", 473481),
    E("Honshu", "Honshu", 227960), E("Großbritannien", "Great Britain", 209331), E("Sulawesi", "Sulawesi", 180681),
    E("Südinsel (Neuseeland)", "South Island (New Zealand)", 150437), E("Java", "Java", 128297), E("Kuba", "Cuba", 105006),
    E("Island", "Iceland", 101826), E("Irland", "Ireland", 84421), E("Hokkaido", "Hokkaido", 77981),
    E("Hispaniola", "Hispaniola", 76192), E("Tasmanien", "Tasmania", 64519), E("Sizilien", "Sicily", 25711),
    E("Zypern", "Cyprus", 9251), E("Korsika", "Corsica", 8680), E("Kreta", "Crete", 8336), E("Mallorca", "Majorca", 3640),
    E("Teneriffa", "Tenerife", 2034), E("Rügen", "Rügen", 926), E("Usedom", "Usedom", 445), E("Fehmarn", "Fehmarn", 185),
    E("Sylt", "Sylt", 99), E("Helgoland", "Heligoland", 1.7), E("Sardinien", "Sardinia", 24090),
    E("Sri Lanka", "Sri Lanka", 65610), E("Luzon", "Luzon", 109965),
]

ELEVATION = [
    E("La Paz", "La Paz", 3640), E("Quito", "Quito", 2850), E("Bogotá", "Bogotá", 2640), E("Addis Abeba", "Addis Ababa", 2355),
    E("Mexiko-Stadt", "Mexico City", 2240), E("Nairobi", "Nairobi", 1795), E("Denver", "Denver", 1609),
    E("Teheran", "Tehran", 1190), E("Madrid", "Madrid", 657), E("Innsbruck", "Innsbruck", 574), E("München", "Munich", 519),
    E("Zürich", "Zurich", 408), E("Wien", "Vienna", 190), E("Berlin", "Berlin", 34), E("Baku", "Baku", -28),
    E("Jericho", "Jericho", -258), E("Lhasa", "Lhasa", 3650), E("Cusco", "Cusco", 3399), E("Johannesburg", "Johannesburg", 1753),
]


def build(b, f):
    area_q = L("Wie groß ist die Fläche des Landes?", "How large is the country's area?")
    pop_q = L("Wie viele Menschen leben in dem Land (ca. 2023)?", "How many people live in the country (approx. 2023)?")
    km2 = L("km²")
    mio = L("Mio. Einwohner", "million people")
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"geo-{p}-{n:03d}"

    for cont, label, diffs in [("EU", ("Europa", "Europe"), (1, 2, 2)), ("AS", ("Asien", "Asia"), (2, 2)), ("AF", ("Afrika", "Africa"), (2, 3)),
                               ("AM", ("Amerika", "the Americas"), (2, 3)), ("OC", ("Ozeanien", "Oceania"), (3,))]:
        for k, d in enumerate(diffs):
            b.card(f, nid("area"), "GEOGRAPHY", d, L(f"Wie groß ist die Fläche des Landes ({label[0]})?", f"How large is the country's area ({label[1]})?"),
                   SMALL_BIG, "asc", km2, attr(COUNTRIES, "area", cont=cont), S_AREA, seed=f"area{cont}{k}")
    for k, d in enumerate((1, 1, 2)):
        b.card(f, nid("area"), "GEOGRAPHY", d, area_q, SMALL_BIG, "asc", km2, attr(COUNTRIES, "area"), S_AREA, seed=f"areaW{k}")
    for cont, label, diffs in [("EU", ("Europa", "Europe"), (1, 2, 2)), ("AS", ("Asien", "Asia"), (2, 2)), ("AF", ("Afrika", "Africa"), (3, 3)),
                               ("AM", ("Amerika", "the Americas"), (2, 3))]:
        for k, d in enumerate(diffs):
            b.card(f, nid("pop"), "GEOGRAPHY", d, L(f"Wie viele Menschen leben in dem Land ({label[0]}, ca. 2023)?", f"How many people live in the country ({label[1]}, approx. 2023)?"),
                   FEW_MANY, "asc", mio, attr(COUNTRIES, "pop", cont=cont), S_POP, seed=f"pop{cont}{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("pop"), "GEOGRAPHY", d, pop_q, FEW_MANY, "asc", mio, attr(COUNTRIES, "pop"), S_POP, seed=f"popW{k}")
    for k, d in enumerate((1, 2, 2, 3)):
        b.card(f, nid("lat"), "GEOGRAPHY", d, L("Wie weit nördlich bzw. südlich liegt die Hauptstadt?", "How far north or south is the capital?"),
               NORTH_SOUTH, "desc", L("° Breite", "° latitude"), CAPITALS, S_LAT, seed=f"lat{k}")
    mh = L("Wie hoch ist der Berg (über dem Meeresspiegel)?", "How high is the mountain (above sea level)?")
    for k, d in enumerate((1, 2)):
        b.card(f, nid("mount"), "GEOGRAPHY", d, mh, LOW_HIGH, "asc", L("m"), MOUNTAINS, S_MOUNT, seed=f"mount{k}")
    b.card(f, nid("mount"), "GEOGRAPHY", 2, L("Wie hoch ist der Berg in Alpen und Mittelgebirgen?", "How high is the mountain in the Alps and German uplands?"),
           LOW_HIGH, "asc", L("m"), flt(MOUNTAINS, region=["ALPS", "DE"]), S_MOUNT, seed="alps")
    b.card(f, nid("mount"), "GEOGRAPHY", 3, L("Wie hoch ist der Berg in Europa?", "How high is the mountain in Europe?"),
           LOW_HIGH, "asc", L("m"), flt(MOUNTAINS, region=["ALPS", "DE", "EU"]), S_MOUNT, seed="europe")
    rq = L("Wie lang ist der Fluss?", "How long is the river?")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("river"), "GEOGRAPHY", d, rq, SHORT_LONG, "asc", L("km"), RIVERS, S_RIVER, seed=f"river{k}")
    lq = L("Wie groß ist die Fläche des Sees?", "How large is the lake's surface area?")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("lake"), "GEOGRAPHY", d, lq, SMALL_BIG, "asc", km2, LAKES, S_LAKE, seed=f"lake{k}")
    iq = L("Wie groß ist die Insel?", "How large is the island?")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("island"), "GEOGRAPHY", d, iq, SMALL_BIG, "asc", km2, ISLANDS, S_ISLAND, seed=f"isl{k}")
    for k, d in enumerate((3, 2)):
        b.card(f, nid("elev"), "GEOGRAPHY", d, L("Auf welcher Höhe liegt die Stadt?", "At what altitude is the city?"),
               LOW_HIGH, "asc", L("m ü. NN", "m above sea level"), ELEVATION, S_ELEV, seed=f"elev{k}")
