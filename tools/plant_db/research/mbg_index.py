import os,re,json,html,collections
idx=collections.OrderedDict()
for f in os.listdir('cache/raw_mbgg'):
    if not f.endswith('.txt'): continue
    h=open('cache/raw_mbgg/'+f,encoding='utf-8').read()
    for m in re.finditer(r'PlantFinderDetails\.aspx\?(taxonid=\d+|kempercode=\w+)[^"]*"[^>]*>(.*?)</a>(.*?)</div>',h,re.S):
        n=re.sub(r'\s+',' ',html.unescape(re.sub(r'<[^>]+>','',m.group(2)))).strip()
        idx[n]=m.group(1)
json.dump(idx,open('mbg_index.json','w',encoding='utf-8'),ensure_ascii=False)
tx=json.load(open('taxa_auto.json',encoding='utf-8')); gb=json.load(open('gbif.json',encoding='utf-8')); nm=json.load(open('ncsu_map.json'))
def slug(t):
    t=t.lower().replace('×','x').replace('ö','o').replace('ü','u').replace('é','e')
    t=re.sub(r'\b(subsp|var|f)\.','\\1',t); return re.sub(r'[^a-z0-9]+','-',t).strip('-')
norm=lambda n: re.sub(r'\s+',' ',n.lower().replace('×','x ').replace(' x ',' ')).strip()
low={}
for n in idx: low.setdefault(norm(n),n)
SYN={'Dracaena trifasciata':['Sansevieria trifasciata'],'Dracaena angolensis':['Sansevieria cylindrica'],'Curio rowleyanus':['Senecio rowleyanus'],'Curio radicans':['Senecio radicans'],'Kroenleinia grusonii':['Echinocactus grusonii'],'Streptocarpus ionanthus':['Saintpaulia ionantha'],'Salvia yangii':['Perovskia atriplicifolia'],'Salvia rosmarinus':['Rosmarinus officinalis'],'Lamprocapnos spectabilis':['Dicentra spectabilis'],'Heptapleurum actinophyllum':['Schefflera actinophylla'],'Heptapleurum arboricola':['Schefflera arboricola'],'Plerandra elegantissima':['Schefflera elegantissima'],'Thaumatophyllum bipinnatifidum':['Philodendron bipinnatifidum','Philodendron selloum'],'Thaumatophyllum xanadu':['Philodendron xanadu','Philodendron Xanadu'],'Coleus scutellarioides':['Plectranthus scutellarioides','Solenostemon scutellarioides'],'Pontederia crassipes':['Eichhornia crassipes'],'Selenicereus undatus':['Hylocereus undatus'],'Feijoa sellowiana':['Acca sellowiana'],'Agave amica':['Polianthes tuberosa'],'Scilla forbesii':['Chionodoxa forbesii','Scilla luciliae','Chionodoxa luciliae'],'Dracaena reflexa var. angustifolia':['Dracaena marginata'],'Goeppertia makoyana':['Calathea makoyana'],'Goeppertia insignis':['Calathea lancifolia'],'Goeppertia ornata':['Calathea ornata'],'Goeppertia orbifolia':['Calathea orbifolia'],'Goeppertia roseopicta':['Calathea roseopicta'],'Goeppertia zebrina':['Calathea zebrina'],'Goeppertia kegeljanii':['Calathea musaica'],'Hylotelephium':['Hylotelephium Herbstfreude AUTUMN JOY','Sedum Autumn Joy','Hylotelephium spectabile','Sedum spectabile'],'Eutrochium purpureum':['Eupatorium purpureum'],'Symphyotrichum novae-angliae':['Aster novae-angliae'],'Symphyotrichum laeve':['Aster laevis'],'Oenothera lindheimeri':['Gaura lindheimeri'],'Eriocapitella hupehensis':['Anemone hupehensis','Anemone x hybrida'],'Mahonia aquifolium':['Mahonia aquifolium','Berberis aquifolium'],'Callistemon citrinus':['Melaleuca citrina','Callistemon citrinus'],'Chaenostoma cordatum':['Sutera cordata'],'Jacobaea maritima':['Senecio cineraria'],'Xerochrysum bracteatum':['Helichrysum bracteatum'],'Delphinium ajacis':['Consolida ajacis'],'Citrus limon':['Citrus limon','Citrus x limon'],'Citrus × microcarpa':['Citrofortunella microcarpa','x Citrofortunella microcarpa'],'Bergera koenigii':['Murraya koenigii'],'Aquarius grisebachii':['Echinodorus bleheri'],'Rhipsalidopsis gaertneri':['Hatiora gaertneri','Schlumbergera gaertneri'],'Aporocactus flagelliformis':['Disocactus flagelliformis'],'Dypsis lutescens':['Dypsis lutescens','Chrysalidocarpus lutescens'],'Eruca sativa':['Eruca vesicaria','Eruca vesicaria subsp. sativa'],'Hibiscus moscheutos':['Hibiscus moscheutos'],'Phedimus kamtschaticus':['Sedum kamtschaticum'],'Yucca gigantea':['Yucca guatemalensis','Yucca elephantipes'],'Cleome houtteana':['Cleome hassleriana'],'Osteospermum ecklonis':['Osteospermum ecklonis','Osteospermum'],'Curio × peregrinus':['Senecio peregrinus'],'Eutrema japonicum':['Wasabia japonica'],'Allium fistulosum':['Allium fistulosum'],'Pilea':['Pilea'],'Begonia × semperflorens-cultorum':['Begonia Semperflorens Cultorum Group','Begonia (Semperflorens-Cultorum Group)'],'Pelargonium × hortorum':['Pelargonium x hortorum','Pelargonium']}
res={};no=[]
for i,v in tx.items():
    L=[]
    for t in v[:4]:
        c=[t]+SYN.get(t,[]); a=gb.get(slug(t),{})
        if a.get('species') and a.get('species')!=t: c.append(a['species'])
        if ' ' in t: c.append(re.sub(r'\s+(subsp|var|f)\..*','',t))
        for x in c:
            n=norm(x)
            if n in low: L.append(low[n]); break
    if L: res[i]=L
    else: no.append(i)
json.dump(res,open('mbg_map.json','w',encoding='utf-8'),ensure_ascii=False)
names=sorted({n for L in res.values() for n in L})
with open('mbg.tsv','w',encoding='utf-8') as f:
    prim=[L[0] for L in res.values()]; seen=[]
    for n in prim+names:
        if n in seen: continue
        seen.append(n); f.write(slug(n)+'\thttps://plantfinder.mobot.org/PlantFinderDetails.aspx?'+idx[n]+'\n')
print('index',len(idx),'ids matched',len(res),'pages',len(seen)); print('no match',len(no)); print(' '.join(i+'='+tx[i][0].replace(' ','_') for i in no))
