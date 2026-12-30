"""me.py < lines 'group[,group] | field[,field] | src/key regex | sentence regex' : evidence read by eye.
Accepts a line only when the cached page really has a sentence that matches; writes group | field | url | pattern."""
import sys,re,pickle,os
sys.path.insert(0,'code')
ROOT='C:/Users/Longs/Desktop/FlowerWorld/.claude/worktrees/working-branches-claude-folder-82be1f/tools/plant_db/manual_evidence.txt'
F=pickle.load(open('facts.pkl','rb')); X=pickle.load(open('cvidx.pkl','rb'))
old=set(open(ROOT,encoding='utf8').read().split('\n')) if os.path.exists(ROOT) else set()
out=[]
def open_url(k):
    import glob
    g=[x for x in glob.glob('cache/*/'+k[1]+'.txt')]
    return open(g[0],encoding='utf8').readline()[4:].strip() if g else '?'
for l in sys.stdin.buffer.read().decode('utf8').splitlines():
    p=[x.strip() for x in l.split(' | ',3)]
    if len(p)<4: continue
    pr=re.compile(p[2],re.I); sr=re.compile(p[3],re.I); n=0
    for k,t in X.items():
        kk=k[0]+'/'+re.sub(r'^p\d+-','',re.sub(r'_+','-',k[1]))
        if not pr.search(kk): continue
        for s in re.split(r'(?<=[.!?])\s|\n',t):
            m=sr.search(s)
            if m:
                u=F[k]['u'] if k in F else open_url(k)
                r=f'{p[0]} | {p[1]} | {u} | {p[3]}'
                if r not in old: out.append(r); old.add(r)
                a=max(0,m.start()-90); print(f'OK {p[0]}/{p[1]} {kk[:60]}: {re.sub(chr(32)+"+"," ",s[a:a+260])}'); n+=1; break
    if not n: print('NO MATCH',l)
new=not os.path.exists(ROOT)
with open(ROOT,'a',encoding='utf8',newline='\n') as f:
    if new: f.write('# Evidence read by eye where the automatic extractor missed it: group | field | page | words that the page contains\n')
    f.write(''.join(x+'\n' for x in out))
