"""evd.py FIELD MAXSUP N LEN [names regex]: weak cells with the best raw sentences about them"""
import sys,re,pickle; sys.path.insert(0,'code'); import verify as v
f=sys.argv[1]; mx=int(sys.argv[2]); n=int(sys.argv[3]); L=int(sys.argv[4]); pat=re.compile(sys.argv[5]) if len(sys.argv)>5 else None
X=pickle.load(open('cvidx.pkl','rb')); C=v.care()
Q={'water':(r'\bwater(ed|ing)?\b|irrigat',[(r'\b(every|once|twice|times?|per|each|a)\b[^.]{0,30}\b(days?|weeks?|month)|\bdaily\b|\bweekly\b|every other day',4),(r'inch|\bcm\b|dry|moist|soggy|drought',2),(r'summer|winter|spring|grow',1)]),
'winter':(r'winter|dorman|cold|fall',[(r'\bwater',4),(r'day|week|month',3),(r'dry|sparing|less|reduce|cut back',2)]),
'fert':(r'fertili[sz]|\bfeed',[(r'every|once|twice|month|week|year|spring',3),(r'balanced|\d+-\d+-\d+|nitrogen|potassium|phosph|compost|manure|slow',2)]),
'repot':(r'repot|\bpot[- ]?bound|divid|division|re-?plant',[(r'every|years?|annual|once',4),(r'spring|summer|fall|autumn',1)]),
'prune':(r'prun|trim|pinch|dead-?head|cut (it |them |the \w+ )?back|\bcut\b',[(r'spring|summer|fall|autumn|winter|after (flower|bloom)|month',3)]),
'temp':(r'°|degrees|\bF\b|temperature|frost|hardy',[(r'\d',4)]),
'pot':(r'\bpots?\b|container|gallon|planter',[(r'\d+[- ]?(inch|gallon|cm|litre|liter|”|")',5),(r'larger|bigger|size|deep|heavy|snug|bound',2)]),
'dis':(r'disease|rot\b|blight|mildew|leaf spot|rust|virus|wilt|canker|mold|mould|fung',[(r'common|suscept|prone|problem|serious|include',3)]),
'ease':(r'easy|difficult|challeng|fuss|low[- ]maint|beginner|care|demanding|finicky',[(r'easy|difficult|challeng|fussy|beginner|low[- ]maint|finicky|demanding',4)]),
'soil':(r'\bsoil|potting|mix\b|media',[(r'perlite|peat|sand|loam|drain|bark|acid|coir|rich|poor',2)])}
key={'water':'water','winter':'water','fert':'fert','repot':'repot','prune':'prune','temp':'temp','pot':'pot','dis':'dis','ease':'ease','soil':'soil'}
chk={'water':['water'],'winter':['winter'],'fert':['fert'],'repot':['repot'],'prune':['pmon','pkind'],'temp':['temp','tmin'],'pot':['pot'],'dis':['dis'],'ease':['ease'],'soil':['soil']}[f]
base,sc=Q[f]; base=re.compile(base,re.I); sc=[(re.compile(r,re.I),w) for r,w in sc]
for g,c in C.items():
    if pat and not pat.search(g): continue
    P=v.pages(g,c); R=v.check(g,c,P); bad=[k for k in chk if k in R and len(R[k][0])<=mx]
    if not bad: continue
    H=[]
    for (d,k),lv in P.items():
        t=X.get((d,k)); 
        if not t: continue
        for s in re.split(r'(?<=[.!?])\s|\n',t):
            s=re.sub(r'\s+',' ',s).strip()
            if 30<len(s)<420 and base.search(s):
                w=sum(x for r,x in sc if r.search(s))
                if w>=3: H.append((w+(2 if lv=='sp' else 0),d,k,s))
    H.sort(key=lambda x:-x[0]); u={}; o=[]
    for w,d,k,s in H:
        if u.get(d,0)>=1 and len(u)<n or u.get(d,0)>=2: 
            if u.get(d,0)>=1: continue
        u[d]=u.get(d,0)+1
        m=None
        for r,x in sc:
            m=r.search(s)
            if m: break
        a=max(0,(m.start() if m else 0)-L//2); o.append(f'   {d}/{re.sub("^p[0-9]+-","",k)[-26:]}: {s[a:a+L]}')
        if len(o)>=n: break
    print(f'@{g} ({len(P)}p) [{c[key[f]]}] '+' ; '.join(f'{k}:{"+".join(R[k][0])} <{R[k][1][:90]}>' for k in bad)); print('\n'.join(o))
