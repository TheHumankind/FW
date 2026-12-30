"""idsent.py 'id id ...' 'must regex' [per page] [len] [max pages]: sentences from the plant's own pages (own-species first, then genus)"""
import sys,re,os,json
sys.path.insert(0,'code'); from ev import MULTI
IP=json.load(open('idpages.json',encoding='utf8')); IDX={}
for d in os.listdir('cache'):
    if os.path.isdir('cache/'+d):
        for f in os.listdir('cache/'+d):
            if f.endswith('.txt'): IDX.setdefault(f[:-4],[]).append(d)
rx=re.compile(sys.argv[2],re.I); n=int(sys.argv[3]) if len(sys.argv)>3 else 1; L=int(sys.argv[4]) if len(sys.argv)>4 else 170; M=int(sys.argv[5]) if len(sys.argv)>5 else 5
JUNK=re.compile(r'Gifts?|Recipe|Prune in|Things Before|Shop|Newsletter|Ideas|These \d|\d+ (?:Easy|Best|Plants|Flowers)|Your Zone|Right Now|▶|Year After Year',re.I)
for i in sys.argv[1].split():
    print('@'+i); c=0
    for d,k,l in sorted(IP.get(i,[]),key=lambda z:z[2]!='sp'):
        if c>=M: break
        ds=[x for x in IDX.get(k,[]) if x==d or x in MULTI]
        if not ds: continue
        t=open(f'cache/{ds[0]}/{k}.txt',encoding='utf8',errors='replace').read(); q=0
        for s in re.split(r'(?<=[.!?])\s+|\n',t):
            m=rx.search(s)
            if m and len(s)>14 and not JUNK.search(s):
                a=max(0,m.start()-L//2); print(f' {l} {d}/{k[-26:]}: {s[a:a+L]}'); q+=1
                if q>=n: break
        c+=bool(q)
