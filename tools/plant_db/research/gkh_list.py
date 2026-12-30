"""picks gardeningknowhow articles about our plants: slug must hold the plant name (or genus) and a care topic"""
import re,json,collections
ROOT='C:/Users/Longs/Desktop/FlowerWorld/.claude/worktrees/working-branches-claude-folder-82be1f/tools/plant_db/'
U=[u.strip() for u in open('idx/gkh_urls.txt',encoding='utf8') if u.strip()]
sl=lambda s:re.sub(r'[^a-z0-9]+','-',s.lower()).strip('-')
tax=json.load(open('taxa_auto.json',encoding='utf8')); N={}
for l in open('names_dump.txt',encoding='utf8'):
    p=[x.strip() for x in l.split('|')]
    if len(p)>=2: N[p[0]]=p[1]
TOP=[('water',r'water|irrigat|drought'),('pot',r'repot|transplant|contain|potted|in-pots|-pots?\b|planter|indoor'),('fert',r'fertiliz|feed|nutrient'),('prune',r'prun|trim|deadhead|cutting-back|cut-back|pinch'),('temp',r'cold|winter|temperature|frost|hardiness|heat'),('dis',r'disease|problem|rot\b|blight|mildew|virus|spot|rust|dying|yellow'),('bloom',r'bloom|flower'),('care',r'care|grow|plant-info|information|tips|about|how-to|light|soil')]
BAD=re.compile(r'compan|recipe|cook|craft|propagat|cuttings|seed-sav|insect|pest|beetle|aphid|mite|worm|weevil|borer|control|weed|kill|get-rid|harvest|storing|history|meaning|poison|toxic|wreath|gift|varieties|types-of|ideas|design|garden-spaces|lideas|book|editor|quiz|news|question|uses-|using-|benefit|video|deal')
def plural(w): return {w,w+'s',w+'es',re.sub(r'y$','ies',w),re.sub(r's$','',w),re.sub(r'es$','',w)}
idx=[]
for u in U:
    p=re.sub(r'\.htm.*$','',u.split('.com/')[1]); seg=p.split('/'); idx.append((u,'-'+seg[-1]+'-','-'+seg[-2]+'-' if len(seg)>1 else ''))
out=collections.OrderedDict(); per=collections.Counter()
G={}
for l in open(ROOT+'groups.txt',encoding='utf8'):
    if ':' in l and not l.startswith('#'): n,x=l.split(':',1); G[n.strip()]=x.split()
STOP={'red','black','green','lemon','golden','white','blue','giant','sweet','wild','common','rock','moss','rose','lily','iris','aster','cactus'}
for n,ids in G.items():
    for i in ids:
        names={sl(N.get(i,i)),i}; gen={(t.split()[0]).lower() for t in (tax.get(i) or [])[:1]}
        w=set()
        for x in names:
            h,_,t=x.rpartition('-'); w|={(h+'-'+q if h else q) for q in plural(t)}
        w={x for x in w if len(x)>2}; w2=w|{g for g in gen if len(g)>4 and g not in STOP}
        c=collections.Counter()
        for u,s,f in idx:
            if BAD.search(s): continue
            if any(f'-{x}-' in s for x in w2) or any(f'-{x}-'==f for x in w2):
                t=next((k for k,r in TOP if re.search(r,s)),None)
                if t and c[t]<(3 if t in('water','pot','care') else 2): c[t]+=1; out.setdefault(u,(n,t)); per[i]+=1
rows=[]; seen=set()
for u,(n,t) in out.items():
    k=re.sub(r'\.htm.*$','',u.split('.com/')[1]).replace('/','_')[-110:]
    if k in seen: continue
    seen.add(k); rows.append((k,u,t))
order={k:i for i,(k,_) in enumerate(TOP)}
rows.sort(key=lambda r:order[r[2]])
open('gkh.tsv','w',encoding='utf8',newline='\n').write('\n'.join(k+'\t'+u for k,u,t in rows)+'\n')
print(len(rows),collections.Counter(t for _,_,t in rows)); print('ids with none',len([i for v in G.values() for i in v if not per[i]]),[i for v in G.values() for i in v if not per[i]][:150])
