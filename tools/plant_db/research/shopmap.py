"""shopmap.py host ...: product and page links of shops from their public sitemap -> shop_<host>.txt"""
import sys,re,urllib.request,time
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
def get(u):
    return urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':UA}),timeout=30).read().decode('utf8','replace')
for h in sys.argv[1:]:
    try:
        m=get(f'https://{h}/sitemap.xml'); subs=[x.replace('&amp;','&') for x in re.findall(r'<loc>([^<]+)</loc>',m)]
        out=[]
        for s in subs:
            if re.search(r'sitemap',s) and re.search('product',s):
                time.sleep(1); out+=[x for x in re.findall(r'<loc>([^<]+)</loc>',get(s)) if '/products/' in x]
        if not out: out=[x for x in subs if '/product' in x]
        open(f'shop_{h}.txt','w',encoding='utf8').write('\n'.join(sorted(set(out)))); print(h,len(subs),'subs',len(set(out)),'products')
    except Exception as x: print(h,'ERR',repr(x)[:120])
