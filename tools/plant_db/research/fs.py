"""fs.py 'group regex' | fs.py -i id,id : compact fact sheets for writing descriptions"""
import json,re,sys
J=lambda f:json.load(open(f,encoding='utf-8'))
sys.path.insert(0,'code'); import verify as v
NC,MB,RH,A=J('ncsu.json'),J('mbg.json'),J('rhs.json'),J('auto.json')
N={}; 
for l in open('names_dump.txt',encoding='utf8'):
    p=[x.strip() for x in l.split('|')]
    if len(p)>=2: N[p[0]]=(p[1],p[2] if len(p)>2 else '')
cl=lambda s,n:re.sub(r'\s+',' ',s or '')[:n]
def J2(x): return ', '.join(x) if isinstance(x,list) else (x or '')
def first(s,n):
    s=re.sub(r'\s+',' ',s or ''); o=''
    for q in re.split(r'(?<=[.!])\s',s):
        if re.search(r'^(Description|Common Name|Genus|Phonetic)',q): continue
        if len(o)+len(q)>n: 
            if not o: o=q[:n]
            break
        o+=(' ' if o else '')+q
    return o
def sheet(i,L=230):
    T=A[i]['taxa']; S=A[i]['src']; o=[]; fam=next((d['fam'] for d in S if d.get('fam')),None)
    b=[d for d in S if d['lv'] in('species','genus')] or S
    org=[]
    for d in b:
        if d.get('origin') and len(org)<3: org.append(d['s'][0]+':'+cl(J2(d['origin']),70))
    col='';hab='';de=[]
    for d in b:
        if d['s']=='ncsu':
            n=NC[d['k']]
            hab=hab or J2(n.get('Habit/Form')); col=col or J2(n.get('Flower Color'))
            if n.get('desc') and len(de)<2: de.append('N'+('' if d['lv']=='species' else '('+d['k']+')')+': '+first(n['desc'],L))
        if d['s']=='rhs':
            r=RH[d['k']]
            if r['desc']: de.append('R'+('' if d['lv']=='species' else '('+d['k']+')')+': '+first(r['desc'],L))
            elif r['genus'] and len(de)<2: de.append('Rg: '+first(r['genus'],L-60))
        if d['s']=='mbg':
            m=MB[d['k']]
            if m.get('desc') and len(de)<2: de.append('M: '+first(m['desc'],L))
    h=[d['h'] for d in b if d.get('h')]; mo=sorted({x for d in b for x in d.get('months') or []})
    return f"{i} | {N.get(i,('?',''))[0]} | {', '.join(T[:3])} | {fam} | {' / '.join(org)} | {cl(hab,40)} | h {h[:2]} | fl {cl(col,40)} {mo} | "+' || '.join(de[:3])
if __name__=='__main__':
    if sys.argv[1]=='-i': ids=sys.argv[2].split(','); L=int(sys.argv[3]) if len(sys.argv)>3 else 230
    else:
        r=re.compile(sys.argv[1]); ids=[i for n in v.G if r.search(n) for i in v.G[n]]; L=int(sys.argv[2]) if len(sys.argv)>2 else 230
    for i in ids: print(sheet(i,L))
