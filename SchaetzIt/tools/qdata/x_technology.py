"""Additional technology facts (V3)."""
from qdata.common import *
from qdata import technology as T

S_COMP = src("Unternehmensgeschichte (Gründungsjahre laut Unternehmensangaben)", "Unternehmen, zusammengestellt", 2024, "https://www.britannica.com/money/topic/company")


def build(b, f):
    T.STORAGE.extend([
        E("5,25-Zoll-Diskette (HD)", "5.25-inch floppy disk (HD)", 1228800), E("Lochkarte (80 Spalten)", "Punched card (80 columns)", 80),
        E("Arbeitsspeicher Amiga 500", "Amiga 500 RAM", 524288), E("Arbeitsspeicher ZX Spectrum 48K", "ZX Spectrum 48K RAM", 49152),
        E("SD-Karte 256 GB", "256 GB SD card", 256000000000),
    ])
    T.VOLTAGE.extend([
        E("Knopfzelle CR2032", "CR2032 button cell", 3), E("9-Volt-Block", "9-volt battery", 9), E("Drehstrom (Haushalt)", "Three-phase current (household)", 400),
        E("Mittelspannungsnetz (typisch)", "Medium-voltage grid (typical)", 20000), E("Stromschiene der Berliner U-Bahn", "Berlin U-Bahn conductor rail", 750),
    ])
    T.DATARATE.extend([
        E("LTE (Kategorie 4)", "LTE (category 4)", 150000000), E("NFC (maximal)", "NFC (maximum)", 424000), E("Fernschreiber (Telex)", "Teleprinter (telex)", 50),
        E("HDMI 2.1", "HDMI 2.1", 48000000000),
    ])
    T.WINGSPAN.extend([
        E("Pilatus PC-12", "Pilatus PC-12", 16.3), E("Airbus A400M", "Airbus A400M", 42.4), E("Airbus BelugaXL", "Airbus BelugaXL", 60.3), E("Embraer 190", "Embraer 190", 28.7),
    ])
    T.CHIPS.extend([
        E("Intel 8080 (1974)", "Intel 8080 (1974)", 6000), E("Zilog Z80 (1976)", "Zilog Z80 (1976)", 8500), E("Intel 80486 (1989)", "Intel 80486 (1989)", 1200000),
        E("Intel Core i7 (2008)", "Intel Core i7 (2008)", 731000000), E("Apple M2 (2022)", "Apple M2 (2022)", 20000000000),
    ])
    T.LANGS.extend([
        E("Perl", "Perl", 1987), E("Haskell", "Haskell", 1990), E("Ada", "Ada", 1980), E("R", "R", 1993), E("TypeScript", "TypeScript", 2012), E("SQL", "SQL", 1974),
    ])
    T.CONSOLES.extend([
        E("Magnavox Odyssey", "Magnavox Odyssey", 1972), E("Super Nintendo (Japan)", "Super Nintendo (Japan)", 1990), E("Sega Dreamcast", "Sega Dreamcast", 1998),
        E("Steam Deck", "Steam Deck", 2022), E("Sega Master System", "Sega Master System", 1985), E("Nintendo 3DS", "Nintendo 3DS", 2011),
    ])
    ids = Ids("tec-x")
    companies = [
        E("Zeiss", "Zeiss", 1846), E("Siemens", "Siemens", 1847), E("Nokia", "Nokia", 1865), E("Bosch", "Bosch", 1886), E("Nintendo", "Nintendo", 1889),
        E("Philips", "Philips", 1891), E("Telefunken", "Telefunken", 1903), E("IBM (als CTR)", "IBM (as CTR)", 1911), E("Samsung", "Samsung", 1938),
        E("Sony", "Sony", 1946), E("Intel", "Intel", 1968), E("SAP", "SAP", 1972), E("Microsoft", "Microsoft", 1975), E("Apple", "Apple", 1976),
        E("Huawei", "Huawei", 1987), E("Amazon", "Amazon", 1994), E("Google", "Google", 1998), E("Tesla", "Tesla", 2003), E("Twitter", "Twitter", 2006),
    ]
    series(b, f, ids, "comp", "TECHNOLOGY", L("In welchem Jahr wurde das Unternehmen gegründet?", "In which year was the company founded?"), EARLY_LATE, "asc", YEAR, companies, S_COMP,
           (1, 1, 2), years=True)
