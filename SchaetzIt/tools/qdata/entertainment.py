from qdata.common import *

S_FILM = src("Filmportal / Internet Movie Database – Erstaufführung", "filmportal.de (Deutsches Filminstitut & Filmmuseum) / IMDb", 2024, "https://www.filmportal.de/")
S_MUSIC = src("Discogs – Veröffentlichungsdaten / Werkverzeichnisse", "Discogs / Encyclopaedia Britannica", 2024, "https://www.discogs.com/")
S_BOOK = src("Katalog der Deutschen Nationalbibliothek / Erstausgaben", "Deutsche Nationalbibliothek / Encyclopaedia Britannica", 2024, "https://portal.dnb.de/")
S_TV = src("Fernsehlexikon – Erstausstrahlungen", "fernsehserien.de / Encyclopaedia Britannica", 2024, "https://www.fernsehserien.de/")
S_GAME = src("Spiele- und Videospielgeschichte (Erstveröffentlichung)", "Deutsches Spielearchiv Nürnberg / Computerspielemuseum Berlin", 2024, "https://www.computerspielemuseum.de/")
S_ART = src("Museumsdatenbanken zu den Gemälden (Entstehungsjahr)", "Louvre, MoMA, Rijksmuseum, Nationalmuseum Oslo u. a.", 2024, "https://www.britannica.com/art")
S_COMIC = src("Comic-Geschichte – Erstauftritte der Figuren", "Encyclopaedia Britannica / Verlagsangaben", 2024, "https://www.britannica.com/art/comic-strip")

FILMS = [
    E("Metropolis", "Metropolis", 1927), E("King Kong und die weiße Frau", "King Kong", 1933), E("Vom Winde verweht", "Gone with the Wind", 1939),
    E("Casablanca", "Casablanca", 1942), E("Ist das Leben nicht schön?", "It's a Wonderful Life", 1946), E("Sissi", "Sissi", 1955), E("Psycho", "Psycho", 1960),
    E("James Bond jagt Dr. No", "Dr. No", 1962), E("Mary Poppins", "Mary Poppins", 1964), E("2001: Odyssee im Weltraum", "2001: A Space Odyssey", 1968),
    E("Der Pate", "The Godfather", 1972), E("Der weiße Hai", "Jaws", 1975), E("Krieg der Sterne", "Star Wars", 1977), E("Alien", "Alien", 1979),
    E("Das Boot", "Das Boot", 1981), E("E.T. – Der Außerirdische", "E.T. the Extra-Terrestrial", 1982), E("Die unendliche Geschichte (Film)", "The NeverEnding Story (film)", 1984),
    E("Zurück in die Zukunft", "Back to the Future", 1985), E("Dirty Dancing", "Dirty Dancing", 1987), E("Kevin – Allein zu Haus", "Home Alone", 1990),
    E("Jurassic Park", "Jurassic Park", 1993), E("Forrest Gump", "Forrest Gump", 1994), E("Titanic", "Titanic", 1997), E("Lola rennt", "Run Lola Run", 1998),
    E("Matrix", "The Matrix", 1999), E("Harry Potter und der Stein der Weisen (Film)", "Harry Potter and the Philosopher's Stone (film)", 2001),
    E("Good Bye, Lenin!", "Good Bye, Lenin!", 2003), E("Das Leben der Anderen", "The Lives of Others", 2006), E("Avatar", "Avatar", 2009),
    E("Inception", "Inception", 2010), E("Avengers: Endgame", "Avengers: Endgame", 2019), E("Barbie", "Barbie", 2023), E("Im Westen nichts Neues (Netflix)", "All Quiet on the Western Front (Netflix)", 2022),
]
MUSIC = [
    E("Mozart: Die Zauberflöte", "Mozart: The Magic Flute", 1791), E("Beethoven: 9. Sinfonie", "Beethoven: Symphony No. 9", 1824),
    E("Tschaikowsky: Schwanensee", "Tchaikovsky: Swan Lake", 1877), E("Elvis Presley: Heartbreak Hotel", "Elvis Presley: Heartbreak Hotel", 1956),
    E("Bernstein: West Side Story (Musical)", "Bernstein: West Side Story (musical)", 1957), E("The Beatles: Please Please Me (Album)", "The Beatles: Please Please Me (album)", 1963),
    E("The Rolling Stones: Satisfaction", "The Rolling Stones: Satisfaction", 1965), E("The Beatles: Abbey Road", "The Beatles: Abbey Road", 1969),
    E("John Lennon: Imagine", "John Lennon: Imagine", 1971), E("ABBA: Waterloo (ESC-Sieg)", "ABBA: Waterloo (Eurovision win)", 1974),
    E("Queen: Bohemian Rhapsody", "Queen: Bohemian Rhapsody", 1975), E("AC/DC: Highway to Hell", "AC/DC: Highway to Hell", 1979),
    E("Cats (Musical, London)", "Cats (musical, London)", 1981), E("Michael Jackson: Thriller", "Michael Jackson: Thriller", 1982),
    E("Nena: 99 Luftballons", "Nena: 99 Luftballons", 1983), E("Madonna: Like a Virgin", "Madonna: Like a Virgin", 1984),
    E("Das Phantom der Oper (Musical)", "The Phantom of the Opera (musical)", 1986), E("Nirvana: Nevermind", "Nirvana: Nevermind", 1991),
    E("Spice Girls: Wannabe", "Spice Girls: Wannabe", 1996), E("Britney Spears: …Baby One More Time", "Britney Spears: …Baby One More Time", 1998),
    E("Beyoncé: Crazy in Love", "Beyoncé: Crazy in Love", 2003), E("Lena: Satellite (ESC-Sieg)", "Lena: Satellite (Eurovision win)", 2010),
    E("Psy: Gangnam Style", "Psy: Gangnam Style", 2012), E("Helene Fischer: Atemlos durch die Nacht", "Helene Fischer: Atemlos durch die Nacht", 2013),
    E("Luis Fonsi: Despacito", "Luis Fonsi: Despacito", 2017), E("The Weeknd: Blinding Lights", "The Weeknd: Blinding Lights", 2019),
    E("Taylor Swift: Anti-Hero", "Taylor Swift: Anti-Hero", 2022), E("Hamilton (Musical)", "Hamilton (musical)", 2015),
]
BOOKS = [
    E("Cervantes: Don Quijote (Teil 1)", "Cervantes: Don Quixote (part 1)", 1605), E("Defoe: Robinson Crusoe", "Defoe: Robinson Crusoe", 1719),
    E("Swift: Gullivers Reisen", "Swift: Gulliver's Travels", 1726), E("Goethe: Die Leiden des jungen Werthers", "Goethe: The Sorrows of Young Werther", 1774),
    E("Goethe: Faust I", "Goethe: Faust, Part One", 1808), E("Grimms Kinder- und Hausmärchen", "Grimms' Fairy Tales", 1812), E("Shelley: Frankenstein", "Shelley: Frankenstein", 1818),
    E("Dickens: Oliver Twist", "Dickens: Oliver Twist", 1838), E("Busch: Max und Moritz", "Busch: Max and Moritz", 1865), E("Tolstoi: Krieg und Frieden", "Tolstoy: War and Peace", 1869),
    E("Spyri: Heidi", "Spyri: Heidi", 1880), E("Stevenson: Die Schatzinsel", "Stevenson: Treasure Island", 1883), E("Doyle: Eine Studie in Scharlachrot", "Doyle: A Study in Scarlet", 1887),
    E("Stoker: Dracula", "Stoker: Dracula", 1897), E("Mann: Der Zauberberg", "Mann: The Magic Mountain", 1924), E("Kästner: Emil und die Detektive", "Kästner: Emil and the Detectives", 1929),
    E("Tolkien: Der Hobbit", "Tolkien: The Hobbit", 1937), E("Saint-Exupéry: Der kleine Prinz", "Saint-Exupéry: The Little Prince", 1943),
    E("Lindgren: Pippi Langstrumpf", "Lindgren: Pippi Longstocking", 1945), E("Orwell: 1984", "Orwell: Nineteen Eighty-Four", 1949),
    E("Tolkien: Die Gefährten", "Tolkien: The Fellowship of the Ring", 1954), E("Ende: Jim Knopf und Lukas der Lokomotivführer", "Ende: Jim Button and Luke the Engine Driver", 1960),
    E("Ende: Momo", "Ende: Momo", 1973), E("Ende: Die unendliche Geschichte", "Ende: The Neverending Story", 1979), E("Eco: Der Name der Rose", "Eco: The Name of the Rose", 1980),
    E("Süskind: Das Parfum", "Süskind: Perfume", 1985), E("Rowling: Harry Potter und der Stein der Weisen", "Rowling: Harry Potter and the Philosopher's Stone", 1997),
    E("Funke: Tintenherz", "Funke: Inkheart", 2003), E("Kinney: Gregs Tagebuch", "Kinney: Diary of a Wimpy Kid", 2007), E("Collins: Die Tribute von Panem", "Collins: The Hunger Games", 2008),
]
TV = [
    E("Tagesschau", "Tagesschau", 1952), E("Unser Sandmännchen", "Unser Sandmännchen", 1959), E("Doctor Who", "Doctor Who", 1963),
    E("Raumschiff Enterprise", "Star Trek", 1966), E("Sesamstraße (USA)", "Sesame Street (USA)", 1969), E("Die Sendung mit der Maus", "Die Sendung mit der Maus", 1971),
    E("Die Muppet Show", "The Muppet Show", 1976), E("Dallas", "Dallas", 1978), E("Wetten, dass..?", "Wetten, dass..?", 1981), E("Lindenstraße", "Lindenstraße", 1985),
    E("Die Simpsons", "The Simpsons", 1989), E("Gute Zeiten, schlechte Zeiten", "Gute Zeiten, schlechte Zeiten", 1992), E("Friends", "Friends", 1994),
    E("Big Brother (Deutschland)", "Big Brother (Germany)", 2000), E("Deutschland sucht den Superstar", "Deutschland sucht den Superstar", 2002),
    E("Lost", "Lost", 2004), E("Breaking Bad", "Breaking Bad", 2008), E("Game of Thrones", "Game of Thrones", 2011), E("Stranger Things", "Stranger Things", 2016),
    E("Squid Game", "Squid Game", 2021), E("Tatort", "Tatort", 1970), E("Bonanza", "Bonanza", 1959),
]
GAMES = [
    E("Mensch ärgere Dich nicht", "Mensch ärgere Dich nicht", 1914), E("Monopoly", "Monopoly", 1935), E("Risiko", "Risk", 1957), E("Spiel des Lebens", "The Game of Life", 1960),
    E("Uno", "Uno", 1971), E("Pong", "Pong", 1972), E("Space Invaders", "Space Invaders", 1978), E("Pac-Man", "Pac-Man", 1980), E("Jenga", "Jenga", 1983),
    E("Tetris", "Tetris", 1984), E("Super Mario Bros.", "Super Mario Bros.", 1985), E("The Legend of Zelda", "The Legend of Zelda", 1986),
    E("Die Siedler von Catan", "The Settlers of Catan", 1995), E("Pokémon Rot und Grün", "Pokémon Red and Green", 1996), E("Grand Theft Auto", "Grand Theft Auto", 1997),
    E("Die Sims", "The Sims", 2000), E("World of Warcraft", "World of Warcraft", 2004), E("Wii Sports", "Wii Sports", 2006), E("Minecraft (erste Version)", "Minecraft (first version)", 2009),
    E("Fortnite", "Fortnite", 2017), E("Among Us", "Among Us", 2018), E("Carcassonne", "Carcassonne", 2000), E("Scrabble (als „Criss-Crosswords“, Verkauf)", "Scrabble (sold as Criss-Crosswords)", 1948),
]
ANIMATION = [
    E("Schneewittchen und die sieben Zwerge", "Snow White and the Seven Dwarfs", 1937), E("Pinocchio", "Pinocchio", 1940), E("Bambi", "Bambi", 1942),
    E("Cinderella", "Cinderella", 1950), E("Susi und Strolch", "Lady and the Tramp", 1955), E("Das Dschungelbuch", "The Jungle Book", 1967), E("Aristocats", "The Aristocats", 1970),
    E("Arielle, die Meerjungfrau", "The Little Mermaid", 1989), E("Die Schöne und das Biest", "Beauty and the Beast", 1991), E("Aladdin", "Aladdin", 1992),
    E("Der König der Löwen", "The Lion King", 1994), E("Toy Story", "Toy Story", 1995), E("Shrek", "Shrek", 2001), E("Findet Nemo", "Finding Nemo", 2003),
    E("Ratatouille", "Ratatouille", 2007), E("Oben", "Up", 2009), E("Die Eiskönigin", "Frozen", 2013), E("Zoomania", "Zootopia", 2016), E("Coco", "Coco", 2017),
    E("Encanto", "Encanto", 2021),
]
RUNTIME = [
    E("Toy Story", "Toy Story", 81), E("Der König der Löwen (1994)", "The Lion King (1994)", 88), E("Findet Nemo", "Finding Nemo", 100), E("Psycho", "Psycho", 109),
    E("E.T. – Der Außerirdische", "E.T. the Extra-Terrestrial", 115), E("Jurassic Park", "Jurassic Park", 127), E("Matrix", "The Matrix", 136), E("Avatar", "Avatar", 162),
    E("Der Pate", "The Godfather", 175), E("Titanic", "Titanic", 194), E("Vom Winde verweht", "Gone with the Wind", 238), E("Die Eiskönigin", "Frozen", 102),
    E("Der Herr der Ringe: Die Rückkehr des Königs (Kino)", "The Lord of the Rings: The Return of the King (theatrical)", 201), E("Kurzfilm-Oscar-Grenze (max.)", "Short film Oscar limit (max.)", 40),
    E("Fantasia", "Fantasia", 125), E("Interstellar", "Interstellar", 169), E("Lawrence von Arabien", "Lawrence of Arabia", 222),
]
PAINTINGS = [
    E("Botticelli: Die Geburt der Venus (ca.)", "Botticelli: The Birth of Venus (approx.)", 1485), E("Leonardo: Das letzte Abendmahl (ca.)", "Leonardo: The Last Supper (approx.)", 1495),
    E("Leonardo: Mona Lisa (Beginn, ca.)", "Leonardo: Mona Lisa (begun, approx.)", 1503), E("Michelangelo: Decke der Sixtinischen Kapelle (vollendet)", "Michelangelo: Sistine Chapel ceiling (completed)", 1512),
    E("Rembrandt: Die Nachtwache", "Rembrandt: The Night Watch", 1642), E("Vermeer: Das Mädchen mit dem Perlenohrring (ca.)", "Vermeer: Girl with a Pearl Earring (approx.)", 1665),
    E("Friedrich: Der Wanderer über dem Nebelmeer (ca.)", "Friedrich: Wanderer above the Sea of Fog (approx.)", 1818), E("Hokusai: Die große Welle vor Kanagawa (ca.)", "Hokusai: The Great Wave off Kanagawa (approx.)", 1831),
    E("Monet: Impression, Sonnenaufgang", "Monet: Impression, Sunrise", 1872), E("Van Gogh: Die Sternennacht", "Van Gogh: The Starry Night", 1889),
    E("Munch: Der Schrei", "Munch: The Scream", 1893), E("Klimt: Der Kuss", "Klimt: The Kiss", 1908), E("Dalí: Die Beständigkeit der Erinnerung", "Dalí: The Persistence of Memory", 1931),
    E("Picasso: Guernica", "Picasso: Guernica", 1937), E("Warhol: Campbell's Soup Cans", "Warhol: Campbell's Soup Cans", 1962), E("Dürer: Junger Feldhase", "Dürer: Young Hare", 1502),
]
COMICS = [
    E("Micky Maus (Steamboat Willie)", "Mickey Mouse (Steamboat Willie)", 1928), E("Tim und Struppi", "Tintin", 1929), E("Donald Duck", "Donald Duck", 1934),
    E("Superman", "Superman", 1938), E("Batman", "Batman", 1939), E("Lucky Luke", "Lucky Luke", 1946), E("Die Peanuts", "Peanuts", 1950),
    E("Die Schlümpfe", "The Smurfs", 1958), E("Asterix", "Asterix", 1959), E("Spider-Man", "Spider-Man", 1962), E("Garfield", "Garfield", 1978),
    E("Calvin und Hobbes", "Calvin and Hobbes", 1985), E("Wonder Woman", "Wonder Woman", 1941), E("Die Fantastischen Vier (Marvel)", "Fantastic Four (Marvel)", 1961),
    E("Popeye", "Popeye", 1929), E("Biene Maja (Buch von Bonsels)", "Maya the Bee (book by Bonsels)", 1912), E("Pumuckl (Hörspiel)", "Pumuckl (radio play)", 1962),
]


def build(b, f):
    n = 0

    def nid(p):
        nonlocal n
        n += 1
        return f"ent-{p}-{n:03d}"

    def multi(key, q, labels, unit, table, s, diffs, years=True):
        for k, d in enumerate(diffs):
            b.card(f, nid(key), "ENTERTAINMENT", d, q, labels, "asc", unit, table, s, years=years, seed=f"{key}{k}")

    multi("film", L("Wann kam der Film heraus?", "When was the film released?"), EARLY_LATE, YEAR, FILMS, S_FILM, (1, 1, 1, 2, 2, 2, 3, 3))
    multi("music", L("Wann wurde das Werk veröffentlicht bzw. uraufgeführt?", "When was the work released or premiered?"), EARLY_LATE, YEAR, MUSIC, S_MUSIC, (1, 1, 2, 2, 3, 3))
    multi("book", L("Wann erschien das Buch zum ersten Mal?", "When was the book first published?"), EARLY_LATE, YEAR, BOOKS, S_BOOK, (1, 1, 2, 2, 3, 3, 3))
    multi("tv", L("Wann lief die erste Folge?", "When did the first episode air?"), EARLY_LATE, YEAR, TV, S_TV, (1, 1, 2, 2, 3))
    multi("game", L("Wann erschien das Spiel?", "When was the game released?"), EARLY_LATE, YEAR, GAMES, S_GAME, (1, 1, 2, 3, 3))
    multi("anim", L("Wann kam der Animationsfilm ins Kino?", "When was the animated film released?"), EARLY_LATE, YEAR, ANIMATION, S_FILM, (1, 2, 3))
    multi("runtime", L("Wie lang ist der Film (Kinofassung)?", "How long is the film (theatrical cut)?"), SHORT_LONG, L("Minuten", "minutes"), RUNTIME, S_FILM, (3,), years=False)
    multi("paint", L("Wann entstand das Kunstwerk?", "When was the artwork created?"), EARLY_LATE, YEAR, PAINTINGS, S_ART, (1, 2, 2, 3))
    multi("comic", L("Wann hatte die Figur ihren ersten Auftritt?", "When did the character first appear?"), EARLY_LATE, YEAR, COMICS, S_COMIC, (1, 2, 2, 3))
