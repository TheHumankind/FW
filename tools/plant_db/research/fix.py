"""fix.py < lines 'group[,group] | field | new value' : rewrites the cells in the care files (and logs old values)"""
import sys,re,glob
ROOT='C:/Users/Longs/Desktop/FlowerWorld/.claude/worktrees/working-branches-claude-folder-82be1f/tools/plant_db/care/'
F={f:open(f,encoding='utf8').read().split('\n') for f in sorted(glob.glob(ROOT+'*.txt'))}; n=0; log=open('fixlog.txt','a',encoding='utf8')
for l in sys.stdin.buffer.read().decode('utf8').splitlines():
    if not l.strip() or l.startswith('#'): continue
    gs,k,val=[x.strip() for x in l.split('|',2)]
    for g in gs.split(','):
        g=g.strip(); done=False
        for f,L in F.items():
            i=next((i for i,x in enumerate(L) if x.startswith('@') and x[1:].split('||')[0].strip()==g),None)
            if i is None: continue
            j=i+1
            while j<len(L) and not L[j].startswith('@'):
                if L[j].split(' ')[0]==k:
                    if L[j]!=k+' '+val: log.write(f'{g}|{L[j]} -> {val}\n'); L[j]=k+' '+val; n+=1
                    done=True; break
                j+=1
            if not done and k=='re': L[i]='@'+g+' || '+val; done=True; n+=1
            if not done:
                L.insert(i+1,k+' '+val); log.write(f'{g}|(new) {k} {val}\n'); done=True; n+=1
            break
        if not done: print('NOT FOUND',g,k)
for f,L in F.items(): open(f,'w',encoding='utf8',newline='\n').write('\n'.join(L))
print('changed',n)
