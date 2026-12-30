"""w.py 'page regex' 'sentence regex' [max per page] [max len]: raw sentences"""
import sys,re; sys.path.insert(0,'code'); from dos import load
mp=int(sys.argv[3]) if len(sys.argv)>3 else 4; ml=int(sys.argv[4]) if len(sys.argv)>4 else 230
for a,b in [(sys.argv[1],sys.argv[2])]:
    for d,k,u,S in load():
        if not re.search(a,d+'/'+k,re.I): continue
        h=[(s,re.search(b,s,re.I)) for s in S if re.search(b,s,re.I)][:mp]
        if h: print(f'[{d}/{k[-44:]}]',' | '.join(s if len(s)<=ml else '…'+s[max(0,m.start()-ml//2):m.start()+ml//2] for s,m in h))
