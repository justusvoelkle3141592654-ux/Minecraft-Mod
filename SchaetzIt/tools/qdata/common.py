"""Helpers shared by the fact tables."""


def L(de, en=None):
    return {"de": de, "en": en if en is not None else de}


def E(de, en, v, note=None, **tags):
    """One fact: German name, English name, value, optional note, tags (filters)."""
    d = {"de": de, "en": en, "v": v}
    if note:
        d["note"] = note
    d.update(tags)
    return d


def src(title, publisher, year=None, url=None):
    s = {"title": title, "publisher": publisher}
    if year:
        s["year"] = year
    if url:
        s["url"] = url
    return s


# common arrow labels
SMALL_BIG = (L("klein", "small"), L("groß", "big"))
LIGHT_HEAVY = (L("leicht", "light"), L("schwer", "heavy"))
EARLY_LATE = (L("früh", "early"), L("spät", "late"))
LOW_HIGH = (L("niedrig", "low"), L("hoch", "high"))
FEW_MANY = (L("wenige", "few"), L("viele", "many"))
SHORT_LONG = (L("kurz", "short"), L("lang", "long"))
SLOW_FAST = (L("langsam", "slow"), L("schnell", "fast"))
NEAR_FAR = (L("nah", "near"), L("fern", "far"))
COLD_HOT = (L("kalt", "cold"), L("heiß", "hot"))
YOUNG_OLD = (L("jung", "young"), L("alt", "old"))
NORTH_SOUTH = (L("Norden", "north"), L("Süden", "south"))
SHALLOW_DEEP = (L("flach", "shallow"), L("tief", "deep"))
CHEAP_EXPENSIVE = (L("günstig", "cheap"), L("teuer", "expensive"))
SMALL_LARGE_NUM = (L("wenig", "little"), L("viel", "a lot"))

YEAR = L("Jahr", "year")


def flt(table, **conds):
    """Filter entries: conds key=value or key=list of values."""
    out = []
    for e in table:
        ok = True
        for k, v in conds.items():
            ev = e.get(k)
            if isinstance(v, (list, tuple, set)):
                if ev not in v:
                    ok = False
            elif ev != v:
                ok = False
        if ok:
            out.append(e)
    return out


def attr(table, key, **conds):
    """Turn a multi-attribute table into entries with v = table[key] (skips missing values)."""
    out = []
    for e in flt(table, **conds):
        if e.get(key) is None:
            continue
        d = dict(e)
        d["v"] = e[key]
        out.append(d)
    return out


class Ids:
    """Card id generator: <prefix>-<part>-<number>."""

    def __init__(self, prefix):
        self.prefix = prefix
        self.n = 0

    def __call__(self, part):
        self.n += 1
        return f"{self.prefix}-{part}-{self.n:03d}"


def series(b, f, ids, part, category, q, labels, order, unit, table, source, diffs=(1, 2, 3), years=False, max_items=10):
    """Several cards from one fact table (the builder keeps them sufficiently different)."""
    for k, d in enumerate(diffs):
        b.card(f, ids(part), category, d, q, labels, order, unit, table, source, years=years, seed=f"{ids.prefix}-{part}-{k}", max_items=max_items)


HEAVY_LIGHT = (L("schwer", "heavy"), L("leicht", "light"))
FAST_SLOW = (L("schnell", "fast"), L("langsam", "slow"))
OLD_NEW = (L("alt", "old"), L("neu", "new"))
