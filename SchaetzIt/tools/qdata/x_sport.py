"""Additional sport facts (V3)."""
from qdata.common import *

S_CLUBS = src("Vereinschroniken (Gründungsdaten)", "Vereine, zusammengestellt", 2024, "https://www.dfb.de/")


def build(b, f):
    ids = Ids("spo-x")
    clubs = [
        E("Manchester United", "Manchester United", 1878), E("Arsenal", "Arsenal", 1886), E("Hamburger SV", "Hamburger SV", 1887), E("Liverpool FC", "Liverpool FC", 1892),
        E("VfB Stuttgart", "VfB Stuttgart", 1893), E("Juventus Turin", "Juventus", 1897), E("FC Barcelona", "FC Barcelona", 1899), E("FC Bayern München", "FC Bayern Munich", 1900),
        E("Real Madrid", "Real Madrid", 1902), E("FC Schalke 04", "FC Schalke 04", 1904), E("Borussia Dortmund", "Borussia Dortmund", 1909),
        E("VfL Wolfsburg", "VfL Wolfsburg", 1945), E("1. FC Köln", "1. FC Köln", 1948), E("1. FC Union Berlin", "1. FC Union Berlin", 1966),
        E("RB Leipzig", "RB Leipzig", 2009), E("Hertha BSC", "Hertha BSC", 1892), E("Chelsea FC", "Chelsea FC", 1905), E("FC St. Pauli", "FC St. Pauli", 1910),
    ]
    series(b, f, ids, "clubs", "SPORT", L("In welchem Jahr wurde der Fußballverein gegründet?", "In which year was the football club founded?"), EARLY_LATE, "asc", YEAR, clubs, S_CLUBS,
           (1, 2, 3), years=True)
