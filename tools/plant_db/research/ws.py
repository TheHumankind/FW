"""ws.py N LEN 'page regex' 'sentence regex' ... pairs: raw sentences, at most N per pair and 2 per domain"""
import sys,re,pickle
X=pickle.load(open('cvidx.pkl','rb')); n=int(sys.argv[1]); L=int(sys.argv[2]); a=sys.argv[3:]
for p,q in zip(a[::2],a[1::2]):
    r=re.compile(p,re.I); c=re.compile(q,re.I); u={}; o=0; print('##',p,'|',q[:60])
    for (d,k),t in X.items():
        if not r.search(d+'/'+k.replace('_','-')): continue
        for s in re.split(r'(?<=[.!?])\s|\n',t):
            s=re.sub(r'\s+',' ',s).strip(); m=c.search(s)
            if m and 25<len(s)<500 and u.get(d,0)<2:
                u[d]=u.get(d,0)+1; o+=1; b=max(0,m.start()-L//2); print(f'  {d}/{re.sub("^p[0-9]+-","",k)[-24:]}: {s[b:b+L]}')
                if o>=n: break
        if o>=n: break
