from qdata.common import *

S_USDA = src("FoodData Central (Nährwerte je 100 g)", "U.S. Department of Agriculture (USDA)", 2024, "https://fdc.nal.usda.gov/")
S_BLS = src("Bundeslebensmittelschlüssel (BLS) – Nährwerte", "Max Rubner-Institut", 2024, "https://www.blsdb.de/")
S_SCOV = src("Scoville-Skala / Guinness-Rekord schärfste Chili", "Guinness World Records / Encyclopaedia Britannica", 2024, "https://www.guinnessworldrecords.com/")
S_BRAND = src("Unternehmens- und Markengeschichte (Herstellerangaben)", "Herstellerangaben, zusammengestellt (z. B. Haus der Geschichte, LeMO)", 2024, "https://www.hdg.de/lemo/")
S_COOK = src("Garen und Lebensmittelsicherheit – Temperaturen", "Bundeszentrum für Ernährung (BZfE)", 2024, "https://www.bzfe.de/")
S_FAO = src("FAOSTAT – Crops and livestock products (Weltproduktion 2022)", "Food and Agriculture Organization of the United Nations (FAO)", 2024, "https://www.fao.org/faostat/")

F = lambda de, en, g, kcal, prot=None, fat=None, sugar=None: {"de": de, "en": en, "g": g, "kcal": kcal, "prot": prot, "fat": fat, "sugar": sugar}
FOODS = [
    F("Apfel", "Apple", "fruit", 52, 0.3, 0.2, 10.4), F("Banane", "Banana", "fruit", 89, 1.1, 0.3, 12.2), F("Orange", "Orange", "fruit", 47, 0.9, 0.1, 9.4),
    F("Erdbeere", "Strawberry", "fruit", 32, 0.7, 0.3, 4.9), F("Wassermelone", "Watermelon", "fruit", 30, 0.6, 0.2, 6.2), F("Weintrauben", "Grapes", "fruit", 69, 0.7, 0.2, 15.5),
    F("Kiwi", "Kiwi", "fruit", 61, 1.1, 0.5, 9.0), F("Mango", "Mango", "fruit", 60, 0.8, 0.4, 13.7), F("Avocado", "Avocado", "fruit", 160, 2.0, 14.7, 0.7),
    F("Datteln (getrocknet)", "Dates (dried)", "fruit", 282, 2.5, 0.4, 63), F("Rosinen", "Raisins", "fruit", 299, 3.1, 0.5, 59), F("Heidelbeeren", "Blueberries", "fruit", 57, 0.7, 0.3, 10.0),
    F("Zitrone", "Lemon", "fruit", 29, 1.1, 0.3, 2.5), F("Kokosnuss (Fruchtfleisch)", "Coconut (flesh)", "fruit", 354, 3.3, 33.5, 6.2), F("Ananas", "Pineapple", "fruit", 50, 0.5, 0.1, 9.9),
    F("Salatgurke", "Cucumber", "veg", 15, 0.7, 0.1, 1.7), F("Tomate", "Tomato", "veg", 18, 0.9, 0.2, 2.6), F("Karotte", "Carrot", "veg", 41, 0.9, 0.2, 4.7),
    F("Brokkoli", "Broccoli", "veg", 34, 2.8, 0.4, 1.7), F("Paprika (rot)", "Red pepper", "veg", 31, 1.0, 0.3, 4.2), F("Kartoffel (gekocht)", "Potato (boiled)", "veg", 87, 1.9, 0.1, 0.9),
    F("Erbsen (grün)", "Green peas", "veg", 81, 5.4, 0.4, 5.7), F("Linsen (gekocht)", "Lentils (cooked)", "veg", 116, 9.0, 0.4, 1.8),
    F("Kichererbsen (gekocht)", "Chickpeas (cooked)", "veg", 164, 8.9, 2.6, 4.8), F("Spinat", "Spinach", "veg", 23, 2.9, 0.4, 0.4), F("Zuckermais", "Sweetcorn", "veg", 86, 3.3, 1.4, 6.3),
    F("Weißbrot", "White bread", "staple", 265, 9.0, 3.2, 5.0), F("Nudeln (gekocht)", "Pasta (cooked)", "staple", 158, 5.8, 0.9, 0.6), F("Reis (gekocht)", "Rice (cooked)", "staple", 130, 2.7, 0.3, 0.1),
    F("Haferflocken", "Rolled oats", "staple", 379, 13.2, 6.5, 1.0), F("Cornflakes", "Cornflakes", "staple", 357, 7.5, 0.4, 10.0), F("Zucker", "Sugar", "staple", 387, 0.0, 0.0, 100),
    F("Honig", "Honey", "staple", 304, 0.3, 0.0, 82), F("Weizenmehl", "Wheat flour", "staple", 364, 10.3, 1.0, 0.3),
    F("Speiseöl", "Cooking oil", "snack", 884, 0.0, 100, 0.0), F("Butter", "Butter", "snack", 717, 0.9, 81, 0.1), F("Mayonnaise", "Mayonnaise", "snack", 680, 1.0, 75, 0.6),
    F("Erdnussbutter", "Peanut butter", "snack", 588, 25, 50, 9.0), F("Walnüsse", "Walnuts", "snack", 654, 15, 65, 2.6), F("Mandeln", "Almonds", "snack", 579, 21, 50, 4.4),
    F("Vollmilchschokolade", "Milk chocolate", "snack", 535, 7.7, 30, 52), F("Kartoffelchips", "Potato crisps", "snack", 536, 7.0, 35, 0.3),
    F("Gummibärchen", "Gummy bears", "snack", 343, 6.9, 0.2, 46), F("Nuss-Nougat-Creme", "Chocolate hazelnut spread", "snack", 539, 6.3, 31, 56.3),
    F("Ketchup", "Ketchup", "snack", 112, 1.0, 0.1, 22), F("Popcorn (ohne Fett)", "Popcorn (air-popped)", "snack", 387, 13, 4.5, 0.9),
    F("Vollmilch", "Whole milk", "dairy", 64, 3.4, 3.6, 4.8), F("Magerquark", "Low-fat quark", "dairy", 67, 12, 0.3, 4.0), F("Gouda", "Gouda", "dairy", 356, 25, 27, 2.2),
    F("Parmesan", "Parmesan", "dairy", 431, 38, 29, 0.9), F("Hühnerei", "Chicken egg", "dairy", 155, 13, 11, 1.1), F("Hähnchenbrust", "Chicken breast", "meat", 165, 31, 3.6, 0.0),
    F("Lachs", "Salmon", "meat", 208, 20, 13, 0.0), F("Thunfisch (in Wasser)", "Tuna (in water)", "meat", 116, 26, 0.8, 0.0), F("Schweinebauch", "Pork belly", "meat", 518, 9.3, 53, 0.0),
    F("Tofu", "Tofu", "meat", 76, 8.0, 4.8, 0.6), F("Salami", "Salami", "meat", 380, 22, 32, 1.0),
]
DRINKS = [
    E("Cola", "Cola", 42), E("Orangensaft", "Orange juice", 45), E("Bier", "Beer", 43), E("Rotwein", "Red wine", 85), E("Apfelschorle", "Apple spritzer", 24),
    E("Kakao (mit Milch)", "Cocoa (with milk)", 77), E("Kaffee (schwarz)", "Coffee (black)", 2), E("Vollmilch", "Whole milk", 64), E("Smoothie (Frucht, typisch)", "Fruit smoothie (typical)", 55),
    E("Sahne (30 %)", "Cream (30 %)", 292), E("Kokosmilch", "Coconut milk", 197), E("Tee (ungesüßt)", "Tea (unsweetened)", 1), E("Hafermilch", "Oat milk", 46),
]
SCOVILLE = [
    E("Reines Capsaicin", "Pure capsaicin", 16000000), E("Pepper X (Rekord 2023)", "Pepper X (2023 record)", 2690000), E("Carolina Reaper", "Carolina Reaper", 1641000),
    E("Bhut Jolokia", "Bhut jolokia", 1000000), E("Habanero", "Habanero", 200000), E("Thai-Chili", "Thai chilli", 75000), E("Cayennepfeffer", "Cayenne pepper", 40000),
    E("Jalapeño", "Jalapeño", 5000), E("Poblano", "Poblano", 1500), E("Peperoncini (Friggitelli)", "Pepperoncini", 300), E("Gemüsepaprika", "Bell pepper", 0),
    E("Serrano", "Serrano", 15000),
]
BRANDS = [
    E("Lindt (Gründung)", "Lindt (founded)", 1845), E("Heinz Tomatenketchup", "Heinz tomato ketchup", 1876), E("Coca-Cola", "Coca-Cola", 1886),
    E("Leibniz-Keks", "Leibniz biscuit", 1891), E("Pepsi", "Pepsi", 1893), E("Milka", "Milka", 1901), E("Toblerone", "Toblerone", 1908),
    E("Ritter Sport (Gründung)", "Ritter Sport (founded)", 1912), E("Haribo (Gründung)", "Haribo (founded)", 1920), E("Club-Mate", "Club-Mate", 1924),
    E("Snickers", "Snickers", 1930), E("KitKat", "KitKat", 1935), E("Fanta", "Fanta", 1940), E("Ferrero (Gründung)", "Ferrero (founded)", 1946),
    E("Currywurst (Berlin)", "Currywurst (Berlin)", 1949), E("Bounty", "Bounty", 1951), E("Nutella", "Nutella", 1964), E("Big Mac", "Big Mac", 1967),
    E("Capri-Sonne", "Capri-Sun", 1969), E("Erster Starbucks (Seattle)", "First Starbucks (Seattle)", 1971), E("Kinder Überraschung", "Kinder Surprise", 1974),
    E("Ben & Jerry's", "Ben & Jerry's", 1978), E("Red Bull", "Red Bull", 1987), E("Bionade", "Bionade", 1995), E("Coca-Cola Zero", "Coca-Cola Zero", 2005),
    E("Sachertorte (erfunden)", "Sachertorte (created)", 1832), E("Pizza Margherita (Überlieferung)", "Pizza Margherita (tradition)", 1889),
    E("Eis am Stiel (Popsicle)", "Ice lolly (Popsicle)", 1905), E("Nescafé (Instantkaffee)", "Nescafé (instant coffee)", 1938), E("Pringles", "Pringles", 1968),
]
COOK_TEMP = [
    E("Gefrierschrank", "Freezer", -18), E("Kühlschrank (empfohlen, max.)", "Fridge (recommended max.)", 7), E("Butter schmilzt (ca.)", "Butter melts (approx.)", 32),
    E("Steak „medium“ (Kerntemperatur)", "Steak \"medium\" (core temperature)", 56), E("Hähnchen durchgegart (Kerntemperatur)", "Chicken cooked through (core temperature)", 75),
    E("Wasser kocht (Meereshöhe)", "Water boils (sea level)", 100), E("Zucker karamellisiert (ca.)", "Sugar caramelises (approx.)", 160),
    E("Frittierfett (typisch)", "Deep-frying oil (typical)", 175), E("Brot backen (typisch)", "Baking bread (typical)", 230), E("Neapolitanischer Pizzaofen", "Neapolitan pizza oven", 450),
    E("Tiefkühlen schockgefroren (Industrie, ca.)", "Industrial blast freezing (approx.)", -40), E("Schokolade schmilzt im Mund (ca.)", "Chocolate melts in the mouth (approx.)", 34.0),
]
PIECE_WEIGHT = [
    E("Wassermelone", "Watermelon", 5000), E("Ananas", "Pineapple", 1500), E("Hokkaido-Kürbis", "Hokkaido pumpkin", 1200), E("Weißkohl (Kopf)", "White cabbage (head)", 1800),
    E("Mango", "Mango", 300), E("Apfel", "Apple", 150), E("Banane (ohne Schale)", "Banana (peeled)", 120), E("Kiwi", "Kiwi", 75), E("Hühnerei (Größe M)", "Chicken egg (medium)", 58),
    E("Erdbeere", "Strawberry", 12), E("Weintraube", "Grape", 5), E("Heidelbeere", "Blueberry", 1.0), E("Reiskorn", "Grain of rice", 0.02),
]
PRODUCTION = [
    E("Zuckerrohr", "Sugar cane", 1922), E("Mais", "Maize", 1163), E("Weizen", "Wheat", 808), E("Kartoffeln", "Potatoes", 375), E("Tomaten", "Tomatoes", 186),
    E("Bananen", "Bananas", 135), E("Äpfel", "Apples", 96), E("Kaffee (Rohkaffee)", "Coffee (green)", 10.7), E("Kakaobohnen", "Cocoa beans", 5.9),
    E("Sojabohnen", "Soybeans", 349), E("Zwiebeln (trocken)", "Onions (dry)", 111), E("Hopfen", "Hops", 0.12),
]
VITC = [
    E("Acerola-Kirsche", "Acerola cherry", 1700), E("Hagebutte", "Rose hip", 1250), E("Sanddorn", "Sea buckthorn", 450), E("Schwarze Johannisbeere", "Blackcurrant", 180),
    E("Paprika (rot)", "Red pepper", 140), E("Brokkoli", "Broccoli", 90), E("Erdbeere", "Strawberry", 60), E("Orange", "Orange", 50), E("Apfel", "Apple", 12),
    E("Banane", "Banana", 9), E("Gurke", "Cucumber", 3), E("Kartoffel (roh)", "Potato (raw)", 20),
]
PORTIONS = [
    E("Gummibärchen (Tüte, 200 g)", "Gummy bears (200 g bag)", 686), E("Tafel Vollmilchschokolade (100 g)", "Bar of milk chocolate (100 g)", 535),
    E("Big Mac", "Big Mac", 563), E("Liter Cola", "Litre of cola", 420), E("Croissant", "Croissant", 230), E("Bier (0,5 l)", "Beer (0.5 l)", 215),
    E("Banane (mittelgroß)", "Banana (medium)", 105), E("Hühnerei (Größe M)", "Chicken egg (medium)", 78), E("Apfel (mittelgroß)", "Apple (medium)", 72),
    E("Gurke (ganze, 400 g)", "Cucumber (whole, 400 g)", 60), E("Tasse schwarzer Kaffee", "Cup of black coffee", 2), E("Pizza Margherita (ganze, ca.)", "Whole Margherita pizza (approx.)", 900),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"foo-{p}-{n:03d}"

    kq = L("Wie viele Kilokalorien stecken in 100 Gramm?", "How many kilocalories are in 100 grams?")
    for k, d in enumerate((1, 1, 1, 2, 2, 2, 3, 3)):
        b.card(f, nid("kcal"), "FOOD", d, kq, FEW_MANY, "asc", L("kcal"), attr(FOODS, "kcal"), S_USDA if k % 2 == 0 else S_BLS, seed=f"kc{k}")
    for g, label, diffs in [(["fruit", "veg"], ("Obst und Gemüse", "fruit and vegetables"), (2, 3)), (["snack", "staple"], ("Grundnahrungsmittel und Snacks", "staples and snacks"), (1, 2))]:
        for k, d in enumerate(diffs):
            b.card(f, nid("kcal"), "FOOD", d, L(f"Wie viele Kilokalorien stecken in 100 Gramm ({label[0]})?", f"How many kilocalories are in 100 grams ({label[1]})?"),
                   FEW_MANY, "asc", L("kcal"), attr(FOODS, "kcal", g=g), S_USDA, seed=f"kcg{label[0]}{k}")
    for k, d in enumerate((1, 2)):
        b.card(f, nid("drink"), "FOOD", d, L("Wie viele Kilokalorien stecken in 100 Millilitern?", "How many kilocalories are in 100 millilitres?"), FEW_MANY, "asc",
               L("kcal"), DRINKS, S_USDA, seed=f"dr{k}")
    for key, q, unit, diffs in [
        ("prot", L("Wie viel Eiweiß steckt in 100 Gramm?", "How much protein is in 100 grams?"), L("g"), (1, 2, 3)),
        ("fat", L("Wie viel Fett steckt in 100 Gramm?", "How much fat is in 100 grams?"), L("g"), (1, 2, 3)),
        ("sugar", L("Wie viel Zucker steckt in 100 Gramm?", "How much sugar is in 100 grams?"), L("g"), (1, 2, 3)),
    ]:
        entries = [e for e in attr(FOODS, key) if e["v"] > 0] if key != "sugar" else attr(FOODS, key)
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "FOOD", d, q, FEW_MANY, "asc", unit, entries, S_USDA, seed=f"{key}{k}")
    for k, d in enumerate((2, 3)):
        b.card(f, nid("scov"), "FOOD", d, L("Wie scharf ist es (Scoville-Grad)?", "How hot is it (Scoville heat units)?"), (L("mild", "mild"), L("scharf", "hot")),
               "asc", L("Scoville"), SCOVILLE, S_SCOV, seed=f"sc{k}")
    for k, d in enumerate((1, 1, 2, 2, 3, 3)):
        b.card(f, nid("brand"), "FOOD", d, L("Wann wurde es erfunden bzw. gegründet?", "When was it invented or founded?"), EARLY_LATE, "asc", YEAR,
               BRANDS, S_BRAND, years=True, seed=f"br{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("cook"), "FOOD", d, L("Welche Temperatur ist es?", "Which temperature is it?"), COLD_HOT, "asc", L("°C"), COOK_TEMP, S_COOK, seed=f"ck{k}")
    for k, d in enumerate((1, 2, 3)):
        b.card(f, nid("piece"), "FOOD", d, L("Wie schwer ist ein typisches Stück?", "How heavy is a typical piece?"), LIGHT_HEAVY, "asc", L("g"), PIECE_WEIGHT, S_BLS, seed=f"pw{k}")
    b.card(f, nid("prod"), "FOOD", 3, L("Wie viel wird davon weltweit pro Jahr geerntet (2022)?", "How much of it is harvested worldwide per year (2022)?"),
           SMALL_LARGE_NUM, "asc", L("Mio. Tonnen", "million tonnes"), PRODUCTION, S_FAO)
    b.card(f, nid("vitc"), "FOOD", 3, L("Wie viel Vitamin C steckt in 100 Gramm?", "How much vitamin C is in 100 grams?"), SMALL_LARGE_NUM, "asc", L("mg"), VITC, S_BLS)
    for k, d in enumerate((2, 3)):
        b.card(f, nid("portion"), "FOOD", d, L("Wie viele Kilokalorien hat die Portion?", "How many kilocalories does the portion have?"), FEW_MANY, "asc", L("kcal"),
               PORTIONS, S_USDA, seed=f"po{k}")
