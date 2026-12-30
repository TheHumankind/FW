"""idpages.json: id -> [[src,key,level]] ; level sp = page about exactly this plant, ge = genus page or another species of the genus page name"""
import json,re,pickle,collections
F=pickle.load(open('facts.pkl','rb')); tax=json.load(open('taxa_auto.json',encoding='utf-8'))
sl=lambda s:re.sub(r'-+','-',re.sub(r"[^a-z0-9]+",'-',s.lower().replace("'",'').replace('×',' x '))).strip('-')
def sing(w):
    if re.search(r'(ss|us|is|ies)$',w): return re.sub(r'ies$','y',w)
    return re.sub(r'(?<=[oxsh])es$|s$','',w)
nm={};ex={}
for l in open('names_dump.txt',encoding='utf-8'):
    p=[x.strip() for x in l.split('|')]
    if len(p)>=2 and not l.startswith('##'): nm[p[0]]=p[1]; ex[p[0]]=p[2] if len(p)>2 else ''
K={}   # normalised key -> page
idx=collections.defaultdict(set)
for (d,k) in F:
    n='-'+re.sub(r'[-_]+','-',re.sub(r'^p\d+-','',k.lower()))+'-'; K[(d,k)]=n
    for w in n.strip('-').split('-'): idx[w].add((d,k)); idx[sing(w)].add((d,k))
NOISE=re.compile(r'recipe|cook|eat|beetle|borer|moth|aphid|weevil|weed|kill|extract|fake|artificial|bugs?-|mite|scale-|sawfly|fly-|allotment|jam-|what-to-do-with|storing')
GEN=set('tree trees plant plants bush bushes vine vines shrub shrubs flower flowers bulbs fern ferns cactus cacti palm palms grass grasses herb herbs lily lilies'.split())
CAT={}
for (d,k) in F:
    if d=='gkh':
        p=k.split('_'); 
        if len(p)>=4 and p[0] in('edible','ornamental','houseplants','garden-how-to') or (len(p)>=3 and p[0]=='houseplants'): CAT[(d,k)]=(p[2] if p[0]!='houseplants' else p[1]).lower()
def gkh_ok(p,k):
    c=CAT.get(p)
    if not c or 'gen' in c: return True
    a=[sing(w) for w in c.split('-') if w not in GEN]; b=[sing(w) for w in k.split('-') if w not in GEN]
    if not b: return True
    return set(a)==set(b) or len(b)>1 or (len(a)==0)
def find(k):
    ws=[w for w in k.split('-') if w]
    if not ws: return set()
    c=idx.get(ws[0],set())|idx.get(sing(ws[0]),set()); pat=re.compile('-'+'-'.join(re.escape(sing(w))+'(?:e?s|ies)?' if not w.endswith('y') else re.escape(w[:-1])+'(?:y|ies)' for w in ws)+'-')
    return {p for p in c if pat.search(K[p]) and not NOISE.search(K[p]) and gkh_ok(p,k)}
gen_count=collections.Counter((T or ['?'])[0].split()[0].lower() for T in tax.values())
COMMON=set('fern palm orchid lily grass tree vine pine cactus moss rose herbs bulbs annuals perennials shrubs succulents beans peas squash'.split())
import sys; sys.path.insert(0,'code'); from exc import EXC
ALLGEN={(T or ['?'])[0].split()[0].lower() for T in tax.values()}
O={}
for i,T in tax.items():
    r={}
    names={i,sl(nm.get(i,''))}
    for t in T or []:
        if sl(t).split('-')[0] not in ALLGEN or sl(t).split('-')[0] in('red','black','green','lemon','golden','white','blue','giant','sweet','wild','common'): continue
        t2=re.sub(r"\s'[^']*'|\s(cv|var|subsp)\..*$",'',t)
        if ' ' in t2:
            for p in find(sl(t2)): r[p]='sp'
        else:
            for p in find(sl(t2)): r.setdefault(p,'ge')
    for n in names:
        if not n: continue
        multi='-' in n
        for p in find(n): 
            if multi or n not in COMMON: r[p]='sp' if not (T and len(T)==1 and ' ' not in T[0] and n==T[0].lower()) else r.get(p,'ge')
    if T:
        g=sl(T[0].split()[0])
        for p in find(g):
            r.setdefault(p,'ge')
    if i in EXC: r={p:l for p,l in r.items() if not re.search(EXC[i],p[0]+'/'+K[p].strip('-'))}
    O[i]=[[d,k,l] for (d,k),l in sorted(r.items())]
json.dump(O,open('idpages.json','w',encoding='utf-8'))
c=collections.Counter(); 
for i,v in O.items():
    c['any']+=bool(v); c['sp']+=any(x[2]=='sp' for x in v); c['sp2']+=len({x[0] for x in v if x[2]=='sp'})>=2; c['any3']+=len({x[0] for x in v})>=3
print(c); print('no page:',[i for i,v in O.items() if not v])
print('one source only:',[i for i,v in O.items() if len({x[0] for x in v})==1])
for i in('monstera-deliciosa','tulips','kale','aglaonema-red-valentine','oak','goji-berry'): print(i,[(x[0]+'/'+x[1],x[2]) for x in O.get(i,[])][:14])
