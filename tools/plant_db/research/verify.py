"""verify.py [names regex] [-v]: checks every drafted care value against the extracted facts; prints weak cells with what the sources say"""
import re,sys,json,pickle,collections,glob
sys.path.insert(0,'code')
ROOT='C:/Users/Longs/Desktop/FlowerWorld/.claude/worktrees/working-branches-claude-folder-82be1f/tools/plant_db/'
F=pickle.load(open('facts.pkl','rb')); IP=json.load(open('idpages.json',encoding='utf-8'))
G={}
from ev import host
MAN=collections.defaultdict(lambda: collections.defaultdict(set))   # evidence read by eye: group -> field -> sites
if __import__('os').path.exists(ROOT+'manual_evidence.txt'):
    for l in open(ROOT+'manual_evidence.txt',encoding='utf-8'):
        p=[x.strip() for x in l.split('|')]
        if len(p)>=4 and not l.startswith('#'):
            for g in p[0].split(','):
                for f in p[1].split(','): MAN[g.strip()][f.strip()].add(host(p[2]))
for l in open(ROOT+'groups.txt',encoding='utf-8'):
    if ':' in l and not l.startswith('#'): n,x=l.split(':',1); G[n.strip()]=x.split()
def care():
    C=collections.OrderedDict(); cur=None
    for f in sorted(glob.glob(ROOT+'care/*.txt')):
        for l in open(f,encoding='utf-8'):
            l=l.rstrip('\n')
            if not l.strip() or l.startswith('#'): continue
            if l.startswith('@'):
                n,_,r=l[1:].partition('||'); cur=C.setdefault(n.strip(),{'re':r.strip(),'file':f}); continue
            k,_,v=l.partition(' '); cur[k]=v.split(' #')[0].strip()
    return C
NK={p:re.sub(r'_+','-',p[0]+'/'+p[1]) for p in F}
DROP={g:{tuple(p) for p in L} for g,L in json.load(open('redrop.json')).items()} if __import__('os').path.exists('redrop.json') else {}   # group-regex pages about another genus
def pages(n,c):
    r=re.compile(c['re'],re.I) if c['re'] else None; P={}
    for i in G[n]:
        for d,k,l in IP.get(i,[]):
            if (d,k) in F and (l=='sp' or P.get((d,k))!='sp'): P[(d,k)]=l
    if r:
        for p,k in NK.items():
            k2=re.sub(r'/p\d+-','/',k)
            if r.search(k2) and p not in DROP.get(n,()): P.setdefault(p,'re')
    for p,k in NK.items():      # pages fetched for one group: key 'grp-<group>__<topic>_<site>'
        if f'grp-{n}__' in k: P.setdefault(p,'re')
    return P
XT=json.load(open('xtemp.json',encoding='utf-8')) if __import__('os').path.exists('xtemp.json') else {}
AU=json.load(open('auto.json',encoding='utf-8'))
XM=collections.defaultdict(list)   # hardiness of the plant itself: id -> [(site, C)]
for _i,_v in json.load(open('auto.json',encoding='utf-8')).items():
    for _s in _v['src']:
        if _s.get('tmin') is not None and _s['s'] in('rhs','ncsu','mbg','pfaf') and _s.get('lv') in('species','cogen','genus',None): XM[_i].append((_s['s'],float(_s['tmin'])))
        if _s['s']=='ecocrop' and _s.get('lv')=='species' and _s.get('abs') and _s['abs'][0] not in('NA','') and float(_s['abs'][0])>=5: XM[_i].append(('ecocrop',float(_s['abs'][0])))   # growth stops below (tender crops)
rng=lambda s:tuple(float(x) for x in (s.split('-') if '-' in s[1:] and not s.startswith('-') else (re.match(r'(-?[\d.]+)-(-?[\d.]+)$',s).groups() if re.match(r'(-?[\d.]+)-(-?[\d.]+)$',s) else (s,s))))
def months(s):
    r=set()
    for p in s.split(','):
        m=re.match(r'(\d+)(?:-(\d+))?$',p)
        if m:
            a=int(m.group(1)); b=int(m.group(2) or a); x=a
            while True:
                r.add(x)
                if x==b: break
                x=x%12+1
    return r
ov=lambda a,b,c,d,t=0.2: a<=d*(1+t)+0.01 and c<=b*(1+t)+0.01
RULE={'fully':'fully mostly','mostly':'mostly fully top5','top5':'top5 top3 mostly','top3':'top3 surface top5','surface':'surface top3 moist','moist':'moist surface','wet':'wet moist','week25':'week25 moist','drought':'drought sparing week25','aquatic':'aquatic wet','soak':'soak fully','cup':'cup','bark':'mostly surface fully top5','rinse':'','flood':'wet aquatic moist','change':'','none':''}
SOIL={'airy':'perlite bark pumice orchidmix coir drain','potting':'potting drain humus','cactus':'cactusmix sand pumice perlite','bark':'bark orchidmix','epiphyte':'bark orchidmix sphagnum perlite','violet':'violet peat','acid':'acid','carniv':'sphagnum peat distilled bog','fern':'humus peat moist','mount':'bark orchidmix sphagnum','humus':'humus moist','loam':'loam humus poor drain','sandyloam':'sand loam drain','sand':'sand poor drain','clay':'clay','bog':'bog moist','pond':'loam clay','rock':'poor sand','moss':'acid moist','bonsai':'sand loam','avg':'poor drain','lean':'poor sand','rocky':'poor sand'}
TAB={'fully':(7,18),'mostly':(7,12),'top5':(5,10),'top3':(5,7),'surface':(3.5,7),'moist':(2,7),'wet':(1,5),'week25':(5,8),'drought':(5,14)}  # measured by rulestat.py (quartiles)
med=lambda v:sorted(v)[len(v)//2] if v else None
f1=lambda x:('%g'%round(x,1))
def summ(ev):
    by=collections.OrderedDict()
    for d,t in ev: by.setdefault(d,[]); by[d].append(t) if t not in by[d] and len(by[d])<3 else None
    return ' '.join(f'{d}[{",".join(v)}]' for d,v in by.items())
def check(n,c,P):
    """field -> (support domains, summary)"""
    R=collections.OrderedDict(); Q=sorted(P,key=lambda p:{'sp':0,'ge':1,'re':2}[P[p]])
    # water
    w=c['water'].split(); sp,su,au,wi=[rng(x) for x in w[:4]]; rule=w[4] if len(w)>4 else ''
    S=set();ev=[];SW=set();ew=[];SR=set();er=collections.defaultdict(set)
    for p in Q:
        f=F[p]
        for s,lo,hi,new,sn in f['W']:
            if s=='win': ew.append((p[0],f1(lo)+'-'+f1(hi))); (SW.add(p[0]) if wi[1] and ov(lo,hi,*wi) else None)
            else:
                ev.append((p[0],f1(lo)+'-'+f1(hi)+('n' if new else '')))
                if any(ov(lo,hi,*x) for x in(sp,su) if x[1]): S.add(p[0])
        for k in f['WR']: er[k].add(p[0])
    if rule=='week25': S|=er.get('week25',set())
    for k in RULE.get(rule,'').split(): SR|=er.get(k,set())
    R['water']=(S,summ(ev)); R['winter']=(SW,summ(ew)+(' sparing:%d'%len(er['sparing']) if er['sparing'] else '')); R['rule']=(SR,' '.join(f'{k}:{len(v)}' for k,v in sorted(er.items(),key=lambda z:-len(z[1]))[:7]))
    if rule in TAB and len(R['rule'][0])>=2 and len(S)<2 and any(ov(x[0],x[1],*TAB[rule],0.01) for x in(sp,su) if x[1]): R['water']=(S|{'d'},'derived from rule; '+R['water'][1])
    if len(SW)<2 and wi[1]:
        sm=su if su[1] else sp; q=(wi[0]+wi[1])/max(sm[0]+sm[1],0.1)
        if 1.4<=q<=3.2: R['winter']=(SW|{'d'},f'ratio {q:.1f}; '+R['winter'][1])
        else: R['winter']=(SW,f'RATIO {q:.1f}; '+R['winter'][1])
    if not wi[1]: R['winter']=({'0'},'no watering in winter; '+R['winter'][1])
    if rule=='change':
        s2={p[0] for p in Q for lo,hi,sn in F[p].get('WC',[]) if ov(lo,hi,*(su if su[1] else sp))}; R['water']=(s2,'change '+summ([(p[0],f1(lo)+'-'+f1(hi)) for p in Q for lo,hi,sn in F[p].get('WC',[])])); R['rule']=(s2,'change'); R['winter']=(s2,'constant')
    elif rule=='rinse':
        s2={p[0] for p in Q if F[p].get('RN')}; R['water']=(s2,'rinse '+summ([(p[0],x) for p in Q for x in F[p].get('RN',[])][:12])); R['rule']=(s2,'rinse'); R['winter']=(s2,'constant')
    elif rule in('aquatic','none','cup'): R['water']=(S|{'-'},R['water'][1])
    # fertilizer
    t=c['fert'].split(); S=set();ev=[];ST=collections.defaultdict(set)
    for p in Q:
        f=F[p]
        for k in f['FT']: ST[k].add(p[0])
        for lo,hi,s,sn in f['F']:
            ev.append((p[0],f1(lo)+'-'+f1(hi)+'d'))
            if len(t)>1 and not t[1].endswith('/y') and ov(lo,hi,*rng(t[1])): S.add(p[0])
        for lo,hi,sn in f['FY']:
            ev.append((p[0],f1(lo)+'-'+f1(hi)+'/y'))
            if len(t)>1 and t[1].endswith('/y') and ov(lo,hi,*rng(t[1][:-2]),0.01): S.add(p[0])
    if t[0]=='none': S=ST['none']
    if t[0]=='insects': S|=ST['insects']
    if len(t)>1 and t[1].startswith('0-'): S|=ST['none']|ST['lowN']
    R['fert']=(S,summ(ev)); m={'bal_half':'half','bal_quarter':'quarter half','manure':'compost','tabs':'tabs','lawn':'highN bal','rose':'rose bal'}.get(t[0],t[0])
    R['ftype']=(set().union(*[ST[x] for x in m.split()]) if m else set(),' '.join(f'{k}:{len(v)}' for k,v in sorted(ST.items(),key=lambda z:-len(z[1]))[:8]))
    # repot
    r=c['repot'].split(); S=set();ev=[];SM=collections.Counter();mm=months(r[2]) if len(r)>2 else set(); dm=collections.defaultdict(set)
    for p in Q:
        f=F[p]
        for lo,hi,sn in f['R']:
            ev.append((p[0],f1(lo)+'-'+f1(hi)))
            if len(r)>1 and ov(lo,hi,*rng(r[1]),0.01): S.add(p[0])
        for q in (f.get('SO',{}) if r[0] in('sow','plant','start','annual','lift') else f['RS']): dm[q].add(p[0])
    if r[0] in('sow','annual','plant','none','offsets','start','lift') : R['repot']=({'-','--'},summ(ev))
    else: R['repot']=(S,summ(ev))
    if mm: R['rmon']=(set().union(*[dm[q] for q in mm]),' '.join(f'{q}:{len(dm[q])}' for q in sorted(dm)))
    # prune
    r=c['prune'].split(); pk=collections.defaultdict(set);pm=collections.defaultdict(set);pf=collections.defaultdict(set)
    for p in Q:
        f=F[p]
        for k in f['P']: pk[k].add(p[0])
        for q in f['PS']: pm[q].add(p[0])
        for q in f['PF']: pf[q].add(p[0])
    if r[0]!='0':
        mm=months(r[0]); s=set().union(*[pm[q] for q in mm]) if mm else set()
        if len(mm)>=11: s|=pf['any']|pk['dead']
        if 'after_bloom' in r: s|=pf['after_bloom']
        GROWK={'spent','dead','pinch','suckers','harvest','train','thin','shape','mow','runners'}   # work that follows growth and flowering, no calendar date of its own
        ks=set(r[1].split(',')) if len(r)>1 else set()
        if len(s)<2 and mm and ks<=GROWK and mm<=set(range(3,12)): s=set(s)|{'d'}
        R['pmon']=(s,' '.join(f'{q}:{len(pm[q])}' for q in sorted(pm))+' '+' '.join(f'{k}:{len(v)}' for k,v in pf.items()))
    kinds=[k for k in (r[1].split(',') if len(r)>1 else ['none'])]
    bad=[k for k in kinds if len(pk[k])<2 and k not in('none',)]
    R['pkind']=(set() if bad and len(bad)==len(kinds) else {'a','b'} if not bad else {'a'},('weak '+','.join(bad)+' | ' if bad else '')+' '.join(f'{k}:{len(v)}' for k,v in sorted(pk.items(),key=lambda z:-len(z[1]))[:9]))
    # temperature
    r=c['temp'].split(); a,b=rng(r[0]); S=set();ev=[];SM=set();em=[]
    for p in Q:
        for lo,hi,sn in F[p]['TO']:
            ev.append((p[0],f'{lo}-{hi}'))
            if (abs(lo-a)<=3 and abs(hi-b)<=3) or (min(hi,b)-max(lo,a))>=0.6*(hi-lo): S.add(p[0])
        for x,sn in F[p]['TM']:
            em.append((p[0],str(x)))
            if len(r)>1 and abs(x-float(r[1]))<=3: SM.add(p[0])
    fit=lambda lo,hi:(abs(lo-a)<=3 and abs(hi-b)<=3) or (min(hi,b)-max(lo,a))>=0.6*(hi-lo) and min(hi,b)>=max(lo,a)
    xs=collections.defaultdict(list)
    for i in G[n]:
        for x in XT.get(i,[]): xs[x[0]].append((x[1],x[2]))
    for d,L in xs.items():
        ev+=[(d,f'{lo:g}-{hi:g}') for lo,hi in L]
        if sum(fit(lo,hi) for lo,hi in L)*2>=len(L): S.add(d)
    R['temp']=(S,summ(ev))
    if len(r)>1:
        xs=collections.defaultdict(list)
        for i in G[n]:
            for d,x in XM.get(i,[]): xs[d].append(x)
        for d,L in xs.items():
            em+=[(d+'*',f'{x:g}') for x in sorted(set(L))]
            if sum(abs(x-float(r[1]))<=4 for x in L)*2>=len(L): SM.add(d)
        R['tmin']=(SM,summ(em))
    # soil
    kw=collections.defaultdict(set)
    for p in Q:
        for k in F[p]['S']: kw[k].add(p[0])
    R['soil']=(set().union(*[kw[k] for k in SOIL.get(c['soil'].split()[0],'').split()]) if c['soil'].split()[0] in SOIL else {'-','--'},' '.join(f'{k}:{len(v)}' for k,v in sorted(kw.items(),key=lambda z:-len(z[1]))[:9]))
    # pot
    r=c['pot'].split(); ev=[];S=set();cx=collections.defaultdict(set)
    for p in Q:
        for k in F[p]['CX']: cx[k].add(p[0])
        for lo,hi,u in F[p]['C']:
            if u in('in','cm'):
                x,y=(lo*2.54,hi*2.54) if u=='in' else (lo,hi); ev.append((p[0],f'{x:.0f}-{y:.0f}cm' if x!=y else f'{x:.0f}cm'))
                if re.match(r'\d',r[0]) and ov(x,y,*rng(r[0]),0.1): S.add(p[0])
                mw=re.search(r'\bw(\d+)(?:-(\d+))?',c['pot'])
                if mw and ov(x,y,float(mw.group(1)),float(mw.group(2) or mw.group(1)),0.1): S.add(p[0])
            else:
                x,y=(lo*3.8,hi*3.8) if u=='gal' else (lo,hi); ev.append((p[0],f'{x:.0f}-{y:.0f}l' if x!=y else f'{x:.0f}l'))
                m=re.search(r'\bc(\d+)(?:-(\d+))?',c['pot'])
                if m and ov(x,y,float(m.group(1)),float(m.group(2) or m.group(1)),0.3): S.add(p[0])
                if re.match(r'\d',r[0]):
                    dl,dh=[(v*1000*4/3.14159)**(1/3)*1.0 for v in(x,y)]
                    if ov(dl,dh,*rng(r[0]),0.15): S.add(p[0])
    R['pot']=(S if re.match(r'\d',r[0]) or ' c' in c['pot'] or ' w' in c['pot'] else {'-','--'},summ(ev)+' | '+' '.join(f'{k}:{len(v)}' for k,v in sorted(cx.items(),key=lambda z:-len(z[1]))))
    # POTH: no direct size on two sites -> compare with the plant height: nursery chart (plantaddicts.com: pot 10 cm for 13-25 cm plants, 15: 20-40, 20: 30-60, 25: 40-90) and the one-third rule (bromeliads.info, healthyhouseplants.com, leonandgeorge.com)
    if re.match(r'\d',r[0]) and len(R['pot'][0])<2:
        hs=[z['h'] for i in G[n] for z in AU.get(i,{}).get('src',[]) if z.get('h') and z.get('lv') in('species','cogen',None)]
        if hs:
            a,b=min(h[0] for h in hs),max(h[1] for h in hs); lo,hi=rng(r[0])
            if hi<=0.77*b*1.15 and (hi>=0.28*a*0.8 or a>90): R['pot']=(set(R['pot'][0])|{'d'},R['pot'][1]+f' | height {a:.0f}-{b:.0f} cm')
    # disease
    dd=collections.defaultdict(set); dn=collections.Counter()
    for p in Q:
        for k,v in F[p]['D'].items(): dd[k].add(p[0]); dn[k]+=1
    rank=sorted(dd,key=lambda k:(-len(dd[k]),-dn[k])); dr=c['dis'].split(); weak=[k for k in dr if len(dd[k])<2]
    R['dis']=(set() if len(weak)==len(dr) else {'a'} if weak else {'a','b'},('weak '+','.join(f'{k}({len(dd[k])})' for k in weak)+' | ' if weak else '')+'top '+' '.join(f'{k}:{len(dd[k])}/{dn[k]}' for k in rank if k!='mildewany')[:150])
    # ease / hours
    ez=set();hd=set();ev=[];S=set()
    for p in Q:
        e=F[p]['E']
        if e[0]>e[1]: ez.add(p[0])
        elif e[1]: hd.add(p[0])
        for lo,hi in F[p]['H']: ev.append((p[0],f1(lo)+'-'+f1(hi)))
    v=c['ease']; R['ease']=(ez if v=='easy' else hd if v=='hard' else (ez|hd if ez and hd else {'x'} if not ez and not hd else {'m'}),f'easy {len(ez)} hard {len(hd)}: {",".join(sorted(hd))}')
    if v=='easy' and len(hd)>len(ez): R['ease']=(set(),R['ease'][1])
    r=c['light'].split(); 
    if len(r)>1 and rng(r[1])[1]>=4:
        for p in Q:
            for lo,hi in F[p]['H']:
                if ov(lo,hi,*rng(r[1]),0.01): S.add(p[0])
        R['hours']=(S,summ(ev))
    # light level: classes of NCSU, MBG, RHS, PFAF for the group's own plants + light words of the pages; hours follow the class definitions (NCSU, Almanac, Chicago Botanic Garden: full sun 6+ h, partial 2-6 h, shade < 2 h)
    lv=r[0]; W=collections.defaultdict(set); K=collections.defaultdict(set)
    for p in Q:
        for k in F[p].get('L',{}): W[k].add(p[0])
    for i in G[n]:
        for z in AU.get(i,{}).get('src',[]):
            if z.get('lv') in('species','cogen','genus',None):
                for l in z.get('light') or []: K['part' if l=='dapple' else l].add((z['s'],i))
    cl=lambda l:{a for a in {a for a,_ in K[l]} if len({i for b,i in K[l] if b==a})>=max(1,0.4*len({i for x in K.values() for b,i in x if b==a}))}
    if lv in('sun','sun_part','part','shade'):
        w={'sun':cl('sun'),'sun_part':cl('sun')&cl('part') or cl('sun')|cl('part'),'part':cl('part'),'shade':cl('shade')|cl('part')}[lv]
        w=w|{x for x in W['sun' if lv in('sun','sun_part') else 'part' if lv=='part' else 'shade']}
        R['light']=(w,f"classes sun {sorted(cl('sun'))} part {sorted(cl('part'))} shade {sorted(cl('shade'))}")
        if 'hours' in R and len(r)>1:
            lo,hi=rng(r[1]); fit={'sun':lo>=4 and hi>=6,'sun_part':lo<=6 and hi>=6,'part':lo>=0 and 3<=hi<=6,'shade':hi<=3}[lv]
            if fit and len(w)>=2 and lv=='sun': R['hours']=(set(R['hours'][0])|{'d'},R['hours'][1])   # full sun = 6+ h by definition
            if fit: R['hours']=(set(R['hours'][0])|{a+'(class)' for a in {'sun':cl('sun'),'sun_part':cl('sun')|cl('part'),'part':cl('part'),'shade':cl('shade')|cl('part')}[lv]},R['hours'][1])
    else:
        w=W[{'bright':'bright','medium':'medium','low':'low','any':'low'}[lv]]
        if 'hours' in R and 'ncsu' in cl('part') and rng(r[1])[1]<=6: R['hours']=(set(R['hours'][0])|{'ncsu(class26)'},R['hours'][1])   # NCSU defines partial shade as 2-6 h of direct sun
        if lv=='any': w=w&W['bright']
        if lv=='medium': w=w|(W['low']&W['bright'])
        R['light']=(w,' '.join(f'{k}{len(W[k])}' for k in('sun','part','bright','medium','low','shade','nodirect')))
    for k,ds in MAN.get(n,{}).items():
        if k in R: R[k]=(set(R[k][0])|ds,R[k][1])
    return R
if __name__=='__main__':
    C=care(); pat=re.compile(sys.argv[1]) if len(sys.argv)>1 and not sys.argv[1].startswith('-') else None; V='-v' in sys.argv; cnt=collections.Counter(); tot=collections.Counter()
    for n,c in C.items():
        if pat and not pat.search(n): continue
        P=pages(n,c); R=check(n,c,P); o=[]
        for k,(s,t) in R.items():
            tot[k]+=1; lv=min(2,len(s)); cnt[k,lv]+=1
            if lv<2 or V: o.append(f'  {k} {["0","1","ok"][lv]}{"" if lv!=1 else "("+",".join(s)+")"} <{t[:210]}>')
        if pat:
            print(f'\n@{n} {len(P)}p {len({p[0] for p in P})}src | '+' | '.join(f'{k} {v}' for k,v in c.items() if k not in('re','file')))
            print('\n'.join(o))
    print('\nfield: 0 / 1 / 2+ sources'); 
    for k in tot: print(f'  {k:7}',cnt[k,0],cnt[k,1],cnt[k,2])
