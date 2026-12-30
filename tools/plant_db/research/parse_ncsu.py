import os,json,re,collections
LAB=['Genus','Species','Family','Life Cycle','Country Or Region Of Origin','Edibility','Dimensions','Plant Type','Habit/Form','Growth Rate','Maintenance','Light','Soil Texture','Soil pH','Soil Drainage','Available Space To Plant','Planting Space Diameter','USDA Plant Hardiness Zone','Flower Bloom Time','Flower Color','Flower Description','Problems','Poisonous to Humans','Poison Severity','Poison Symptoms','Poison Toxic Principle','Causes Contact Dermatitis','Poison Part','Resistance To Challenges','Recommended Propagation Strategy','Landscape Location','Woody Plant Leaf Characteristics','Fruit Description','Leaf Description','Stem Description']
out={}
cnt=collections.Counter()
for f in os.listdir('cache/ncsu'):
    if not f.endswith('.txt'): continue
    L=open('cache/ncsu/'+f,encoding='utf-8').read().split('\n'); s=f[:-4]; r={'url':L[0][4:]}
    try: a=len(L)-1-L[::-1].index('Attributes:')
    except ValueError: a=0
    cur=None
    for l in L[a+1:]:
        if l.endswith(':') and len(l)<45: cur=l[:-1]; cnt[cur]+=1; r.setdefault(cur,[]); continue
        if cur: r[cur].append(l)
    # header lists
    head=L[:a]
    for i,l in enumerate(head):
        m=re.search(r'has some common (insect|disease|other plant) problems?:',l)
        if m:
            v=[]
            for x in head[i+1:]:
                if x.endswith(':') or x.startswith('Post this') or 'has some common' in x: break
                v.append(x)
            r['common_'+m.group(1)]=v
    try:
        d=head.index('Description'); e=next((i for i in range(d+1,len(head)) if re.match(r'(See this plant|Profile Video|Cultivars / Varieties|Tags|VIDEO|More information)',head[i])),len(head))
        r['desc']=' '.join(head[d+1:e])
    except ValueError: r['desc']=''
    m=re.search(r'(Insects?,? Diseases?,?[^:]{0,40}:)(.*?)(?=$|VIDEO|Profile)',r['desc']); r['pd']=m.group(2).strip()[:900] if m else ''
    out[s]=r
json.dump(out,open('ncsu.json','w',encoding='utf-8'),ensure_ascii=False)
print(len(out)); print(cnt.most_common(75))
print(sum(bool(r['pd']) for r in out.values()),'with problems text;',sum('common_disease' in r for r in out.values()),'with disease list')
