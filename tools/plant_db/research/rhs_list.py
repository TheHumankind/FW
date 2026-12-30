import json,re
M=json.load(open('rhs_map.json',encoding='utf-8'))
U=open('idx/rhs_all.txt',encoding='utf-8').read().split('\n')
S={u.split('/')[5]:u for u in U if re.search(r'/plants/\d+/[^/]+/details$',u)}
ext={'alocasia-amazonica':'alocasia-sanderiana','alocasia-black-velvet':'alocasia-reginula','alocasia-maharani':'alocasia','graptoveria':'graptoveria','abelia':'abelia','shasta-daisy':'leucanthemum','broccoli':'brassica-oleracea','kohlrabi':'brassica-oleracea','peppermint':'mentha','napa-cabbage':'brassica-rapa','choy-sum':'brassica-rapa','mizuna':'brassica-rapa','gai-lan':'brassica-oleracea'}
for i,k in ext.items():
    c=sorted([s for s in S if s.startswith(k)],key=len)[:3]; print(i,c)
urls=sorted({v[0] for x in M.values() for v in x})
path=lambda u:'_'.join(u.split('rhs.org.uk/')[1].strip('/').split('/'))
L=[('p'+u.split('/')[4]+'-'+u.split('/')[5][:80],u) for u in urls]
G=[('guide__'+path(u).replace('_growing-guide','').replace('growing-guide',''),u) for u in U if 'growing-guide' in u or re.search(r'/(vegetables|herbs|fruit)/[^/]+/?$',u)]
Y=[(('gyo__'+u.split('grow-your-own/')[-1].strip('/').replace('/','_'))[:110],u) for u in U if '/advice/grow-your-own/' in u]
seen=set(); R=[]
for a,b in G+Y+L:
    if a not in seen: seen.add(a); R.append(a+'\t'+b)
open('rhs.tsv','w',encoding='utf-8').write('\n'.join(R)+'\n')
print(len(L),'plant pages',len(G),'guides',len(Y),'grow-your-own'); print([a for a,_ in G][:200]); print([a for a,_ in Y][:15])
