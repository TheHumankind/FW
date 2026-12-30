"""auto.json: per id, the values every structured source gives for light, size, bloom, pH, zone, upkeep, toxicity (with the page level: species/genus/related)"""
import json,re,collections,os
J=lambda f:json.load(open(f,encoding='utf-8'))
NC,MB,PF,EC,TX,GB=J('ncsu.json'),J('mbg.json'),J('pfaf.json'),J('ecocrop.json'),J('tox.json'),J('gbif.json')
RH=J('rhs.json'); RM=J('rhs_map.json')
nm,mm,taxa=J('ncsu_map.json'),J('mbg_map.json'),J('taxa_auto.json')
norm=lambda s:re.sub(r'[^a-z ]','',re.sub(r'\b(x|subsp|var|f|spp|sp)\b\.?','',s.lower().replace('×',' ').replace('-',' '))).split()
def syn(t):
    r={' '.join(norm(t)[:2])}
    g=GB.get(t) or {}
    for k in('species','canonicalName','accepted','acceptedName','scientificName'):
        v=g.get(k) if isinstance(g,dict) else None
        if isinstance(v,str): r.add(' '.join(norm(v)[:2]))
    return {x for x in r if x}
def level(names,ids):
    """names: page taxon words; ids: taxa of the entry"""
    pg=' '.join(names[:2]); S=set().union(*[syn(t) for t in ids]) if ids else set()
    if pg in S: return 'species'
    g={x.split()[0] for x in S}
    if len(names)==1: return 'genus'
    return 'cogen' if names[0] in g else 'related'
ORDER={'species':0,'genus':1,'cogen':2,'related':3}
ZC={str(z)+h:round(((-60+ (z-1)*10+(5 if h=='b' else 0))-32)*5/9,1) for z in range(1,14) for h in('a','b','')}
MON={m:i+1 for i,m in enumerate(['jan','feb','mar','apr','may','jun','jul','aug','sep','oct','nov','dec'])}
def ftin(s):
    m=re.findall(r'(\d+) ft\. (\d+) in\.',s); return [round((int(a)*12+int(b))*2.54) for a,b in m][:2]
def dims(v):
    o={}
    for x in (v if isinstance(v,list) else [v]):
        for k,t in(('h',r'Height: ([^W]*)'),('w',r'Width: (.*)')):
            m=re.search(t,x)
            if m and ftin(m.group(1)): o[k]=ftin(m.group(1))
    return o
LT={'Full sun':'sun','Partial':'part','Dappled':'dapple','Deep':'shade'}
A={}
for i in taxa:
    T=taxa[i] or []; r=dict(taxa=T,src=[])
    prim=T[:1]
    for slug in nm.get(i) or []:
        v=NC.get(slug); 
        if not v: continue
        L=level(norm(slug.replace('-',' ')),T); d=dict(s='ncsu',k=slug,url=v['url'],lv=L)
        li=v.get('Light'); d['light']=[c for x in (li if isinstance(li,list) else [li or '']) for k,c in LT.items() if x.startswith(k)]
        if v.get('Dimensions'): d.update(dims(v['Dimensions']))
        b=v.get('Flower Bloom Time'); d['bloom']=b if isinstance(b,list) else ([b] if b else [])
        d['ph']=[x.split()[0] for x in (v.get('Soil pH') if isinstance(v.get('Soil pH'),list) else [v.get('Soil pH') or '']) if x]
        z=v.get('USDA Plant Hardiness Zone'); z=', '.join(z) if isinstance(z,list) else (z or ''); z=re.findall(r'\d+[ab]',z)
        if z: d['zmin']=z[0]; d['tmin']=ZC[z[0]]
        d['care']=v.get('Maintenance'); d['grow']=v.get('Growth Rate'); d['tex']=v.get('Soil Texture'); d['dr']=v.get('Soil Drainage')
        p=v.get('Problems') or []; p=p if isinstance(p,list) else [p]
        d['prob']=[x for x in p if re.match(r'(Problem for|Poisonous|Contact Derm|Spines|Weedy|Invasive|Allelo|Frequent)',x)]
        d['ps']=v.get('Poison Severity'); d['pt']=v.get('Poison Toxic Principle'); d['pp']=v.get('Poison Part'); d['psy']=(v.get('Poison Symptoms') or '')[:300] if isinstance(v.get('Poison Symptoms'),str) else v.get('Poison Symptoms')
        d['safe']=re.findall(r'non-?toxic (?:for|to) (?:cats|dogs|horses|humans)',v.get('desc','')+' '+json.dumps(v.get('Landscape Theme') or ''),re.I)[:4]
        d['fam']=v.get('Family'); d['origin']=v.get('Country Or Region Of Origin')
        r['src'].append(d)
    for t in mm.get(i) or []:
        k=re.sub(r'[^a-z0-9]+','-',t.lower().replace('×','x')).strip('-')
        v=MB.get(k)
        if not v: continue
        d=dict(s='mbg',k=k,url=v['url'],lv=level(norm(t),T),light=[c for p,c in(('Full sun','sun'),('part shade','part'),('Part shade','part'),('full shade','shade'),('Full shade','shade')) if p in v.get('Sun','')],h=v.get('h_cm'),w=v.get('w_cm'),water=v.get('Water'),care=v.get('Maintenance'))
        b=v.get('Bloom Time',''); d['bloomtxt']=b; ms=[MON[x.lower()[:3]] for x in re.findall(r'January|February|March|April|May|June|July|August|September|October|November|December',b)]
        if len(ms)==2: a,z=ms; d['months']=[(a-1+j)%12+1 for j in range((z-a)%12+1)]
        elif len(ms)==1: d['months']=ms
        z=re.findall(r'\d+',v.get('Zone',''))
        if z: d['zmin']=z[0]; d['tmin']=ZC[z[0]]
        d['fam']=v.get('Family'); d['origin']=v.get('Native Range'); r['src'].append(d)
    for t in T[:3]:
        k=re.sub(r'[^a-z0-9]+','-',t.lower().replace('×','x')).strip('-'); v=PF.get(k)
        if not v: continue
        d=dict(s='pfaf',k=k,url=v.get('url') or 'https://pfaf.org/user/Plant.aspx?LatinName='+t.replace(' ','+'),lv='species')
        if v.get('h_m'): d['hmax']=round(v['h_m']*100)
        if v.get('w_m'): d['wmax']=round(v['w_m']*100)
        ms=[MON[x.lower()[:3]] for x in (v.get('flower') or [])]
        if len(ms)>=2: d['months']=[(ms[0]-1+j)%12+1 for j in range((ms[-1]-ms[0])%12+1)]
        elif ms: d['months']=ms
        l=v.get('light') or ''; d['light']=[c for p,c in(('no shade','sun'),('semi-shade','part'),('full shade','shade')) if p in l]
        s=v.get('soil') or ''; d['ph']=[c for p,c in(('mildly acid','Acid'),('very acid','Acid'),('neutral','Neutral'),('mildly alkaline','Alkaline'),('very alkaline','Alkaline')) if p in s]; d['soil']=s[:200]
        d['haz']=(v.get('haz') or '')[:260]; z=re.findall(r'\d+',v.get('zone') or '')
        if z: d['zmin']=z[0]; d['tmin']=ZC.get(z[0])
        r['src'].append(d)
    for t in T[:3]:
        v=EC.get(t.lower())
        if v: r['src'].append(dict(s='ecocrop',k=t,lv='species',opt=[v.get('TOPMN'),v.get('TOPMX')],abs=[v.get('TMIN'),v.get('TMAX')],pho=[v.get('PHOPMN'),v.get('PHOPMX')],tex=v.get('TEXT'),dr=v.get('DRA'),li=[v.get('LIOPMN'),v.get('LIOPMX')],killt=v.get('KTMP')))
    for u,name,kind in RM.get(i) or []:
        m=re.search(r'/plants/(\d+)/([^/]+)/',u); k='p%s-%s'%m.groups() if m else None; v=RH.get(k)
        if not v: continue
        d=dict(s='rhs',k=k,url=u,lv=level(norm(name),T),fam=v.get('fam'),origin=v.get('range'))
        d['light']=[c for p,c in(('Full sun','sun'),('Partial shade','part'),('Full shade','shade')) if p in v['pos']]
        if v.get('h'): d['h']=v['h']
        if v.get('w'): d['w']=v['w']
        if v['bm']: d['months']=v['bm']
        elif v.get('bmg'): d['mgen']=v['bmg']
        d['ph']=[c for c in('Acid','Neutral','Alkaline') if c in v['ph']]
        if v.get('hardy'): d['tmin']=v['tmin']; d['hardy']=v['hardy']; d['zmin']=v['hardy']
        d['harm']=v['harm'][:200]; d['prune']=v['prune'][:200]; d['dis']=v['dis'][:200]; d['moist']=v['moist']; d['cult']=v['cult'][:400]; d['loc']=v['loc'][:120]
        r['src'].append(d)
    # toxicity lists
    tx={}
    for t in T:
        for s in syn(t):
            g=s.split()[0]
            for key in(s,g+' spp.',g+' spp',g+' species',g+' sp.',g+' sp',g):
                a=TX['aspca'].get(key)
                if a: tx.setdefault('aspca',{}).setdefault(key,{x:a[x] for x in a if x!='names'})
            for key in(s,g+' spp.'):
                if key in TX['uc']: tx.setdefault('uc',{})[key]=TX['uc'][key][1]
                if key in TX['uc2']: tx.setdefault('uc2',{})[key]=TX['uc2'][key]['effect']
            for st in 'TN':
                for a,b in TX['po'][st]:
                    if b==s or b.split()[0]==g and len(b.split())==1 or b==g+' spp.': tx.setdefault('po',{})[b]=st
    r['tox']=tx; r['src'].sort(key=lambda d:ORDER[d['lv']]); A[i]=r
json.dump(A,open('auto.json','w',encoding='utf-8'),ensure_ascii=False)
def cov(f,n=1):
    return sum(sum(1 for d in r['src'] if f(d))>=n for r in A.values())
good=('species','genus')
for nme,f in dict(light=lambda d:d.get('light'),height=lambda d:d.get('h') or d.get('hmax'),bloom=lambda d:d.get('bloom') or d.get('months'),ph=lambda d:d.get('ph') or (d.get('pho') and d['pho'][0]),zone=lambda d:d.get('zmin'),care=lambda d:d.get('care')).items():
    print(nme,'>=1:',cov(f),'>=2:',cov(f,2),'| own species/genus page >=1:',cov(lambda d:f(d) and d['lv'] in good),'>=2:',cov(lambda d:f(d) and d['lv'] in good,2),'| species >=1:',cov(lambda d:f(d) and d['lv']=='species'))
print('tox lists hit',sum(bool(r['tox']) for r in A.values()),'ncsu problems/safe',sum(any(d.get('prob') or d.get('safe') for d in r['src']) for r in A.values()))
print('no source at all:',[i for i,r in A.items() if not r['src']])
print(collections.Counter(d['lv'] for r in A.values() for d in r['src'])); print('related:',[(i,d['k']) for i,r in A.items() for d in r['src'] if d['lv']=='related'][:60])
