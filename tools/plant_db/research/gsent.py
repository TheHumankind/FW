"""gsent.py group[,group] 'regex' [n] [len]: sentences of the group's pages that match the regex (own-species pages first)"""
import sys,re,os
sys.path.insert(0,'code'); from verify import care,pages,F
from ev import MULTI,host
C=care(); rx=re.compile(sys.argv[2],re.I); n=int(sys.argv[3]) if len(sys.argv)>3 else 2; L=int(sys.argv[4]) if len(sys.argv)>4 else 200
IDX={}
for d in os.listdir('cache'):
    if os.path.isdir('cache/'+d):
        for f in os.listdir('cache/'+d):
            if f.endswith('.txt'): IDX.setdefault(f[:-4],[]).append(d)
for gg in sys.argv[1].split(','):
    P=pages(gg,C[gg]); print('@'+gg,len(P))
    for p,l in sorted(P.items(),key=lambda z:(z[1]!='sp',z[0])):
        ds=[d for d in IDX.get(p[1],[]) if d==p[0] or d in MULTI]
        if not ds: continue
        t=open(f'cache/{ds[0]}/{p[1]}.txt',encoding='utf8',errors='replace').read(); c=0; seen=set()
        for s in re.split(r'(?<=[.!?])\s+|\n',t):
            m=rx.search(s)
            if m and s not in seen:
                seen.add(s); a=max(0,m.start()-L//2); print(f' {l} {p[0]}/{p[1][-30:]}: {s[a:a+L]}'); c+=1
                if c>=n: break
