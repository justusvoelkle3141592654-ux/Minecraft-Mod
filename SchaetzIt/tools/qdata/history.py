from qdata.common import *

S_EVENTS = src("Encyclopaedia Britannica – Artikel zu den jeweiligen Ereignissen", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/")
S_DE = src("Chronik der deutschen Geschichte (LeMO – Lebendiges Museum Online)", "Deutsches Historisches Museum / Haus der Geschichte", 2024,
           "https://www.dhm.de/lemo/")
S_PERSONS = src("Gemeinsame Normdatei (GND) – Lebensdaten der Personen", "Deutsche Nationalbibliothek", 2024, "https://portal.dnb.de/")
S_BUILD = src("Encyclopaedia Britannica – Artikel zu den Bauwerken (Fertigstellung/Eröffnung)", "Encyclopaedia Britannica", 2024,
              "https://www.britannica.com/")

CA = ("ca. (Jahr nicht exakt überliefert)", "approx. (year not known exactly)")


def V(de, en, year, era, note=None, de_hist=False):
    d = E(de, en, year, note, era=era)
    d["de_hist"] = de_hist
    return d


EVENTS = [
    # antiquity
    V("Bau der Cheops-Pyramide vollendet", "Great Pyramid of Giza completed", -2560, "anc", CA),
    V("Codex Hammurapi entsteht", "Code of Hammurabi written", -1754, "anc", CA),
    V("Erste überlieferte Olympische Spiele", "First recorded Olympic Games", -776, "anc"),
    V("Sagenhafte Gründung Roms", "Legendary founding of Rome", -753, "anc"),
    V("Schlacht bei Marathon", "Battle of Marathon", -490, "anc"),
    V("Beginn des Peloponnesischen Krieges", "Start of the Peloponnesian War", -431, "anc"),
    V("Tod des Sokrates", "Death of Socrates", -399, "anc"),
    V("Tod Alexanders des Großen", "Death of Alexander the Great", -323, "anc"),
    V("Qin Shihuangdi einigt China", "Qin Shi Huang unifies China", -221, "anc"),
    V("Hannibal überquert die Alpen", "Hannibal crosses the Alps", -218, "anc"),
    V("Ermordung Julius Caesars", "Assassination of Julius Caesar", -44, "anc"),
    V("Tod Kleopatras", "Death of Cleopatra", -30, "anc"),
    V("Varusschlacht", "Battle of the Teutoburg Forest", 9, "anc", de_hist=True),
    V("Vesuv begräbt Pompeji", "Vesuvius buries Pompeii", 79, "anc"),
    V("Baubeginn des Hadrianswalls", "Construction of Hadrian's Wall begins", 122, "anc"),
    V("Mailänder Toleranzedikt", "Edict of Milan", 313, "anc"),
    V("Ende des Weströmischen Reiches", "End of the Western Roman Empire", 476, "anc"),
    # middle ages
    V("Kaiserkrönung Karls des Großen", "Coronation of Charlemagne", 800, "med", de_hist=True),
    V("Schlacht auf dem Lechfeld", "Battle of Lechfeld", 955, "med", de_hist=True),
    V("Kaiserkrönung Ottos I.", "Coronation of Otto I", 962, "med", de_hist=True),
    V("Schlacht bei Hastings", "Battle of Hastings", 1066, "med"),
    V("Beginn des Ersten Kreuzzugs", "Start of the First Crusade", 1096, "med"),
    V("Magna Carta", "Magna Carta", 1215, "med"),
    V("Die Pest erreicht Europa", "The Black Death reaches Europe", 1347, "med"),
    V("Goldene Bulle", "Golden Bull of 1356", 1356, "med", de_hist=True),
    V("Gründung der Universität Heidelberg", "Founding of Heidelberg University", 1386, "med", de_hist=True),
    V("Tod der Jeanne d'Arc", "Death of Joan of Arc", 1431, "med"),
    V("Fall Konstantinopels", "Fall of Constantinople", 1453, "med"),
    V("Kolumbus erreicht Amerika", "Columbus reaches the Americas", 1492, "med"),
    V("Vasco da Gama erreicht Indien", "Vasco da Gama reaches India", 1498, "med"),
    # early modern
    V("Luthers 95 Thesen", "Luther's 95 Theses", 1517, "early", de_hist=True),
    V("Magellans Flotte bricht zur Weltumsegelung auf", "Magellan's fleet sets out to circle the globe", 1519, "early"),
    V("Kopernikus veröffentlicht sein Hauptwerk", "Copernicus publishes his main work", 1543, "early"),
    V("Augsburger Religionsfrieden", "Peace of Augsburg", 1555, "early", de_hist=True),
    V("Untergang der Spanischen Armada", "Defeat of the Spanish Armada", 1588, "early"),
    V("Beginn des Dreißigjährigen Krieges", "Start of the Thirty Years' War", 1618, "early", de_hist=True),
    V("Galilei wird verurteilt", "Galileo is convicted", 1633, "early"),
    V("Westfälischer Frieden", "Peace of Westphalia", 1648, "early", de_hist=True),
    V("Newtons „Principia“ erscheinen", "Newton's Principia published", 1687, "early"),
    V("Gründung von Sankt Petersburg", "Founding of Saint Petersburg", 1703, "early"),
    V("Erdbeben von Lissabon", "Lisbon earthquake", 1755, "early"),
    V("Unabhängigkeitserklärung der USA", "US Declaration of Independence", 1776, "early"),
    V("Französische Revolution", "French Revolution", 1789, "early"),
    # 19th century
    V("Napoleon krönt sich zum Kaiser", "Napoleon crowns himself emperor", 1804, "c19"),
    V("Schlacht bei Waterloo", "Battle of Waterloo", 1815, "c19"),
    V("Hambacher Fest", "Hambach Festival", 1832, "c19", de_hist=True),
    V("Erste deutsche Eisenbahn (Nürnberg–Fürth)", "First German railway (Nuremberg–Fürth)", 1835, "c19", de_hist=True),
    V("Märzrevolution", "March Revolution", 1848, "c19", de_hist=True),
    V("Darwins „Über die Entstehung der Arten“", "Darwin's On the Origin of Species", 1859, "c19"),
    V("Beginn des Amerikanischen Bürgerkriegs", "Start of the American Civil War", 1861, "c19"),
    V("Gründung des Roten Kreuzes", "Founding of the Red Cross", 1863, "c19"),
    V("Abschaffung der Sklaverei in den USA", "Abolition of slavery in the USA", 1865, "c19"),
    V("Eröffnung des Suezkanals", "Opening of the Suez Canal", 1869, "c19"),
    V("Gründung des Deutschen Kaiserreichs", "Founding of the German Empire", 1871, "c19", de_hist=True),
    V("Einweihung der Freiheitsstatue", "Statue of Liberty dedicated", 1886, "c19"),
    V("Röntgen entdeckt die X-Strahlen", "Röntgen discovers X-rays", 1895, "c19", de_hist=True),
    V("Erste Olympische Spiele der Neuzeit", "First modern Olympic Games", 1896, "c19"),
    # 20th century (first half)
    V("Erster Motorflug der Brüder Wright", "Wright brothers' first powered flight", 1903, "c20a"),
    V("Einsteins Spezielle Relativitätstheorie", "Einstein's special relativity", 1905, "c20a"),
    V("Untergang der Titanic", "Sinking of the Titanic", 1912, "c20a"),
    V("Beginn des Ersten Weltkriegs", "Start of World War I", 1914, "c20a"),
    V("Russische Oktoberrevolution", "Russian October Revolution", 1917, "c20a"),
    V("Weimarer Verfassung", "Weimar Constitution", 1919, "c20a", de_hist=True),
    V("Erster abendfüllender Tonfilm", "First feature-length sound film", 1927, "c20a"),
    V("Börsenkrach in New York", "Wall Street Crash", 1929, "c20a"),
    V("Beginn des Zweiten Weltkriegs", "Start of World War II", 1939, "c20a"),
    V("Ende des Zweiten Weltkriegs", "End of World War II", 1945, "c20a"),
    V("Fleming entdeckt das Penicillin", "Fleming discovers penicillin", 1928, "c20a"),
    # 20th century (second half)
    V("Unabhängigkeit Indiens", "Independence of India", 1947, "c20b"),
    V("Gründung der Bundesrepublik Deutschland", "Founding of West Germany", 1949, "c20b", de_hist=True),
    V("Start von Sputnik 1", "Launch of Sputnik 1", 1957, "c20b"),
    V("Bau der Berliner Mauer", "Construction of the Berlin Wall", 1961, "c20b", de_hist=True),
    V("Erste Mondlandung", "First Moon landing", 1969, "c20b"),
    V("Erstes „Retortenbaby“ geboren", "First IVF baby born", 1978, "c20b"),
    V("Reaktorunglück von Tschernobyl", "Chernobyl disaster", 1986, "c20b"),
    V("Fall der Berliner Mauer", "Fall of the Berlin Wall", 1989, "c20b", de_hist=True),
    V("Ende der Sowjetunion", "Dissolution of the Soviet Union", 1991, "c20b"),
    V("Nelson Mandela wird Präsident Südafrikas", "Nelson Mandela becomes President of South Africa", 1994, "c20b"),
    V("Kubakrise", "Cuban Missile Crisis", 1962, "c20b"),
    V("Einführung der D-Mark", "Introduction of the Deutsche Mark", 1948, "c20b", de_hist=True),
    V("Deutsche Wiedervereinigung", "German reunification", 1990, "c20b", de_hist=True),
    V("Unterzeichnung des Vertrags von Maastricht", "Maastricht Treaty signed", 1992, "c20b"),
    # 21st century
    V("Gründung der Wikipedia", "Wikipedia founded", 2001, "c21"),
    V("EU-Osterweiterung um zehn Staaten", "EU enlargement by ten countries", 2004, "c21"),
    V("Angela Merkel wird erste Bundeskanzlerin", "Angela Merkel becomes the first female German chancellor", 2005, "c21", de_hist=True),
    V("Ausbruch des Eyjafjallajökull legt den Flugverkehr lahm", "Eyjafjallajökull eruption grounds air traffic", 2010, "c21"),
    V("Rücktritt von Papst Benedikt XVI.", "Resignation of Pope Benedict XVI", 2013, "c21"),
    V("Die WHO erklärt COVID-19 zur Pandemie", "WHO declares COVID-19 a pandemic", 2020, "c21"),
    V("Tod von Königin Elisabeth II.", "Death of Queen Elizabeth II", 2022, "c21"),
    V("Euro-Bargeld wird eingeführt", "Euro banknotes and coins introduced", 2002, "c21", de_hist=True),
    V("Erstes iPhone wird vorgestellt", "First iPhone unveiled", 2007, "c21"),
    V("Pleite der Bank Lehman Brothers", "Collapse of Lehman Brothers", 2008, "c21"),
    V("Atomunfall von Fukushima", "Fukushima nuclear accident", 2011, "c21"),
    V("Nachweis des Higgs-Bosons", "Discovery of the Higgs boson", 2012, "c21"),
    V("Landung von Philae auf einem Kometen", "Philae lands on a comet", 2014, "c21"),
    V("Pariser Klimaabkommen", "Paris Climate Agreement", 2015, "c21"),
    V("Brexit-Referendum", "Brexit referendum", 2016, "c21"),
    V("Erstes Foto eines Schwarzen Lochs", "First image of a black hole", 2019, "c21"),
    V("Start des James-Webb-Teleskops", "Launch of the James Webb Space Telescope", 2021, "c21"),
]

# name de, name en, birth, death, group
P = lambda de, en, b, d, g: {"de": de, "en": en, "born": b, "died": d, "group": g}
PERSONS = [
    P("Johann Sebastian Bach", "Johann Sebastian Bach", 1685, 1750, "music"), P("Wolfgang Amadeus Mozart", "Wolfgang Amadeus Mozart", 1756, 1791, "music"),
    P("Ludwig van Beethoven", "Ludwig van Beethoven", 1770, 1827, "music"), P("Frédéric Chopin", "Frédéric Chopin", 1810, 1849, "music"),
    P("Richard Wagner", "Richard Wagner", 1813, 1883, "music"), P("Johann Strauss (Sohn)", "Johann Strauss II", 1825, 1899, "music"),
    P("Antonio Vivaldi", "Antonio Vivaldi", 1678, 1741, "music"), P("Joseph Haydn", "Joseph Haydn", 1732, 1809, "music"),
    P("Franz Schubert", "Franz Schubert", 1797, 1828, "music"), P("Giuseppe Verdi", "Giuseppe Verdi", 1813, 1901, "music"),
    P("Elvis Presley", "Elvis Presley", 1935, 1977, "pop"), P("John Lennon", "John Lennon", 1940, 1980, "pop"),
    P("Freddie Mercury", "Freddie Mercury", 1946, 1991, "pop"), P("Michael Jackson", "Michael Jackson", 1958, 2009, "pop"),
    P("Isaac Newton", "Isaac Newton", 1643, 1727, "sci"), P("Galileo Galilei", "Galileo Galilei", 1564, 1642, "sci"),
    P("Albert Einstein", "Albert Einstein", 1879, 1955, "sci"), P("Marie Curie", "Marie Curie", 1867, 1934, "sci"),
    P("Charles Darwin", "Charles Darwin", 1809, 1882, "sci"), P("Carl Friedrich Gauß", "Carl Friedrich Gauss", 1777, 1855, "sci"),
    P("Alexander von Humboldt", "Alexander von Humboldt", 1769, 1859, "sci"), P("Robert Koch", "Robert Koch", 1843, 1910, "sci"),
    P("Nikola Tesla", "Nikola Tesla", 1856, 1943, "sci"), P("Thomas Edison", "Thomas Edison", 1847, 1931, "sci"),
    P("Ada Lovelace", "Ada Lovelace", 1815, 1852, "sci"), P("Stephen Hawking", "Stephen Hawking", 1942, 2018, "sci"),
    P("Nikolaus Kopernikus", "Nicolaus Copernicus", 1473, 1543, "sci"), P("Johannes Kepler", "Johannes Kepler", 1571, 1630, "sci"),
    P("William Shakespeare", "William Shakespeare", 1564, 1616, "lit"), P("Johann Wolfgang von Goethe", "Johann Wolfgang von Goethe", 1749, 1832, "lit"),
    P("Friedrich Schiller", "Friedrich Schiller", 1759, 1805, "lit"), P("Jane Austen", "Jane Austen", 1775, 1817, "lit"),
    P("Charles Dickens", "Charles Dickens", 1812, 1870, "lit"), P("Leo Tolstoi", "Leo Tolstoy", 1828, 1910, "lit"),
    P("Mark Twain", "Mark Twain", 1835, 1910, "lit"), P("Jacob Grimm", "Jacob Grimm", 1785, 1863, "lit"),
    P("Franz Kafka", "Franz Kafka", 1883, 1924, "lit"), P("Thomas Mann", "Thomas Mann", 1875, 1955, "lit"),
    P("Astrid Lindgren", "Astrid Lindgren", 1907, 2002, "lit"), P("Agatha Christie", "Agatha Christie", 1890, 1976, "lit"),
    P("Leonardo da Vinci", "Leonardo da Vinci", 1452, 1519, "art"), P("Michelangelo", "Michelangelo", 1475, 1564, "art"),
    P("Albrecht Dürer", "Albrecht Dürer", 1471, 1528, "art"), P("Rembrandt", "Rembrandt", 1606, 1669, "art"),
    P("Vincent van Gogh", "Vincent van Gogh", 1853, 1890, "art"), P("Claude Monet", "Claude Monet", 1840, 1926, "art"),
    P("Pablo Picasso", "Pablo Picasso", 1881, 1973, "art"), P("Frida Kahlo", "Frida Kahlo", 1907, 1954, "art"),
    P("Salvador Dalí", "Salvador Dalí", 1904, 1989, "art"), P("Andy Warhol", "Andy Warhol", 1928, 1987, "art"),
    P("Martin Luther", "Martin Luther", 1483, 1546, "pol"), P("Napoleon Bonaparte", "Napoleon Bonaparte", 1769, 1821, "pol"),
    P("Otto von Bismarck", "Otto von Bismarck", 1815, 1898, "pol"), P("Abraham Lincoln", "Abraham Lincoln", 1809, 1865, "pol"),
    P("Queen Victoria", "Queen Victoria", 1819, 1901, "pol"), P("Elisabeth II.", "Elizabeth II", 1926, 2022, "pol"),
    P("Mahatma Gandhi", "Mahatma Gandhi", 1869, 1948, "pol"), P("Martin Luther King", "Martin Luther King Jr.", 1929, 1968, "pol"),
    P("Nelson Mandela", "Nelson Mandela", 1918, 2013, "pol"), P("John F. Kennedy", "John F. Kennedy", 1917, 1963, "pol"),
    P("Konrad Adenauer", "Konrad Adenauer", 1876, 1967, "pol"), P("Willy Brandt", "Willy Brandt", 1913, 1992, "pol"),
    P("Friedrich der Große", "Frederick the Great", 1712, 1786, "pol"), P("Maria Theresia", "Maria Theresa", 1717, 1780, "pol"),
    P("Ludwig XIV.", "Louis XIV", 1638, 1715, "pol"), P("Heinrich VIII.", "Henry VIII", 1491, 1547, "pol"),
    P("Elisabeth I.", "Elizabeth I", 1533, 1603, "pol"), P("Julius Caesar", "Julius Caesar", -100, -44, "pol"),
    P("Kleopatra VII.", "Cleopatra VII", -69, -30, "pol"), P("Alexander der Große", "Alexander the Great", -356, -323, "pol"),
    P("Charlie Chaplin", "Charlie Chaplin", 1889, 1977, "film"), P("Walt Disney", "Walt Disney", 1901, 1966, "film"),
    P("Marilyn Monroe", "Marilyn Monroe", 1926, 1962, "film"), P("Alfred Hitchcock", "Alfred Hitchcock", 1899, 1980, "film"),
    P("Steve Jobs", "Steve Jobs", 1955, 2011, "tech"), P("Konrad Zuse", "Konrad Zuse", 1910, 1995, "tech"),
    P("Carl Benz", "Carl Benz", 1844, 1929, "tech"), P("Rudolf Diesel", "Rudolf Diesel", 1858, 1913, "tech"),
    P("Otto Lilienthal", "Otto Lilienthal", 1848, 1896, "tech"), P("Alfred Nobel", "Alfred Nobel", 1833, 1896, "tech"),
    P("Immanuel Kant", "Immanuel Kant", 1724, 1804, "phil"), P("Karl Marx", "Karl Marx", 1818, 1883, "phil"),
    P("Sigmund Freud", "Sigmund Freud", 1856, 1939, "phil"), P("Friedrich Nietzsche", "Friedrich Nietzsche", 1844, 1900, "phil"),
]

BUILDINGS = [
    E("Cheops-Pyramide", "Great Pyramid of Giza", -2560, CA), E("Parthenon", "Parthenon", -432),
    E("Kolosseum", "Colosseum", 80), E("Hagia Sophia", "Hagia Sophia", 537), E("Petersdom", "St. Peter's Basilica", 1626),
    E("Taj Mahal", "Taj Mahal", 1653, ("Hauptarbeiten bis ca. 1653", "main works until approx. 1653")),
    E("Brandenburger Tor", "Brandenburg Gate", 1791), E("Elizabeth Tower (Big Ben)", "Elizabeth Tower (Big Ben)", 1859),
    E("Kölner Dom", "Cologne Cathedral", 1880), E("Freiheitsstatue", "Statue of Liberty", 1886),
    E("Eiffelturm", "Eiffel Tower", 1889), E("Tower Bridge", "Tower Bridge", 1894), E("Chrysler Building", "Chrysler Building", 1930),
    E("Empire State Building", "Empire State Building", 1931), E("Golden Gate Bridge", "Golden Gate Bridge", 1937),
    E("Atomium", "Atomium", 1958), E("Berliner Fernsehturm", "Berlin TV Tower", 1969), E("Oper von Sydney", "Sydney Opera House", 1973),
    E("CN Tower", "CN Tower", 1976), E("Burj Khalifa", "Burj Khalifa", 2010), E("Elbphilharmonie", "Elbphilharmonie", 2017),
    E("Schiefer Turm von Pisa", "Leaning Tower of Pisa", 1372), E("Notre-Dame de Paris", "Notre-Dame de Paris", 1345),
    E("Ulmer Münster (Turm)", "Ulm Minster (spire)", 1890), E("Schloss Versailles (Hauptbau)", "Palace of Versailles (main building)", 1682),
]

DURATIONS = [
    E("Heiliges Römisches Reich (962–1806)", "Holy Roman Empire (962–1806)", 844), E("Hundertjähriger Krieg", "Hundred Years' War", 116),
    E("Regentschaft von Elisabeth II.", "Reign of Elizabeth II", 70), E("Regentschaft von Ludwig XIV.", "Reign of Louis XIV", 72),
    E("DDR", "East Germany (GDR)", 41), E("Dreißigjähriger Krieg", "Thirty Years' War", 30), E("Weimarer Republik", "Weimar Republic", 14),
    E("Siebenjähriger Krieg", "Seven Years' War", 7), E("Zweiter Weltkrieg", "World War II", 6), E("Erster Weltkrieg", "World War I", 4),
    E("Amerikanischer Bürgerkrieg", "American Civil War", 4), E("Regentschaft von Queen Victoria", "Reign of Queen Victoria", 63),
    E("Byzantinisches Reich (395–1453)", "Byzantine Empire (395–1453)", 1058), E("Römische Republik (509–27 v. Chr.)", "Roman Republic (509–27 BC)", 482),
    E("Kanzlerschaft Helmut Kohls", "Helmut Kohl's chancellorship", 16), E("Kanzlerschaft Konrad Adenauers", "Konrad Adenauer's chancellorship", 14),
    E("Berliner Mauer (Bestehen)", "Berlin Wall (existence)", 28), E("Deutsches Kaiserreich (1871–1918)", "German Empire (1871–1918)", 47),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"his-{p}-{n:03d}"

    when = L("Wann geschah es?", "When did it happen?")
    for k, d in enumerate((1, 1, 1, 2, 2, 2, 3, 3, 3)):
        b.card(f, nid("mix"), "HISTORY", d, when, EARLY_LATE, "asc", YEAR, EVENTS, S_EVENTS, years=True, seed=f"mix{k}")
    eras = [("anc", ("in der Antike", "in antiquity"), (2, 3)), ("med", ("im Mittelalter", "in the Middle Ages"), (2, 3)),
            ("early", ("in der frühen Neuzeit", "in the early modern period"), (2, 3)), ("c19", ("im 19. Jahrhundert", "in the 19th century"), (2,)),
            ("c20a", ("zwischen 1900 und 1945", "between 1900 and 1945"), (3,)), ("c20b", ("zwischen 1945 und 2000", "between 1945 and 2000"), (1, 2)),
            ("c21", ("im 21. Jahrhundert", "in the 21st century"), (1,))]
    for era, label, diffs in eras:
        for k, d in enumerate(diffs):
            b.card(f, nid(era), "HISTORY", d, L(f"Wann geschah es {label[0]}?", f"When did it happen {label[1]}?"), EARLY_LATE, "asc", YEAR,
                   flt(EVENTS, era=era), S_EVENTS, years=True, seed=f"{era}{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("de"), "HISTORY", d, L("Wann geschah es in der deutschen Geschichte?", "When did it happen in German history?"), EARLY_LATE, "asc", YEAR,
               flt(EVENTS, de_hist=True), S_DE, years=True, seed=f"de{k}")
    born = L("In welchem Jahr wurde die Person geboren?", "In which year was the person born?")
    groups = [(None, born, (1, 1, 2, 3)), (["music", "pop"], L("Wann wurde der Musiker bzw. die Musikerin geboren?", "When was the musician born?"), (2, 3)),
              (["sci"], L("Wann wurde die Forscherin bzw. der Forscher geboren?", "When was the scientist born?"), (2, 3)),
              (["lit"], L("Wann wurde die Autorin bzw. der Autor geboren?", "When was the writer born?"), (2,)),
              (["art"], L("Wann wurde die Künstlerin bzw. der Künstler geboren?", "When was the artist born?"), (3,)),
              (["pol"], L("Wann wurde die Herrscherin bzw. der Politiker geboren?", "When was the ruler or politician born?"), (1, 2)),
              (["tech", "film", "phil"], L("Wann wurde die Person geboren (Technik, Film, Philosophie)?", "When was the person born (technology, film, philosophy)?"), (3,))]
    for g, q, diffs in groups:
        entries = attr(PERSONS, "born") if g is None else attr(PERSONS, "born", group=g)
        for k, d in enumerate(diffs):
            b.card(f, nid("born"), "HISTORY", d, q, EARLY_LATE, "asc", YEAR, entries, S_PERSONS, years=True, seed=f"born{g}{k}")
    bq = L("Wann wurde das Bauwerk fertiggestellt?", "When was the structure completed?")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("build"), "HISTORY", d, bq, EARLY_LATE, "asc", YEAR, BUILDINGS, S_BUILD, years=True, seed=f"build{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("dur"), "HISTORY", d, L("Wie viele Jahre dauerte es?", "How many years did it last?"), SHORT_LONG, "asc", L("Jahre", "years"),
               DURATIONS, S_EVENTS, seed=f"dur{k}")
