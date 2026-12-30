# Plant database v2: format

980 plants x 14 fields. Every value comes from a published source; nothing is copied word for word and nothing is guessed.
The old catalog (`tools/backup/plant_catalog_v1/`) supplies only ids and names.

## How a value gets into the base
1. `groups.txt`: every plant belongs to one care group (273 groups).
2. `care/*.txt`: care that sources describe per genus or crop (soil mix, watering, pot, diseases, fertilizer, pruning, repotting, temperature, upkeep). Read by hand from the cited pages.
3. Structured per-plant data (light, size, bloom months, pH, hardiness, toxicity) from NC State, Missouri Botanical Garden, PFAF, FAO EcoCrop, ASPCA, University of California, National Capital Poison Center.
4. `names.json`: English and Latin names; `descriptions/*.txt`: descriptions (`id | en | ru`), `descriptions/<language>/*.txt`: their translations (`id | text`, a folder must cover every plant).
5. `overrides.txt`: corrections for a single plant.
6. `build_plant_db.py` merges everything into `app/src/main/assets/plant_db.json`.

## Record of `plant_db.json`
Codes are listed with their meaning in `domain/model/SpeciesTraits.kt`; ranges are `[from, to]`, months `[[first, last]]` (Northern Hemisphere, may run over the new year). `null` = no source.

| key | content |
|---|---|
| id, name, latin, description | `description` has `en`, `ru`, `uk`, `pl` and `be`, 1-2 sentences |
| group, houseplant | for the filter and the order of the search |
| soil | `mix`, `ph` (acid, neutral, alkaline), `phRange` |
| water | `rule` (how dry the soil gets), days between waterings per season (`[0, 0]` = no watering), `youngOnly` = the intervals are for young plants |
| light | `level`, `sunHours` a day (`[6, null]` = 6 or more) |
| pot | `place`, then `cm` + `style` for pots or `spacingCm` + `containerCm` / `containerL` for open ground |
| diseases | most common first |
| fertilizer | `type`, `everyDays` or `timesPerYear`, `months` |
| pruning | `kinds`, `months`, `afterBloom`; or null |
| repotting | `kind`, `everyYears`, `months`, `note` |
| bloom | `kind` (months, rare, none, once), `months`, `indoor` = the months are for plants kept indoors; or null |
| temperature | `optimum`, `min`, `minKind` (keep = do not let it get colder, survives = frost it survives), C |
| size | `height` and `spread` as `[typical, max]` (equal when only one figure is known), `indoorHeight`, cm |
| toxicity | `adults`, `children`, `animals`: safe, not_listed (one source, no harm mentioned), mild, toxic, dangerous; `pets`, `causes` |
| difficulty | easy, medium, hard |

## Provenance
`plant_facts.json` has `ck` for every field: `[status, basis, number of sites]`; statuses are explained in `STATUS.md`. Pages read by eye are in `manual_evidence.txt`, sources of single values in `overrides.txt`.
