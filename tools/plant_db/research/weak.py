"""weak.py FIELD[,FIELD] [0|1]: lists groups whose cell has at most N supporting sources, with what the sources say (short)"""
import sys; sys.path.insert(0,'code')
import verify as v
f=sys.argv[1].split(','); mx=int(sys.argv[2]) if len(sys.argv)>2 else 0; w=int(sys.argv[3]) if len(sys.argv)>3 else 150
C=v.care()
key={'water':'water','winter':'water','rule':'water','fert':'fert','ftype':'fert','repot':'repot','rmon':'repot','pmon':'prune','pkind':'prune','temp':'temp','tmin':'temp','soil':'soil','pot':'pot','dis':'dis','ease':'ease','hours':'light'}
for x in f:
    print('##',x)
    for n,c in C.items():
        P=v.pages(n,c); R=v.check(n,c,P)
        if x in R and len(R[x][0])<=mx: print(f'{n} ({len(P)}p) [{c[key[x]]}] {"" if not R[x][0] else "+"+",".join(R[x][0])} <{R[x][1][:w]}>')
