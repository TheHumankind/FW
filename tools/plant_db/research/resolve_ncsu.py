import json,re
tx=json.load(open('taxa_auto.json',encoding='utf-8')); nc=set(json.load(open('idx/ncsu_slugs.json'))); gb=json.load(open('gbif.json',encoding='utf-8'))
def slug(t):
    t=t.lower().replace('×','x').replace('ö','o').replace('ü','u').replace('é','e')
    t=re.sub(r'\b(subsp|var|f)\.','\\1',t); return re.sub(r'[^a-z0-9]+','-',t).strip('-')
names={l.split(' | ')[0]:l for l in open('names_dump.txt',encoding='utf-8') if ' | ' in l}
import collections
bye=collections.defaultdict(list)
for s in nc:
    p=s.split('-')
    if len(p)>=2: bye[p[-1] if p[1]=='x' else p[1]].append(s)
res={};un=[]
for i,v in tx.items():
    t=v[0]; s=slug(t); how=None
    if s in nc: res[i]=(s,'direct'); continue
    base=re.sub(r'-(subsp|var|f)-.*','',s)
    if base in nc: res[i]=(base,'species'); continue
    alt=slug(t.replace('× ',''));
    if alt in nc: res[i]=(alt,'nox'); continue
    a=gb.get(s,{}); acc=a.get('species') if a.get('status')=='SYNONYM' else None
    if acc and slug(acc) in nc: res[i]=(slug(acc),'accepted'); continue
    ep=t.split()[-1].lower() if ' ' in t else None
    c=[x for x in bye.get(ep,[]) if len(x.split('-'))<=3] if ep else []
    if c: res[i]=(sorted(c,key=len)[0],'epithet?'); continue
    un.append(i)
json.dump(res,open('ncsu_res.json','w'))
print(collections.Counter(h for _,h in res.values()))
print('EPITHET:'); print('; '.join(f'{i}: {tx[i][0]} ~ {s}' for i,(s,h) in res.items() if h in('epithet?','accepted','nox')))
print('UNRESOLVED',len(un))
for i in un:
    g=tx[i][0].split()[0].lower(); gs=sorted(x for x in nc if x.split('-')[0]==g)
    print(i,'|',tx[i][0],'|',('GENUSPAGE ' if g in nc else ''),' '.join(gs[:7]))
