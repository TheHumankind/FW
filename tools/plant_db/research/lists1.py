import json,re,urllib.parse as U
tx=json.load(open('taxa_auto.json',encoding='utf-8'))
def slug(t):
    t=t.lower().replace('×','x').replace('ö','o').replace('ü','u').replace('é','e')
    t=re.sub(r'\b(subsp|var|f)\.','\\1',t); return re.sub(r'[^a-z0-9]+','-',t).strip('-')
nc={u for u in re.findall(r'<loc>https://plants\.ces\.ncsu\.edu/plants/([^/<]+)/',open('idx/ncsu.xml',encoding='utf-8').read())}
json.dump(sorted(nc),open('idx/ncsu_slugs.json','w'))
prim=[];
for v in tx.values():
    if v[0] not in prim: prim.append(v[0])
allt=prim+[t for v in tx.values() for t in v[1:4] if t not in prim]
allt=list(dict.fromkeys(allt))
print('ncsu slugs',len(nc),'taxa',len(prim),len(allt))
with open('raw_gbif.tsv','w',encoding='utf-8') as f:
    for t in allt: f.write(slug(t)+'\thttps://api.gbif.org/v1/species/match?kingdom=Plantae&name='+U.quote(t.replace('× ','×'))+'\n')
hit=0
with open('ncsu.tsv','w') as f:
    for t in allt:
        s=slug(t)
        if s in nc: hit+=1; f.write(s+'\thttps://plants.ces.ncsu.edu/plants/'+s+'/\n')
print('ncsu direct hits',hit,'of',len(allt),'| primaries',sum(slug(t) in nc for t in prim))
with open('pfaf.tsv','w',encoding='utf-8') as f:
    for t in prim:
        b=re.sub(r'\s+(subsp|var|f)\..*','',t).replace('× ','x ')
        if ' ' in b: f.write(slug(t)+'\thttps://pfaf.org/user/Plant.aspx?LatinName='+U.quote_plus(b)+'\n')
