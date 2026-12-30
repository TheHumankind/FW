import json,re,collections
tax=json.load(open('taxa_auto.json',encoding='utf-8'))
nm={}
for l in open('names_dump.txt',encoding='utf-8'):
    p=[x.strip() for x in l.split('|')]
    if len(p)>=2 and not l.startswith('##'): nm[p[0]]=p[1]
sl=lambda s:re.sub(r'-+','-',re.sub(r"[^a-z0-9]+",'-',s.lower().replace("'",'').replace('×',' '))).strip('-')
sing=lambda s:re.sub(r'ies$','y',s) if s.endswith('ies') else (re.sub(r'es$','',s) if re.search(r'(oes|ches|shes)$',s) else re.sub(r's$','',s) if not s.endswith(('ss','us','is')) else s)
BAD=re.compile(r'recipe|cook|eat|health|best-|types-of|varieties|kinds-of|vs-|meaning|gift|decor|bugs?$|beetle|weed|kill|product|review|companion|fake|dream|tattoo|benefits|facts|ideas|preserv|freez|dry(?:ing)?-|can(?:ning)?-|stor(?:e|ing)|podcast|video|landscap|toxic-to|poisonous-to|\d')
GOOD=re.compile(r'care|grow|how-to|plant|water|prun|repot|fertil|disease|propagat|guide|tree$|soil')
def run(name,f,top):
    U=[u.strip().rstrip('/') for u in open(f,encoding='utf-8')]; S=[(re.sub(r'\.html$','',u.split('/')[-1]),u) for u in U]
    idx=collections.defaultdict(list)
    for s,u in S:
        for w in set(s.split('-')): idx[w].append((s,u))
    M={}
    for i,T in tax.items():
        keys=[]
        for t in (T or [])[:4]:
            if ' ' in t: keys.append((sl(t),3))
        for n in {sl(nm.get(i,'')),i}:
            if n: keys.append((n,2)); keys.append(('-'.join([sing(x) for x in n.split('-')]),2))
        if T and ' ' not in T[0]: keys.append((sl(T[0]),1.5))
        elif T: keys.append((sl(T[0].split()[0]),0.4))
        c={}
        for k,w in keys:
            ws=k.split('-')
            if not ws or len(k)<3: continue
            for s,u in idx.get(ws[0],[]):
                if re.search(r'(^|-)'+re.escape(k)+r's?($|-)',s):
                    sc=w+(1 if s==k else 0)+(0.5 if GOOD.search(s) else 0)-(1.5 if BAD.search(s) else 0)-0.12*len(s.split('-'))
                    c[u]=max(c.get(u,-9),sc)
        L=sorted(c.items(),key=lambda z:-z[1]); L=[x for x in L if x[1]>0.3][:top]
        if L: M[i]=[u for u,_ in L]
    urls=sorted({u for v in M.values() for u in v})
    with open(name+'.tsv','w',encoding='utf-8') as o:
        for u in urls: o.write(re.sub(r'\.html$','',u.split('/')[-1])+'\t'+(u if u.endswith('.html') else u+'/')+'\n')
    json.dump(M,open(name+'_map.json','w',encoding='utf-8'))
    print(name,'ids matched',len(M),'pages',len(urls)); return M
a=run('pct','idx/pct_urls.txt',2); b=run('epi','idx/epi_urls.txt',2); c=run('pla','idx/pla_urls.txt',2)
al=set(a)|set(b)|set(c); print('any',len(al)); print('none:',' '.join(i for i in tax if i not in al))
import random; random.seed(4)
for i in random.sample(sorted(al),14): print(i,'=>',[x.split('/')[-1] for m in(a,b,c) for x in m.get(i,[])])
