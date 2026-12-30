"""redis.py: recomputes only the disease counts (D) of every cached page after the patterns in ev.py changed"""
import os,sys,re,pickle,collections,time
sys.path.insert(0,'code')
from multiprocessing import Pool
from ev import DIS,DIRS,MULTI,host
def one(a):
    k,t=a; D={}
    for l in t.split('\n'):
        if len(l)<18 or (len(l)>60 and l.count(' ')<len(l)/14): continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if not 15<len(s)<900: continue
            for c,r in DIS.items():
                n=len(r.findall(s))
                if n: D[c]=D.get(c,0)+n
    return k,D
if __name__=='__main__':
    t0=time.time(); F=pickle.load(open('facts.pkl','rb')); J=[]
    for d in DIRS:
        p='cache/'+d
        if not os.path.isdir(p): continue
        fs=[f for f in os.listdir(p) if f.endswith('.txt')]; T={}; c=collections.Counter()
        for f in fs: L=open(p+'/'+f,encoding='utf-8').read().split('\n'); T[f]=L; c.update(set(L))
        lim=10**9 if d=='fao' else max(4,len(fs)*0.06)
        for f,L in T.items():
            k=(host(L[0][4:]) if d in MULTI else d,f[:-4])
            if k in F: J.append((k,'\n'.join(x for x in L[1:] if c[x]<=lim or len(x)>160)[:90000]))
    with Pool(12) as pool:
        for k,D in pool.imap_unordered(one,J,chunksize=40): F[k]['D']=D
    import json
    for k,v in json.load(open('rhs.json',encoding='utf-8')).items():      # the disease line of the RHS plant page (dropped from the text as boilerplate)
        p=('rhs',k); d=v.get('dis') or ''
        if p not in F or not d: continue
        if re.match('Generally disease-free',d,re.I): F[p]['D']['noserious']=F[p]['D'].get('noserious',0)+1
        else:
            for c,x in DIS.items():
                if x.search(d): F[p]['D'][c]=F[p]['D'].get(c,0)+1
    pickle.dump(F,open('facts.pkl','wb')); print('recomputed',len(J),'of',len(F),round(time.time()-t0,1),'s')
