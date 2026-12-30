"""export.py [id regex]: per-plant facts and per-plant verification -> plant_facts.json (numbers, codes and URLs only, no source text)"""
import sys,re,json,collections,pickle,statistics as st,time
sys.path.insert(0,'code'); import verify as V, disauto
from verify import care,pages,check,F,IP,G,AU,XT,months,rng
from multiprocessing import Pool
TOK={'-','--','a','b','m','x','d','0','constant'}
C=care(); IND=json.load(open('indoor.json',encoding='utf8')); TOXSRC=None
NOTSYN={'graptoveria','prayer-plants','cherimoya','sprouts-microgreens','indoor-aquatics','cool-season-annuals'}
for _i,_v in AU.items():      # pages under an older or newer name of the same species
    if _i not in NOTSYN:
        for _s in _v['src']:
            if _s.get('lv')=='related': _s['lv']='species'
INDOOR=('bright','medium','low','any')
RANK={(s,b):r for r,(s,b) in enumerate([('2+','species'),('2+','genus'),('2+','group'),('1','species'),('1','genus'),('1','group'),('d','species'),('d','genus'),('d','group'),('n','group'),('0','group')])}
def sites(S): return {re.sub(r'\(.*','',x) for x in S if x not in TOK and x not in('n','')}
def stat(f,S):
    n=len(sites(S))
    if f in('dis','pkind'): return '2+' if S>={'a','b'} else '1' if 'a' in S else '0'
    if f=='winter' and '0' in S: return 'n'
    if f=='winter' and 'constant' in S: return 'd'
    if n>=2: return '2+'
    if n==1: return '1'
    return 'd' if S&{'d','m','x'} else 'n' if S&{'-','--'} else '0'
def best(*c):
    c=[x for x in c if x]; return min(c,key=lambda x:RANK.get((x[0],x[1]),99)) if c else ('0','group',0)
nice=lambda x:int(round(x/5.0)*5) if x>=30 else int(round(x))
def r2(x): return int(round(x/50.0)*50) if x>=400 else int(round(x/10.0)*10) if x>=100 else nice(x)
def own(i,lv=('species',)): return [s for s in AU[i]['src'] if s.get('lv') in lv]
def size(i,n,key):
    """(typical, max, sites, basis)"""
    for lv,b in ((('species',),'species'),(('cogen','genus'),'genus'),(None,'group')):
        S=own(i,lv) if lv else [s for j in G[n] for s in AU[j]['src'] if s.get('lv')=='species']
        v=[(s['s'],float(s[key][0]),float(s[key][1])) for s in S if s.get(key)]
        if not v: continue
        by={}
        for a,l,h in v: by.setdefault(a,[]).append((l,h))
        mids=[st.mean((l+h)/2 for l,h in x) for x in by.values()]; hi=max(h for x in by.values() for l,h in x); typ=st.median(mids)
        ps={s['s'] for s in S if s.get(key+'max')}
        if b=='species' and ps: hi=max(hi,max(float(s[key+'max']) for s in S if s.get(key+'max')) if len(by)<2 else hi)
        ok={a for a,x in by.items() if any(l*0.6<=typ<=h*1.6 for l,h in x)}|{a for a in ps if any(typ<=float(s[key+'max'])*1.3 for s in S if s.get(key+'max'))}
        return [r2(typ),r2(max(hi,typ))],ok,b
    S=own(i); v=[float(s[key+'max']) for s in S if s.get(key+'max')]
    if v: return [r2(max(v)*0.7),r2(max(v))],{'pfaf'},'species'
    return None,set(),'group'
SEAS={'Spring':(3,4,5),'Summer':(6,7,8),'Fall':(9,10,11),'Winter':(12,1,2)}
def bloom(i,n,c):
    g=c.get('bloom','? ?').split()
    if g[0] in('rare','none','once'): return {'kind':g[0]},None
    if g[0]=='indoor': return {'kind':'months','months':sorted(months(g[1])),'indoor':True},None
    for lv,b in ((('species',),'species'),(('cogen','genus'),'genus')):
        W=collections.Counter(); tot=0; M=[]
        for s in own(i,lv):
            if s.get('months'): M.append((s['s'],set(s['months']),1.0))
            elif s['s']=='ncsu' and s.get('bloom'):
                q={m for x in s['bloom'] for m in SEAS.get(x,())}
                if q: M.append(('ncsu',q,0.6))
        if not M: continue
        by={}
        for a,q,w in M: by.setdefault(a,[]).append((q,w))
        for a,x in by.items():
            tot+=x[0][1]
            for q,w in x:
                for m in q: W[m]+=w/len(x)
        res={m for m in W if W[m]>=0.5*tot-1e-6}
        if not res: res=max(M,key=lambda z:z[2])[1]
        ok={a for a,x in by.items() if any(len(q&res)>=0.5*min(len(q),len(res)) for q,w in x)}
        return {'kind':'months','months':sorted(res)},(ok,b)
    q=sorted(months(g[0])) if g[0]!='?' else []
    return ({'kind':'months','months':q} if q else None),None
def ph(i,n):
    for lv,b in ((('species',),'species'),(('cogen','genus'),'genus'),(None,'group')):
        S=own(i,lv) if lv else [s for j in G[n] for s in AU[j]['src'] if s.get('lv')=='species']
        by={}
        for s in S:
            if s.get('ph'): by.setdefault(s['s'],set()).update(x.lower() for x in s['ph'] if x in('Acid','Neutral','Alkaline'))
        num=[(float(s['pho'][0]),float(s['pho'][1])) for s in S if s['s']=='ecocrop' and s.get('pho') and 'NA' not in s['pho'] and s['pho'][0]]
        if not by and not num: continue
        cl=[k for k in('acid','neutral','alkaline') if by and sum(k in x for x in by.values())*2>=len(by)]
        r={'classes':cl or sorted(max(by.values(),key=len)) if by else []}
        if num: r['range']=[round(min(a for a,_ in num),1),round(max(b2 for _,b2 in num),1)]
        ok={a for a,x in by.items() if x&set(cl)}|({'ecocrop'} if num else set())
        return r,ok,b
    return None,set(),'group'
HARD_OK=('ncsu','mbg','rhs','pfaf')
def tmin(i,n,c):
    t=c['temp'].split()
    if len(t)>1: return None
    for lv,b in ((('species',),'species'),(('cogen','genus'),'genus')):
        by={}
        for s in own(i,lv):
            if s.get('tmin') is not None and s['s'] in HARD_OK: by.setdefault(s['s'],[]).append(float(s['tmin']))
        if by:
            v=sorted(max(x) for x in by.values()); m=v[len(v)//2] if len(v)%2 else v[len(v)//2]   # median, the warmer one of the middle pair
            return round(m),{a for a,x in by.items() if max(x)<=m+3},b
    v=sorted(float(s['tmin']) for j in G[n] for s in AU[j]['src'] if s.get('tmin') is not None and s['s'] in HARD_OK and s.get('lv')=='species')
    return (round(v[len(v)//2]),set(),'group') if v else None
def topt(i,n,c,sp):
    lo,hi=rng(c['temp'].split()[0]); E=[]
    for p in sp:
        for x in F[p]['TO'][:3]: E.append((p[0],float(x[0]),float(x[1])))
    for x in XT.get(i,[]): 
        if x[4]=='species': E.append((x[0],float(x[1]),float(x[2])))
    E=[e for e in E if e[2]-e[1]<=22 and e[2]<=40]
    ok={a for a,l,h in E if l<=hi and h>=lo and abs((l+h)/2-(lo+hi)/2)<=5}
    return ok
def light(i,n,c):
    g=c['light'].split()[0]
    if g in INDOOR: return None
    by={}
    for s in own(i):
        if s.get('light'): by.setdefault(s['s'],set()).update('part' if x=='dapple' else x for x in s['light'])
    N=len(by)
    if N<2: return None
    fs,fp,fd=[sum(k in x for x in by.values())/N for k in('sun','part','shade')]
    l='sun_part' if fs>=0.5 and fp>0.5 else 'sun' if fs>=0.5 else 'shade' if fp>=0.5 and fd>0.5 else 'part' if fp>=0.5 else 'shade' if fd>=0.5 else g
    need={'sun':{'sun'},'sun_part':{'sun','part'},'part':{'part'},'shade':{'shade','part'}}[l]
    return l,{a for a,x in by.items() if x&need}
CAUSE=[('oxalates',r'oxalate|raphide'),('cardiac',r'cardiac|cardio|glycosides? .*heart|bufadienolide|convallatoxin|oleandrin|digitoxin|cardenolide'),('cyanide',r'cyano|cyanid|amygdalin|prunasin|hydrocyan'),('solanine',r'solanin|solanid|glycoalkaloid|tomatin'),('cycasin',r'cycasin|cycad'),('taxine',r'taxin'),('toxalbumin',r'ricin\b|abrin|toxalbumin|robin\b|phytotoxin'),('grayanotoxin',r'grayanotox|andromedotox'),('colchicine',r'colchicin'),('lycorine',r'lycorin'),('tulipalin',r'tulipalin|tuliposide'),('aloin',r'anthraquinon|aloin|barbaloin|anthracene'),('photo',r'psoralen|furanocoumarin|furocoumarin|phototox|photosens|sunlight'),('allium',r'propyl disul|allyl|thiosulph|sulfoxide|disulfide'),('caffeine',r'caffein|theobromin'),('persin',r'persin\b'),('capsaicin',r'capsaicin'),('lectins',r'lectin|haemagglut|hemagglut|phasin'),('thujone',r'thujon'),('nicotine',r'nicotin'),('saponins',r'saponin'),('alkaloids',r'alkaloid|atropin|scopolam|aconitin|delphin|hyoscyam|protopin|berberin|lobelin|sanguinar'),('terpenes',r'terpen|diterpen|euphorb|ingenol|phorbol|latex|sap\b'),('oils',r'essential oil|volatile oil|limonene|linalool|menthol|pulegone|carvacrol|thymol|camphor'),('glycosides',r'glycosid|protoanemonin|ranunculin')]
def tox(i,n):
    S=[s for s in AU[i]['src'] if s.get('lv') in('species','genus','cogen')]; T=AU[i].get('tox') or {}; ad=collections.defaultdict(set); an=collections.defaultdict(set); ch=collections.defaultdict(set); txt=''; pets=collections.defaultdict(set); seen=set()
    for s in S:
        a=s['s']; pr=s.get('prob') or []
        if a=='ncsu':
            seen.add(a); sev=(s.get('ps') or [''])[0]; txt+=' '.join(map(str,(s.get('pt') or [])))+' '+' '.join(map(str,(s.get('psy') or [])))+' '
            L={'Low':'mild','Medium':'toxic','High':'dangerous'}.get(sev)
            if 'Poisonous to Humans' in pr or (L and L!='mild'): ad[L or 'mild'].add(a)
            elif 'Contact Dermatitis' in pr: ad['mild'].add(a)
            else: ad['safe'].add(a)
            if 'Problem for Children' in pr: ch[{'mild':'toxic','toxic':'toxic','dangerous':'dangerous'}.get(L,'mild') if 'Poisonous to Humans' in pr else 'mild'].add(a)
            pz=[k for k in('Cats','Dogs','Horses') if 'Problem for '+k in pr]
            for k in pz: pets[k.lower()].add(a)
            if pz: an[{'dangerous':'dangerous','toxic':'toxic'}.get(L,'mild')].add(a)
            else: an['safe'].add(a)
        elif a=='rhs':
            seen.add(a); h=s.get('harm') or ''; txt+=h+' '
            H,_,Pt=h.partition('Pets') if 'Pets' in h and not h.startswith('Humans/Pets') else (h,'',h if h.startswith('Humans/Pets') else '')
            if h.startswith('Pets'): H=''; Pt=h
            lev=lambda x:'dangerous' if re.search(r'fatal|deadly|HIGHLY TOXIC',x) else 'toxic' if 'TOXIC' in x else 'mild' if re.search(r'harmful|irritant|allergen|not to be eaten|bitter|toxin',x,re.I) else 'safe'
            ad[lev(H)].add(a); q=lev(Pt); q='toxic' if 'TOXIC to pets' in h and q in('safe','mild') else q; an[q].add(a)
            for k,w in(('dogs','dog'),('cats','cat'),('horses','horse')):
                if re.search(w,Pt or h[h.find('pets'):] if 'pets' in h else Pt,re.I) and q!='safe': pets[k].add(a)
        elif a=='pfaf':
            h=s.get('haz') or ''
            if h.startswith('Habitats') or not h: continue
            seen.add(a); 
            if h.lower().startswith('none known'): ad['safe'].add(a)
            else: ad['toxic' if re.search(r'\bfatal|deadly|very poisonous|highly toxic|highly poisonous',h,re.I) else 'mild'].add(a); txt+=h+' '
    for nm,x in (T.get('aspca') or {}).items():
        seen.add('aspca'); tt=[k for k in x if 'T' in x[k]]
        for k in tt: pets[k].add('aspca')
        an['toxic' if tt else 'safe'].add('aspca')
    for nm,x in (T.get('uc') or {}).items():
        seen.add('uc'); ad['toxic' if 1 in x else 'mild'].add('uc'); an['toxic' if 1 in x else 'mild'].add('uc'); txt+=(' oxalate' if 3 in x else '')
    for nm,x in (T.get('uc2') or {}).items():
        seen.add('uc'); sv='dangerous' if re.search('very toxic',x) else 'toxic' if re.search(r'severe|strong|CV|RP',x) else 'mild'; ad[sv].add('uc')
    for nm,x in (T.get('po') or {}).items(): seen.add('poison.org'); ad['mild' if x=='T' else 'safe'].add('poison.org')
    O=['safe','mild','toxic','dangerous']
    def pick(D):
        """the strictest level that two sites support (a stricter single vote counts as support for the milder level); a single stricter vote wins over 'safe' as one source"""
        if not D: return None,set()
        for k in(3,2,1):
            s=set().union(*[D[O[q]] for q in range(k,4) if O[q] in D]) if any(O[q] in D for q in range(k,4)) else set()
            if len(s)>=2 or (len(s)==1 and (k==1 or not any(O[q] in D for q in range(0,k)) )): return O[k],s
        s=set().union(*[D[O[q]] for q in(1,2,3) if O[q] in D]) if any(O[q] in D for q in(1,2,3)) else set()
        return ('mild',s) if s else ('safe',D['safe'])
    A,sa=pick(ad); N,sn=pick(an)
    flag=lambda D:set().union(*[D[k] for k in('mild','toxic','dangerous') if k in D]) if any(k in D for k in('mild','toxic','dangerous')) else set()
    if 'dangerous' in ad and 'ncsu' in ad['dangerous']: A,sa='dangerous',flag(ad)
    for k in('toxic','dangerous'):      # animals: the strictest rating wins, every site that calls the plant harmful counts as support
        if k in an: N,sn=k,flag(an)
    if A is None: A='safe'
    # children: at least the adult level; NCSU 'Problem for Children' lifts it
    c1,sc=pick(ch) if ch else (None,set()); K=max([A]+([c1] if c1 else []),key=O.index)
    if A in('toxic',) and ch: K=max(K,'toxic',key=O.index)
    cause=[k for k,r in CAUSE if re.search(r,txt,re.I)][:3]
    return {'adults':A,'children':K,'animals':N,'cause':cause,'pets':{k:sorted(v) for k,v in pets.items()}},{'adults':sa,'children':sc|sa if K==A else sc,'animals':sn},sorted(seen),{k:sorted(set().union(v)) for k,v in an.items()}
SKIPF=('light','hours','temp','tmin')
def group(n):
    c=C[n]; P=pages(n,c); man=V.MAN; Rg=check(n,c,P); out={}
    V.MAN=collections.defaultdict(lambda: collections.defaultdict(set))
    gst={f:(stat(f,S),'group',len(sites(S))) for f,(S,_) in Rg.items()}
    for i in G[n]:
        L=[(d,k,l) for d,k,l in IP.get(i,[]) if (d,k) in F]; sp={(d,k):'sp' for d,k,l in L if l=='sp'}; ge={(d,k):l for d,k,l in L}
        Rs=check(n,c,sp) if sp else {}; Rx=check(n,c,ge) if ge else {}; ck={}
        for f in Rg:
            if f in SKIPF: continue
            q=[gst[f]]
            for R,b in((Rs,'species'),(Rx,'genus')):
                if f in R:
                    s=stat(f,R[f][0]); 
                    if s in('2+','1') and not(f=='ease' and c['ease']=='medium'): q.append((s,b,len(sites(R[f][0]))))
            ck[f]=best(*q)
        if c['ease']=='medium': ck['ease']=('d','group',gst['ease'][2])
        o={'group':n}
        # diseases
        rk,dd,dn,_=disauto.propose(n,c,sp,i) if sp else ([],{},{},set()); a=[k for k in rk if len(dd[k])>=2][:5]; hand=c['dis'].split()
        if len(a)>=2 and hand[0]!='noserious': o['dis']=a; ck['dis']=('2+','species',len(dd[a[0]]))
        # light
        l=light(i,n,c); g=c['light'].split()[0]
        if l: o['light']=l[0]; ck['light']=('2+' if len(l[1])>=2 else '1','species',len(l[1])); ck['hours']=ck['light'] if l[0]!=g or gst.get('hours',('0',))[0] in('0','d') else best(gst['hours'],('2+','species',len(l[1])) if len(l[1])>=2 else None)
        else:
            w={'bright':'bright','medium':'medium','low':'low','any':'low','sun':'sun','sun_part':'sun','part':'part','shade':'shade'}[g]; q={p[0] for p in sp if w in F[p].get('L',{})}|{s['s'] for s in own(i) if s.get('light') and w in ['part' if x=='dapple' else x for x in s['light']] and g not in INDOOR}
            ck['light']=best(gst['light'],('2+','species',len(q)) if len(q)>=2 else None); 
            if 'hours' in gst: ck['hours']=gst['hours']
        # temperature
        q=topt(i,n,c,sp); ck['temp']=best(gst['temp'],('2+' if len(q)>1 else '1','species',len(q)) if q else None)
        t=tmin(i,n,c)
        if t: o['tmin']=t[0]; ck['tmin']=('2+' if len(t[1])>=2 else '1' if t[1] else 'd',t[2],len(t[1]))
        else:
            v={p[0] for p in sp for x in F[p]['TM'] if len(c['temp'].split())>1 and abs(float(x[0])-float(c['temp'].split()[1]))<=2.5}; ck['tmin']=best(gst.get('tmin',('0','group',0)),('2+' if len(v)>1 else '1','species',len(v)) if v else None)
        # size
        for key in('h','w'):
            v,ok,b=size(i,n,key); o[key]=v; ck[key]=('2+' if len(ok)>=2 else '1' if ok else 'd' if v else '0',b,len(ok))
        if g in INDOOR and o['h']:
            nat=[float(s['h'][0]) for s in own(i) if s.get('h')]; by=collections.defaultdict(list)
            for a,lo,hi,_ in IND.get(i,[]):
                if not(nat and min(nat)>=150 and hi<60): by[a].append(hi)
            if by:
                m=sorted(max(x) for x in by.values()); v=m[len(m)//2] if len(m)%2 else (m[len(m)//2-1]+m[len(m)//2])/2; o['hin']=r2(v); ck['hin']=('2+' if len(by)>1 else '1','species',len(by))
        # flowering, pH
        b,s=bloom(i,n,c); o['bloom']=b
        ck['bloom']=('2+' if len(s[0])>=2 else '1' if s[0] else 'd',s[1],len(s[0])) if s else None
        if b is None: ck['bloom']=('0','group',0)
        elif not s:   # status or indoor months from the care group: supported by own data?
            q={x['s'] for x in own(i) if (b['kind']=='rare' and re.search(r'rare|seldom|not? (?:usually |typically |often )?(?:flower|bloom)|infrequent',str(x.get('bloomtxt') or '')+str(x.get('cult') or ''),re.I)) or (b['kind']=='none' and not x.get('bloom') and not x.get('months'))}
            ck['bloom']=('2+' if len(q)>=2 else '1' if q else 'n','species' if q else 'group',len(q))
        p,ok,bb=ph(i,n); o['ph']=p; ck['ph']=('2+' if len(ok)>=2 else '1' if ok else '0',bb,len(ok))
        # toxicity
        t,s,seen,an=tox(i,n); o['tox']=t; o['toxsrc']=seen
        for k in('adults','children','animals'): ck['tox_'+k]=('2+' if len(s[k])>=2 else '1' if s[k] else '0','species',len(s[k]))
        # upkeep in the garden databases
        o['care']=sorted({str(x if isinstance(x,str) else x[0]) for s in own(i) for x in [s.get('care')] if x})
        # links
        U=[]; hs=set()
        for s in sorted(AU[i]['src'],key=lambda s:(s.get('lv')!='species',{'ncsu':0,'mbg':1,'rhs':2,'pfaf':3}.get(s['s'],4))):
            u=s.get('url') or ('https://gaez.fao.org/pages/ecocrop' if s['s']=='ecocrop' else None)
            if u and u not in U and (s['s'] not in hs or len(AU[i]['taxa'])>1 and len(U)<6): U.append(u); hs.add(s['s'])
        if 'aspca' in seen: U.append('https://www.aspca.org/pet-care/animal-poison-control/cats-plant-list')
        if 'uc' in seen: U.append('https://ccfruitandnuts.ucanr.edu/sites/default/files/2022-02/363609.pdf')
        if 'poison.org' in seen: U.append('https://www.poison.org/articles/plant')
        val=lambda p:sum(bool(F[p][x]) for x in('W','WR','F','FT','R','RS','P','PS','TO','TM','S','C','D','L','H'))
        ns=0
        for ps,cap in((sp,7),(ge,8),(P,4)):
            for p in sorted(ps,key=lambda p:-val(p)):
                if ns>=cap: break
                if p[0] in hs or p[0] in HARD_OK or val(p)<3 or not str(F[p].get('u','')).startswith('http'): continue
                hs.add(p[0]); U.append(F[p]['u']); ns+=1
        o['src']=U; o['ck']=ck; out[i]=o
    V.MAN=man
    return n,out
if __name__=='__main__':
    t0=time.time(); rx=re.compile(sys.argv[1]) if len(sys.argv)>1 else None; ns=[n for n in C if not rx or any(rx.search(i) for i in G[n])]; R={}
    with Pool(8) as pool:
        for n,o in pool.imap_unordered(group,ns,chunksize=2): R.update(o)
    if rx: print(json.dumps({i:R[i] for i in R if rx.search(i)},ensure_ascii=False,indent=0)[:6000]); sys.exit()
    order=[i for n in G for i in G[n]]; json.dump({i:R[i] for i in order},open('plant_facts.json','w',encoding='utf8'),ensure_ascii=False)
    print(len(R),'plants',round(time.time()-t0,1),'s'); T=collections.defaultdict(collections.Counter)
    for i,o in R.items():
        for f,x in o['ck'].items(): T[f][x[0],x[1]]+=1
    for f,c in T.items(): print(f'{f:13}',' '.join(f'{a}/{b[:2]}:{m}' for (a,b),m in sorted(c.items(),key=lambda z:RANK.get(z[0],99))))
