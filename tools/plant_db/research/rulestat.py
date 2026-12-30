"""watering interval by rule and winter/summer ratio, measured on all pages that give both"""
import pickle,collections,statistics as st
F=pickle.load(open('facts.pkl','rb')); q=lambda v:(round(st.quantiles(v,n=4)[0],1),st.median(v),round(st.quantiles(v,n=4)[2],1)) if len(v)>3 else (min(v),st.median(v),max(v)) if v else None
IN={'ohp','sill','jug','bloom','gth','pct','epi','plauk','gkh','ifas','aos','rhs','iowa','clemson'}
S=collections.defaultdict(list);W=collections.defaultdict(list);D=collections.defaultdict(set);ra=[];rp=[]
for (d,k),f in F.items():
    s=[(lo+hi)/2 for se,lo,hi,new,sn in f['W'] if se!='win' and not new]; w=[(lo+hi)/2 for se,lo,hi,new,sn in f['W'] if se=='win']
    r=[x for x in f['WR'] if x in('fully','mostly','top5','top3','surface','moist','wet','drought','week25')]
    if len(r)==1:
        if s: S[r[0]].append(st.median(s)); D[r[0]].add(d)
        if w: W[r[0]].append(st.median(w))
    if s and w:
        a,b=st.median(s),st.median(w)
        if b>=a and a>=2: ra.append(b/a); rp.append((d,k,a,b))
for r in S: print(r,'summer q1/med/q3',q(S[r]),'n',len(S[r]),'domains',len(D[r]),'| winter',q(W[r]) if W[r] else None,'n',len(W[r]))
print('winter/summer ratio',q(ra),'n',len(ra),'domains',len({x[0] for x in rp})); print(collections.Counter(round(x*2)/2 for x in ra).most_common(12))
b=collections.defaultdict(list)
for d,k,a,c in rp: b['<=5' if a<=5 else '6-8' if a<=8 else '9-14' if a<=14 else '>14'].append((a,c))
for k,v in b.items(): print(k,len(v),'summer med',st.median(x[0] for x in v),'winter q',q([x[1] for x in v]))
