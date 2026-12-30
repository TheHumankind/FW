"""pothgt.py: for groups with a weak pot cell shows plant heights from the structured sources and the pot range that follows from the nursery chart
chart (plantaddicts.com): pot 5 cm: plant 5-10 cm; 7.5: 5-15; 10: 13-25; 15: 20-40; 20: 30-60; 25: 40-90   (about 1/3-1/2 of the height)"""
import json,sys,re,statistics as st
sys.path.insert(0,'code'); from verify import care,G
C=care(); A=json.load(open('auto.json',encoding='utf8'))
w=[l.split()[0].lstrip('@') for l in open('tmp/pot1.txt',encoding='utf8') if l.strip()]
rx=re.compile(sys.argv[1]) if len(sys.argv)>1 else None
for n in C:
    if (rx and not rx.search(n)) or (not rx and n not in w): continue
    H=[]
    for i in G[n]:
        hs=[(s['s'],s['h']) for s in A[i]['src'] if s.get('h') and s.get('lv') in('species',None)]
        if hs: H.append((i,[f"{a}:{int(h[0])}-{int(h[1])}" for a,h in hs]))
    lo=[]; hi=[]
    for i,hs in H:
        for x in hs:
            a,b=x.split(':')[1].split('-'); lo.append(int(a)); hi.append(int(b))
    print(f"{n:18} pot {C[n]['pot'] if 'pot' in C[n] else '-':28} n={len(G[n])} h lo-med {int(st.median(lo)) if lo else '-'} hi-med {int(st.median(hi)) if hi else '-'} max {max(hi) if hi else '-'} | "+' '.join(f"{i}({','.join(h[:3])})" for i,h in H[:3])[:170])
