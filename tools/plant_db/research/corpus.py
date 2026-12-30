"""builds corpus.json: [src,key,title,text] with site boilerplate (lines repeated on many pages) removed"""
import os,json,collections,re
out=[]
for d in('clemson','wisc','ifas','aos','iowa','umd','ncsu','mbg','ohp','jug','bloom','sill','gth','pct','epi','pla','web','extra'):
    p='cache/'+d
    if not os.path.isdir(p): continue
    fs=[f for f in os.listdir(p) if f.endswith('.txt')]; pages={}
    c=collections.Counter()
    for f in fs:
        L=open(p+'/'+f,encoding='utf-8').read().split('\n'); pages[f]=L; c.update(set(L))
    lim=max(4,len(fs)*0.06)
    for f,L in pages.items():
        T=[x for x in L[1:] if c[x]<=lim or len(x)>160]
        t='\n'.join(T); out.append([d,f[:-4],L[0][4:],t])
json.dump(out,open('corpus.json','w',encoding='utf-8'),ensure_ascii=False); print(len(out),collections.Counter(o[0] for o in out),sum(len(o[3]) for o in out)//1000,'KB')
