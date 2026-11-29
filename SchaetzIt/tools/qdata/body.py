from qdata.common import *

S_ANAT = src("Anatomie des Menschen – Organgewichte und Maße (Lehrbuchwerte)", "Schünke et al., Prometheus Lernatlas der Anatomie (Thieme)", 2022, "https://www.thieme.de/")
S_PHYS = src("Physiologie des Menschen – Normalwerte", "Schmidt/Lang/Heckmann, Physiologie des Menschen (Springer)", 2019, "https://link.springer.com/book/10.1007/978-3-662-56468-4")
S_MET = src("2024 Adult Compendium of Physical Activities (MET-Werte)", "Arizona State University / Herrmann et al.", 2024, "https://pacompendium.com/")
S_NOISE = src("Lärm – typische Schallpegel", "Umweltbundesamt", 2024, "https://www.umweltbundesamt.de/themen/verkehr-laerm/laermwirkung")

ORGANS = [
    E("Steigbügel (kleinster Knochen)", "Stapes (smallest bone)", 0.003), E("Zirbeldrüse", "Pineal gland", 0.15), E("Hirnanhangdrüse", "Pituitary gland", 0.6),
    E("Nebenniere", "Adrenal gland", 5), E("Augapfel", "Eyeball", 7.5), E("Schilddrüse", "Thyroid gland", 25), E("Bauchspeicheldrüse", "Pancreas", 90),
    E("Niere", "Kidney", 150), E("Herz", "Heart", 300), E("Lunge (beide Flügel, ca.)", "Lungs (both, approx.)", 1100), E("Gehirn", "Brain", 1350),
    E("Leber", "Liver", 1500), E("Blut (gesamt, ca.)", "Blood (total, approx.)", 5000), E("Gehirn eines Neugeborenen (ca.)", "Newborn's brain (approx.)", 380),
    E("Herz eines Neugeborenen (ca.)", "Newborn's heart (approx.)", 20), E("Neugeborenes (Durchschnitt)", "Newborn (average)", 3400),
    E("Gebärmutter (ca.)", "Uterus (approx.)", 60), E("Sportlerherz (ca.)", "Athlete's heart (approx.)", 500), E("Augenlinse (ca.)", "Eye lens (approx.)", 0.2)
]
LENGTHS = [
    E("Steigbügel", "Stapes", 0.3), E("Weibliche Harnröhre (ca.)", "Female urethra (approx.)", 4), E("Luftröhre", "Trachea", 11),
    E("Speiseröhre", "Oesophagus", 25), E("Rückenmark", "Spinal cord", 45), E("Oberschenkelknochen", "Thigh bone (femur)", 48),
    E("Neugeborenes (Körperlänge)", "Newborn (body length)", 51), E("Wirbelsäule (ca.)", "Spine (approx.)", 72), E("Dickdarm", "Large intestine", 150),
    E("Dünndarm (ca.)", "Small intestine (approx.)", 600), E("Haarwachstum pro Jahr (ca.)", "Hair growth per year (approx.)", 12),
    E("Schienbein", "Shin bone (tibia)", 37), E("Oberarmknochen", "Upper arm bone (humerus)", 33), E("Durchschnittliche Körpergröße eines Mannes in Deutschland", "Average height of a man in Germany", 180),
    E("Fingernagelwachstum pro Jahr (ca.)", "Fingernail growth per year (approx.)", 3.5), E("Nabelschnur (ca.)", "Umbilical cord (approx.)", 55),
    E("Augapfel (Durchmesser)", "Eyeball (diameter)", 2.4), E("Ohrmuschel (ca.)", "Outer ear (approx.)", 6.5), E("Fuß eines Erwachsenen (ca.)", "Adult foot (approx.)", 26), E("Hand eines Erwachsenen (ca.)", "Adult hand (approx.)", 19), E("Alle Blutgefäße hintereinander (ca. 100.000 km)", "All blood vessels end to end (approx. 100,000 km)", 10000000000)
]
COUNTS = [
    E("Rippen", "Ribs", 24), E("Milchzähne", "Milk teeth", 20), E("Bleibende Zähne", "Permanent teeth", 32), E("Chromosomen in einer Körperzelle", "Chromosomes in a body cell", 46),
    E("Knochen einer Hand", "Bones in one hand", 27), E("Knochen eines Erwachsenen", "Bones of an adult", 206), E("Knochen eines Neugeborenen (ca.)", "Bones of a newborn (approx.)", 300),
    E("Muskeln (ca.)", "Muscles (approx.)", 650), E("Kopfhaare (ca.)", "Hairs on the head (approx.)", 100000), E("Herzschläge pro Minute in Ruhe (ca.)", "Heartbeats per minute at rest (approx.)", 70),
    E("Atemzüge pro Minute in Ruhe (ca.)", "Breaths per minute at rest (approx.)", 15), E("Halswirbel", "Cervical vertebrae", 7), E("Schädelknochen (ca.)", "Skull bones (approx.)", 22),
    E("Nervenzellen im Gehirn (ca.)", "Nerve cells in the brain (approx.)", 86000000000),
    E("Gehörknöchelchen pro Ohr", "Ossicles per ear", 3), E("Herzkammern und Vorhöfe", "Heart chambers and atria", 4),
    E("Lungenbläschen (ca.)", "Alveoli (approx.)", 300000000), E("Schweißdrüsen (ca.)", "Sweat glands (approx.)", 3000000), E("Körperzellen (ca.)", "Body cells (approx.)", 30000000000000), E("Lidschläge pro Tag (ca.)", "Blinks per day (approx.)", 14000), E("Nephrone pro Niere (ca.)", "Nephrons per kidney (approx.)", 1000000)
]
KCAL = [
    E("Schlafen", "Sleeping", 65), E("Fernsehen", "Watching TV", 90), E("Bügeln", "Ironing", 125), E("Spazierengehen (langsam)", "Walking (slow)", 195),
    E("Gehen (5 km/h)", "Walking (5 km/h)", 245), E("Radfahren (gemütlich)", "Cycling (leisurely)", 280), E("Fußball", "Football (soccer)", 490),
    E("Tennis (Einzel)", "Tennis (singles)", 560), E("Schwimmen (Kraul, mittel)", "Swimming (front crawl, moderate)", 600), E("Joggen (8 km/h)", "Jogging (8 km/h)", 580),
    E("Laufen (12 km/h)", "Running (12 km/h)", 800), E("Seilspringen (schnell)", "Rope skipping (fast)", 860), E("Klavierspielen", "Playing the piano", 160),
    E("Kochen", "Cooking", 140), E("Bergwandern", "Mountain hiking", 420), E("Klettern", "Rock climbing", 560),
    E("Tanzen", "Dancing", 315), E("Yoga", "Yoga", 175)
]
NOISE = [
    E("Atemgeräusch (ca.)", "Breathing (approx.)", 10), E("Blätterrauschen", "Rustling leaves", 20), E("Flüstern", "Whispering", 30), E("Kühlschrank", "Fridge", 40),
    E("Normales Gespräch", "Normal conversation", 60), E("Staubsauger", "Vacuum cleaner", 75), E("Starker Straßenverkehr", "Heavy traffic", 85),
    E("Presslufthammer", "Jackhammer", 100), E("Rockkonzert", "Rock concert", 110), E("Schmerzgrenze", "Threshold of pain", 130),
    E("Düsenjet beim Start (in 30 m)", "Jet taking off (at 30 m)", 140), E("Hörschwelle", "Threshold of hearing", 0),
]
DURATIONS = [
    E("Darmpassage der Nahrung (ca.)", "Food passing through the gut (approx.)", 2), E("Erkältung (typisch)", "Common cold (typical)", 7),
    E("Lebensdauer eines Blutplättchens (ca.)", "Lifespan of a platelet (approx.)", 9), E("Erneuerung der Oberhaut (ca.)", "Renewal of the epidermis (approx.)", 28),
    E("Heilung eines Unterarmbruchs (ca.)", "Healing of a broken forearm (approx.)", 42), E("Lebensdauer eines roten Blutkörperchens", "Lifespan of a red blood cell", 120),
    E("Bis ein Baby sein Geburtsgewicht verdoppelt (ca.)", "Until a baby doubles its birth weight (approx.)", 150), E("Schwangerschaft (ab letzter Periode)", "Pregnancy (from last period)", 280),
    E("Bis die ersten Milchzähne durchbrechen (ca.)", "Until the first milk teeth appear (approx.)", 180),
]

S_MED = src("Meilensteine der Medizingeschichte", "Deutsches Medizinhistorisches Museum / Encyclopaedia Britannica", 2024, "https://www.britannica.com/science/history-of-medicine")

MEDICINE = [
    E("Erste Brillen (Italien, ca.)", "First spectacles (Italy, approx.)", 1286), E("Blutkreislauf beschrieben (Harvey)", "Blood circulation described (Harvey)", 1628),
    E("Bakterien unter dem Mikroskop (Leeuwenhoek)", "Bacteria seen under the microscope (Leeuwenhoek)", 1676), E("Pockenimpfung (Jenner)", "Smallpox vaccination (Jenner)", 1796),
    E("Stethoskop (Laennec)", "Stethoscope (Laennec)", 1816), E("Äthernarkose öffentlich vorgeführt", "Ether anaesthesia demonstrated in public", 1846),
    E("Röntgenstrahlen entdeckt", "X-rays discovered", 1895), E("Aspirin", "Aspirin", 1897), E("Blutgruppen entdeckt (Landsteiner)", "Blood groups discovered (Landsteiner)", 1901),
    E("Erstes EKG-Gerät (Einthoven)", "First ECG machine (Einthoven)", 1903), E("Insulin erstmals behandelt", "Insulin first used for treatment", 1922),
    E("Penicillin entdeckt", "Penicillin discovered", 1928), E("DNA-Doppelhelix beschrieben", "DNA double helix described", 1953),
    E("Polio-Impfstoff (Salk) zugelassen", "Polio vaccine (Salk) licensed", 1955), E("Erster implantierter Herzschrittmacher", "First implanted pacemaker", 1958),
    E("Antibabypille (Zulassung USA)", "Contraceptive pill (US approval)", 1960), E("Erste Herztransplantation", "First heart transplant", 1967),
    E("Erste Computertomografie eines Patienten", "First CT scan of a patient", 1971), E("Erstes Retortenbaby", "First IVF baby", 1978),
    E("Menschliches Genom (weitgehend) entschlüsselt", "Human genome (largely) sequenced", 2003), E("Erster mRNA-Impfstoff zugelassen", "First mRNA vaccine approved", 2020),
    E("Erste erfolgreiche Nierentransplantation", "First successful kidney transplant", 1954),
    E("Tuberkulose-Erreger entdeckt (Koch)", "Tuberculosis bacterium discovered (Koch)", 1882), E("Erste Defibrillation am offenen Herzen", "First defibrillation of an open heart", 1947),
    E("Erste Bluttransfusion von Mensch zu Mensch (Blundell)", "First human-to-human blood transfusion (Blundell)", 1818)
]
MICRO = [
    E("Wassermolekül (ca.)", "Water molecule (approx.)", 0.00028), E("DNA-Doppelhelix (Durchmesser)", "DNA double helix (diameter)", 0.002), E("Coronavirus (ca.)", "Coronavirus (approx.)", 0.1),
    E("Bakterium E. coli (Länge)", "E. coli bacterium (length)", 2), E("Blutplättchen", "Platelet", 3), E("Kopf eines Spermiums (ca.)", "Head of a sperm cell (approx.)", 5),
    E("Rotes Blutkörperchen", "Red blood cell", 7.5), E("Weißes Blutkörperchen (ca.)", "White blood cell (approx.)", 12), E("Pollenkorn (typisch, ca.)", "Pollen grain (typical, approx.)", 30),
    E("Menschliches Haar (Dicke, ca.)", "Human hair (thickness, approx.)", 70), E("Eizelle", "Egg cell", 120), E("Hausstaubmilbe (ca.)", "House dust mite (approx.)", 300),
    E("Längster Nervenzellfortsatz (ca. 1 m)", "Longest nerve fibre (approx. 1 m)", 1000000), E("Feiner Sandkorn (ca.)", "Fine grain of sand (approx.)", 200),
]

SPEEDS = [
    E("Fingernagelwachstum", "Fingernail growth", 0.0000000012), E("Haarwachstum", "Hair growth", 0.000000004), E("Spermium (ca.)", "Sperm cell (approx.)", 0.00005),
    E("Blut in den Kapillaren (ca.)", "Blood in the capillaries (approx.)", 0.0005), E("Bissen in der Speiseröhre (ca.)", "Food in the oesophagus (approx.)", 0.04),
    E("Blut in der Aorta (ca.)", "Blood in the aorta (approx.)", 0.3), E("Schmerzsignal in langsamen Nervenfasern (ca.)", "Pain signal in slow nerve fibres (approx.)", 1),
    E("Gehen (5 km/h)", "Walking (5 km/h)", 1.4), E("Usain Bolt (Spitzentempo)", "Usain Bolt (top speed)", 12.4), E("Signal in schnellen Nervenfasern", "Signal in fast nerve fibres", 120),
    E("Ultraschall im Gewebe", "Ultrasound in tissue", 1540),
]


def build(b, f):
    ids = Ids("bod")
    C = "BODY"
    series(b, f, ids, "organ", C, L("Wie schwer ist es (beim Erwachsenen, sofern nicht anders angegeben)?", "How heavy is it (in adults unless stated otherwise)?"), LIGHT_HEAVY, "asc",
           L("g"), ORGANS, S_ANAT, (1, 2, 3))
    series(b, f, ids, "len", C, L("Wie lang ist es?", "How long is it?"), SHORT_LONG, "asc", L("cm"), LENGTHS, S_ANAT, (1, 2, 3))
    series(b, f, ids, "count", C, L("Wie viele sind es?", "How many are there?"), FEW_MANY, "asc", L("Anzahl", "count"), COUNTS, S_ANAT, (1, 2, 2))
    series(b, f, ids, "kcal", C, L("Wie viele Kilokalorien verbraucht eine 70 kg schwere Person pro Stunde?", "How many kilocalories does a 70 kg person burn per hour?"), FEW_MANY, "asc",
           L("kcal"), KCAL, S_MET, (2, 2, 3))
    series(b, f, ids, "dur", C, L("Wie lange dauert es?", "How long does it take?"), SHORT_LONG, "asc", L("Tage", "days"), DURATIONS, S_PHYS, (2, 3))
    series(b, f, ids, "med", C, L("In welchem Jahr war das?", "In which year was that?"), EARLY_LATE, "asc", YEAR, MEDICINE, S_MED, (1, 2, 3), years=True)
    series(b, f, ids, "micro", C, L("Wie groß ist es?", "How large is it?"), SMALL_BIG, "asc", L("µm"), MICRO, S_PHYS, (2, 3, 3))
    series(b, f, ids, "speed", C, L("Wie schnell ist es im bzw. am Körper?", "How fast is it in or on the body?"), SLOW_FAST, "asc", L("m/s"), SPEEDS, S_PHYS, (2, 3))
