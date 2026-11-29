"""Additional everyday facts (V3)."""
from qdata.common import *
from qdata import everyday as D


def build(b, f):
    D.COUNTS.extend([
        E("Karten im Tarot", "Cards in a tarot deck", 78), E("Farbflächen eines Zauberwürfels", "Coloured facets of a Rubik's Cube", 54),
        E("Schnittpunkte auf dem Go-Brett", "Intersections on a Go board", 361), E("Steine beim Mahjong", "Mahjong tiles", 144),
        E("Buchstabensteine bei Scrabble (deutsch)", "Letter tiles in Scrabble (German)", 102), E("Karten bei UNO", "UNO cards", 108),
        E("Zungen beim Backgammon", "Points in backgammon", 24), E("Würfel beim Kniffel", "Dice in Yahtzee", 5), E("Kegel beim Kegeln", "Pins in nine-pin bowling", 9),
        E("Karten beim Doppelkopf", "Cards in Doppelkopf", 48),
    ])
    D.POWER.extend([
        E("Mikrowelle (typisch)", "Microwave (typical)", 800), E("Spielkonsole PS5 (max., ca.)", "PS5 console (max., approx.)", 200),
        E("Gaming-PC (ca.)", "Gaming PC (approx.)", 400), E("Schnellladesäule für E-Autos (typisch)", "EV fast charger (typical)", 150000),
        E("Herdplatte (ca.)", "Hob plate (approx.)", 1500),
    ])
    D.LENGTHS.extend([
        E("Zahnstocher", "Toothpick", 6.5), E("Skateboard", "Skateboard", 80), E("Konzertgitarre (ca.)", "Classical guitar (approx.)", 100),
        E("Tennisplatz", "Tennis court", 2377), E("Olympisches Schwimmbecken", "Olympic swimming pool", 5000), E("40-Fuß-Container", "40-foot container", 1219),
    ])
    D.HEIGHTS.extend([
        E("Lkw (zulässige Höhe in Deutschland)", "Lorry (permitted height in Germany)", 4.0), E("Hochspannungsmast (ca.)", "High-voltage pylon (approx.)", 60),
        E("Weihnachtsbaum im Wohnzimmer (ca.)", "Christmas tree in the living room (approx.)", 1.8),
    ])
    D.GERMANY.extend([
        E("Frauenwahlrecht", "Women's suffrage", 1918), E("Bau der Berliner Mauer", "Berlin Wall built", 1961), E("Deutsche Wiedervereinigung", "German reunification", 1990),
        E("Pflegeversicherung", "Long-term care insurance", 1995), E("Wehrpflicht ausgesetzt", "Conscription suspended", 2011),
    ])
