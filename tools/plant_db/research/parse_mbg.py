import os,re,json
R={}
F=['Common Name','Type','Family','Native Range','Zone','Height','Spread','Bloom Time','Bloom Description','Sun','Water','Maintenance','Suggested Use','Flower','Attracts','Fruit','Leaf','Tolerate','Invasive','Other']
S=['Culture','Noteworthy Characteristics','Problems','Uses','Garden Uses']
def ft(s):
    n=[float(x) for x in re.findall(r'\d+\.\d+|\d+',s)]
    k=30.48 if 'feet' in s or 'foot' in s else 2.54
    return [round(x*k) for x in n[:2]] if n else None
for f in os.listdir('cache/mbg'):
    if not f.endswith('.txt'): continue
    L=open('cache/mbg/'+f,encoding='utf-8').read().split('\n'); d={'url':L[0][4:]}
    st=next((i for i,l in enumerate(L) if l.startswith('Common Name:')),None)
    if st is None: d['bad']=1; R[f[:-4]]=d; continue
    i=st
    while i<len(L):
        m=re.match(r'([A-Z][A-Za-z ]+):\s*(.*)',L[i])
        if m and m.group(1) in F:
            v=m.group(2).strip()
            if not v and i+1<len(L) and not re.match(r'[A-Z][A-Za-z ]+:',L[i+1]): v=L[i+1].strip()
            d[m.group(1)]=v
        if L[i].strip() in S:
            k=L[i].strip(); b=[]; i+=1
            while i<len(L) and L[i].strip() not in S and not L[i].startswith(('Missouri Botanical Garden','Plant Finder','Powered','4344 Shaw','© ')): b.append(L[i].strip()); i+=1
            d[k]=' '.join(b)[:4000]; continue
        i+=1
    if 'Height' in d: d['h_cm']=ft(d['Height'])
    if 'Spread' in d: d['w_cm']=ft(d['Spread'])
    R[f[:-4]]=d
json.dump(R,open('mbg.json','w',encoding='utf-8'),ensure_ascii=False)
import collections
print(len(R),'bad',sum('bad' in v for v in R.values())); print(collections.Counter(k for v in R.values() for k in v))
k='abelia-x-grandiflora'; print(json.dumps(R[k],ensure_ascii=False)[:1800])
