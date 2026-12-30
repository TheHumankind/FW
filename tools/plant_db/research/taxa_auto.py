import json,re,sys
d=json.load(open(sys.argv[1],encoding='utf-8'))
def split(s):
    out=[];dep=0;cur=''
    for ch in s:
        if ch=='(':dep+=1
        if ch==')':dep=max(0,dep-1)
        if ch==',' and dep==0: out.append(cur);cur=''
        else: cur+=ch
    out.append(cur); return [x.strip() for x in out if x.strip()]
W=r"[a-zéüöè\-]+"
def parse(x):
    res=[];gen=[]
    for it in split(x['commonExamples']):
        it=re.sub(r'^×\s*','',it)
        m=re.match(r"^([A-Z][a-zé]+|[A-Z]\.)\s*(.*)$",it)
        if not m: continue
        g,rest=m.groups()
        if g.endswith('.'):
            c=[y for y in gen if y[0]==g[0]]
            if not c: continue
            g=c[-1]
        else: gen.append(g)
        m=re.match(r"^((?:×\s*)?%s)((?:\s+(?:subsp\.|var\.|f\.)\s+%s)?)"%(W,W),rest)
        sp=''
        if m and m.group(1) not in('spp.','sp','spp','hybrids','cultivars','in','various','some'): sp=(m.group(1)+m.group(2)).strip()
        cv=re.search(r"'([^']+(?:'[a-z][^']*)?)'",rest)
        t=(g+' '+sp).strip()
        if t not in res: res.append(t)
    return res
out={}
for x in d: out[x['id']]=parse(x)
json.dump(out,open('taxa_auto.json','w',encoding='utf-8'),ensure_ascii=False,indent=0)
bad=[k for k,v in out.items() if not v]
print('no taxon:',len(bad),bad)
import collections
g=collections.Counter(v[0] for v in out.values() if v)
print('unique primary',len(g),'unique all',len({t for v in out.values() for t in v}))
one=[k+': '+v[0] for k,v in out.items() if v and ' ' not in v[0]]
print('genus-only primaries',len(one)); print('; '.join(one))
