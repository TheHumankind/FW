# Status of the plant database (2026-12-31): in the app, 70 plants have gaps, 33 of them sprouts without a minimum temperature on purpose

The app reads `app/src/main/assets/plant_db.json`; a gap is shown there as "No data".

## Done
- `../backup/plant_catalog_v1/`: backup of the old catalogue with checksums.
- `groups.txt`: 980 plants in 273 care groups. `care/*.txt`: care values of every group.
- `descriptions/*.txt`: 980 descriptions (`id | en | ru`). `descriptions/uk/`, `descriptions/pl/` and `descriptions/be/`: the same 980 in Ukrainian, Polish and Belarusian (`id | text`), translated from the Russian text by hand, not reviewed by a native speaker. A changed description must be changed there too.
- `plant_facts.json`: size, flowering, pH, toxicity, diseases, links and the verification status (`ck`) of every field.
- `overrides.txt`: values of single plants; they win over the group. `build_plant_db.py` applies them.
- `manual_evidence.txt`: pages read by eye. `research/`: scripts; `research/data/` (ignored by git): intermediate data.

## Verification status, number of plants
`2+` = two or more sites, `1` = one site (overrides are counted here), `d` = derived by a rule, `n` = follows from the way of growing, not checked, `0` = no source.

| field | 2+ | 1 | d | n | 0 |
|---|---|---|---|---|---|
| water | 894 | 52 | 26 | 8 | 0 |
| winter | 224 | 114 | 133 | 509 | 0 |
| rule | 976 | 4 | 0 | 0 | 0 |
| fert | 974 | 3 | 3 | 0 | 0 |
| ftype | 972 | 5 | 3 | 0 | 0 |
| repot | 551 | 6 | 0 | 423 | 0 |
| rmon | 965 | 10 | 0 | 0 | 0 |
| pmon | 773 | 29 | 32 | 0 | 0 |
| pkind | 972 | 0 | 0 | 0 | 8 |
| soil | 936 | 0 | 0 | 44 | 0 |
| pot | 729 | 111 | 18 | 122 | 0 |
| dis | 977 | 1 | 0 | 0 | 2 |
| ease | 749 | 0 | 231 | 0 | 0 |
| light | 980 | 0 | 0 | 0 | 0 |
| temp | 961 | 18 | 1 | 0 | 0 |
| tmin | 912 | 65 | 1 | 0 | 2 |
| h | 762 | 215 | 0 | 0 | 3 |
| w | 735 | 242 | 0 | 0 | 3 |
| hin | 68 | 53 | 0 | 0 | 0 |
| bloom | 524 | 269 | 0 | 176 | 11 |
| ph | 707 | 264 | 0 | 0 | 9 |
| tox_adults | 742 | 234 | 0 | 0 | 4 |
| tox_children | 667 | 309 | 0 | 0 | 4 |
| tox_animals | 739 | 237 | 0 | 0 | 4 |
| hours | 730 | 6 | 1 | 0 | 1 |

## Gaps: no source yet, do not invent a value
- `bloom` (11): hoya-callistophylla, hoya-cumingiana, hoya-mathilde, hoya-obovata, bonsai, succulent-aloe-v-black, desert-trees, oil-palm, cashew, nutmeg, rubber-tree-hevea
- `pkind` (8): cymbidium, dendrobium-orchid, vanda-orchid, sempervivum, duckweed, water-hyacinth, water-lettuce, jerusalem-artichoke
- `ph` (9): dendrobium-orchid, vanda-orchid, geogenanthus, welwitschia, air-plants, tillandsia-xerographica, spanish-moss, lichen, resurrection-fern
- `w` (3): corpse-flower, mosses, lichen
- `hours` (1): norfolk-island-pine
- `tmin` (2): mosses, lichen
- `h` (3): mosses, lichen, marimo-moss-ball
- `tox_adults` (4): mosses, lichen, java-moss, sprouts-microgreens
- `tox_children` (4): mosses, lichen, java-moss, sprouts-microgreens
- `tox_animals` (4): mosses, lichen, java-moss, sprouts-microgreens

The table above was made before the overrides; `geogenanthus` and `welwitschia` got sizes and diseases from single pages.

## Disease lists
Counted by words in the sources, so words with a second meaning gave false diseases. Corrected on 2026-12-30 for 225 plants: generic "mold" (gray, sooty, white, leaf mold), "yellows" (shades of yellow), "mosaic" (pattern), "brown patches" (sunburn), 'Red Fire' (a lettuce), curling leaves, scab-like corking of cacti. The rules are in `research/disauto.py`; `mould` is left only for sprouts, microgreens and moss. Early and late blight of celery and lovage are leaf spots, not potato blight.

## Review of 2026-12-31
- Toxicity for animals: the ASPCA list was matched by exact names, so plants listed under a synonym (jade plant, hostas, lemon, oregano, moss rose...) were "safe" or "mild". They are `toxic` now, as every ASPCA match. Citrus fruits and coleus that ASPCA does not list by species went from "safe" to "not_listed". Grapes, cacao and coffee come from the ASPCA page about people foods; tobacco, jessamine, cassava and garlic chives from the pages in `overrides.txt` (search summaries, the pages were not opened).
- Minimum temperature of annuals: USDA zones of an annual say where it can be grown, not what frost it survives. Ten annuals and parsley-like herbs have the RHS hardiness now. Without an RHS value and still from the zones: cool-season-annuals, dusty-miller, pansy, statice.
- Sprouts and microgreens have no minimum temperature: they grow in a tray indoors.
- Names: 39 groups of different plants were shown under one name in ru, uk, pl or be; `SpeciesJsonTest` keeps them apart. About 30 misspelled or wrong names were corrected. Where no common name is known, the Latin epithet is kept (`Бутелуа Curtipendula`).

## Next steps
1. Close the gaps above.
2. Check: geogenanthus toxicity (guides disagree), string-of-rubies (one source), per-plant disease lists, single-source claims in the descriptions. The pages behind "dangerous for cats" of lilies and daylilies (FDA, ASPCApro) are known from search summaries only and still have to be opened.
3. Labels were translated by hand and not reviewed by native speakers.
4. Descriptions in uk, pl and be.
5. Sizes were checked on 2026-12-30: about 125 plants had the size of their genus, care group or a climbing relative (microgreens 70-400 cm, self-heading philodendrons 5-9 m). They now have their own values in `overrides.txt`, mostly from search summaries (the pages were not opened); many cultivar sizes come from shop pages. "-" there means no source and is shown as "No data": the spread of sprouts and of a few other plants. For the PFAF rows only a maximum is known, so typical = max. Entries named after a whole genus (banana, amaranth, gladiolus...) keep the genus size on purpose.
