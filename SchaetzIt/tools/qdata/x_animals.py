"""Additional animal facts (V3)."""
from qdata.common import *
from qdata import animals as A

S_DIVE = src("Tauchzeiten von Meeressäugern und Vögeln (Studien und Übersichten)", "Encyclopaedia Britannica / Schorr et al., PLOS ONE 2014", 2024, "https://www.britannica.com/animal/cetacean")
S_TEETH = src("Gebisse der Säugetiere und anderer Tiere (Zahnformeln)", "Animal Diversity Web, University of Michigan", 2024, "https://animaldiversity.org/")
S_MIG = src("Tierwanderungen – Strecken (Studien und Übersichten)", "National Geographic / Egevang et al., PNAS 2010", 2024, "https://www.nationalgeographic.com/animals")


def build(b, f):
    A.RECORD_AGE.extend([
        E("Grönlandhai (geschätzt)", "Greenland shark (estimated)", 392), E("Laysanalbatros „Wisdom“ (mind., 2024)", "Laysan albatross \"Wisdom\" (at least, 2024)", 73),
        E("Kuh „Big Bertha“", "Cow \"Big Bertha\"", 48), E("Gorilla „Fatou“ (2024)", "Gorilla \"Fatou\" (2024)", 67),
    ])
    A.LENGTH.extend([
        E("Wolf", "Wolf", 1.3), E("Igel", "Hedgehog", 0.25), E("Flusspferd", "Hippopotamus", 4.0), E("Rotfuchs (ca.)", "Red fox (approx.)", 0.7),
    ])
    A.BRAIN.extend([E("Schwertwal (Orca, ca.)", "Orca (approx.)", 6000), E("Schaf", "Sheep", 140)])
    ids = Ids("ani-x")
    dive = [
        E("Mensch (untrainiert, ca.)", "Human (untrained, approx.)", 1), E("Eisbär (Rekord, ca.)", "Polar bear (record, approx.)", 3), E("Flusspferd", "Hippopotamus", 5),
        E("Großer Tümmler", "Bottlenose dolphin", 8), E("Mensch (Apnoe-Weltrekord)", "Human (breath-hold world record)", 11.5), E("Biber", "Beaver", 15),
        E("Seekuh", "Manatee", 20), E("Kaiserpinguin (Rekord)", "Emperor penguin (record)", 27), E("Weddellrobbe", "Weddell seal", 80),
        E("Pottwal", "Sperm whale", 90), E("See-Elefant", "Elephant seal", 120), E("Cuvier-Schnabelwal (Rekord)", "Cuvier's beaked whale (record)", 222),
    ]
    series(b, f, ids, "dive", "ANIMALS", L("Wie lange kann das Tier höchstens tauchen?", "How long can the animal dive at most?"), SHORT_LONG, "asc",
           L("Minuten", "minutes"), dive, S_DIVE, (2, 3))
    teeth = [
        E("Großer Ameisenbär", "Giant anteater", 0), E("Hausmaus", "House mouse", 16), E("Kaninchen", "Rabbit", 28), E("Hauskatze", "Cat", 30),
        E("Mensch (Erwachsener)", "Human (adult)", 32), E("Pferd (Hengst)", "Horse (stallion)", 40), E("Hund", "Dog", 42), E("Hausschwein", "Pig", 44),
        E("Opossum", "Opossum", 50), E("Nilkrokodil (ca.)", "Nile crocodile (approx.)", 66), E("Großer Tümmler (ca.)", "Bottlenose dolphin (approx.)", 88),
        E("Weißer Hai (sichtbare Zähne, ca.)", "Great white shark (visible teeth, approx.)", 300), E("Weinbergschnecke (Raspelzähnchen, ca.)", "Roman snail (radula teeth, approx.)", 14000),
    ]
    series(b, f, ids, "teeth", "ANIMALS", L("Wie viele Zähne hat das Tier?", "How many teeth does the animal have?"), FEW_MANY, "asc", L("Zähne", "teeth"), teeth, S_TEETH, (1, 2))
    migration = [
        E("Monarchfalter (einfache Strecke, bis zu)", "Monarch butterfly (one way, up to)", 4000), E("Gnu (Rundwanderung Serengeti, ca.)", "Wildebeest (Serengeti circuit, approx.)", 1600),
        E("Karibu (jährlich, bis zu)", "Caribou (yearly, up to)", 5000), E("Weißstorch (einfache Strecke, ca.)", "White stork (one way, approx.)", 10000),
        E("Europäischer Aal (zur Sargassosee, ca.)", "European eel (to the Sargasso Sea, approx.)", 6000), E("Buckelwal (Hin und zurück, ca.)", "Humpback whale (round trip, approx.)", 16000),
        E("Grauwal (Hin und zurück, ca.)", "Grey whale (round trip, approx.)", 20000), E("Küstenseeschwalbe (jährlich, ca.)", "Arctic tern (yearly, approx.)", 70000),
        E("Königslachs im Yukon (flussaufwärts, ca.)", "Chinook salmon in the Yukon (upstream, approx.)", 3000), E("Kranich (einfache Strecke, ca.)", "Common crane (one way, approx.)", 2500),
    ]
    series(b, f, ids, "mig", "ANIMALS", L("Wie weit wandert das Tier?", "How far does the animal migrate?"), NEAR_FAR, "asc", L("km"), migration, S_MIG, (2, 3))
