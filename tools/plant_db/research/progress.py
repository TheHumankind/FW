import os,sys
for d in sorted(x[:-4] for x in os.listdir('.') if x.endswith('.tsv')):
    n=sum(1 for _ in open(d+'.tsv',encoding='utf-8')); p='cache/'+d
    L=os.listdir(p) if os.path.isdir(p) else []
    print(d,n,'ok',sum(x.endswith('.txt') for x in L),'err',sum(x.endswith('.err') for x in L))
