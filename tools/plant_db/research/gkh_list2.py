"""second pass over gardeningknowhow urls: by group regex (care files) + plant names, capped per topic; quick (token index)"""
import re,json,collections,sys
sys.path.insert(0,'code'); import verify as v
U=[u.strip() for u in open('idx/gkh_urls.txt',encoding='utf8') if u.strip()]
sl=lambda s:re.sub(r'[^a-z0-9]+','-',s.lower()).strip('-')
tax=json.load(open('taxa_auto.json',encoding='utf8')); N={}
for l in open('names_dump.txt',encoding='utf8'):
    p=[x.strip() for x in l.split('|')]
    if len(p)>=2: N[p[0]]=p[1]
TOP=[('water',r'water|irrigat|drought|moisture'),('pot',r'repot|transplant|contain|potted|in-pots|-pots?\b|planter|indoor|houseplant'),('fert',r'fertiliz|feed|nutrient'),('prune',r'prun|trim|deadhead|cutting-back|cut-back|cutting|pinch'),('temp',r'cold|winter|temperature|frost|hardiness|heat'),('dis',r'disease|problem|rot\b|blight|mildew|virus|spot|rust|dying|yellow|brown|leaf|curl'),('bloom',r'bloom|flower'),('care',r'.')]
CAP={'water':5,'pot':5,'fert':3,'prune':3,'temp':3,'dis':4,'bloom':2,'care':9}
BAD=re.compile(r'compan|recipe|cook|craft|propagat|seed-sav|insect|pest|beetle|aphid|mite|worm|weevil|borer|weed-|weeds|-kill|get-rid|harvest|storing|history|meaning|poison|toxic|wreath|gift|ideas|design|garden-spaces|book|editor|quiz|news|question|uses-|-uses|benefit|video|deal|what-is|best-|smart|gardening-by-zone|zone-\d|landscap|kids|project')
def forms(x):
    h,_,t=x.rpartition('-'); q={t,t+'s',t+'es',re.sub(r'y$','ies',t),re.sub(r's$','',t),re.sub(r'es$','',t)}
    return {(h+'-'+a if h else a) for a in q if a}
idx=[]
for u in U:
    p=re.sub(r'\.htm.*$','',u.split('.com/')[1]); seg=p.split('/')
    if seg[0] in('tbt','blog','news') or BAD.search(seg[-1]) or BAD.search(p): continue
    t=next(k for k,r in TOP if re.search(r,seg[-1])); idx.append((u,'/'.join(seg[-2:]),t))
print('usable',len(idx)); C=v.care(); sel=collections.OrderedDict(); none=[]; cnt=collections.Counter()
STOP=set('red black green lemon golden white blue giant sweet wild common rock moss rose lily iris aster cactus star fig'.split())
for n,c in C.items():
    W=set()
    for i in v.G[n]:
        for x in {sl(N.get(i,i)),i}: W|=forms(x)
        for t in (tax.get(i) or [])[:1]:
            g=t.split()[0].lower()
            if len(g)>3 and g not in STOP: W.add(g)
    W={w for w in W if len(w)>2 and w not in STOP}
    rx=re.compile(r'(?:^|[-/])(?:'+'|'.join(sorted(map(re.escape,W),key=len,reverse=True))+r')(?=[-/]|$)')
    cr=re.compile(c['re'],re.I) if c['re'] else None
    k=collections.Counter()
    for u,s,t in idx:
        if rx.search(s) or (cr and cr.search('gkh/'+s.replace('/','-'))):
            if k[t]<CAP[t]+(len(v.G[n])//2 if t=='care' else 0): k[t]+=1; sel.setdefault(u,t)
    cnt[n]=sum(k.values())
    if not k: none.append(n)
order={k:i for i,(k,_) in enumerate(TOP)}; order['care']=1.5
rows=sorted(sel.items(),key=lambda r:order[r[1]])
open('gkh.tsv','w',encoding='utf8',newline='\n').write('\n'.join(re.sub(r'\.htm.*$','',u.split('.com/')[1]).replace('/','_')[-110:]+'\t'+u for u,t in rows)+'\n')
print(len(rows),collections.Counter(sel.values())); print('groups with none',none); print('few',[n for n in cnt if cnt[n]<4 and cnt[n]])
