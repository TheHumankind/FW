"""near.py < lines 'file glob | heading regex | n chars': prints the text right after a heading/keyword in cached pages"""
import sys,re,glob
for l in sys.stdin:
    p=[x.strip() for x in l.rstrip('\n').split(' | ')]
    if len(p)<2: continue
    n=int(p[2]) if len(p)>2 else 420
    for f in sorted(glob.glob('cache/'+p[0]+'.txt')):
        t=open(f,encoding='utf-8').read(); t=re.sub(r'\s*\n\s*',' / ',t)
        ms=[m for m in re.finditer(p[1],t,re.I)]
        if not ms: continue
        m=max(ms,key=lambda m:len(re.findall(r'rot|fung|mildew|spot|blight|disease|wilt|rust|virus',t[m.start():m.start()+n],re.I)))
        print('['+f[6:-4].replace('\\','/')[:46]+'] '+t[m.start():m.start()+n])
