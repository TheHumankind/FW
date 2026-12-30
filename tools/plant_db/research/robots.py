"""Shows what robots.txt says for our generic client on given hosts. usage: robots.py host [host ...]"""
import sys,re,urllib.request,threading
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
res={}
def one(h):
    try:
        r=urllib.request.Request('https://'+h+'/robots.txt',headers={'User-Agent':UA})
        t=urllib.request.urlopen(r,timeout=15).read().decode('utf8','replace')
    except Exception as x: res[h]='ERR '+repr(x)[:80]; return
    groups=[];cur=None;last=None
    for l in t.splitlines():
        l=l.split('#')[0].strip()
        if ':' not in l: continue
        k,v=[x.strip() for x in l.split(':',1)]; k=k.lower()
        if k=='user-agent':
            if last!='user-agent': cur={'ua':[],'r':[]}; groups.append(cur)
            cur['ua'].append(v.lower())
        elif cur is not None and k in('disallow','allow','crawl-delay'): cur['r'].append((k,v))
        last=k
    out=[]
    for g in groups:
        if any(a=='*' or 'claude' in a or 'anthropic' in a for a in g['ua']):
            out.append('|'.join(a for a in g['ua'] if a=='*' or 'claude' in a or 'anthropic' in a)+' -> '+'; '.join(f'{k[:3]} {v}' for k,v in g['r'])[:420])
    res[h]=' ## '.join(out) or 'no rule for us'
th=[threading.Thread(target=one,args=(h,)) for h in sys.argv[1:]]
[t.start() for t in th]; [t.join(20) for t in th]
for h in sys.argv[1:]: print('*',h,':',res.get(h,'timeout'))
