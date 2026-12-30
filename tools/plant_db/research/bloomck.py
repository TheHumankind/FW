"""bloomck.py -> bloomck.json: what the cached pages say about flowering: page -> {st: status words, m: months}"""
import sys,re,os,json,collections
sys.path.insert(0,'code'); from ev import MULTI
from multiprocessing import Pool
RARE=re.compile(r"\b(?:rarely|seldom|hardly ever|not often|infrequent\w*|unlikely|uncommon|unusual|almost never|occasional\w*)\b[^.;]{0,60}\b(?:flower|bloom|blossom)|\b(?:flower|bloom|blossom)\w*\b[^.;]{0,60}\b(?:rarely|rare\b|seldom|uncommon|unlikely|infrequent\w*|insignificant|inconspicuous|unusual|not (?:showy|common|likely))|(?:does|do|will|wo)(?: not|n[’']t) (?:usually |typically |often |normally |generally )?(?:flower|bloom)|grown (?:primarily |mainly |mostly |chiefly |only )?for (?:its|their|the)[^.;]{0,50}(?:foliage|leaves)",re.I)
NONE=re.compile(r"\b(?:non-?flowering|never (?:flower|bloom)|(?:does|do)(?: not|n[’']t) (?:produce |have |bear |make )?(?:any )?(?:flower|bloom)|no flowers?\b|flowerless|spores?\b|reproduces? by spores|cones?\b)",re.I)
ONCE=re.compile(r"\b(?:monocarpic|(?:flower|bloom)s? (?:only )?once|once (?:it|the plant|they) (?:has |have )?(?:flower|bloom)\w*[^.;]{0,40}\b(?:die|dies|dying)|dies? (?:after|once)[^.;]{0,30}(?:flower|bloom))",re.I)
FL=re.compile(r'\b(?:flower|bloom|blossom)\w*\b',re.I)
MO={m:i+1 for i,m in enumerate(['january','february','march','april','may','june','july','august','september','october','november','december'])}
SE={'spring':(3,4,5),'summer':(6,7,8),'fall':(9,10,11),'autumn':(9,10,11),'winter':(12,1,2)}
RM=re.compile(r'\b(January|February|March|April|May|June|July|August|September|October|November|December)\b(?:\s?(?:-|–|to|through|until|and)\s?(?:early |late |mid-?)?(January|February|March|April|May|June|July|August|September|October|November|December)\b)?')
RS=re.compile(r'\b(spring|summer|fall|autumn|winter)\b',re.I); YR=re.compile(r'year[- ]round|all year|throughout the year|any time of (?:the )?year|continuous\w*|several times a year|ever-?bloom',re.I)
def one(a):
    p,t=a; st=collections.Counter(); m=set(); q=[]
    for s in re.split(r'(?<=[.!?])\s+|\n',t[:60000]):
        if len(s)<12 or len(s)>400: continue
        if RARE.search(s): st['rare']+=1
        if NONE.search(s): st['none']+=1
        if ONCE.search(s): st['once']+=1
        if FL.search(s) and not re.search(r'fertili|prun|repot|water|sow|plant(?:ed|ing)? in|seed|cutting',s,re.I):
            if YR.search(s): m|=set(range(1,13))
            for x in RM.finditer(s):
                a1=MO[x.group(1).lower()]; b=MO[(x.group(2) or x.group(1)).lower()]
                while True:
                    m.add(a1)
                    if a1==b: break
                    a1=a1%12+1
            for x in RS.findall(s): m|=set(SE[x.lower()])
    return p,[dict(st),sorted(m)]
if __name__=='__main__':
    J=[]
    for d in os.listdir('cache'):
        if not os.path.isdir('cache/'+d): continue
        for f in os.listdir('cache/'+d):
            if f.endswith('.txt'): J.append((d+'/'+f[:-4],open(f'cache/{d}/{f}',encoding='utf8',errors='replace').read()))
    with Pool(12) as pool: R={p:o for p,o in pool.imap_unordered(one,J,chunksize=60) if o[0] or o[1]}
    json.dump(R,open('bloomck.json','w')); print(len(J),len(R))
