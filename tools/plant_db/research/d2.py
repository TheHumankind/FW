"""d2.py [CLASSES] < lines 'group || page regex [|| body regex] ' : compact numeric evidence per care field, all sources at once"""
import sys,re,json,collections
sys.path.insert(0,'code'); from dos import load,SRC
N=r'(?:\d+(?:\.\d)?|one|two|three|four|five|six|seven|eight|nine|ten|twelve|fourteen|other|few|couple(?: of)?|several)'
IV=re.compile(r'(?:(?:about |only )?every (?:'+N+r')?(?:\s?(?:-|–|to|or)\s?'+N+r')?\s?(?:other )?(?:days?|weeks?|months?|years?|spring|summer|season)|(?:once|twice|'+N+r' times)(?: or (?:twice|two|three))?(?: times)? (?:a|per|each|every|during|in|over)(?: the)? (?:day|week|month|year|season|spring|summer|growing season|winter)|\b(?:weekly|bi-?weekly|daily|monthly|bi-?monthly|annually|yearly)\b|(?:at )?'+N+r'(?:\s?(?:-|–|to)\s?'+N+r')?[- ](?:day|week|month|year)s?(?: intervals?)?)',re.I)
DR=re.compile(r'(?:top (?:\w+ ){0,5}(?:inch(?:es)?|third|half|cm|layer|of the (?:soil|potting mix|compost))[^.;]{0,34}|dry (?:out )?(?:completely|slightly|thoroughly|between)[^.;]{0,18}|(?:evenly|consistently|constantly|always|slightly|moderately) moist[^.;]{0,24}|\d+ ?(?:-|–)? ?\d*% [^.;]{0,24}dry|(?:half|halfway|3/4|1/2|2/3|1/3|three[- ]quarters)[^.;]{0,20}dry|sparingly[^.;]{0,20}|inch of water|surface[^.;]{0,20}dry|dry to the touch[^.;]{0,26})',re.I)
TE=re.compile(r'(?:-?\d{1,3}\s?(?:°|º|degrees)?\s?[FC]?\s?(?:-|–|to|and)\s?)?-?\d{1,3}\s?(?:°|º|degrees)\s?(?:F(?:ahrenheit)?|C(?:elsius)?)?\b',re.I)
PO=re.compile(r'(?:\d+(?:\.\d+)?(?:\s?(?:-|–|to|or)\s?\d+)?\s?(?:″|"|”|-?\s?inch(?:es)?|-?\s?cm|-?\s?gallons?|-?\s?quarts?|\'\')(?:[- ](?:diameter|wide|deep|size[d]?|plastic|clay|round))?\s?(?:pots?|containers?|grow pots?|baskets?)|(?:one|two|1|2|1-2|a) (?:pot )?sizes? (?:up|larger|bigger)|\d(?:\s?(?:-|–|to)\s?\d)? ?(?:″|"|”|inch(?:es)?) (?:larger|wider|bigger)|(?:slightly )?(?:pot|root)[- ]?bound|snug|shallow (?:pot|container)|deep (?:pot|container)|terra ?cotta|(?:spac|apart|space)[^.;]{0,40}(?:inch|feet|foot|cm)[^.;]{0,10}|\d+(?:\s?(?:-|–|to)\s?\d+)? (?:inches|feet) apart)',re.I)
SO=re.compile(r'(?:perlite|pumice|orchid bark|fir bark|\bbark\b|cactus (?:and succulent )?(?:mix|soil)|succulent (?:mix|soil)|peat(?: moss)?|sphagnum|vermiculite|coarse sand|coco(?:nut)? (?:coir|chips|fiber)|sandy loam|loam\b|humus|organic matter|all[- ]purpose potting (?:soil|mix)|general[- ]purpose potting|potting (?:soil|mix)|pH (?:of |between |range of |should be )?[^.;]{0,24}\d(?:\.\d)?(?:\s?(?:-|–|to|and)\s?\d(?:\.\d)?)?|acidic?|alkaline|well[- ]drain(?:ed|ing))',re.I)
DIS={'rootrot':r'root[- ]?rots?','crownrot':r'crown rot','stemrot':r'stem rot|stem blight','softrot':r'soft rot|erwinia','bactspot':r'bacterial (?:leaf ?spot|blight|leaf|spot)|xanthomonas','leafspot':r'leaf[- ]?spots?\b','pmildew':r'powdery mildew','dmildew':r'downy mildew','mildew':r'(?<!powdery )(?<!downy )mildew','rust':r'\brusts?\b','botrytis':r'botrytis|gr[ae]y mou?ld','anthrac':r'anthracnose','southern':r'southern (?:stem )?blight|sclerotium','virus':r'mosaic|virus','fusarium':r'fusarium','vertic':r'verticillium','blackspot':r'black ?spot','fireblight':r'fire ?blight','canker':r'canker','scab':r'\bscab\b','clubroot':r'club ?root','lateblight':r'late blight','earlyblight':r'early blight','endrot':r'end[- ]rot','damping':r'damping[- ]?off','bulbrot':r'(?:bulb|corm|tuber|rhizome|basal) rots?','nemat':r'nematode','edema':r'edema|oedema','scorch':r'scorch','needle':r'needle ?cast|needle blight','tipblight':r'tip blight|twig blight|diplodia','phytoph':r'phytophthora','smut':r'\bsmuts?\b','yellows':r'aster yellows','curl':r'leaf curl','brownrot':r'brown rot','gall':r'crown gall','petal':r'petal blight|flower blight|blossom blight','chlorosis':r'chlorosis','oakwilt':r'oak wilt','dutch':r'dutch elm','blackrot':r'black rot','blackleg':r'blackleg','leafblight':r'leaf blight','bactwilt':r'bacterial wilt','whitemold':r'white mold|sclerotinia','noserious':r'no serious (?:insect|disease|pest)'}
PC={'W':r'\bwater(?:ing|ed|s)?\b|moist|soak|dry out|dries out|irrigat','F':r'fertili|\bfeed(?:ing)?\b|plant food|compost','R':r'repot|re-pot|\bpot(?:ted)? (?:it |them )?on\b|transplant|divi(?:de|sion|ding)|new pot|larger (?:pot|container)','P':r'\bprun|cut (?:\w+ ){0,3}back|pinch|deadhead|trim|remove (?:spent|faded|dead|old)'}
SE=re.compile(r'(?:early |late |mid-?)?(?:spring|summer|fall|autumn|winter|january|february|march|april|june|july|august|september|october|november|december)(?:[^.;]{0,12}(?:spring|summer|fall|autumn|winter|march|april|september|october))?|after (?:flower|bloom)[^.;]{0,18}|any ?time[^.;]{0,16}',re.I)
def snip(s,m,a=26,b=30):
    x=s[max(0,m.start()-a):m.end()+b]; x=re.sub(r'^\S*\s','',x) if m.start()>a else x
    return re.sub(r'\s\S*$','',x) if m.end()+b<len(s) else x
def main():
    I=load(); CL=sys.argv[1] if len(sys.argv)>1 else 'WFRPTSCDO'; LIM=int(sys.argv[2]) if len(sys.argv)>2 else 330
    for l in sys.stdin:
        p=[x.strip() for x in l.rstrip('\n').split('||')]
        if len(p)<2: continue
        pg=[x for x in I if re.search(p[1],x[0]+'/'+x[1],re.I) and (len(p)<3 or any(re.search(p[2],s,re.I) for s in x[3]))]
        pg.sort(key=lambda x:SRC.index(x[0]) if x[0] in SRC else 99)
        print(f'\n### {p[0]}: {len(pg)} pages:',' '.join(sorted({x[0]+'('+str(sum(y[0]==x[0] for y in pg))+')' for x in pg})))
        for c in CL:
            if c in 'WFRP':
                o=[];tot=0;cnt=collections.Counter()
                C=[]
                for i,(d,k,u,S) in enumerate(pg):
                    for s in S:
                        if not re.search(PC[c],s,re.I): continue
                        if c=='W' and re.search(r'fertili|\bfeed',s,re.I): continue
                        if c in 'FRP' and c!='F' and False: continue
                        m=IV.search(s); q=3
                        if c=='W':
                            if not m or re.search(r'hours?|year',m.group(0)): m=DR.search(s); q=2
                        elif c=='P' or (not m): m=SE.search(s) or m; q=2 if m else 0
                        if c=='R' and m and not re.search(r'year|spring|summer|fall|winter|month|season|flower',m.group(0),re.I): q=1
                        if c=='F' and m and re.search(r'year|hours',m.group(0)): q=1
                        if m: C.append((q-cnt[d]*0.8-len(s)/900,d,snip(s,m))); cnt[d]+=1
                C.sort(key=lambda z:-z[0]); by=collections.OrderedDict()
                for q,d,x in C:
                    if tot+len(x)>LIM: continue
                    if len(by.get(d,[]))>=3: continue
                    by.setdefault(d,[]).append(x); tot+=len(x)+3
                if by: print(c+': '+' '.join(f'{d}[{"; ".join(v)}]' for d,v in by.items()))
            elif c=='T':
                by=collections.OrderedDict()
                for d,k,u,S in pg:
                    for s in S:
                        for m in TE.finditer(s):
                            if re.search(r'latitude|angle|slope|rotat',s): continue
                            w=re.sub(r'\s?(degrees|°|º)\s?','°',m.group(0)); a=re.findall(r'(below|above|under|night|day|winter|min\w*|ideal\w*|best|prefer\w*|optim\w*|avoid|tolerat\w*|soil|germinat\w*|hardy|store|chill\w*|frost)',s[max(0,m.start()-45):m.start()],re.I)
                            v=(a[-1].lower()+' ' if a else '')+w
                            if len(by.get(d,[]))<5 and v not in by.get(d,[]): by.setdefault(d,[]).append(v)
                if by: print('T: '+' '.join(f'{d}[{"; ".join(v)}]' for d,v in by.items())[:LIM+120])
            elif c in 'SC':
                by=collections.defaultdict(collections.Counter)
                for d,k,u,S in pg:
                    for s in S:
                        for m in (SO if c=='S' else PO).finditer(s): by[m.group(0).lower().replace('”','"').replace('″','"')][d]+=1
                L=sorted(by.items(),key=lambda z:(-len(z[1]),-sum(z[1].values()))); o='';
                for w,cn in L:
                    x=f'{w}({",".join(list(cn)[:4])}) '
                    if len(o)+len(x)>LIM: break
                    o+=x
                if o: print(c+': '+o)
            elif c=='D':
                t=collections.defaultdict(set)
                for d,k,u,S in pg:
                    tx=' '.join(S)
                    for n,r in DIS.items():
                        if re.search(r,tx,re.I): t[n].add(d)
                print('D: '+' '.join(f'{n}({",".join(sorted(v))})' for n,v in sorted(t.items(),key=lambda z:-len(z[1]))[:12]))
            elif c=='O':
                o=[]
                for d,k,u,S in pg:
                    for s in S:
                        m=re.search(r'ranked it (\w+)|\b(easy|easiest|difficult|challenging|finicky|fussy|beginners?)\b[^.]{0,40}',s,re.I)
                        if m and d in('ohp','sill','clemson','wisc','mbg','bloom','aos','iowa','ncsu','ifas','umd') and sum(x.startswith(d) for x in o)<2: o.append(f'{d}:{m.group(0)[:46]}')
                print('O: '+' | '.join(o)[:LIM-60])
if __name__=='__main__': main()
