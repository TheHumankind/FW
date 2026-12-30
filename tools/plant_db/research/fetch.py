"""Polite resumable page reader: reads URL lists, one worker group per host, stops at a time budget.
usage: fetch.py BUDGET_SECONDS list1.tsv [list2.tsv ...]   (tsv: key<TAB>url; cached in cache/<listname>/<key>.txt)"""
import sys,time,os,re,threading,urllib.request,urllib.error,gzip,ssl
from urllib.parse import urlsplit
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from totext import totext
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
DELAY={'soltech.com':8,'www.aspca.org':10.5,'plantaddicts.com':10.3}
WORKERS={'soltech.com':1,'hgic.clemson.edu':3,'yardandgarden.extension.iastate.edu':3,'extension.umd.edu':3,'gardeningsolutions.ifas.ufl.edu':3,'api.gbif.org':6,'plants.ces.ncsu.edu':3,'plantfinder.mobot.org':4,'www.missouribotanicalgarden.org':3,'pfaf.org':2,'www.aspca.org':1,'en.wikipedia.org':1,'plantaddicts.com':1,'www.gardeningknowhow.com':3}
def fetch(url,raw):
    req=urllib.request.Request(url,headers={'User-Agent':UA,'Accept-Encoding':'gzip','Accept':'text/html,*/*'})
    with urllib.request.urlopen(req,timeout=20) as r:
        b=r.read()
        if r.headers.get('Content-Encoding')=='gzip': b=gzip.decompress(b)
        t=b.decode(r.headers.get_content_charset() or 'utf-8','replace')
        return r.geturl(), t
def main():
    end=time.time()+float(sys.argv[1]); hosts={}; stats={}
    for lst in sys.argv[2:]:
        name=os.path.splitext(os.path.basename(lst))[0]; d=os.path.join('cache',name); os.makedirs(d,exist_ok=True)
        for line in open(lst,encoding='utf-8'):
            if '\t' not in line: continue
            k,u=line.rstrip('\n').split('\t')[:2]
            st=stats.setdefault(name,dict(total=0,cached=0,ok=0,err=0)); st['total']+=1
            p=os.path.join(d,k+'.txt'); e=os.path.join(d,k+'.err')
            if os.path.exists(p) or os.path.exists(e): st['cached']+=1; continue
            hosts.setdefault(urlsplit(u).netloc,[]).append((name,k,u,p,e))
    lock=threading.Lock()
    def work(h,q):
        while time.time()<end:
            with lock:
                if not q: return
                name,k,u,p,e=q.pop(0)
            t0=time.time()
            try:
                final,t=fetch(u,False)
                body=t if name.startswith('raw_') else totext(t)
                with open(p,'w',encoding='utf-8',newline='\n') as f: f.write('URL '+final+'\n'+body)
                with lock: stats[name]['ok']+=1
            except urllib.error.HTTPError as x:
                with lock: stats[name]['err']+=1
                if x.code in(404,410,403,500):
                    with open(e,'w') as f: f.write(str(x.code)+' '+u)
                if x.code in(429,503):
                    try: ra=float(x.headers.get('Retry-After') or 8)
                    except ValueError: ra=30
                    with lock: q.append((name,k,u,p,e))
                    time.sleep(min(120,ra+2))
            except Exception as x:
                with lock: stats[name]['err']+=1; stats[name]['last']=repr(x)[:90]
            time.sleep(max(0,DELAY.get(h,0.4)-(time.time()-t0)*0.3))
    th=[]
    for h,q in hosts.items():
        for _ in range(WORKERS.get(h,2)):
            t=threading.Thread(target=work,args=(h,q),daemon=True); t.start(); th.append(t)
    for t in th: t.join(max(0.1,end+22-time.time()))
    for n,s in stats.items(): print(n,s,'left',s['total']-s['cached']-s['ok']-s['err'])
main()
