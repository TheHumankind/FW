"""rd.py [perSite] [len] < lines 'name | page regex or @group | must regex | also regex' : prints matching sentences grouped by site"""
import sys,re,pickle
sys.path.insert(0,'code')
N=int(sys.argv[1]) if len(sys.argv)>1 else 2; L=int(sys.argv[2]) if len(sys.argv)>2 else 260
X=pickle.load(open('cvidx.pkl','rb')); V=None
for l in sys.stdin.buffer.read().decode('utf8').splitlines():
    if not l.strip() or l.startswith('#'): continue
    p=[x.strip() for x in l.split(' | ')]; p+=['.']*(4-len(p))
    if p[1].startswith('@'):
        if V is None: import verify as V; C=V.care()
        g=p[1][1:]; S={k for k,l in V.pages(g,C[g]).items() if l!='re' or '+' in p[1]}; ok=lambda k,kk:k in S
    else:
        r=re.compile(p[1],re.I); ok=lambda k,kk,r=r:r.search(kk)
    a=re.compile(p[2],re.I); b=re.compile(p[3],re.I); n={}; print('##',p[0])
    for k,t in X.items():
        kk=k[0]+'/'+re.sub(r'^p\d+-','',re.sub(r'_+','-',k[1]))
        if not ok(k,kk): continue
        for s in re.split(r'(?<=[.!?])\s|\n',t):
            if 25<len(s)<500 and n.get(k[0],0)<N:
                m=a.search(s)
                if m and b.search(s):
                    n[k[0]]=n.get(k[0],0)+1; c=max(0,m.start()-L//2); print('  ',kk[:14]+'~'+kk[-22:] if len(kk)>38 else kk,':',re.sub(r'\s+',' ',s)[c:c+L])
