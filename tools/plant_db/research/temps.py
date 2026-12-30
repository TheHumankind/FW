"""temps.py: per-plant temperature evidence from FAO EcoCrop (species) and Walters Gardens sheets (genus) -> xtemp.json {id:[[site,lo,hi,url,level]]}"""
import json,re
A=json.load(open('auto.json',encoding='utf-8')); T=json.load(open('taxa_auto.json',encoding='utf-8')); W=json.load(open('walters.json',encoding='utf-8'))
EC='https://gaez.fao.org/pages/ecocrop'
ALIAS={'Phlox (Creeping)':('Phlox',r'subulata|stolonifera|creeping'),'Phlox (Tall Garden)':('Phlox',r'paniculata|^Phlox$'),'Phlox (Hybrid)':None,'Phlox (Hybrid Spring)':None,'Iris (Tall Bearded)':('Iris',r'germanica|^Iris$|hybrid'),'Iris (Siberian)':('Iris',r'sibirica'),'Clematis (Herbaceous)':('Clematis',r'.'),'Clematis (Vining)':None,'Primula BELARINA® Series':None,'Strawberries':('Fragaria',r'.'),'Digiplexis':None,'Heucherella':('Heucherella',r'.'),'Rhubarb':('Rheum',r'.'),'Oredenia':None,'Cimicifuga':('Actaea|Cimicifuga',r'.'),'Gaura':('Oenothera|Gaura',r'lindheimeri|^Gaura'),'Perovskia':('Perovskia|Salvia',r'^Perovskia|yangii|atriplicifolia'),'Salvia':('Salvia',r'nemorosa|sylvestris|^Salvia$|pratensis'),'Aster':('Aster|Symphyotrichum',r'.'),'Hibiscus':('Hibiscus',r'moscheutos|laevigat|coccineus'),'Lagerstroemia':('Lagerstroemia',r'.'),'Dicentra':('Dicentra|Lamprocapnos',r'.'),'Buddleia':('Buddleja|Buddleia',r'.'),'Agave':('Agave',r'.'),'Aralia':('Aralia',r'cordata|racemosa|^Aralia$'),'Belamcanda':('Iris|Belamcanda',r'domestica|^Belamcanda'),'Euphorbia':('Euphorbia',r'polychroma|epithymoides|characias|amygdaloides|myrsinites|griffithii|martini'),'Cordyline':('Cordyline',r'australis|banksii|indivisa'),'Tradescantia':('Tradescantia',r'virginiana|andersoniana|ohiensis'),'Asparagus':('Asparagus',r'officinalis'),'Artemisia':('Artemisia',r'schmidtiana|ludoviciana|stelleriana|absinthium|^Artemisia$'),'Yucca':('Yucca',r'filamentosa|flaccida|^Yucca$'),'Sedum':('Sedum|Hylotelephium|Phedimus',r'spectabile|telephium|spurium|rupestre|kamtschaticum|acre|album|^Hylotelephium$|^Sedum$'),'Lobelia':('Lobelia',r'cardinalis|siphilitica|speciosa'),'Hibiscus ':None,'Allium':('Allium',r'schoenoprasum|tuberosum|giganteum|aflatunense|christophii|^Allium$'),'Anemone':('Anemone|Eriocapitella',r'hupehensis|japonica|hybrida|sylvestris'),'Geranium':('Geranium',r'.'),'Dianthus':('Dianthus',r'gratianopolitanus|plumarius|deltoides|^Dianthus$'),'Viola':('Viola',r'cornuta|odorata|sororia|labradorica|^Viola$'),'Primula':('Primula',r'.'),'Actinidia':('Actinidia',r'.')}
X={}
for i,v in A.items():
    for s in v['src']:
        if s['s']=='ecocrop' and s['lv'] in('species','cogen','genus') and s.get('opt') and 'NA' not in s['opt']:
            X.setdefault(i,[]).append(['ecocrop',float(s['opt'][0]),float(s['opt'][1]),EC,s['lv'],s['k']])
for w in W:
    if not w['grow']: continue
    n=w['name']; a=ALIAS.get(n,(re.sub(r'\W.*','',n),r'.'))
    if not a: continue
    for i,tx in T.items():
        if any(re.match(r'(?:'+a[0]+r')\b',t) and re.search(a[1],t if t.split(' ')[0]==t or a[1].startswith('^') or a[1]=='.' else t) for t in tx[:3]):
            X.setdefault(i,[]).append(['walters',w['grow'][0],w['grow'][1],w['url'],'genus',n])
json.dump(X,open('xtemp.json','w',encoding='utf-8'),ensure_ascii=False)
print(len(X),'ids; ecocrop',sum(any(x[0]=='ecocrop' for x in v) for v in X.values()),'walters',sum(any(x[0]=='walters' for x in v) for v in X.values()))
