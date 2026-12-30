"""cv.py N 'regex' ['regex' ...] : up to N telling sentences about each cultivar (evidence for descriptions), all cached pages"""
import sys,re,os,pickle,time
sys.path.insert(0,'code'); from ev import host,MULTI
n=int(sys.argv[1]); P=[(p,re.compile(p,re.I)) for p in sys.argv[2:]]
DS=('plnts','patch','soltech','hpc','ukh','misc2','misc','fao','htt','np','icps','carn','calc','purdue','ohp','sill','jug','bloom','gth','epi','pct','plauk','gkh','alm','ifas','ncsu','mbg','rhs','iowa','clemson','wisc','umd','aos','padd','web','web2','extra')
X=pickle.load(open('cvidx.pkl','rb')) if os.path.exists('cvidx.pkl') else {}
if isinstance(X,list): X={(d,k):t for d,k,t in X}
X={q:t for q,t in X.items() if q[0] not in MULTI}
new=0
for d in DS:
    if not os.path.isdir('cache/'+d): continue
    for f in os.listdir('cache/'+d):
        k=f[:-4]
        if not f.endswith('.txt'): continue
        if d in MULTI:
            t=open('cache/'+d+'/'+f,encoding='utf8',errors='replace').read(); q=(host(t[4:].split('\n')[0]),k)
            if q not in X: X[q]=t; new+=1
        elif (d,k) not in X:
            X[(d,k)]=open('cache/'+d+'/'+f,encoding='utf8',errors='replace').read(); new+=1
if new: pickle.dump(X,open('cvidx.pkl','wb'))
G=re.compile(r'\b(leaf|leaves|variegat\w*|flower\w*|bloom\w*|colou?r\w*|cultivar|native|hybrid|foliage|patent\w*|discovered|bred|shape\w*|pink|white|cream\w*|yellow\w*|green|silver\w*|purple|red|orange|stems?|fruit\w*|tall|compact|dwarf|velvet\w*|speckl\w*|splash\w*|margin\w*|edges?|veins?|spots?|stripe\w*)\b',re.I)
def sents(t): return [re.sub(r'\s+',' ',s).strip() for q in t.split('\n') for s in re.split(r'(?<=[.!?])\s',q)]
ALL=re.compile('|'.join('(?:'+p+')' for p,_ in P),re.I)
X={q:t for q,t in X.items() if ALL.search(t) or ALL.search(q[1].replace('-',' ').replace('_',' '))}
SN={}
for p,r in P:
    H=[]
    for (d,k),t in X.items():
        own=bool(r.search(k.replace('-',' ').replace('_',' ')))
        if not own and not r.search(t): continue
        for s in SN.setdefault((d,k),None) or SN.__setitem__((d,k),sents(t)) or SN[(d,k)]:
            if 40<len(s)<340 and (r.search(s) or own):
                g=len({x.lower() for x in G.findall(s)}); 
                if g>=2: H.append((g+(3 if r.search(s) else 0)+(2 if own else 0),d,k,s))
    H.sort(key=lambda x:-x[0]); print('##',p,len(H)); u={}; o=0
    for sc,d,k,s in H:
        if u.get(d,0)>=max(1,(n+1)//2): continue
        u[d]=u.get(d,0)+1; o+=1; print(f'  {d}: {s[:240]}')
        if o>=n: break
