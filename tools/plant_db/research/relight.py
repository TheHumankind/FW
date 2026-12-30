"""relight.py: adds light words (L) to the facts of every cached page: counts of sentences naming bright / medium / low / sun / part / shade / no direct sun"""
import os,sys,re,pickle,collections,time
sys.path.insert(0,'code')
from multiprocessing import Pool
from ev import DIRS,MULTI,host
LX={'bright':r'bright,? (?:but )?(?:indirect|filtered|diffused?|natural|ambient)|bright(?:est)? (?:spot|location|place|room|window|light|position|area)|(?:lots|plenty) of (?:bright )?(?:indirect )?light|strong indirect|high light',
'medium':r'(?:medium|moderate)(?: to (?:bright|high))?,? (?:indirect |filtered )?(?:light|sun)|(?:medium|moderate)[- ]light|semi-shade|low to bright|bright to low|medium,? indirect',
'low':r'low(?:er)?[- ]light|low levels? of light|\bdim(?:mer|ly)?\b|shady (?:corner|room|spot)|low,? indirect',
'sun':r'full sun|direct (?:morning )?sun|sunny|(?:six|6|eight|8|five|5|four|4)\+? ?(?:or more |to \w+ |-\d+ )?hours of (?:direct |full |bright )?sun',
'nodirect':r'(?:avoid|keep\w*|no|not|never|protect\w*|away|out|shield\w*)(?: \w+){0,5} (?:direct|hot|harsh|strong|afternoon|midday|full|intense) (?:afternoon |midday |summer )?sun|sun(?:light)? (?:can|will|may|could)?(?: \w+)? ?(?:burn|scorch|bleach|damage)|(?:burn|scorch)\w* (?:the |its |their )?(?:leaves|foliage)',
'part':r'part(?:ial|ly)?[- ](?:shade|sun|shaded)|dappled|light shade|filtered (?:sun|light)|morning sun|semi-shade',
'shade':r'full shade|deep shade|heavy shade|shade[- ]loving|(?:grow|thrive|do|best|well|plant)\w* in (?:the )?shade'}
LX={k:re.compile(v,re.I) for k,v in LX.items()}
def one(a):
    k,t=a; L={}
    for l in t.split('\n'):
        if len(l)<18: continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if not 12<len(s)<900: continue
            for c,r in LX.items():
                if r.search(s): L[c]=L.get(c,0)+1
    return k,L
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
        for k,D in pool.imap_unordered(one,J,chunksize=40): F[k]['L']=D
    pickle.dump(F,open('facts.pkl','wb')); print('light words',len(J),round(time.time()-t0,1),'s')
