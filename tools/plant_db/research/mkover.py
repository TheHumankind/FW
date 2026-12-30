import json,re,glob
GE={(i,'bloom') for i in('colocasia','taro','calathea-freddie','calathea-musaica','calathea-vittata')}|{('nepenthes','h'),('nepenthes','w')}; out=[]; bad=[]
L='''colocasia,taro | bloom | 6-8 | epi/colocasia
mammillaria | bloom | 3-8 | htt/.*mammillaria-pincushion-cactus;pct/mammillaria-cactus
old-lady-cactus | bloom | 2-6 | epi/old-lady-cactus
saguaro | bloom | 4-6 | web2/saguaro_wikipedia;htt/.*saguaro
dischidia | bloom | 6-8 | ukh/dischidia
dendrobium-orchid | bloom | 3-5,8 | gth/dendrobium-orchid-care;epi/dendrobium-orchids
calathea-freddie,calathea-musaica,calathea-vittata | bloom | rare | mbg/goeppertia-zebrina;ncsu/goeppertia$
acacia | bloom | 2-6 | htt/how-to-grow-acacia;ifas/.*sweet-acacia
bodhi-tree | bloom | 2 | web2/aft_ficus-religiosa
mangrove | bloom | 1-12 | ifas/.*mangroves
moringa | bloom | 4-6 | web2/moringa_wikipedia
neem | bloom | 3-5 | mbg/azadirachta-indica
mango | bloom | 12-5 | epi/mango-tree
papaya | bloom | 3-4 | epi/papaya-tree
rambutan | bloom | 3-11 | epi/rambutan-tree
cherimoya | bloom | 3-5 | purdue/cherimoya
durian | bloom | 2-3 | purdue/durian
jackfruit | bloom | 3-11 | mbg/artocarpus-heterophyllus
starfruit | bloom | 1-12 | mbg/averrhoa-carambola
coconut | bloom | 1-12 | web2/coconut_wikipedia
black-pepper | bloom | 6-8 | mbg/piper-nigrum
cacao | bloom | 1-12 | mbg/theobroma-cacao
clove | bloom | 2-5 | web2/aft_syzygium-aromaticum
corpse-flower | h | 300-600 | web2/corpse-flower_gardenia;web2/titanarum_wikipedia
geogenanthus | h | 20-25 | web2/geogenanthus_gkh
geogenanthus | w | 45-60 | web2/geogenanthus_gkh;web2/geogenanthus_bobvila
welwitschia | h | 60-150 | web2/welwitschia_toptropicals;web2/welwitschia_wikipedia
welwitschia | w | 180-180 | web2/welwitschia_hscactus
nepenthes | h | 75-90 | web2/nepenthes_clemson
nepenthes | w | 45-60 | web2/nepenthes_clemson
amazon-sword | h | 50-50 | web2/amazon-sword_tfh
amazon-sword | fert | tabs 90-120 1-12 | web2/amazon-sword_tfh
java-fern | fert | aqua | web2/java-fern_2hr;pct/java-fern
hornwort | fert | aqua | web2/hornwort_aquariumcoop
anubias | h | 33-40 | web2/anubias_aquafish
java-fern | h | 30-70 | web2/java-fern_hepper;ukh/microsorum-java-ferns-copy
java-moss | h | 10-10 | web2/java-moss_fishkeepingworld
crocosmia | h | 85-120 | htt/how-to-grow-crocosmia;plauk/.*crocosmia-overview;web2/grp-crocosmia__pot_promesse
crocosmia | w | 43-80 | htt/how-to-grow-crocosmia;web2/grp-crocosmia__pot_promesse
croton,croton-mammy | ph | 4.5-6.5 | pct/croton-soil
gladiolus | ph | 5.8-7 | htt/how-to-grow-gladiolus
mosses | ph | 5-6 | web2/moss_bobvila
corpse-flower | ph | 6.5-6.9 | web2/corpse-flower_plantdelights
java-fern | tox | safe safe safe | ukh/microsorum-java-ferns-copy
marimo-moss-ball | tox | safe safe safe | ukh/marimo-moss-balls'''
P={}
for f in glob.glob('cache/*/*.txt'):
    f=f.replace('\\','/'); d,k=f.split('/')[1:]; P[d+'/'+k[:-4]]=f
for l in L.split('\n'):
    ids,f,v,ks=[x.strip() for x in l.split(' | ')]; U=[]
    for k in ks.split(';'):
        q=k.replace('_','-'); N=lambda p:p.replace('_','-')
        m=[p for p in P if re.search('^'+q+'$',N(p))] or [p for p in P if re.search(q,N(p))] or [p for p in P if re.search('/'+q.split('/',1)[1]+'$',N(p))]
        if m: U.append(open(P[sorted(m,key=len)[0]],encoding='utf8').readline()[4:].strip())
        else: bad.append((ids,k))
    if U: out+= [f"{i} | {f} | {v} | {' ; '.join(U)}{' | genus' if (i,f) in GE else ''}" for i in ids.split(',')]
open('overrides.txt','w',encoding='utf8',newline='\n').write('# Values for single plants, they win over the care group: id | field | value | pages where it was read | genus = page describes the genus or a relative\n# size = typical-max in cm; bloom = months or status; tox = adults children animals; fert as in care files\n'+'\n'.join(out)+'\n'); print(len(out),'overrides; not found:',bad)
