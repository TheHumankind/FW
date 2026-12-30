"""fc.py 'group regex' : very compact fact sheets (one line per plant); repeated texts are printed once per call"""
import json,re,sys
sys.path.insert(0,'code'); sys.argv_=sys.argv
from fs import NC,MB,RH,A,N,J2,cl,first
import verify as v
def go(ids,L=170):
    seen={}
    for i in ids:
        T=A[i]['taxa']; S=A[i]['src']; b=[d for d in S if d['lv'] in('species','genus')] or S
        fam=next((d['fam'] for d in S if d.get('fam')),None); fam=fam[0] if isinstance(fam,list) else fam
        org=[]
        for d in b:
            if d.get('origin') and len(org)<2:
                x=cl(J2(d['origin']),48)
                if x not in org: org.append(x)
        col='';hab=''
        for d in b:
            if d['s']=='ncsu': n=NC[d['k']]; hab=hab or cl(J2(n.get('Habit/Form')),30); col=col or cl(J2(n.get('Flower Color')),30)
        D=''
        for s in('rhs','ncsu','mbg'):
            for d in b:
                if d['s']!=s or D: continue
                if s=='rhs': t=RH[d['k']]['desc']
                elif s=='ncsu': t=NC[d['k']].get('desc'); 
                else: t=MB[d['k']].get('Noteworthy Characteristics')
                if t: D=s[0].upper()+('' if d['lv']=='species' and d['k'].split('-')[-1] else '~')+':'+first(t,L)
        if not D:
            for d in b:
                if d['s']=='rhs' and RH[d['k']]['genus']: D='Rg:'+first(RH[d['k']]['genus'],L); break
        if D in seen: D='='+seen[D]
        elif D: seen[D]=i
        h=[x for d in b for x in (d.get('h') or [])]; mo=sorted({x for d in b for x in d.get('months') or []}); m=f'{mo[0]}-{mo[-1]}' if mo else ''
        nm=N.get(i,('?',''))[0]
        print('|'.join([i if re.sub(r'\W','',i.lower())==re.sub(r'\W','',nm.lower()) else i+' "'+nm+'"',T[0] if T else '-',fam or '-',' / '.join(org),hab,(f'{min(h)}-{max(h)}cm' if h else ''),col+' '+m,D]))
if __name__=='__main__':
    if sys.argv[1]=='-i': go(sys.argv[2].split(','),int(sys.argv[3]) if len(sys.argv)>3 else 170)
    else: r=re.compile(sys.argv[1]); go([i for n in v.G if r.search(n) for i in v.G[n]],int(sys.argv[2]) if len(sys.argv)>2 else 170)
