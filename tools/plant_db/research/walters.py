"""walters.py: Walters Gardens culture sheets -> walters.json [{id,name,url,grow:[lo,hi] C,nights,hold,ph,pests,moist,light}]"""
import re,json,glob
f2c=lambda f:round((f-32)*5/9)
O=[]
for p in sorted(glob.glob('cache/walters/*.txt')):
    L=open(p,encoding='utf-8').read().split('\n')
    if 'error.php' in L[0] or len(L)<6: continue
    n=L[1].strip(); d={}; cur=None
    for l in L[4:]:
        l=l.strip()
        if re.match(r'^[A-Z][A-Za-z&/().? ]{2,30}:$',l): cur=l[:-1]; d.setdefault(cur,[]); continue
        if cur: d[cur].append(l)
    g=' '.join(d.get('Growing Temperature',[])); r=None
    m=re.search(r'(\d{2})\s?°?\s?F?\s?(?:-|–|to)\s?(\d{2})\s?(?:°|degrees)?',g)
    if m and int(m.group(1))>=40: r=[f2c(int(m.group(1))),f2c(int(m.group(2)))]
    elif (m:=re.search(r'(\d{2})\s?(?:°|degrees)',g)): r=[f2c(int(m.group(1)))]*2
    O.append(dict(id=p[-8:].split('/')[-1].split('\\')[-1][:-4],name=n,url=L[0][4:],grow=r,raw=g[:140],ph=' '.join(d.get('Soil PH',[]))[:20],pests=' '.join(d.get('Pests & Diseases',[]))[:400],moist=' '.join(d.get('Moisture',[]))[:160],light=' '.join(d.get('Lighting',[]))[:100]))
json.dump(O,open('walters.json','w',encoding='utf-8'),ensure_ascii=False)
print(len(O),'sheets',sum(1 for x in O if x['grow']),'with temperature')
print(' ; '.join(f"{x['name']}={x['grow']}" for x in O if x['grow'])[:7000])
