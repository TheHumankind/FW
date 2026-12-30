"""q.py 'title regex' CLASSES [maxchars] [body regex]  -> relevant sentences per page"""
import sys,re,json
K={'W':r'\bwater(?:ing|ed)?\b|moist|dry out|drought|inch(?:es)? of water','F':r'fertili[sz]|\bfeed|compost|manure|nitrogen','R':r'repot|re-pot|transplant|divid(?:e|ing)|division|pot[- ]?bound|root[- ]?bound|larger pot|container','P':r'prun|cut back|pinch|deadhead|trim|shear','T':r'\d ?° ?[FC]|degrees|temperature','D':r'\brot\b|mildew|blight|leaf spot|rust|wilt|anthracnose|virus|canker|botrytis|disease','L':r'\blight\b|full sun|shade','S':r'soil|potting mix|\bpH\b|peat|perlite','B':r'bloom|flower','Z':r'feet tall|inches tall|feet high|height|spread','X':r'toxic|poison'}
C=json.load(open('corpus.json',encoding='utf-8'))
def run(rx,cl,mx=1200,body=None,srcs=None):
    n=0
    for d,k,u,t in C:
        if srcs and d not in srcs: continue
        if not re.search(rx,k,re.I): continue
        if body and not re.search(body,t,re.I): continue
        S=[s.strip() for l in t.split('\n') for s in re.split(r'(?<=[.!?])\s+(?=[A-Z])',l) if len(s)>25]
        o=[];tot=0;seen=set()
        for c in cl:
            got=0
            for s in S:
                if s in seen or not re.search(K[c],s,re.I): continue
                x=re.sub(r'\s+',' ',s)[:240]
                if got>=3 or tot+len(x)>mx: break
                o.append(c+': '+x); seen.add(s); got+=1; tot+=len(x)
        if o: n+=1; print(f'[{d}/{k}]'); print('\n'.join(o))
    return n
if __name__=='__main__':
    a=sys.argv; print('pages',run(a[1],a[2],int(a[3]) if len(a)>3 else 1200,a[4] if len(a)>4 else None))
