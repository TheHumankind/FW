import os,re,json,csv
out={}
for f in os.listdir('cache/pfaf'):
    if not f.endswith('.txt'): continue
    t=open('cache/pfaf/'+f,encoding='utf-8').read(); r={}
    m=re.search(r'is an? ([^.]{3,120}?) growing to ([\d.]+) ?(m|cm)[^.]*?(?: by ([\d.]+) ?(m|cm)[^.]*?)?(?: at an? (\w+) rate)?\.',t)
    if m: r['habit']=m.group(1); r['h_m']=float(m.group(2))/(100 if m.group(3)=='cm' else 1); r['w_m']=(float(m.group(4))/(100 if m.group(5)=='cm' else 1)) if m.group(4) else None; r['rate']=m.group(6)
    m=re.search(r'in flower (?:from )?([A-Z][a-z]+)(?: to ([A-Z][a-z]+))?',t); r['flower']=[x for x in m.groups() if x] if m else None
    m=re.search(r'Suitable for: (.*?)\n',t); r['soil']=m.group(1)[:330] if m else None
    m=re.search(r'\n(It can(?:not)? grow in [^\n]*)',t); r['light']=m.group(1)[:260] if m else None
    m=re.search(r'Known Hazards\n(.*?)\nHabitats',t,re.S); r['haz']=re.sub(r'\[[^\]]*\]','',m.group(1)).strip()[:400] if m else None
    m=re.search(r'USDA hardiness\n([\d\-]+)',t); r['zone']=m.group(1) if m else None
    m=re.search(r'\nCultivation details\n(.*?)\n(?:References|Propagation|Plant Propagation)',t,re.S); r['cult']=m.group(1)[:1800] if m else None
    if any(r.values()): out[f[:-4]]=r
json.dump(out,open('pfaf.json','w',encoding='utf-8'),ensure_ascii=False)
print('pfaf',len(out),{k:sum(bool(r.get(k)) for r in out.values()) for k in('h_m','flower','soil','light','haz','zone','cult')})
eco={}
for r in csv.DictReader(open('probe/ecocrop.csv',encoding='utf-8')): eco[r['ScientificName'].strip().lower()]=r
json.dump(eco,open('ecocrop.json','w',encoding='utf-8'),ensure_ascii=False); print('ecocrop',len(eco))
