from qdata.common import *

S_RULES = src("Offizielle Regelwerke der Sportverbände (FIFA, FIBA, IHF, ITF, ITTF, FIVB, World Athletics)", "Internationale Sportverbände", 2024,
              "https://www.worldathletics.org/about-iaaf/documents/book-of-rules")
S_OLY = src("Olympische Spiele – Austragungsorte", "Internationales Olympisches Komitee (IOC)", 2024, "https://olympics.com/de/olympische-spiele")
S_WR = src("World Records (Stand 2024)", "World Athletics", 2024, "https://worldathletics.org/records/by-category/world-records")
S_HIST = src("Gründungsdaten von Sportverbänden und Wettbewerben", "Encyclopaedia Britannica", 2024, "https://www.britannica.com/sports")
S_WC = src("FIFA World Cup – frühere Turniere", "FIFA", 2024, "https://www.fifa.com/")
S_STAD = src("Stadionkapazitäten (Stand 2024, Vereins- und Betreiberangaben)", "Vereins-/Betreiberangaben, zusammengestellt", 2024, "https://www.stadiumguide.com/")
S_ATH = src("Biografien der Sportlerinnen und Sportler (Geburtsjahre)", "Olympedia / Encyclopaedia Britannica", 2024, "https://www.olympedia.org/")
S_REC = src("Guinness World Records – sports speed records", "Guinness World Records", 2024, "https://www.guinnessworldrecords.com/")

BALL_DIAM = [
    E("Gymnastikball (Größe M)", "Exercise ball (size M)", 65), E("Basketball", "Basketball", 24.3), E("Fußball", "Football (soccer)", 22),
    E("Handball (Herren)", "Handball (men)", 18.8), E("Baseball", "Baseball", 7.4), E("Tennisball", "Tennis ball", 6.7), E("Billardkugel", "Pool ball", 5.72),
    E("Golfball", "Golf ball", 4.27), E("Tischtennisball", "Table tennis ball", 4.0), E("Murmel (typisch)", "Marble (typical)", 1.6),
    E("Boule-Kugel (typisch)", "Boules ball (typical)", 7.5), E("Wasserball (Herren)", "Water polo ball (men)", 22.0), E("Eishockey-Puck", "Ice hockey puck", 7.62),
    E("Medizinball (3 kg, typisch)", "Medicine ball (3 kg, typical)", 30), E("Squashball", "Squash ball", 4.0),
]
GEAR_WEIGHT = [
    E("Tischtennisball", "Table tennis ball", 2.7), E("Federball", "Shuttlecock", 5.0), E("Golfball", "Golf ball", 45.9), E("Tennisball", "Tennis ball", 58),
    E("Baseball", "Baseball", 145), E("Eishockey-Puck", "Ice hockey puck", 170), E("Fußball", "Football (soccer)", 430), E("Basketball", "Basketball", 600),
    E("Speer (Männer)", "Javelin (men)", 800), E("Diskus (Männer)", "Discus (men)", 2000), E("Kugel (Frauen)", "Shot (women)", 4000),
    E("Kugel (Männer)", "Shot (men)", 7260), E("Bowlingkugel (max.)", "Bowling ball (max.)", 7260), E("Curlingstein", "Curling stone", 19000),
    E("Squashball", "Squash ball", 24), E("Volleyball", "Volleyball", 270),
]
SUMMER = [
    E("St. Louis", "St. Louis", 1904), E("Antwerpen", "Antwerp", 1920), E("Amsterdam", "Amsterdam", 1928), E("Berlin", "Berlin", 1936),
    E("Helsinki", "Helsinki", 1952), E("Melbourne", "Melbourne", 1956), E("Rom", "Rome", 1960), E("Mexiko-Stadt", "Mexico City", 1968),
    E("München", "Munich", 1972), E("Montreal", "Montreal", 1976), E("Moskau", "Moscow", 1980), E("Seoul", "Seoul", 1988),
    E("Barcelona", "Barcelona", 1992), E("Atlanta", "Atlanta", 1996), E("Sydney", "Sydney", 2000), E("Peking (Sommerspiele)", "Beijing (Summer Games)", 2008),
    E("Rio de Janeiro", "Rio de Janeiro", 2016),
]
WINTER = [
    E("Chamonix", "Chamonix", 1924), E("Garmisch-Partenkirchen", "Garmisch-Partenkirchen", 1936), E("Oslo", "Oslo", 1952), E("Squaw Valley", "Squaw Valley", 1960),
    E("Grenoble", "Grenoble", 1968), E("Sapporo", "Sapporo", 1972), E("Sarajevo", "Sarajevo", 1984), E("Calgary", "Calgary", 1988),
    E("Albertville", "Albertville", 1992), E("Lillehammer", "Lillehammer", 1994), E("Nagano", "Nagano", 1998), E("Salt Lake City", "Salt Lake City", 2002),
    E("Turin", "Turin", 2006), E("Vancouver", "Vancouver", 2010), E("Sotschi", "Sochi", 2014), E("Pyeongchang", "Pyeongchang", 2018),
    E("Peking (Winterspiele)", "Beijing (Winter Games)", 2022),
]
DISTANCES = [
    E("Marathon", "Marathon", 42195), E("Halbmarathon", "Half marathon", 21097.5), E("Eine Runde auf der Laufbahn", "One lap of the running track", 400),
    E("American-Football-Feld (mit Endzonen)", "American football field (incl. end zones)", 109.7), E("Eishockeyfeld (Länge)", "Ice hockey rink (length)", 60),
    E("Olympisches Schwimmbecken", "Olympic swimming pool", 50), E("Basketballfeld (Länge)", "Basketball court (length)", 28),
    E("Tennisplatz (Länge)", "Tennis court (length)", 23.77), E("Volleyballfeld (Länge)", "Volleyball court (length)", 18),
    E("Badmintonfeld (Länge)", "Badminton court (length)", 13.4), E("Abstand Elfmeterpunkt–Tor", "Penalty spot to goal", 11),
    E("Tischtennisplatte (Länge)", "Table tennis table (length)", 2.74), E("Abwurflinie beim Darts", "Darts throwing distance", 2.37),
    E("Golfloch (Durchmesser)", "Golf hole (diameter)", 0.108), E("Freiwurflinie Basketball (Abstand zum Korb, ca.)", "Basketball free-throw line (distance, approx.)", 4.6),
]
TEAM = [
    E("Australian Football", "Australian rules football", 18), E("Rugby Union", "Rugby union", 15), E("Fußball", "Football (soccer)", 11),
    E("Baseball", "Baseball", 9), E("Handball", "Handball", 7), E("Volleyball", "Volleyball", 6), E("Basketball", "Basketball", 5),
    E("Beachvolleyball", "Beach volleyball", 2), E("Tennis (Einzel)", "Tennis (singles)", 1), E("Polo", "Polo", 4), E("Rugby League", "Rugby league", 13),
]
RUN_WR = [
    E("100 m (Männer)", "100 m (men)", 9.58), E("100 m (Frauen)", "100 m (women)", 10.49), E("200 m (Männer)", "200 m (men)", 19.19),
    E("200 m (Frauen)", "200 m (women)", 21.34), E("400 m (Männer)", "400 m (men)", 43.03), E("400 m (Frauen)", "400 m (women)", 47.60),
    E("800 m (Männer)", "800 m (men)", 100.91), E("800 m (Frauen)", "800 m (women)", 113.28), E("1500 m (Männer)", "1500 m (men)", 206.0),
    E("5000 m (Männer)", "5000 m (men)", 755.36), E("10 000 m (Männer)", "10,000 m (men)", 1571.0), E("Marathon (Männer)", "Marathon (men)", 7235),
    E("110 m Hürden (Männer)", "110 m hurdles (men)", 12.80),
]
FIELD_WR = [
    E("Hochsprung (Männer)", "High jump (men)", 2.45), E("Weitsprung (Frauen)", "Long jump (women)", 7.52), E("Weitsprung (Männer)", "Long jump (men)", 8.95),
    E("Dreisprung (Männer)", "Triple jump (men)", 18.29), E("Kugelstoßen (Frauen)", "Shot put (women)", 22.63), E("Speerwurf (Frauen)", "Javelin (women)", 72.28),
    E("Diskuswurf (Frauen)", "Discus (women)", 76.80), E("Hammerwurf (Frauen)", "Hammer (women)", 82.98), E("Speerwurf (Männer)", "Javelin (men)", 98.48),
    E("Dreisprung (Frauen)", "Triple jump (women)", 15.74), E("Hammerwurf (Männer)", "Hammer (men)", 86.74),
]
FOUNDED = [
    E("Erstes Wimbledon-Turnier", "First Wimbledon tournament", 1877), E("Hamburger SV gegründet", "Hamburger SV founded", 1887),
    E("Basketball erfunden", "Basketball invented", 1891), E("IOC gegründet", "IOC founded", 1894), E("Volleyball erfunden", "Volleyball invented", 1895),
    E("DFB gegründet", "German Football Association founded", 1900), E("Erste Tour de France", "First Tour de France", 1903),
    E("FIFA gegründet", "FIFA founded", 1904), E("Borussia Dortmund gegründet", "Borussia Dortmund founded", 1909),
    E("Erste Fußball-Weltmeisterschaft", "First FIFA World Cup", 1930), E("NBA gegründet (als BAA)", "NBA founded (as BAA)", 1946),
    E("Erste Formel-1-Weltmeisterschaft", "First Formula 1 World Championship", 1950), E("Europapokal der Landesmeister startet", "European Cup begins", 1955),
    E("Fußball-Bundesliga startet", "Bundesliga begins", 1963), E("Erster Super Bowl", "First Super Bowl", 1967), E("Erster New-York-Marathon", "First New York City Marathon", 1970),
    E("Erster Berlin-Marathon", "First Berlin Marathon", 1974), E("Erster Ironman auf Hawaii", "First Ironman in Hawaii", 1978),
    E("Erste Paralympische Spiele", "First Paralympic Games", 1960), E("Erste Olympische Spiele der Neuzeit", "First modern Olympic Games", 1896),
]
WORLD_CUP = [
    E("Uruguay wird erster Weltmeister", "Uruguay become the first world champions", 1930), E("Italien gewinnt den ersten Titel", "Italy win their first title", 1934),
    E("„Wunder von Bern“: Deutschland Weltmeister", "\"Miracle of Bern\": Germany world champions", 1954), E("Brasilien gewinnt den ersten Titel", "Brazil win their first title", 1958),
    E("England wird Weltmeister", "England become world champions", 1966), E("Deutschland gewinnt im eigenen Land", "Germany win on home soil", 1974),
    E("Argentinien gewinnt den ersten Titel", "Argentina win their first title", 1978), E("Italien wird zum dritten Mal Weltmeister", "Italy win their third title", 1982),
    E("Maradona führt Argentinien zum Titel", "Maradona leads Argentina to the title", 1986), E("Deutschland gewinnt in Rom", "Germany win in Rome", 1990),
    E("Frankreich gewinnt den ersten Titel", "France win their first title", 1998), E("Brasilien gewinnt den fünften Titel", "Brazil win their fifth title", 2002),
    E("Spanien wird erstmals Weltmeister", "Spain become world champions for the first time", 2010), E("Deutschland gewinnt in Rio", "Germany win in Rio", 2014),
    E("Frankreich wird in Russland Weltmeister", "France win in Russia", 2018), E("Argentinien gewinnt in Katar", "Argentina win in Qatar", 2022),
]
STADIUMS = [
    E("Narendra-Modi-Stadion (Ahmedabad)", "Narendra Modi Stadium (Ahmedabad)", 132000), E("Michigan Stadium", "Michigan Stadium", 107601),
    E("Melbourne Cricket Ground", "Melbourne Cricket Ground", 100024), E("Wembley-Stadion", "Wembley Stadium", 90000),
    E("Signal Iduna Park (Dortmund)", "Signal Iduna Park (Dortmund)", 81365), E("Allianz Arena (München)", "Allianz Arena (Munich)", 75024),
    E("Volksparkstadion (Hamburg)", "Volksparkstadion (Hamburg)", 57000), E("Millerntor-Stadion (Hamburg)", "Millerntor Stadium (Hamburg)", 29546),
    E("Stadion An der Alten Försterei (Berlin)", "Stadion An der Alten Försterei (Berlin)", 22012), E("Maracanã (Rio de Janeiro)", "Maracanã (Rio de Janeiro)", 78838),
    E("Weserstadion (Bremen)", "Weserstadion (Bremen)", 42100), E("Wildparkstadion (Karlsruhe)", "Wildparkstadion (Karlsruhe)", 34302),
]
RACES = [
    E("Tour de France (Gesamtstrecke, ca.)", "Tour de France (total distance, approx.)", 3400), E("Paris–Roubaix (ca.)", "Paris–Roubaix (approx.)", 260),
    E("Ironman: Radstrecke", "Ironman: bike leg", 180.25), E("Marathon", "Marathon", 42.195), E("Olympischer Triathlon: Radstrecke", "Olympic triathlon: bike leg", 40),
    E("Halbmarathon", "Half marathon", 21.0975), E("10-km-Volkslauf", "10 km fun run", 10), E("Ironman: Schwimmstrecke", "Ironman: swim leg", 3.86),
    E("Olympischer Triathlon: Schwimmstrecke", "Olympic triathlon: swim leg", 1.5), E("Eine Stadionrunde", "One stadium lap", 0.4),
    E("Skilanglauf: längste olympische Strecke", "Cross-country skiing: longest Olympic distance", 50), E("Rennsteiglauf (Supermarathon, ca.)", "Rennsteiglauf (ultra, approx.)", 73.5),
]
EQUIP_HEIGHT = [
    E("Tischtennisnetz", "Table tennis net", 0.1525), E("Tennisnetz (Mitte)", "Tennis net (centre)", 0.914), E("Hürde (110 m Hürden)", "Hurdle (110 m hurdles)", 1.067),
    E("Badmintonnetz (Mitte)", "Badminton net (centre)", 1.524), E("Handballtor", "Handball goal", 2.0), E("Volleyballnetz (Frauen)", "Volleyball net (women)", 2.24),
    E("Volleyballnetz (Männer)", "Volleyball net (men)", 2.43), E("Basketballkorb", "Basketball hoop", 3.05), E("Sprungturm (Turmspringen)", "Diving platform", 10),
    E("Schwebebalken (Turnen)", "Balance beam (gymnastics)", 1.25), E("Reck (Turnen)", "High bar (gymnastics)", 2.8),
]
ATHLETES = [
    E("Max Schmeling", "Max Schmeling", 1905), E("Jesse Owens", "Jesse Owens", 1913), E("Uwe Seeler", "Uwe Seeler", 1936), E("Pelé", "Pelé", 1940),
    E("Muhammad Ali", "Muhammad Ali", 1942), E("Franz Beckenbauer", "Franz Beckenbauer", 1945), E("Michael Jordan", "Michael Jordan", 1963),
    E("Boris Becker", "Boris Becker", 1967), E("Steffi Graf", "Steffi Graf", 1969), E("Tiger Woods", "Tiger Woods", 1975), E("Dirk Nowitzki", "Dirk Nowitzki", 1978),
    E("Roger Federer", "Roger Federer", 1981), E("Cristiano Ronaldo", "Cristiano Ronaldo", 1985), E("Usain Bolt", "Usain Bolt", 1986),
    E("Lionel Messi", "Lionel Messi", 1987), E("Simone Biles", "Simone Biles", 1997), E("Babe Ruth", "Babe Ruth", 1895), E("Katarina Witt", "Katarina Witt", 1965),
    E("Diego Maradona", "Diego Maradona", 1960), E("Kylian Mbappé", "Kylian Mbappé", 1998),
]
BALL_SPEED = [
    E("Badminton-Smash (Rekord)", "Badminton smash (record)", 565), E("Pelota-Ball (Rekord)", "Pelota ball (record)", 302), E("Tennis-Aufschlag (Rekord)", "Tennis serve (record)", 263),
    E("Speedski (Rekord)", "Speed skiing (record)", 255), E("Fußball-Schuss (Rekord, ca.)", "Football shot (record, approx.)", 211),
    E("Eishockey-Schlagschuss (Rekord)", "Ice hockey slapshot (record)", 175.7), E("Baseball-Wurf (Rekord)", "Baseball pitch (record)", 169),
    E("Ski-Abfahrt (Weltcup-Rekord, ca.)", "Downhill skiing (World Cup record, approx.)", 161.9), E("Usain Bolt (Spitzentempo)", "Usain Bolt (top speed)", 44.7),
    E("Schwimmen (50 m Freistil, Weltrekord-Schnitt)", "Swimming (50 m freestyle, world-record average)", 8.6), E("Marathon-Weltrekord (Schnitt)", "Marathon world record (average pace)", 21.0),
    E("Skispringer im Anlauf (ca.)", "Ski jumper on the in-run (approx.)", 95),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"spo-{p}-{n:03d}"

    for k, d in enumerate((1, 1, 2)):
        b.card(f, nid("diam"), "SPORT", d, L("Wie groß ist der Durchmesser?", "How large is the diameter?"), SMALL_BIG, "asc", L("cm"), BALL_DIAM, S_RULES, seed=f"bd{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("gear"), "SPORT", d, L("Wie schwer ist das Sportgerät?", "How heavy is the sports equipment?"), LIGHT_HEAVY, "asc", L("g"), GEAR_WEIGHT, S_RULES, seed=f"gw{k}")
    for k, d in enumerate((1, 2, 2, 3)):
        b.card(f, nid("summer"), "SPORT", d, L("In welchem Jahr fanden dort Olympische Sommerspiele statt?", "In which year did the city host the Summer Olympics?"),
               EARLY_LATE, "asc", YEAR, SUMMER, S_OLY, years=True, seed=f"su{k}")
    for k, d in enumerate((2, 3, 3)):
        b.card(f, nid("winter"), "SPORT", d, L("In welchem Jahr fanden dort Olympische Winterspiele statt?", "In which year did the place host the Winter Olympics?"),
               EARLY_LATE, "asc", YEAR, WINTER, S_OLY, years=True, seed=f"wi{k}")
    for k, d in enumerate((1, 1, 2)):
        b.card(f, nid("dist"), "SPORT", d, L("Wie lang ist die Strecke bzw. das Spielfeld?", "How long is the distance or the playing field?"), SHORT_LONG, "asc",
               L("m"), DISTANCES, S_RULES, seed=f"di{k}")
    b.card(f, nid("team"), "SPORT", 1, L("Wie viele Spieler einer Mannschaft stehen gleichzeitig auf dem Feld?", "How many players of one team are on the field at once?"),
           FEW_MANY, "asc", L("Spieler", "players"), TEAM, S_RULES)
    for k, d in enumerate((2, 3)):
        b.card(f, nid("run"), "SPORT", d, L("Wie lange dauert der Weltrekord?", "How long is the world record time?"), SHORT_LONG, "asc", L("Sekunden", "seconds"),
               RUN_WR, S_WR, seed=f"rw{k}")
    for k, d in enumerate((2, 3, 3)):
        b.card(f, nid("field"), "SPORT", d, L("Wie weit bzw. hoch ist der Weltrekord?", "How far or high is the world record?"), SHORT_LONG, "asc", L("m"),
               FIELD_WR, S_WR, seed=f"fw{k}")
    for k, d in enumerate((1, 2, 2, 3)):
        b.card(f, nid("found"), "SPORT", d, L("Wann war es so weit?", "When did it happen?"), EARLY_LATE, "asc", YEAR, FOUNDED, S_HIST, years=True, seed=f"fo{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("wc"), "SPORT", d, L("In welchem Jahr war das bei einer Fußball-WM der Männer?", "In which year did this happen at a men's World Cup?"),
               EARLY_LATE, "asc", YEAR, WORLD_CUP, S_WC, years=True, seed=f"wc{k}")
    b.card(f, nid("stad"), "SPORT", 3, L("Wie viele Zuschauer fasst das Stadion?", "How many spectators does the stadium hold?"), FEW_MANY, "asc",
           L("Plätze", "seats"), STADIUMS, S_STAD)
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("race"), "SPORT", d, L("Wie lang ist die Wettkampfstrecke?", "How long is the race distance?"), SHORT_LONG, "asc", L("km"), RACES, S_RULES, seed=f"ra{k}")
    for k, d in enumerate((1, 2)):
        b.card(f, nid("height"), "SPORT", d, L("Wie hoch ist es?", "How high is it?"), LOW_HIGH, "asc", L("m"), EQUIP_HEIGHT, S_RULES, seed=f"eh{k}")
    for k, d in enumerate((1, 2, 2, 3)):
        b.card(f, nid("ath"), "SPORT", d, L("In welchem Jahr wurde die Sportlerin bzw. der Sportler geboren?", "In which year was the athlete born?"),
               EARLY_LATE, "asc", YEAR, ATHLETES, S_ATH, years=True, seed=f"at{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("speed"), "SPORT", d, L("Wie schnell ist es?", "How fast is it?"), SLOW_FAST, "asc", L("km/h"), BALL_SPEED, S_REC, seed=f"bs{k}")
