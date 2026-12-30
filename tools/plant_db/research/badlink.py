"""badlink.py: finds pages linked to a plant by its common name although their text is about another genus"""
import json,re,pickle,collections
X=pickle.load(open('cvidx.pkl','rb')); IP=json.load(open('idpages.json',encoding='utf8')); T=json.load(open('taxa_auto.json',encoding='utf8'))
A=json.load(open('auto.json',encoding='utf8'))
ALL=collections.Counter()
for i,t in T.items():
    for x in t or []: ALL[x.split()[0].lower()]+=1
extra='syngonium sagittaria nandina cycas zamioculcas schlumbergera hippeastrum dracaena sansevieria epipremnum scindapsus philodendron monstera alocasia colocasia iris canna crinum lilium hemerocallis nymphaea nelumbo pistia eichhornia pontederia brassica raphanus daucus beta spinacia lactuca allium capsicum solanum cucumis cucurbita phaseolus vigna pisum glycine arachis zea triticum hordeum avena secale oryza'.split()
GEN=set(ALL)|set(extra); GEN-={'rosa','viola','iris'} if False else set()
common_words={'iris','aster','lily','rosa','viola','magnolia','gardenia','begonia','geranium','camellia','hibiscus','crocus','narcissus','dahlia','zinnia','petunia','lantana','verbena','salvia','sedum','aloe','agave','yucca','hosta','hydrangea','clematis','wisteria','phlox','cosmos','anemone','gladiolus','freesia','cyclamen','primula','lobelia','fuchsia','coleus','asparagus','sesame','canna','caladium','citrus'}
wc={}
def counts(p):
    if p not in wc:
        c=collections.Counter(w for w in re.findall(r'[a-z]{4,}',X.get(p,'').lower()) if w in GEN); wc[p]=c
    return wc[p]
bad=collections.defaultdict(list); n=0
for i,L in IP.items():
    g={x.split()[0].lower() for x in (T.get(i) or [])}
    for s in A[i]['src']: pass
    for d,k,l in L:
        p=(d,k); c=counts(p); own=sum(c[x] for x in g); kk='-'+re.sub(r'[-_]+','-',k.lower())+'-'
        if any('-'+x+'-' in kk for x in g): continue
        oth=[(x,m) for x,m in c.most_common(3) if x not in g]
        if own==0 and oth and oth[0][1]>=2 or (oth and oth[0][1]>=4*max(own,1) and oth[0][1]>=4): bad[i].append((d,re.sub(r'^p\d+-','',k)[-34:],l,own,oth[0])); n+=1
json.dump(bad,open('badlink.json','w'))
print(n,len(bad))
for i,v in bad.items():
    print(i,'|',(T.get(i) or ['?'])[0],'|',' ; '.join(f'{d}/{k}:{l}:{o}<{x[0]}{x[1]}' for d,k,l,o,x in v[:9])+(f' +{len(v)-9}' if len(v)>9 else ''))
