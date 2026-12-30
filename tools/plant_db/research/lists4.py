import re,json
def locs(f): return re.findall(r'<loc>([^<]+)',open('idx/'+f,encoding='utf-8',errors='replace').read())
old=json.load(open('taxa_auto.json',encoding='utf-8'))
import io
names=[l.split(' | ') for l in open('names_dump.txt',encoding='utf-8') if ' | ' in l]
kw=set()
STOP=set('plant plants garden the of and red white pink black blue green yellow silver golden purple common star queen king spider water sweet double tree trees leaf summer winter spring fall lady old man bird paradise snow house field farm corn oil general dwarf mini string creeping climbing vine vines river chinese japanese european american african english asian new england virginia carolina mexican wild shade evergreen deciduous cold warm cool season hardy desert root round false grass grasses moss ball cactus fern ferns palm palms lily lilies annual annuals perennials perennial shrubs flowering fruit fruits money air blanket bean beans herb herbs indoor bush button baby babys tears dead dusty miller'.split())
for i,n,e in names:
    for w in re.findall(r'[a-z]{4,}',i.replace('-',' ')): 
        if w not in STOP: kw.add(w)
for v in old.values():
    for t in v: 
        g=t.split()[0].lower(); kw.add(g)
        for w in t.split()[1:]:
            if len(w)>6: kw.add(w)
kw|=set('houseplant houseplants succulent cacti cactus orchid orchids fern ferns palm palms shamrock pothos ivy lily daffodil tulip container containers repotting fertilizing fertilize pruning prune watering vegetable herb herbs bulb bulbs perennials annuals shrubs evergreens conifers bamboo microgreens sprouts citrus rose roses peony hosta grasses groundcover daylily lilac clematis'.split())
def match(s):
    ws=re.findall(r'[a-z]+',s.lower())
    return any(w in kw or (w.endswith('s') and w[:-1] in kw) or w+'s' in kw or (w.endswith('ies') and w[:-3]+'y' in kw) for w in ws)
BAD=re.compile(r'food|diabet|canning|recipe|weight|snack|meal|eating|health|septic|ants?\b|spider(?!-plant)|mosquito|roach|termite|lawn|turf|weed-id|water-quality|pond|irrigation|preserv|freez|drying|cook|jelly|pickl|livestock|dairy|cattle|poultry|swine|soybean-|crop-budget|4-h|webinar|podcast|event|newsletter|spanish|espanol')
def key(u): return re.sub(r'[^a-z0-9]+','-',u.split('//')[1].split('/',1)[1].lower()).strip('-')[-110:]
def w(name,urls):
    seen=set(); n=0
    with open(name+'.tsv','w',encoding='utf-8') as f:
        for u in urls:
            k=key(u)
            if k in seen: continue
            seen.add(k); n+=1; f.write(k+'\t'+u+'\n')
    print(name,n)
w('clemson',[u.replace('http://','https://') for u in locs('clem_f1.xml')+locs('clem_f2.xml') if '/factsheet/' in u and match(u.split('/factsheet/')[1]) and not BAD.search(u)])
w('wisc',[u for u in locs('wisc_a.xml') if '/articles/' in u and match(u.split('/articles/')[1]) and not re.search(r'weed-id|beetle|worm|maggot|moth|borer|gall|mildew-|blight|rust|canker|lawn|turf',u)])
w('ifas',[u for u in locs('ifas.xml') if '/plants/' in u])
w('aos',locs('aos_care.xml'))
io_=locs('ia1.xml')+locs('ia2.xml'); w('iowa',[u for u in io_ if match(u.rsplit('/',1)[1]) and not BAD.search(u)])
um=locs('umd1.xml')+locs('umd2.xml'); w('umd',[u for u in um if '/resource/' in u and match(u.rsplit('/',1)[1]) and not BAD.search(u)])
