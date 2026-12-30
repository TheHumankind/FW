"""sug.py FIELD MAXSUP [group regex] [-s N]: for weak cells proposes the value that most independent sites support"""
import sys,re,collections; sys.path.insert(0,'code'); import verify as v
f=sys.argv[1]; mx=int(sys.argv[2]); pat=re.compile(sys.argv[3]) if len(sys.argv)>3 and not sys.argv[3].startswith('-') else None
N=int(sys.argv[sys.argv.index('-s')+1]) if '-s' in sys.argv else 0
C=v.care(); W={'sp':3,'ge':2,'re':1}
def best(E,t=0.2,tol=None):
    """E: list (dom, lo, hi, level, snippet) -> candidates by number of sites"""
    c=collections.OrderedDict()
    for d,lo,hi,l,s in E: c.setdefault((lo,hi),0)
    r=[]
    for (lo,hi) in c:
        ds={d for d,a,b,l,s in E if (v.ov(a,b,lo,hi,t) if tol is None else abs(a-lo)<=tol and abs(b-hi)<=tol)}; r.append((len(ds),-(hi/max(lo,.1)) if tol is None else 0,lo,hi,ds))
    r.sort(key=lambda x:(-x[0],-x[1])); return r
for g,c in C.items():
    if pat and not pat.search(g): continue
    P=v.pages(g,c); R=v.check(g,c,P)
    key={'fert':'fert','repot':'repot','temp':'temp','tmin':'temp','pot':'pot','hours':'light','water':'water','dis':'dis'}[f]
    if f not in R or len(R[f][0])>mx: continue
    E=[]
    for p,l in P.items():
        q=v.F[p]
        if f=='fert':
            E+=[(p[0],a,b,l,s) for a,b,ss,s in q['F']]; E+=[(p[0],-a,-b,l,s) for a,b,s in q['FY']]
        if f=='repot': E+=[(p[0],a,b,l,s) for a,b,s in q['R']]
        if f=='temp': E+=[(p[0],a,b,l,s) for a,b,s in q['TO']]
        if f=='tmin': E+=[(p[0],a,a,l,s) for a,s in q['TM']]
        if f=='hours': E+=[(p[0],a,b,l,'') for a,b in q['H']]
        if f=='pot':
            for a,b,u in q['C']:
                if u in('in','cm'): k=2.54 if u=='in' else 1; E.append((p[0],round(a*k),round(b*k),l,'cm'))
                else: k=3.8 if u=='gal' else 1; E.append((p[0],1000+round(a*k),1000+round(b*k),l,'litres'))
        if f=='water': E+=[(p[0],a,b,l,s) for ss,a,b,n,s in q['W'] if ss!='win']
    if f=='fert': r=best([e for e in E if e[1]>0])[:3]+[(n,z,-lo,-hi,d) for n,z,lo,hi,d in best([(d,-a,-b,l,s) for d,a,b,l,s in E if a<0],0.01)[:2]]
    elif f in('temp','tmin'): r=best(E,tol=3)[:3]
    else: r=best(E)[:3]
    lv=collections.Counter(P.values())
    print(f'@{g} sp{lv["sp"]} ge{lv["ge"]} re{lv["re"]} [{c[key]}] has:{"+".join(R[f][0])} => '+' ; '.join(f'{v.f1(lo)}-{v.f1(hi)}({n}:{",".join(sorted(ds)[:4])})' for n,z,lo,hi,ds in r))
    if N:
        u=set()
        for d,a,b,l,s in sorted(E,key=lambda e:-W[e[3]]):
            if d in u or not s: continue
            u.add(d); print(f'    {d}({l}) {v.f1(a)}-{v.f1(b)}: {s[:170]}')
            if len(u)>=N: break
