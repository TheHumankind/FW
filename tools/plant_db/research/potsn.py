"""potsn.py [regex] [max sites] [per site] [len] [min sup only 0/1]: sentences with container sizes on the pages of a group"""
import sys,re,pickle; sys.path.insert(0,'code'); import verify as v
from potsize import A1,A2,A3,PT,BADMID,BADAFT,u,ok,digits
pat=re.compile(sys.argv[1]) if len(sys.argv)>1 else re.compile('.'); ms=int(sys.argv[2]) if len(sys.argv)>2 else 8; ps=int(sys.argv[3]) if len(sys.argv)>3 else 1; L=int(sys.argv[4]) if len(sys.argv)>4 else 130
X=pickle.load(open('cvidx.pkl','rb')); C=v.care()
def hits(s):
    for m in A3.finditer(s): yield m
    for m in A1.finditer(s):
        pre=s[max(0,m.start()-45):m.start()]
        if re.search(r'(?:layer|roots? (?:are|is)|cuttings?|once (?:they|it)|larger|bigger|wider|every|leave|hole)[^,]{0,25}$',pre,re.I): continue
        if ok(float(m.group(1)),0,u(m.group(3))): yield m
    for m in A2.finditer(s):
        if BADMID.search(m.group('mid')) or BADAFT.search(m.group('after')): continue
        if ok(float(m.group(2)),0,u(m.group(4))): yield m
for g,c in C.items():
    if not pat.search(g): continue
    P=v.pages(g,c); H=[]
    for (d,k),lv in P.items():
        t=digits(X.get((d,k)) or '')
        if not t: continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])|\n',t):
            s=re.sub(r'\s+',' ',s).strip()
            if not re.search(PT,s,re.I) or not re.search(r'\d',s): continue
            for m in hits(s):
                w=3*bool(re.search(r'at least|minimum|mature|need|choose|grow (?:in|well)|per plant|one plant|ideal|use a|size|deep|gallon|litre',s,re.I))+2*(lv=='sp')-3*bool(re.search(r'seed|cutting|propagat|sow|start|root in|divi',s,re.I))
                H.append((w,d,k,s[max(0,m.start()-L//2):m.end()+L//2])); break
    H.sort(key=lambda x:-x[0]); n={}; seen=set(); o=[]
    for w,d,k,s in H:
        if n.get(d,0)>=ps or s in seen or (d not in n and len(n)>=ms): continue
        n[d]=n.get(d,0)+1; seen.add(s); o.append(f' {d}/{re.sub("^p[0-9]+-","",k)[-22:]}: {s}')
    print(f'@{g} [{c["pot"]}]'); print('\n'.join(o))
