"""potsize.py: recomputes the container sizes (C) of every cached page: pot diameters / depths and volumes, without 'x cm larger', hole depths, cutting lengths and similar numbers"""
import os,sys,re,pickle,collections,time
sys.path.insert(0,'code')
from multiprocessing import Pool
from ev import DIRS,MULTI,host
N=r'(\d+(?:\.\d+)?)(?:\s?(?:″|"|”|-?\s?inch(?:es)?|cm|-?\s?gallons?)?\s?(?:-|–|—|to|or|and)\s?(\d+(?:\.\d+)?))?\s?-?\s?'
UN=r'((?:″|"|”)(?:\s?inch(?:es)?)?|inch(?:es)?|in\.?|cm|centimet\w+|gallons?|gal\.?|litres?|liters?|l\b)'
ALT=r'(?:\s?\(\s?\d+(?:\.\d+)?(?:\s?(?:-|–|to|x)\s?\d+(?:\.\d+)?)?\s?-?\s?(?:″|"|”|inch(?:es)?|in\.?|cm|centimet\w+|gallons?|litres?|liters?|l)?\.?\s?\))?'
PT=r'(?:pots?|containers?|planters?|baskets?|tubs?|buckets?|troughs?|grow[- ]?bags?)\b'
A1=re.compile(N+UN+ALT+r'[-, ]*(?:(?:in )?(?:diameter|wide|deep|across|sized?|plastic|clay|terra ?cotta|ceramic|nursery|grow(?:er|ing)?|standard|round|square|or (?:larger|bigger|wider|deeper)|hanging|decorative|mesh|and|unglazed|shallow|garden|half|wooden|large|small|\+)[- ,]*){0,4}'+PT,re.I)
A2=re.compile(PT+r'(?P<mid>[^.;:!?]{0,70}?)\b'+N+UN+r'(?P<after>[^.;]{0,30})',re.I)
A3=re.compile(r'fits pots (\d+)cm|(?:nursery )?pot(?: size| diameter)?s?\s?[:Øø]\s?(?:ø\s?)?(\d+)(?:\s?(?:-|–)\s?(\d+))?\s?cm',re.I)
BADMID=re.compile(r'\b(?:roots?|cutting|water|layer|soil surface|apart|hole|tall|height|high|stem|seed|leaves|leaf|below|above|inch(?:es)? of|spac|larger|bigger|wider than|top|rim|gravel|every|feet|window|light|tray|shoots?|sprouts?|plantlets?|offsets?|bury|plant(?:ed)? (?:the )?bulbs?)\b',re.I)
BADAFT=re.compile(r'^\W{0,3}(?:\(\S+(?: \S+)?\)\s*)?(?:larger|bigger|wider than|more than|of (?:water|soil|compost|gravel|mulch|growth|space)|apart|tall|high|below|above|from|deep hole|long|taller|away|greater|at a time|in height|thick|up\b|down\b)',re.I)
WORDN={'two':2,'three':3,'four':4,'five':5,'six':6,'seven':7,'eight':8,'nine':9,'ten':10,'twelve':12,'fourteen':14,'fifteen':15,'sixteen':16,'eighteen':18,'twenty':20,'twenty-four':24,'twenty-five':25,'thirty':30,'forty':40,'fifty':50}
WR=re.compile(r'\b(twenty-four|twenty-five|two|three|four|five|six|seven|eight|nine|ten|twelve|fourteen|fifteen|sixteen|eighteen|twenty|thirty|forty|fifty)(?=(?:[- ](?:to|or|and)[- ]\w+)?[- ]?(?:inch|gallon|cm|cent|lit|foot|feet|in\b))|(?<= to )(twenty-four|two|three|four|five|six|seven|eight|nine|ten|twelve|fourteen|fifteen|sixteen|eighteen|twenty)(?=[- ]?(?:inch|gallon|cm|cent|lit))',re.I)
def digits(s): return WR.sub(lambda m:str(WORDN[(m.group(1) or m.group(2)).lower()]),s)
def u(x):
    x=x.lower(); return 'cm' if x.startswith('c') else 'l' if x[:1]=='l' else 'gal' if x.startswith('g') else 'in'
def ok(a,b,k): return (k=='cm' and 5<=a<=150) or (k=='in' and 2<=a<=48) or (k=='l' and 0.3<=a<=300) or (k=='gal' and 0.2<=a<=80)
def one(a):
    k,t=a; t=digits(t); C=[]
    for l in t.split('\n'):
        if len(l)<6: continue
        for m in A3.finditer(l):
            g=m.groups(); x=g[0] or g[1]; C.append((float(x),float(g[2] or x),'cm'))
        if len(l)<15: continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if not 12<len(s)<900 or not re.search(PT,s,re.I) or not re.search(r'\d',s): continue
            for m in A1.finditer(s):
                x=float(m.group(1)); y=float(m.group(2) or x); q=u(m.group(3))
                pre=s[max(0,m.start()-45):m.start()]
                if re.search(r'(?:layer|roots? (?:are|is)|cuttings?|once (?:they|it)|larger|bigger|wider|every|leave|hole)[^,]{0,25}$',pre,re.I): continue
                if ok(x,y,q) and y>=x: C.append((x,y,q))
            for m in A2.finditer(s):
                x=float(m.group(2)); y=float(m.group(3) or x); q=u(m.group(4))
                if BADMID.search(m.group('mid')) or BADAFT.search(m.group('after')): continue
                if ok(x,y,q) and y>=x: C.append((x,y,q))
    out=[]
    for c in C:
        if c not in out: out.append(c)
    return k,out[:40]
if __name__=='__main__':
    t0=time.time(); F=pickle.load(open('facts.pkl','rb')); J=[]
    for f in F: F[f]['C']=[]
    for d in DIRS:
        p='cache/'+d
        if not os.path.isdir(p) or d=='patch': continue      # patch: 'Fits pots 17cm' is the shop menu, not a fact about the plant
        fs=[f for f in os.listdir(p) if f.endswith('.txt')]; T={}; c=collections.Counter()
        for f in fs: L=open(p+'/'+f,encoding='utf-8').read().split('\n'); T[f]=L; c.update(set(L))
        lim=max(4,len(fs)*0.06)
        for f,L in T.items():
            k=(host(L[0][4:]) if d in MULTI else d,f[:-4])
            if k in F: J.append((k,'\n'.join(x for x in L[1:] if c[x]<=lim or len(x)>160 or x.startswith('Fits pots'))[:90000]))
    with Pool(12) as pool:
        for k,C in pool.imap_unordered(one,J,chunksize=40): F[k]['C']=C
    pickle.dump(F,open('facts.pkl','wb')); print('pot sizes',len(J),sum(1 for f in F.values() if f['C']),round(time.time()-t0,1),'s')
