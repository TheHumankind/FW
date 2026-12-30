"""qq.py CHARS_PER_GROUP < lines 'group | title regex [| classes] [| body regex]': condensed evidence, best pages first"""
import sys,re,json
sys.path.insert(0,'code')
K={'W':r'\bwater(?:ing)?\b.*(?:dry|week|day|inch|moist|when|allow|winter|sparing|regular)|dry out|dry (?:slightly )?between|evenly moist|keep .*moist','F':r'fertili[sz]e|fertilizer|\bfeed\b','R':r'repot|re-pot|transplant(?!ed from)|divid(?:e|ing)|every (?:\w+|\d+)(?: to (?:\w+|\d+))? years|pot[- ]?bound|root[- ]?bound|larger (?:pot|container)|size larger|(?:inch|gallon)[- ]?(?:diameter |wide |deep )?(?:pot|container)','P':r'\bprun(?:e|ing)\b|cut back|pinch|deadhead|remove .*(?:leaves|flowers|fronds)|trim','T':r'\d ?°|degrees','S':r'potting (?:mix|soil|medium)|soil mix|\bpH\b|parts? (?:peat|perlite|sand|bark)|well[- ]drain','D':r'root rot|leaf spot|mildew|blight|botrytis|virus|crown rot|stem rot|rust|anthracnose|wilt\b|scab|canker','E':r'easy|difficult|beginner|challeng|low[- ]maintenance|carefree|finicky|fussy','B':r'bloom|flowers? (?:in|appear|from)'}
C=json.load(open('corpus.json',encoding='utf-8'))
def sents(t):
    r=[]
    for l in t.split('\n'):
        if len(l)<25 or (len(l)>60 and l.count(' ')<len(l)/14): continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if 25<len(s): r.append(re.sub(r'\s+',' ',s).strip())
    return r
def group(name,rx,cl,mx,body):
    print('\n### '+name); P=[]
    for d,k,u,t in C:
        if not re.search(rx,k,re.I): continue
        if body and not re.search(body,t,re.I): continue
        if len(t)>60000: continue
        S=sents(t); h={c:[s for s in S if re.search(K[c],s,re.I)] for c in cl}
        sc=sum(min(2,len(v)) for v in h.values())+(1.5 if d in('clemson','iowa','aos','wisc') else 0)
        if sc: P.append((sc,d,k,h))
    P.sort(key=lambda p:-p[0]); tot=0; have={c:0 for c in cl}; used=set()
    for sc,d,k,h in P[:9]:
        o=[]
        for c in cl:
            n=0
            for s in h[c]:
                if s in used or n>=2 or have[c]>=5: continue
                m=re.search(K[c],s,re.I); a=max(0,m.start()-90); x=s if len(s)<=170 else ('…' if a else '')+s[a:a+170]
                o.append(c+':'+x); used.add(s); n+=1; have[c]+=1
        if o and tot<mx: b=f'[{d}/{k[-46:]}] '+' '.join(o); print(b); tot+=len(b)
    if not P: print('  (nothing)')
mx=int(sys.argv[1])
for l in sys.stdin:
    p=[x.strip() for x in l.rstrip('\n').split('|')] if '||' not in l else [x.strip().replace('\x00','|') for x in l.replace('||','\x00').rstrip('\n').split('|')]
    if len(p)>1: group(p[0],p[1],p[2] if len(p)>2 and p[2] else 'WFRPTSD',mx,p[3] if len(p)>3 else None)
