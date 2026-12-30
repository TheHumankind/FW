"""indoorsize.py -> indoor.json: height that care pages give for the plant indoors / in a container: id -> [[site, lo, hi, sentence], ...] (cm)"""
import sys,re,os,json,pickle,collections,time
sys.path.insert(0,'code'); from ev import MULTI,host
from multiprocessing import Pool
IP=json.load(open('idpages.json',encoding='utf8'))
IND=re.compile(r'\b(indoors?|inside|house ?plants?|at home|in (?:a )?(?:pots?|containers?)|potted|pot[- ]grown|container[- ]grown|as a houseplant|cultivation|domestic)\b',re.I)
NUM=r'(\d+(?:\.\d+)?)(?:\s?(?:″|"|”|\'|′|’|feet|foot|ft\.?|inch(?:es)?|cm|m|met(?:er|re)s?)?\s?(?:-|–|—|to|or|and)\s?(\d+(?:\.\d+)?))?\s?-?\s?(feet|foot|ft\b\.?|′|’|\'(?!s)|inch(?:es)?|in\b\.?|″|"|”|cm\b|centimet\w+|m\b|met(?:er|re)s?)'
RX=re.compile(NUM+r'(?P<a>[^.;]{0,28})',re.I)
UP=re.compile(r'\b(?:tall|high|height|heights)\b',re.I); PRE=re.compile(r'(?:height|tall|reach\w*|grow\w*(?: up)?(?: to)?|up to|heights? of|max\w*)[^.;,]{0,40}$',re.I)
BAD=re.compile(r'\b(?:wide|width|spread|across|long|length|diameter|pot\b|deep|apart|away|from (?:a|the)|leaves|leaf|flower|bloom|trail|vines?|light|soil|water|cut|prun|above|below|per year|a year|each year|annually)\b',re.I)
HP={'gth','ohp','ukh','jug','plnts','patch','soltech','sill','bloom','hpc'}
K={'f':30.48,'′':30.48,'’':30.48,"'":30.48,'i':2.54,'″':2.54,'"':2.54,'”':2.54,'c':1,'m':100}
def one(a):
    p,t=a; out=[]
    for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])|\n',t):
        hl=p[0] in HP and re.match(r'(?:mature |max\w* |average |potential |plant |ultimate )*(?:indoor )?(?:height|size)\b',s,re.I)
        if not 8<len(s)<500 or not (hl or IND.search(s)) or not re.search(r'\d',s): continue
        for m in RX.finditer(s):
            pre=s[max(0,m.start()-60):m.start()]; aft=m.group('a')
            if not (hl or UP.search(aft[:22]) or PRE.search(pre)): continue
            if BAD.search(aft[:16]) or BAD.search(pre[-22:]): continue
            q=K[m.group(3).lower()[0]]; lo=float(m.group(1))*q; hi=float(m.group(2) or m.group(1))*q
            if hi<lo or not 4<=hi<=600: continue
            out.append((round(lo),round(hi),s[:200])); break
    return p,out[:4]
if __name__=='__main__':
    IDX={}
    for d in os.listdir('cache'):
        if os.path.isdir('cache/'+d):
            for f in os.listdir('cache/'+d):
                if f.endswith('.txt'): IDX.setdefault(f[:-4],[]).append(d)
    need={(d,k) for L in IP.values() for d,k,l in L if l=='sp'}; J=[]
    for d,k in need:
        ds=[x for x in IDX.get(k,[]) if x==d or x in MULTI]
        if ds and d not in('ncsu','mbg','rhs','pfaf'): J.append(((d,k),open(f'cache/{ds[0]}/{k}.txt',encoding='utf8',errors='replace').read()[:60000]))
    P={}
    with Pool(12) as pool:
        for p,o in pool.imap_unordered(one,J,chunksize=20):
            if o: P[p]=o
    R={}
    for i,L in IP.items():
        v=[[d,o[0],o[1],o[2]] for d,k,l in L if l=='sp' for o in P.get((d,k),[])]
        if v: R[i]=v
    json.dump(R,open('indoor.json','w',encoding='utf8'),ensure_ascii=False); print('pages',len(J),'with indoor height',len(P),'ids',len(R))
