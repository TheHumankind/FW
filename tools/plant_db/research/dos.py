"""dos.py MAX_PER_GROUP [CLASSES] < lines 'group || page-key regex [|| body regex]' : dossier with the most quantitative sentences per care field"""
import sys,re,json,pickle,os
K={'W':r'\bwater(?:ing|ed)?\b.*(?:dry|week|day|inch|moist|winter|sparing|regular|wet)|dry out|dry (?:slightly )?between|evenly moist|soak','F':r'fertili[sz]e|fertilizer|\bfeed(?:ing)?\b|plant food','R':r'repot|re-pot|transplant(?!ed from)|\bdivi(?:de|sion)|pot[- ]?bound|root[- ]?bound|larger (?:pot|container)|size (?:larger|up|bigger)|(?:inch|gallon|cm)[- ]?(?:diameter |wide |deep )?(?:pot|container)|new pot','P':r'\bprun(?:e|ing)\b|cut (?:it |them )?back|pinch|deadhead|trim','T':r'\d ?°|degrees','S':r'potting (?:mix|soil|medium)|soil mix|\bpH\b|parts? (?:peat|perlite|sand|bark)|perlite|orchid bark|well[- ]drain','D':r'root rot|leaf spot|mildew|blight|botrytis|virus|crown rot|stem rot|rust|anthracnose|wilt\b|scab|canker|soft rot','E':r'easy|difficult|beginner|challeng|low[- ]maintenance|carefree|finicky|fussy|forgiving','B':r'bloom|flowers? (?:in|appear|from)','G':r'spac(?:e|ing)|apart','C':r'container|\bpots?\b|gallon'}
NUM=re.compile(r'\d|every|once|twice|weekly|monthly|(?:one|two|three|four) (?:to|or) (?:two|three|four|five)|annually|year')
SRC=['ohp','sill','jug','clemson','iowa','aos','wisc','umd','ncsu','mbg','ifas','bloom','gth','pla','rhs','pct','epi','web','extra']
def load():
    p='index.pkl'
    if os.path.exists(p) and os.path.getmtime(p)>os.path.getmtime('corpus.json'): return pickle.load(open(p,'rb'))
    I=[]
    for d,k,u,t in json.load(open('corpus.json',encoding='utf-8')):
        S=[]
        if len(t)<90000:
            for l in t.split('\n'):
                if len(l)<25 or (len(l)>60 and l.count(' ')<len(l)/14): continue
                for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
                    if 25<len(s)<900: S.append(re.sub(r'\s+',' ',s).strip())
        I.append((d,k,u,S))
    pickle.dump(I,open(p,'wb')); return I
if __name__=='__main__':
    I=load(); mx=int(sys.argv[1]); CL=sys.argv[2] if len(sys.argv)>2 else 'WFRPTSDE'; seen=set()
    for l in sys.stdin:
        p=[x.strip() for x in l.rstrip('\n').split('||')]
        if len(p)<2: continue
        print('\n### '+p[0]); pages=[x for x in I if re.search(p[1],x[0]+'/'+x[1],re.I) and (len(p)<3 or any(re.search(p[2],s,re.I) for s in x[3]))]
        pages.sort(key=lambda x:SRC.index(x[0]) if x[0] in SRC else 99); print('pages:',len(pages))
        per=mx//len(CL)
        for c in CL:
            cand=[]
            for i,(d,k,u,S) in enumerate(pages):
                n=0
                for s in S:
                    m=re.search(K[c],s,re.I)
                    if m and n<6:
                        n+=1; q=(2 if NUM.search(s) else 0)-(1 if len(s)>300 else 0)-n*0.35-i*0.03
                        cand.append((q,d,k,s,m.start()))
            cand.sort(key=lambda z:-z[0]); tot=0; used={}; o=[]
            for q,d,k,s,a in cand:
                key=d+':'+k[-34:]
                if used.get(key,0)>=2 or s[:60] in seen: continue
                x=s if len(s)<=200 else ('…' if a>80 else '')+s[max(0,a-80):max(0,a-80)+200]
                if tot+len(x)>per: break
                used[key]=used.get(key,0)+1; seen.add(s[:60]); tot+=len(x)+len(key); o.append(f'<{key}> {x}')
            if o: print(c+': '+' '.join(o))
