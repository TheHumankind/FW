import json,re,urllib.parse as U
tx=json.load(open('taxa_auto.json',encoding='utf-8'))
g=[]
for v in tx.values():
    for t in v[:4]:
        x=t.split()[0]
        if x not in g: g.append(x)
extra="Sansevieria Calathea Schefflera Dizygotheca Senecio Sedum Hylotelephium Plectranthus Solenostemon Sutera Callistemon Melaleuca Perovskia Consolida Dicentra Hatiora Rhipsalidopsis Nopalxochia Echinodorus Eichhornia Mahonia Murraya Hylocereus Acca Chionodoxa Polianthes Saintpaulia Echinocactus Notocactus Disocactus Othonna Rosmarinus Taraxacum Dypsis Chrysalidocarpus Gaura Aster Vernonia Eupatorium Anemone Cotyledon Haworthiopsis Kalanchoe Bryophyllum Cimicifuga Blechnum Struthiopteris Zantedeschia Nasturtium Lycopersicon Wasabia Pelargonium Glandularia Cissus Coleus Lablab Dolichos".split()
g+= [x for x in extra if x not in g]
with open('raw_mbgg.tsv','w') as f:
    for x in g: f.write(x.lower()+'\thttps://plantfinder.mobot.org/PlantFinderListResults.aspx?basic='+U.quote(x)+'\n')
print(len(g),'genera')
