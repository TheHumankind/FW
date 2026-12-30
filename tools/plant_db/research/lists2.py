import json,re,urllib.parse as U
exec(open('code/lists1.py',encoding='utf-8').read().split("nc={u")[0])
prim=list(dict.fromkeys(v[0] for v in tx.values()))
with open('raw_mbgs.tsv','w',encoding='utf-8') as f:
    for t in prim:
        b=re.sub(r'\s+(subsp|var|f)\..*','',t).replace('× ','')
        f.write(slug(t)+'\thttps://plantfinder.mobot.org/PlantFinderListResults.aspx?basic='+U.quote(b)+'\n')
