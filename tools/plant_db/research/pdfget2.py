"""pdfget.py list.tsv: downloads public PDF fact sheets into pdfdl/ and stores their text in cache/web2/<key>.txt (first line = URL)"""
import sys,os,subprocess,urllib.request,time
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
for l in open(sys.argv[1],encoding='utf8'):
    if '\t' not in l: continue
    k,u=l.rstrip('\n').split('\t'); o=f'cache/web2/{k}.txt'
    if os.path.exists(o): print(k,'cached'); continue
    try:
        b=urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':UA}),timeout=60).read()
        if b[:4]!=b'%PDF': print(k,'not a pdf',b[:60]); continue
        open(f'pdfdl/{k}.pdf','wb').write(b); subprocess.run(['pdftotext','-layout','-enc','UTF-8',f'pdfdl/{k}.pdf',f'pdfdl/{k}.txt'],check=True)
        t=open(f'pdfdl/{k}.txt',encoding='utf8',errors='replace').read()
        # join the wrapped lines of a paragraph
        ps=[' '.join(x.split()) for x in t.replace('\f','\n\n').split('\n\n')]
        open(o,'w',encoding='utf8',newline='\n').write('URL '+u+'\n'+'\n'.join(p for p in ps if p)); print(k,'OK',len(t))
    except Exception as x: print(k,'ERR',repr(x)[:100])
    time.sleep(float(sys.argv[2]) if len(sys.argv)>2 else 3)
