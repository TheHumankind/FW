"""disauto.py [group regex]: proposes the disease list of every group from the number of independent sites naming it"""
import sys,re,collections; sys.path.insert(0,'code'); import verify as v
PSEUDO={'mildewany','blightany','noserious','scorch','edema'}
def propose(n,c,P=None):
    P=P if P is not None else v.pages(n,c); dd=collections.defaultdict(set); dn=collections.Counter(); sites=set()
    for p in P:
        D=v.F[p]['D']
        if len(D)>14: continue
        if D: sites.add(p[0])
        for k,x in D.items(): dd[k].add(p[0]); dn[k]+=min(x,3)
    if len(dd.get('leafspot',()))>=1 and 'blackspot' in dd and n not in('rose','elm','papaya','citrus','mango','persimmon','hellebore'): dd.pop('blackspot')
    rk=sorted((k for k in dd if k not in PSEUDO),key=lambda k:(-len(dd[k]),-dn[k])); return rk,dd,dn,sites
if __name__=='__main__':
    C=v.care(); r=re.compile(sys.argv[1]) if len(sys.argv)>1 else re.compile('.')
    for n,c in C.items():
        if not r.search(n): continue
        rk,dd,dn,S=propose(n,c); hand=c['dis'].split(); top=len(dd[rk[0]]) if rk else 0
        auto=[k for k in rk if len(dd[k])>=2 and len(dd[k])>=0.25*top][:6]
        ns=len(dd.get('noserious',()))
        print(f"{n} [{' '.join(hand)}] {len(S)}s no{ns} | "+' '.join(f'{k}{len(dd[k])}' for k in auto)+('  !! '+' '.join(f'{k}{len(dd.get(k,()))}' for k in hand if k not in auto) if any(k not in auto for k in hand) else ''))
