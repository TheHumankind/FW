"""ck.py 'page/taxon regex => claim regex' ... : is each claim said anywhere? prints domains + one short sentence"""
import sys,re,pickle
X=pickle.load(open('cvidx.pkl','rb'))
for q in sys.argv[1:]:
    a,b=q.split('=>'); r=re.compile(a.strip(),re.I); c=re.compile(b.strip(),re.I); D={}
    for (d,k),t in X.items():
        own=r.search(k.replace('_',' ').replace('-',' '))
        if not own and not r.search(t): continue
        for s in re.split(r'(?<=[.!?;])\s|\n',t):
            if c.search(s) and (own or r.search(s)):
                D.setdefault(d,re.sub(r'\s+',' ',s).strip()[:150]); break
    print('##',a.strip(),'=>',b.strip()[:50],'|',len(D),','.join(D)); 
    for d,s in list(D.items())[:1]: print('    ',d+':',s)
