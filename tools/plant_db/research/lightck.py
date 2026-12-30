"""lightck.py [regex]: light level of every group against structured classes (NCSU, MBG, RHS, PFAF per plant) and light words on its pages"""
import sys,re,json,collections; sys.path.insert(0,'code'); import verify as v
A=json.load(open('auto.json',encoding='utf-8'))
def stat(n,c):
    P=v.pages(n,c); W=collections.defaultdict(set)
    for p in P:
        for k in v.F[p].get('L',{}): W[k].add(p[0])
    S=collections.defaultdict(set); ids=v.G[n]
    for i in ids:
        for s in A.get(i,{}).get('src',[]):
            if s.get('lv') in('species','cogen','genus',None):
                for l in s.get('light') or []: S[l].add((s['s'],i))
    nid=collections.Counter()
    for l,x in S.items(): nid[l]=len({i for _,i in x})
    return W,S,nid,len(ids)
if __name__=='__main__':
    C=v.care(); r=re.compile(sys.argv[1]) if len(sys.argv)>1 else re.compile('.')
    for n,c in C.items():
        if not r.search(n): continue
        W,S,nid,N=stat(n,c)
        print(f"{n} [{c['light']}] "+' '.join(f'{k}{len(W[k])}' for k in('sun','part','bright','medium','low','shade','nodirect'))+f" | {N}ids "+' '.join(f'{k}:{nid[k]}/{len({a for a,_ in S[k]})}' for k in('sun','part','dapple','shade')))
