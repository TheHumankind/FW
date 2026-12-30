"""disauto.py [group regex]: proposes the disease list of every group from the number of independent sites naming it"""
import sys,re,collections; sys.path.insert(0,'code'); import verify as v
PSEUDO={'mildewany','blightany','noserious','scorch','edema'}
# Codes whose words are mostly something else: 'mould' = gray/sooty/white mold or leaf mold (compost), 'brownpatch' = brown patches
# from sunburn, 'redblotch' = the lettuce 'Red Fire', 'curl' = curling leaves as a symptom, 'yellows' = shades of yellow or
# a leaf that yellows. They count only where the care file, read by hand, or ALLOW (contexts read by eye) names the disease.
AMBIGUOUS={'mould','brownpatch','redblotch','curl','yellows'}
ALLOW={'curl':'cherry-blossom fruit-trees'.split(),
       'yellows':'areca-palm palms windmill-palm coconut dates ash elm asters black-eyed-susan echinacea gaillardia cosmos marigolds '
                 'zinnia strawflower calendula canna carrots dill-microgreens'.split()}
# plant, code: corking, petal marks, 'mosaic' as a pattern or a cultivar name, twigs killed by frost
FALSE={('cacti','scab'),('poppy','blackspot'),('sempervivum','virus'),('calathea-musaica','virus'),('ctenanthe','virus'),
       ('nerve-plant','virus'),('beautyberry','canker')}
APIACEAE=('celery','celeriac','lovage')      # their early and late blight are leaf spots (Cercospora, Septoria), not potato blight
def clean(plant,c,dd,dn):
    hand=c['dis'].split()
    if plant in('cabbage','kohlrabi') and 'yellows' in dd: dd['fusarium']|=dd.pop('yellows'); dn['fusarium']+=dn['yellows']      # cabbage yellows is a fusarium wilt
    for k in list(dd):
        if k in AMBIGUOUS and k not in hand and plant not in ALLOW.get(k,()) or (plant,k) in FALSE: dd.pop(k)
    if plant in APIACEAE:
        for k in('earlyblight','lateblight'):
            if k in dd: dd['leafspot']|=dd.pop(k); dn['leafspot']+=dn[k]
    if 'lateblight' in dd: dd.pop('phytoph',None)      # Phytophthora infestans is late blight itself
    if 'commonscab' in dd: dd['commonscab']|=dd.pop('scab',set())
def propose(n,c,P=None,plant=None):
    P=P if P is not None else v.pages(n,c); dd=collections.defaultdict(set); dn=collections.Counter(); sites=set()
    for p in P:
        D=v.F[p]['D']
        if len(D)>14: continue
        if D: sites.add(p[0])
        for k,x in D.items(): dd[k].add(p[0]); dn[k]+=min(x,3)
    if len(dd.get('leafspot',()))>=1 and 'blackspot' in dd and n not in('rose','elm','papaya','citrus','mango','persimmon','hellebore'): dd.pop('blackspot')
    clean(plant,c,dd,dn)
    rk=sorted((k for k in dd if k not in PSEUDO),key=lambda k:(-len(dd[k]),-dn[k])); return rk,dd,dn,sites
if __name__=='__main__':
    C=v.care(); r=re.compile(sys.argv[1]) if len(sys.argv)>1 else re.compile('.')
    for n,c in C.items():
        if not r.search(n): continue
        rk,dd,dn,S=propose(n,c); hand=c['dis'].split(); top=len(dd[rk[0]]) if rk else 0
        auto=[k for k in rk if len(dd[k])>=2 and len(dd[k])>=0.25*top][:6]
        ns=len(dd.get('noserious',()))
        print(f"{n} [{' '.join(hand)}] {len(S)}s no{ns} | "+' '.join(f'{k}{len(dd[k])}' for k in auto)+('  !! '+' '.join(f'{k}{len(dd.get(k,()))}' for k in hand if k not in auto) if any(k not in auto for k in hand) else ''))
