"""rhs.json: structured fields of the cached RHS plant pages"""
import os,re,json,collections
ST=['Position','Soil Types','Max Height','Max Spread','Moisture','pH','Aspect','Exposure','Hardiness','Drought Resistance','Colour & Scent','Botanical Details','Family','Native to GB/Ireland','Foliage','Habit','Potentially harmful','Genus','Name Status','Plant Range','How to Grow','Cultivation','Propagation','Suggested planting locations and garden types','Pruning','Pests','Diseases','Grow','Size','Growing Conditions','Time to Maturity','Buy plants from RHS Plants and support the work of the RHS','Other common names','Synonyms','RHS Recommended','RHS Recommended: for People & Planet','Season','Join the RHS','Family']
SS=set(ST); H={'H1A':15,'H1B':10,'H1C':5,'H2':1,'H3':-5,'H4':-10,'H5':-15,'H6':-20,'H7':-25}
SEA={'spring':(3,5),'summer':(6,8),'autumn':(9,11),'winter':(12,2)}
def seas(txt):
    """months of bloom named in a description"""
    M=set()
    def one(p,s):
        a,b=SEA[s]; L=[a,a%12+1,(a+1)%12+1]
        return {'early':L[:1],'mid':L[1:2],'mid-':L[1:2],'late':L[2:],None:L}[p]
    t=txt.lower()
    for m in re.finditer(r'(?:from )?(early|mid-?|late)?[ -]*(spring|summer|autumn|winter)?\s*(to|until|and|or|into|through to|-|–)\s*(early|mid-?|late)?[ -]*(spring|summer|autumn|winter)',t):
        p1,s1,j,p2,s2=m.groups(); s1=s1 or s2
        if not p1 and not m.group(2): continue
        fx=lambda p:'mid' if p and p.startswith('mid') else p
        a=one(fx(p1),s1); b=one(fx(p2),s2)
        if j in('and','or') : M|=set(a)|set(b)
        else:
            x=a[0]; n=0
            while n<12:
                M.add(x); n+=1
                if x==b[-1]: break
                x=x%12+1
    if not M:
        for m in re.finditer(r'(early|mid-?|late)?[ -]*(spring|summer|autumn|winter)',t):
            p=m.group(1); M|=set(one('mid' if p and p.startswith('mid') else p,m.group(2)))
        if re.search(r'all year|year[- ]round|throughout the year',t): M=set(range(1,13))
    return sorted(M)
R={}
for f in os.listdir('cache/rhs'):
    m=re.match(r'p(\d+)-(.*)\.txt$',f)
    if not m: continue
    L=open('cache/rhs/'+f,encoding='utf8').read().split('\n'); url=L[0][4:].strip()
    try: i=L.index('CN Collection name')
    except ValueError: i=0
    L=[x.strip() for x in L[i:]]; v={'url':url,'slug':m.group(2)}
    def block(h,start=0,stop=SS,mx=8):
        for j in range(start,len(L)):
            if L[j]==h:
                o=[]
                for x in L[j+1:j+1+mx]:
                    if x in stop: break
                    o.append(x)
                return ' '.join(o),j
        return '',-1
    g=next((j for j,x in enumerate(L) if x=='Growing Conditions'),0); h2g=next((j for j,x in enumerate(L) if x=='How to Grow'),0)
    pos=next((j for j,x in enumerate(L) if x=='Position'),0)
    d=[x for x in L[:pos] if len(x)>60 and not x.startswith(('RHS','Buy','Showing','bloody'))]; dd=[x for x in d if re.search(r'\b(leaves|flowers?|perennial|shrub|tree|annual|climber|succulent|cactus|fern|grass|bulb|foliage|stems?|cultivar|plant|palm|herb)\b',x)]
    v['desc']=dd[-1] if dd else ''
    v['pos']=block('Position',g)[0] or block('Position')[0]
    for k,h in(('h','Max Height'),('w','Max Spread')):
        t=block(h)[0]; n=[float(x) for x in re.findall(r'\d+(?:\.\d+)?',t)]
        if n and 'metre' in t: v[k]=[round(x*100) for x in (n if len(n)>1 else [n[0],n[0]])][:2]; v[k+'t']=t
    v['moist']=block('Moisture',g)[0]; v['ph']=block('pH',g)[0]; v['time']=block('Time to Maturity')[0]
    hh=next((x for x in L[g:h2g or None] if x in H),None)
    if hh: v['hardy']=hh; v['tmin']=H[hh]
    for k,h in(('fam','Family'),('fol','Foliage'),('hab','Habit'),('harm','Potentially harmful'),('genus','Genus'),('range','Plant Range')):
        t,_=block(h,h2g and next((j for j,x in enumerate(L) if x=='Botanical Details'),0)); v[k]=t
    for k,h in(('cult','Cultivation'),('prune','Pruning'),('pests','Pests'),('dis','Diseases'),('loc','Suggested planting locations and garden types')): v[k]=block(h,h2g,mx=12)[0]
    fl=[s for s in re.split(r'(?<=[.;])\s|,(?=[^,]{40,}$)',v['desc']) if re.search(r'flower|bloom|catkin|spathe|raceme|panicle|spike|umbel|trusses|florets|heads|cymes|blossom|plume',s,re.I)]
    v['bm']=seas(' '.join(fl)) if fl else []
    if not v['bm'] and re.search(r'flower|bloom',v['genus']): v['bmg']=seas(' '.join(s for s in re.split(r'(?<=[.;])\s',v['genus']) if re.search(r'flower|bloom',s,re.I)))
    R[f[:-4]]=v
json.dump(R,open('rhs.json','w',encoding='utf8'),ensure_ascii=False)
print(len(R),{k:sum(bool(v.get(k)) for v in R.values()) for k in('desc','pos','h','w','moist','ph','hardy','fam','harm','genus','range','cult','prune','dis','bm','bmg')})
import random; random.seed(3)
for k in random.sample(sorted(R),9): v=R[k]; print(k,'|',v['pos'],'|',v.get('ht'),v.get('wt'),v.get('hardy'),'|',v['harm'][:120],'|',v['bm'],v.get('bmg'),'|',v['desc'][-160:],'|',v['prune'][:80],'|',v['dis'][:80])
print(collections.Counter(v['prune'][:60] for v in R.values()).most_common(25))
