"""Builds app/src/main/assets/plant_db.json, the bundled plant guide.

Reads groups.txt, care/*.txt, plant_facts.json, overrides.txt, descriptions/*.txt,
descriptions/<language>/*.txt and names.json (format: SCHEMA.md).
A value without a source (check "0") is written as null: the app shows "No data", nothing is guessed.

Run from the repository root:  python -I -X utf8 tools/plant_db/build_plant_db.py
"""
import collections
import json
import re
from pathlib import Path

HERE = Path(__file__).parent
OUT = HERE.parent.parent / "app/src/main/assets/plant_db.json"
SEASONS = ("spring", "summer", "autumn", "winter")

# Which kind of plant a care group is (for the filter) and whether it is mostly kept indoors.
# The file name gives the default, the sets below the exceptions.
FILE_KIND = {"01": ("foliage", True), "02": ("flowering", True), "03": ("flowering", True), "04": ("foliage", True),
             "05": ("succulents", True), "06": ("garden", False), "07": ("garden", False), "08": ("garden", False),
             "09": ("garden", False), "10": ("edible", False), "11": ("edible", False), "12": ("edible", False),
             "13": ("edible", False), "14": ("special", False)}
KIND = {
    "succulents": "cactus opuntia holiday_cactus rhipsalis kalanchoe_paddle",
    "flowering": "anthurium spathiphyllum strelitzia oxalis pelargonium",
    "foliage": "ficus begonia_rex coffee aralia aspidistra dracaena lucky_bamboo sansevieria peperomia "
               "maidenhair button_fern geogenanthus",
    "garden": "palm_out forage fibre tobacco alpine",
}
INDOOR = ("pelargonium maidenhair button_fern geogenanthus flytrap sarracenia darlingtonia drosera nepenthes "
          "pinguicula tillandsia indoor_aquatic").split()
OUTDOOR = "palm_out sempervivum".split()


def span(text):
    """'3-7' -> [3, 7]; '7' -> [7, 7]; numbers may be negative."""
    m = re.fullmatch(r"(-?\d+(?:\.\d+)?)(?:-(-?\d+(?:\.\d+)?))?", text)
    if not m:
        raise ValueError(f"bad range {text!r}")
    a, b = (float(x) if "." in x else int(x) for x in (m[1], m[2] or m[1]))
    return [a, b]


def months(text):
    """'3-4,9-10' -> [[3, 4], [9, 10]]; a range may run over the new year."""
    return [span(p) for p in text.split(",")]


def runs(values):
    """[5, 6, 7, 12, 1] -> [[5, 7], [12, 1]]"""
    s = set(values)
    if len(s) == 12:
        return [[1, 12]]
    out = []
    for a in sorted(m for m in s if (m - 2) % 12 + 1 not in s):
        b = a
        while b % 12 + 1 in s:
            b = b % 12 + 1
        out.append([a, b])
    return out


def rows(path):
    for line in path.read_text(encoding="utf8").splitlines():
        if line.strip() and not line.startswith("#"):
            yield line


def read_care():
    care = {}
    for path in sorted((HERE / "care").glob("*.txt")):
        for line in rows(path):
            if line[0] == "@":
                current = care[line[1:].split("||")[0].strip()] = {"file": path.name[:2]}
            else:
                key, _, rest = line.split("#")[0].strip().partition(" ")
                current[key] = rest.strip()
    return care


def soil(care, facts, over, known):
    ph = facts["ph"] or {}
    value = {"mix": care["soil"], "ph": ph.get("classes") or None, "phRange": ph.get("range")}
    if "ph" in over:
        value["ph"], value["phRange"] = None, span(over["ph"])
    elif not known("ph"):
        value["ph"] = value["phRange"] = None
    return value


def water(text):
    *days, rule = text.replace(" est", "").split()
    return {"rule": rule, **{s: span(d) for s, d in zip(SEASONS, days, strict=True)}, "youngOnly": text.endswith(" est")}


# Hours for a plant whose light level differs from its care group: NC State (full sun 6+, part shade 2-6, shade < 2),
# Almanac (part sun from 4)
CLASS_HOURS = {"sun": [6, None], "sun_part": [4, None], "part": [2, 6], "shade": [0, 2]}


def light(text, facts, known):
    """Hours without their own check are the small ones that follow from an indoor level (0-2 h of direct sun)."""
    level, *hours = text.split()
    own = facts.get("light")
    if own and own != level:
        return {"level": own, "sunHours": CLASS_HOURS[own]}
    return {"level": level, "sunHours": span(hours[0]) if hours and ("hours" not in facts["ck"] or known("hours")) else None}


def pot(text):
    first, *rest = text.split()
    value = dict.fromkeys(("cm", "style", "spacingCm", "containerCm", "containerL"))
    if not first[0].isdigit():
        value["place"] = first
        for token in rest:
            value[{"s": "spacingCm", "w": "containerCm", "c": "containerL"}[token[0]]] = span(token[1:])
    else:
        value.update(place="pot", cm=span(first), style=rest[0])
    return value


def fertilizer(text):
    kind, *rest = text.split()
    value = {"type": kind, "everyDays": None, "timesPerYear": None, "months": []}
    if rest:
        if rest[0].endswith("/y"):
            value["timesPerYear"] = span(rest[0][:-2])
        else:
            value["everyDays"] = span(rest[0])
        value["months"] = months(rest[1])
    return value


def pruning(text, known):
    if not known("pkind"):
        return None
    when, kinds, *note = text.split()
    kinds = [k for k in kinds.split(",")]
    return {"kinds": kinds, "months": [] if when == "0" else months(when), "afterBloom": bool(note)}


def repotting(text):
    kind, *rest = text.split()
    value = {"kind": kind, "everyYears": None, "months": [], "note": None}
    if rest:
        value["everyYears"] = span(rest[0]) if rest[0] not in ("-", "0") else None
        value["months"] = months(rest[1]) if rest[1] != "-" else []
        value["note"] = rest[2] if len(rest) > 2 else None
    return value


def bloom(facts, over):
    if "bloom" in over:
        text = over["bloom"]
        return {"kind": text, "months": [], "indoor": False} if text.isalpha() \
            else {"kind": "months", "months": months(text), "indoor": False}
    own = facts["bloom"]
    return own and {"kind": own["kind"], "months": runs(own.get("months", [])), "indoor": own.get("indoor", False)}


def temperature(text, facts, over, known):
    optimum, *floor = text.split()
    value = {"optimum": span(optimum), "min": None, "minKind": None}
    if "tmin" in over:
        *kind, degrees = over["tmin"].split()
        if degrees != "-":
            value.update(min=int(degrees), minKind=kind[0] if kind else "keep")
    elif floor:
        value.update(min=int(floor[0]), minKind="keep")
    elif known("tmin"):
        value.update(min=facts["tmin"], minKind="survives" if facts["tmin"] < 0 else "keep")
    return value


def size(facts, over, known):
    def own(key):
        if key in over:
            return None if over[key] == "-" else span(over[key])
        return facts[key] if known(key) else None

    height, indoor = own("h"), facts.get("hin")
    # an indoor height above the plant's own maximum was read from the wrong sentence
    return {"height": height, "spread": own("w"), "indoorHeight": indoor if indoor and height and indoor <= height[1] else None}


def toxicity(facts, over):
    value = {}
    for who, given in zip(("adults", "children", "animals"), over.get("tox", "").split() or (None,) * 3):
        check, _, sites = facts["ck"]["tox_" + who]
        level = given or (facts["tox"][who] if check != "0" else None)
        # one site that lists no harm is not enough to call a plant safe
        if level == "safe" and (given or check != "2+"):
            level = "not_listed"
        value[who] = level
    value["pets"] = [p for p in ("cats", "dogs", "horses") if facts["tox"]["pets"].get(p)]
    if "pets" in over:
        value["animals"], *value["pets"] = over["pets"].split()
    value["causes"] = facts["tox"]["cause"] if any(v not in (None, "safe", "not_listed") for v in value.values()
                                                   if isinstance(v, (str, type(None)))) else []
    return value


def main():
    care = read_care()
    facts = json.loads((HERE / "plant_facts.json").read_text(encoding="utf8"))
    names = json.loads((HERE / "names.json").read_text(encoding="utf8"))
    over = collections.defaultdict(dict)
    for line in rows(HERE / "overrides.txt"):
        plant, field, value = [x.strip() for x in line.split("|")[:3]]
        assert plant in facts, plant
        over[plant][field] = value
    texts = {}
    for path in (HERE / "descriptions").glob("*.txt"):
        for line in rows(path):
            plant, en, ru = [x.strip() for x in line.split("|")]
            texts[plant] = {"en": en, "ru": ru}
    for folder in sorted(p for p in (HERE / "descriptions").iterdir() if p.is_dir()):  # one folder per translation
        translated = [[x.strip() for x in line.split("|")] for path in folder.glob("*.txt") for line in rows(path)]
        assert sorted(plant for plant, _ in translated) == sorted(texts), folder.name
        for plant, text in translated:
            texts[plant][folder.name] = text

    out, gaps = [], collections.defaultdict(list)
    for plant in names:  # keeps the order of the names list
        f, o = facts[plant], over[plant]
        c = care[f["group"]]
        known = lambda key: f["ck"].get(key, ("0",))[0] != "0"
        kind, indoor = FILE_KIND[c["file"]]
        kind = next((k for k, groups in KIND.items() if f["group"] in groups.split()), kind)
        record = {
            "id": plant, "name": names[plant]["name"], "latin": names[plant]["latin"], "description": texts[plant],
            "group": kind,
            "houseplant": (indoor or f["group"] in INDOOR) and f["group"] not in OUTDOOR,
            "soil": soil(c, f, o, known), "water": water(c["water"]), "light": light(c["light"], f, known),
            "pot": pot(c["pot"]), "diseases": f.get("dis") or c["dis"].split(),
            "fertilizer": fertilizer(o.get("fert", c["fert"])), "pruning": pruning(c["prune"], known),
            "repotting": repotting(c["repot"]), "bloom": bloom(f, o),
            "temperature": temperature(c["temp"], f, o, known), "size": size(f, o, known),
            "toxicity": toxicity(f, o), "difficulty": c["ease"],
        }
        for path, value in {
            "soil.ph": record["soil"]["ph"] or record["soil"]["phRange"], "light.sunHours": record["light"]["sunHours"],
            "pruning": record["pruning"], "bloom": record["bloom"], "temperature.min": record["temperature"]["min"],
            "size.height": record["size"]["height"], "size.spread": record["size"]["spread"],
            **{"toxicity." + w: record["toxicity"][w] for w in ("adults", "children", "animals")},
        }.items():
            if value is None:
                gaps[path].append(plant)
        assert all(texts[plant].values()) and record["diseases"], plant
        out.append(record)

    assert len(out) == len(facts) == len({r["id"] for r in out})
    OUT.write_text("[\n" + ",\n".join(json.dumps(r, ensure_ascii=False, separators=(",", ":")) for r in out) + "\n]\n",
                   encoding="utf8", newline="\n")
    print(len(out), "plants,", OUT.stat().st_size // 1024, "KB,", len({p for v in gaps.values() for p in v}), "with gaps")
    for path, plants in gaps.items():
        print(f"  {path}: {', '.join(plants)}")


if __name__ == "__main__":
    main()
