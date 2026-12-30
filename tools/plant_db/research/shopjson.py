"""shopjson.py host ...: public product list of a shop (title, options, variants, text) -> shop_<host>.json; one request per 250 products, 2 s apart"""
import sys,re,json,urllib.request,time,html
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
for h in sys.argv[1:]:
    out=[]
    for p in range(1,12):
        try: d=json.loads(urllib.request.urlopen(urllib.request.Request(f'https://{h}/products.json?limit=250&page={p}',headers={'User-Agent':UA}),timeout=40).read().decode('utf8','replace'))['products']
        except Exception as x: print(h,p,'ERR',repr(x)[:100]); break
        if not d: break
        for x in d:
            t=re.sub(r'\s+',' ',html.unescape(re.sub(r'<[^>]+>',' ',x.get('body_html') or '')))
            out.append({'h':x['handle'],'t':x['title'],'ty':x.get('product_type'),'o':[o['name'] for o in x.get('options',[])],'v':[v['title'] for v in x.get('variants',[])],'b':t[:3000]})
        time.sleep(2)
    json.dump(out,open(f'shop_{h}.json','w',encoding='utf8'),ensure_ascii=False); print(h,len(out),'products')
