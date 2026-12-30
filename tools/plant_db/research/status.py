import json,sys,collections
R=json.load(open('plant_facts.json',encoding='utf8')); O=collections.defaultdict(set)
for l in open('overrides.txt',encoding='utf8'):
    if l[0]!='#' and '|' in l: i,f=[x.strip() for x in l.split('|')[:2]]; O[i].add(f)
C=collections.defaultdict(collections.Counter); G=collections.defaultdict(list)
for i,o in R.items():
    for f,(c,b,n) in o['ck'].items():
        done=f.split('_')[0] in O[i]
        C[f]['1' if c=='0' and done else c]+=1
        if c=='0' and not done: G[f].append(i)
for f in C: print(f"{f:13}",dict(C[f]))
print('GAPS',{f:(len(v),v[:12]) for f,v in G.items()})
for i in ('oleander','foxglove','sago-palm','tiger-lily','daylilies','daylily','dieffenbachia','tomatoes','tomato','onions','rubber-plant','spider-plant','monstera-deliciosa'):
    if i in R: t=R[i]['tox']; print(i,t['adults'],t['children'],t['animals'],R[i]['ck']['tox_animals'])
gaps='\n'.join(f"- `{f}` ({len(v)}): {', '.join(v)}" for f,v in G.items())
tab='\n'.join('| '+f+' | '+' | '.join(str(C[f][k]) for k in('2+','1','d','n','0'))+' |' for f in C)
open(sys.argv[1],'w',encoding='utf8',newline='\n').write(f"""# Status of the new plant database (2026-12-23): NOT finished

The app still uses the old catalogue; no tracked file was changed.

## Done
- `../backup/plant_catalog_v1/`: backup of the old catalogue with checksums.
- `groups.txt`: 980 plants in 273 care groups. `care/*.txt`: care values of every group.
- `descriptions/*.txt`: 980 descriptions (`id | en | ru`).
- `plant_facts.json`: size, flowering, pH, toxicity, diseases, links and the verification status (`ck`) of every field.
- `overrides.txt`: values of single plants; they win over the group. `plant_facts.json` does not include them yet.
- `manual_evidence.txt`: pages read by eye. `research/`: scripts; `research/data/` (ignored by git): intermediate data.

## Verification status, number of plants
`2+` = two or more sites, `1` = one site (overrides are counted here), `d` = derived by a rule, `n` = follows from the way of growing, not checked, `0` = no source.

| field | 2+ | 1 | d | n | 0 |
|---|---|---|---|---|---|
{tab}

## Gaps: no source yet, do not invent a value
{gaps}

## Next steps
1. Close the gaps above. Find sources again for the single-plant values that are decided but not written: minimum temperature of dates, coconut, pistachio, macadamia, sesame, lentil, chickpea; pot size of coconut, starfruit, contorted hazel, cotton, hemp; difficulty of rubber plant, velvet philodendrons, fiddle-leaf fig, majesty palm.
2. Check: lilies and daylilies as dangerous for cats (needs a source), geogenanthus toxicity (guides disagree), per-plant disease lists, single-source claims in the descriptions.
3. Write ru/en labels of all codes, `sources.json` and `build_plant_db.py`; build `app/src/main/assets/plant_db.json` next to the old catalogue; check that 980 x 14 fields are filled.
4. Review page in Russian and the verification report. Update `SCHEMA.md` and the catalogue paragraph of `CLAUDE.md`.
""")
