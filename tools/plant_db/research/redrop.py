"""redrop.py: group-regex pages whose text never names a genus of the group but names another catalogue genus 3+ times -> redrop.json"""
import json,re,pickle,collections,sys
sys.path.insert(0,'code'); import verify as v
from exc import SYN,EXC
X=pickle.load(open('cvidx.pkl','rb')); A=json.load(open('auto.json',encoding='utf8')); T=json.load(open('taxa_auto.json',encoding='utf8'))
BI=re.compile(r"^([A-Z][a-z]{3,}) (×|x )?[a-z×-]{3,}")
GEN=set()
for i,t in T.items():
    for x in t or []:
        if BI.match(x): GEN.add(x.split()[0].lower())
GEN|=set('syngonium sagittaria nandina cycas zamioculcas schlumbergera hippeastrum sansevieria scindapsus alocasia crinum pistia eichhornia thunbergia clerodendrum ostrya abutilon eryngium limonium santolina ceanothus osmanthus viburnum hedychium asarum luffa pachira michelia parthenocissus selaginella ruellia angelonia'.split())
GEN-=set('spider spray melissa victoria sunflower broccoli radish alfalfa bromeliads sweet common wild lemon vinca various mixed indian june tree basil canna musa thai citrus asparagus'.split())
def syn(gs):
    r=set(gs)
    for s in SYN:
        if s&gs: r|=s
    return r
wc={}
def counts(p):
    if p not in wc: wc[p]=collections.Counter(w for w in re.findall(r'[a-z]{4,}',X.get(p,'').lower()) if w in GEN)
    return wc[p]
v.DROP={}
def sing(w): return re.sub(r'(?<=[oxsh])es$|s$','',re.sub(r'ies$','y',w)) if not re.search(r'(ss|us|is)$',w) else w
GW=set('plant tree fern palm lily cactus cactu grass vine flower garden wild indoor outdoor water sweet japanese red blue white black golden general common giant bush shrub bulb herb leaf root vegetable english king queen lady old new air star snow silver green purple pink orange string ring bird heart rose berry bean sprout microgreen oil field moss orchid aquatic hybrid bog rock desert winter summer annual perennial fruit button nest tail ear alpine african american mexican chinese boston swedish prayer money spider rubber umbrella house tropical deciduous evergreen climber groundcover ground cover'.split())
C=v.care(); D={}; n=0; tot=0; kept=[]
for g,c in C.items():
    own=syn({x.split()[0].lower() for i in v.G[g] for x in (T.get(i) or [])})
    P=v.pages(g,c); dr=[]
    exr=[re.compile(EXC[i]) for i in v.G[g] if i in EXC]
    gw={sing(w) for i in v.G[g] for w in i.split('-')}-GW
    for p,l in P.items():
        if l!='re': continue
        tot+=1; cc=counts(p); o=sum(cc[x] for x in own); k='-'+re.sub(r'[-_]+','-',re.sub(r'^p\d+-','',p[1].lower()))+'-'
        if any('-'+x+'-' in k for x in own): continue
        ot=[(x,m) for x,m in cc.most_common(3) if x not in own]
        ex=bool(exr and any(r.search(p[0]+'/'+k.strip('-')) for r in exr)); has=bool({sing(w) for w in k.strip('-').split('-')}&gw)
        if ex and o<3 or (o==0 and ot and ot[0][1]>=3 and not has): dr.append(p); n+=1
        elif o==0 and ot and ot[0][1]>=3: kept.append(g+':'+p[0]+'/'+k.strip('-')[-30:])
    if dr: D[g]=[list(p) for p in dr]; print(g,len(dr),'of',sum(l=='re' for l in P.values()),':',' '.join(p[0]+'/'+re.sub(r'^.*_','',p[1])[-22:] for p in dr[:7]))
json.dump(D,open('redrop.json','w')); print('kept by name',len(kept),' '.join(kept)[:5000]); print('dropped',n,'of',tot)
