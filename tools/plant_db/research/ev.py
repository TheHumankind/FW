"""ev.py: turns every cached page into structured care facts (evidence), cached in facts.pkl and refreshed incrementally.
facts[(src,key)] = {'u':url,'W':[(season,lo,hi,new,snip)],'WR':{code:snip},'F':[(lo,hi,season,snip)],'FY':[(lo,hi,snip)],'FT':{type:snip},
 'R':[(lo,hi,snip)],'RS':{season:snip},'P':{kind:[season..]},'PS':{season:n},'TO':[(lo,hi,snip)],'TM':[(t,snip)],'S':{kw:n},'C':[(lo,hi,unit)],'D':{code:n},'E':(easy,hard,snip),'H':[(lo,hi)]}"""
import os,re,sys,json,pickle,collections,time
from multiprocessing import Pool
MULTI={'web2','misc','misc2','purdue','fao','web','extra','np','carn','calc','icps'}  # folders that hold several sites: the site name is the source
DIRS=('plnts','patch','soltech','hpc','ukh','misc2','fao','htt','np','icps','carn','calc','aif','purdue','misc','ohp','sill','jug','clemson','iowa','aos','wisc','umd','ncsu','mbg','ifas','bloom','gth','plauk','rhs','alm','pct','epi','gkh','padd','web','web2','extra')
W2N={'a':1,'one':1,'two':2,'three':3,'four':4,'five':5,'six':6,'seven':7,'eight':8,'nine':9,'ten':10,'eleven':11,'twelve':12,'fourteen':14,'couple':2,'couple of':2,'few':3,'several':4}
N=r'(\d+(?:\.\d)?|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve|fourteen)'
SEP=r'\s?(?:-|–|—|to|or|and)\s?(?:every )?'
def num(s):
    s=s.lower().strip()
    return float(s) if re.match(r'\d',s) else W2N.get(s,0)
U={'day':1,'week':7,'month':30,'fortnight':14}
R1=re.compile(r'every\s+(?:'+N+r'(?:'+SEP+N+r')?\s*|(other|second|third|couple of|few|several)\s+)?(day|week|month|fortnight)s?\b',re.I)
R1b=re.compile(r'\b'+N+r'(?:'+SEP+N+r')?[- ](day|week|month)s?\b[- ](?:interval|apart|between water)',re.I)
R2=re.compile(r'\b(once|twice|(?:one|two|three|four|five|1|2|3|4|5) times?|(?:one|two|three|four|1|2|3|4)(?=\s?(?:-|–|to|or)\s?(?:two|three|four|five|2|3|4|5) times)|1x|2x)(?:\s?(?:-|–|to|or)\s?(twice|(?:two|three|four|five|2|3|4|5)(?: times)?|two times|three times))?\s*(?:a|per|each|every|/)?\s*(day|week|month|fortnight|weekly|daily|monthly)\b',re.I)
R2b=re.compile(r'\b(few|couple(?: of)?|several|multiple) times (?:a|per|each|every) (day|week|month)\b',re.I)
R3=re.compile(r'\b(bi-?weekly|weekly|fortnightly|monthly|daily|every day)\b',re.I)
def intervals(s):
    """all (lo,hi,start,end) in days"""
    o=[]
    for m in R1.finditer(s):
        a,b,w,u=m.groups(); k=U[u.lower()]
        if a: lo=num(a)*k; hi=(num(b) if b else num(a))*k
        elif w:
            w=w.lower(); lo,hi={'other':(2,2),'second':(2,2),'third':(3,3),'couple of':(2,2),'few':(2,4),'several':(3,5)}[w]; lo*=k;hi*=k
        else: lo=hi=k
        if hi<lo: lo,hi=hi,lo
        o.append((lo,hi,m.start(),m.end()))
    for m in R1b.finditer(s):
        a,b,u=m.groups(); k=U[u.lower()]; lo=num(a)*k; hi=(num(b) if b else num(a))*k; o.append((min(lo,hi),max(lo,hi),m.start(),m.end()))
    for m in R2.finditer(s):
        a,b,u=m.groups(); u=u.lower().replace('ly','').replace('dai','day'); k=U.get(u,7)
        t=lambda x:{'once':1,'twice':2,'1x':1,'2x':2}.get(x.lower(),num(x.lower().split()[0]))
        x=t(a); y=t(b) if b else x
        if x and y: o.append((round(k/max(x,y),1),round(k/min(x,y),1),m.start(),m.end()))
    for m in R2b.finditer(s):
        a,u=m.groups(); k=U[u.lower()]; x,y={'few':(2,4),'couple':(2,2),'couple of':(2,2),'several':(3,5),'multiple':(2,4)}[a.lower()]; o.append((round(k/y,1),round(k/x,1),m.start(),m.end()))
    for m in R3.finditer(s):
        if any(x[2]-12<=m.start()<=x[3] for x in o): continue
        v={'weekly':7,'fortnightly':14,'monthly':30,'daily':1,'every day':1}.get(m.group(1).lower(),14); o.append((v,v,m.start(),m.end()))
    return o
WIN=re.compile(r'winter|dorman|cool(?:er)? (?:months|season|weather)|cold(?:er)? (?:months|season|weather)|resting|rest period|darker|off-season|november|december|january|february|less light|low(?:er)? light',re.I)
SUM=re.compile(r'summer|growing season|warm(?:er)? (?:months|season|weather)|hot(?:ter)? (?:months|weather|days|conditions|spells?)|active(?:ly)? grow|growth period|spring|in growth|flowering|bloom',re.I)
def season(s,a,b):
    best=('any',999)
    for r,n in((WIN,'win'),(SUM,'sum')):
        for m in r.finditer(s):
            d=min(abs(m.start()-b),abs(a-m.end())); 
            seg=s[min(m.end(),b):max(m.start(),a)] if m.end()<a or m.start()>b else ''
            if re.search(r'[;:]|\bwhile\b|\bwhereas\b|\bbut\b',seg): d+=60
            if d<best[1]: best=(n,d)
    return best[0] if best[1]<95 else 'any'
WAT=re.compile(r'\bwater(?:ing|ed|s)?\b|\bsoak|\bdrink\b|\bmoisture\b|irrigat',re.I)
NOTW=re.compile(r'\bseeds?\b(?!lings? tray)|germinat|cutting|propagat|\bvase|cut flower|\bmist(?:ing|ed)?\b|hydroponic|leaf shine|\broot(?:s|ed|ing)? (?:form|will|appear|in water)|change the water|replace the water|water change|fung|pest|insect|mite|spray|disease|fertili[sz]|\bfeed(?:ing)?\b|repotted|after (?:re)?potting|compost tea|humidif|wipe|shower the',re.I)
NEW=re.compile(r'newly|first (?:year|season|summer|few|two|month)|establish|young (?:plant|tree|shrub)|after planting|transplant',re.I)
DRY=[('fully',r'dry(?:ing)? (?:out )?(?:completely|fully|thoroughly|entirely|totally)|(?:completely|fully|thoroughly|totally|entirely|bone|perfectly) dry|100% (?:of the soil(?: volume)? )?(?:is )?dry|dry all the way|dry through|(?:soil|mix|compost|it|roots?) (?:to )?(?:is |has |have )?(?:completely |fully )?dr(?:y|ied) out (?:completely|fully)'),
('mostly',r'(?:mostly|almost|nearly|75%|50%|50-75%|half|halfway|three[- ]quarters|3/4|2/3|two[- ]thirds) (?:of (?:the )?(?:soil|mix|compost|pot)[^.;]{0,20})?(?:completely )?(?:is |has |are )?dr(?:y|ied)|top half|top two[- ]thirds|half of the (?:soil|potting|mix|compost)[^.;]{0,20}dry|50% of the soil|75% of the soil'),
('top5',r'top (?:\w+ )?(?:two|2|1-2|1 to 2|one to two|2-3|2 to 3|two to three|1–2|2–3|couple(?: of)?|few|3|three|1 or 2|one or two|several|2-inch|two-inch|1½|1\.5) ?(?:inches|inch|in\b|″|")|top (?:5|4|4-5|3-5|3–5|5-7|5 to 7) ?(?:cm|centimet)|(?:upper|top) (?:third|quarter)|25% of the soil|top 25%|first (?:two|2|few|1-2|1 to 2|couple of|several) inches|(?:1-2|1 to 2|2|2-3|two) inches (?:down|deep|below|of (?:the )?(?:top)?soil)'),
('top3',r'top (?:\w+ )?(?:inch|1 ?inch|one inch|1″|1"|one-inch|1-inch|half[- ]inch|½ inch)\b|top (?:1|2|3|2-3|2–3|2\.5|1-2|2 to 3) ?(?:cm|centimet)|first inch|upper inch|(?:an|one|1) inch (?:down|deep|below)'),
('surface',r'surface (?:of (?:the )?(?:\w+ ){1,3})?(?:is |has |becomes? |feels? |starts? |begins? |just |to |should |dries|slightly |appears? )*(?:dry|dries|dried)|dry to the touch|top (?:layer|of the (?:soil|compost|potting mix|mix))[^.;]{0,24}(?:dry|dries|dried)|(?:soil|compost|mix) (?:feels|begins to feel|starts to feel|just begins|starts to) (?:slightly )?dry|dry (?:out )?slightly|slightly dry|topsoil[^.;]{0,16}dr(?:y|ie)'),
('moist',r'(?:evenly|consistently|constantly|continually|continuously|always|uniformly|regularly|permanently|reliably) (?:\w+ )?moist|keep (?:the )?(?:soil|compost|it|them|potting (?:mix|soil)|plants?|medium|roots?)[^.;]{0,14}moist|(?:never|do not|don.t|not) (?:\w+ ){0,3}(?:let|allow|permit)[^.;]{0,40}dry(?:ing)? out|should (?:never|not) (?:be allowed to )?(?:completely )?dry out|soil moist|moist (?:but|soil|, well|at all times)|even moisture|consistent moisture'),
('wet',r'(?:constantly|consistently|permanently|always|very|kept) wet|stand(?:ing)? in (?:\w+ ){0,4}(?:water|saucer|tray)|sit(?:ting)? in (?:\w+ ){0,5}(?:water|saucer|tray)[^.;]{0,40}(?:summer|grow)|tray (?:of|with|filled with) (?:\w+ )?(?:water|rain)|boggy|bog (?:soil|condition|garden)|saturated|waterlogged soils? (?:is|are) (?:fine|ideal)'),
('drought',r'drought[- ](?:toleran|resistan|hardy)|tolerat\w+ (?:\w+ ){0,4}(?:drought|dry)|survive\w* (?:\w+ ){0,4}drought|low water|water(?:ing)? (?:only )?(?:in|during) (?:\w+ ){0,3}(?:drought|dry)|rarely need\w* (?:\w+ )?water|(?:supplemental|additional|extra) (?:water|irrigation)'),
('week25',r'(?:1|one|an)(?:\s?(?:-|–|to)\s?(?:1\.5|2|two|1½|1 ?1/2|one and a half))?[- ]inch(?:es)? (?:of )?(?:water|rain|moisture|irrigation|per week|a week|each week|weekly)|inch(?:es)? of (?:water|rain(?:fall)?)[^.;]{0,20}(?:week|7 days)|25 ?mm'),
('aquatic',r'submerged|water depth|aquatic|floating|pond|under ?water|inches of water|water garden'),
('soak',r'soak(?:ing)?[^.;]{0,50}(?:minutes|hour|bowl|sink|tub|bath)|submerg\w+[^.;]{0,30}(?:minutes|hour)|dunk'),
('cup',r'\b(?:central |leaf )?(?:cup|tank|urn|vase|reservoir)\b[^.;]{0,60}(?:water|fill|full)|(?:water|fill)[^.;]{0,40}\b(?:cup|tank|urn|central|reservoir)\b'),
('sparing',r'sparingly|water (?:only )?(?:lightly|moderately|occasionally|infrequently)|reduce(?:d)? water|less (?:water|often|frequent)|cut back on water|withhold water|water less|drier (?:in|during) winter|keep (?:\w+ )?(?:just moist|drier|dry)')]
DRY=[(c,re.compile(r,re.I)) for c,r in DRY]
FER=re.compile(r'fertili[sz]|\bfeed(?:s|ing)?\b|\bfed\b|plant food|top[- ]?dress|side[- ]?dress|worm castings',re.I)
NOTF=re.compile(r'larva|caterpillar|insect|beetle|aphid|\bmites?\b|birds?|hummingbird|weevil|moth|borer|deer|rabbit|feeds? on\b|feeding on\b|spray|miticide|lawn',re.I)
FT=[('bal',r'balanced|all[- ]purpose|general[- ]purpose|10-10-10|20-20-20|5-5-5|8-8-8|12-12-12|15-15-15|13-13-13|14-14-14|16-16-16|equal parts|houseplant (?:food|fertili|feed)|complete fertili|indoor plant (?:food|fertili)|water[- ]soluble fertili|liquid (?:fertili|feed|houseplant)|general (?:fertili|liquid)'),
('half',r'half(?:[- ]strength| the (?:recommended|strength|normal|usual|suggested|label)| strength|-diluted)|1/2 (?:the )?strength|50% strength|diluted? (?:to |by )?half|(?:diluted|weak|dilute)\b'),('quarter',r'quarter[- ]strength|1/4 strength|one[- ]fourth|quarter of the|very dilute|weakly'),
('highK',r'high[- ]?(?:in )?pota(?:sh|ssium)|potassium[- ]rich|high potash|tomato (?:feed|food|fertili)|rich in potassium|sulphate of potash'),('bloom',r'high[- ]?(?:in )?phosph|phosphorus[- ]rich|bloom (?:booster|fertili)|flowering plant|15-30-15|10-30-20|for (?:flowering|blooming) plants'),
('highN',r'high[- ]?(?:in )?nitrogen|nitrogen[- ]rich|nitrogen fertili|rich in nitrogen|side[- ]?dress'),('lowN',r'low[- ]nitrogen|(?:avoid|excess(?:ive)?|too much) (?:\w+ ){0,3}nitrogen|too much fertili|do(?:es)? not need fertili|fix(?:es|ing)? (?:\w+ ){0,3}nitrogen|nitrogen[- ]fix|light feeder|little (?:or no )?fertili'),
('acid',r'acid(?:ic|ifying|-loving|-forming)?[^.;]{0,24}(?:fertili|plant food|feed|plants)|azalea|ericaceous (?:fertili|feed|plant food)|ammonium sulfate'),('orchid',r'orchid (?:fertili|food|feed)|30-10-10|formulated for orchids'),('cactus',r'(?:cact(?:us|i)|succulent)s?[^.;]{0,24}(?:fertili|food|feed)'),
('slow',r'slow[- ]release|controlled[- ]release|time[- ]release'),('gran',r'granular'),('compost',r'compost|manure|leaf ?mou?ld|worm castings|organic matter'),('citrus',r'citrus (?:fertili|food|feed|tree)|(?:fertili|food)\w* (?:\w+ ){0,4}citrus'),('palm',r'palm (?:fertili|food|special)|(?:fertili|food)\w* (?:\w+ ){0,4}palms?'),
('rose',r'rose (?:fertili|food|feed)|(?:fertili|food)\w* (?:\w+ ){0,3}roses'),('bulb',r'bulb (?:fertili|food|booster)|bone ?meal'),('violet',r'african violet (?:fertili|food)|(?:fertili|food)\w* (?:\w+ ){0,5}african violet'),('brom',r'(?:bromeliad|air plant|tillandsia)[^.;]{0,16}(?:fertili|food)'),('tabs',r'(?:tablet|tab|spike|pellet)s?\b'),('none',r'(?:do(?:es)?(?:n.t| not)|no|rarely|seldom|never) (?:\w+ ){0,2}(?:need|require|necessary|fertili)|(?:not|un)(?: usually| generally)?[- ]?(?:necessary|needed|required)|avoid fertili|don.t fertili|never fertili|without fertili'),
('insects',r'\b(?:insects?|flies|crickets|bloodworms?|bugs)\b'),('citrusm',r'micronutrient|iron|magnesium')]
FT=[(c,re.compile(r,re.I)) for c,r in FT]
REP=re.compile(r're-?pot|pot(?:ted|ting)? (?:it |them |on\b|up\b)|\bdivi(?:de|ded|ding|sion)|(?:larger|bigger|new|next[- ]size|fresh) (?:pot|container)|transplant|lift(?:ed|ing)?\b|replant|move (?:it |them |your plant )?(?:in)?to a (?:larger|bigger|slightly)',re.I)
RY=re.compile(r'every\s+(?:'+N+r'(?:'+SEP+N+r')?\s*|(other|second|third|couple of|few|several)\s+)?(year|spring|autumn|fall)s?\b|\b(annually|yearly|once a year|each (?:year|spring)|biannually|biennially)\b',re.I)
def years(s):
    o=[]
    for m in RY.finditer(s):
        a,b,w,u,x=m.groups()
        if a: lo=num(a); hi=num(b) if b else lo
        elif w: lo,hi={'other':(2,2),'second':(2,2),'third':(3,3),'couple of':(2,2),'few':(2,4),'several':(3,5)}[w.lower()]
        else: lo=hi=1
        if lo and hi: o.append((min(lo,hi),max(lo,hi),m.start(),m.end()))
    return o
SEA=re.compile(r'(?:(early|late|mid)[- ]?(?:to[- ](?:late|mid|early)[- ]?)?)?(spring|summer|autumn|fall|winter)|\b(january|february|march|april|may|june|july|august|september|october|november|december)\b|(after (?:\w+ ){0,3}(?:flower|bloom)|when (?:\w+ ){0,3}(?:finished|done) (?:flower|bloom))|(any ?time|year[- ]round|throughout the year)',re.I)
MO={n:i+1 for i,n in enumerate('january february march april may june july august september october november december'.split())}
def seasons(s):
    """months mentioned"""
    r=set(); fl=set()
    for m in SEA.finditer(s):
        q,se,mo,af,an=m.groups()
        if se:
            b={'spring':(3,4,5),'summer':(6,7,8),'autumn':(9,10,11),'fall':(9,10,11),'winter':(12,1,2)}[se.lower()]
            q=(q or '').lower(); b=b[:2] if q=='early' else b[1:] if q=='late' else b[1:2] if q=='mid' else b; r.update(b)
        elif mo:
            if mo=='may': continue
            r.add(MO[mo.lower()])
        elif af: fl.add('after_bloom')
        elif an: fl.add('any')
    return r,fl
PLT=re.compile(r'\b(?:plant(?:ed|ing|s)?|sow(?:n|ing|s)?|set (?:them |it |plants |transplants )?out|direct[- ]?seed\w*|transplant(?:ed|ing|s)?|seed(?:ed|ing) (?:in|outdoors))\b',re.I)
PRU=re.compile(r'\bprun(?:e|ed|ing)|cut (?:\w+ ){0,4}(?:back|down|to the ground)|\bpinch|deadhead|dead-head|\btrim|remove (?:\w+ ){0,3}(?:spent|faded|dead|old|yellow|damaged|dying|brown|suckers?|flower)|snip|shear|\bthin(?:ning)? out|suckers?\b',re.I)
PK=[('spent',r'deadhead|dead-head|spent|faded|flower (?:stalk|stem|spike|head)s?|old flowers|seed ?heads'),('dead',r'\b(?:dead|dying|yellow(?:ing|ed)?|brown(?:ed|ing)?|damaged|diseased|old) (?:\w+ ){0,3}(?:lea|frond|stem|branch|growth|foliage|wood|part|pads|canes?|or)|dead,|dead or|broken'),('pinch',r'\bpinch|growing tips?|tip prun'),('shape',r'\bshap|leggy|straggl|bush(?:y|ier)|compact|control (?:\w+ ){0,3}size|size|tidy|trim|maintain'),('hard',r'hard prun|prun\w* (?:\w+ ){0,2}hard|cut (?:\w+ ){0,5}back (?:hard|severely|to (?:with)?in|by|to (?:about|\d))|by (?:one[- ])?(?:half|third)|one[- ]third|rejuvenat|severe'),
('ground',r'to (?:the )?ground|ground level|to the (?:base|soil)|(?:\d|few|inches) (?:above|of) (?:the )?(?:ground|soil)|(?:\d|few) inches'),('thin',r'\bthin|crossing|crowded|open (?:up )?(?:the )?(?:center|centre|canopy)|air circulation|inward'),('oldwood',r'old(?:est)? (?:canes?|stems?|wood|branches)|canes?'),('suckers',r'sucker'),('runners',r'runner|stolon|plantlet|babies'),('train',r'\btrain|trellis|central leader|scaffold'),('root',r'root[- ]prun|prun\w* (?:the )?roots|trim (?:\w+ )?roots'),('none',r'(?:no|not|n.t|rarely|seldom|little|never|minimal) (?:\w+ ){0,3}(?:prun|need|requir|necessary)'),('harvest',r'harvest|pick(?:ing)? (?:the )?(?:outer )?leaves'),('fruitwood',r'spur|fruiting|dormant prun|bear(?:ing)? wood'),('mow',r'\bmow')]
PK=[(c,re.compile(r,re.I)) for c,r in PK]
TE=re.compile(r'(-|–|−|minus )?(\d{1,3})\s?(?:°|º|˚|degrees?|deg\.?)?\s?([FC])?(?:ahrenheit|elsius)?\.?\s?(?:-|–|—|to|and|or)\s?(-|−)?(\d{1,3})\s?(?:°|º|˚|degrees?|deg\.?)\s?(F|C|Fahrenheit|Celsius)?\b|(-|–|−|minus )?\b(\d{1,3})\s?(?:°|º|˚|degrees?|deg\.?)\s?(F|C|Fahrenheit|Celsius)?\b|(-|−|minus )?\b(\d{1,3})\s?([FC])\b(?!\w)',re.I)
NOTT=re.compile(r'germinat|\bseeds?\b|stratif|\bstor(?:e|ed|age|ing)\b|harvest|oven|compost pile|boil|preserv|can(?:ning|ned)|water temperature|soil temperature|soil (?:is|has|reach|warm)|forc(?:e|ing)|chill|refrigerat|vernali|cutting|propagat|cur(?:e|ing)|hot water|bak(?:e|ing)|latitude|angle|slope|rotat|dishwasher|steril|pasteur|color temperature|egg|larva|insect|adult|pathogen|fung|spore|disease|infect',re.I)
MINC=re.compile(r'below|under|minimum|min\.|lower than|less than|above|at least|down to|hardy (?:to|down)|tolerat|drop|dips?|warmer than|colder than|no (?:lower|less|cooler)|survive|freez|frost',re.I)
MAXC=re.compile(r'above|over|exceed|hotter|higher than|maximum|more than',re.I)
f2c=lambda f:(f-32)*5/9
def temps(s,uk):
    ra=[];mi=[]
    for m in TE.finditer(s):
        g=m.groups()
        if g[1] is not None:
            a=int(g[1]);b=int(g[4]);u=(g[5] or g[2] or '')[:1].upper()
            if not u: u='F' if max(a,b)>45 else ('C' if uk or max(a,b)<=35 else 'F')
            a=-a if g[0] and g[0].strip() in('minus','-','−') and re.search(r'(?:^|\s|\()$',s[:m.start()][-1:] or ' ') else a
            b=-b if g[3] else b
            if u=='F': a,b=f2c(a),f2c(b)
            if 0<=a<b<=45 and 1.5<=b-a<=22: ra.append((round(a),round(b),m.start(),m.end()))
        else:
            v=g[7] or g[10]; u=(g[8] or g[11] or '')[:1].upper(); sg=g[6] or g[9]
            if v is None: continue
            x=int(v)
            if not u: u='F' if x>45 else ('C' if uk else 'F')
            if sg and sg.strip() in('minus','-','−'): x=-x
            if u=='F': x=f2c(x)
            pre=s[max(0,m.start()-46):m.start()]
            k=[z for z in MINC.finditer(pre)]
            if k and -45<=x<=22:
                w=k[-1].group(0).lower()
                if not (w=='above' and re.search(r'avoid|not|scorch|heat|stress|stop|hot',pre,re.I)): mi.append((round(x),m.start(),m.end()))
    return ra,mi
SK=[('perlite','perlite'),('pumice','pumice|lava rock|scoria'),('bark',r'\bbark\b'),('cactusmix',r'cact(?:us|i)[^.;]{0,24}(?:mix|soil|compost|potting)|succulent[^.;]{0,16}(?:mix|soil|compost|potting)'),('orchidmix',r'orchid (?:mix|bark|compost|medium|potting)|epiphyt'),('sphagnum','sphagnum|long[- ]fiber'),('peat',r'\bpeat\b'),('coir',r'coir|coco(?:nut)? (?:chips|fiber|husk)'),('sand',r'\bsand(?:y)?\b|\bgrit(?:ty)?\b|gravel'),('potting',r'potting (?:soil|mix|compost|medium)|all[- ]purpose|multi-?purpose compost|houseplant (?:soil|compost|mix|potting)|loam-based|john innes'),('acid',r'acid(?:ic)?\b|ericaceous|lime-hating|ph (?:of )?(?:4|5)'),('alkaline',r'alkaline|lime\b|limestone|chalk'),('humus',r'humus|humusy|organic matter|leaf ?mou?ld|organically rich|rich,? |\brich\b|fertile|compost'),('loam',r'\bloam'),('clay',r'\bclay'),('drain',r'well[- ]?drain|good drainage|free[- ]?draining|fast[- ]draining|sharp drainage|drains? (?:well|quickly|freely)'),('moist',r'\bmoist\b|moisture[- ]retentive|damp'),('poor',r'\bpoor\b|infertile|lean|rocky|average'),('bog',r'\bbog|wet soil|swamp|marsh'),('violet',r'african violet (?:mix|soil|potting)'),('vermic','vermiculite'),('distilled',r'distilled|rain ?water|reverse osmosis')]
SK=[(c,re.compile(r,re.I)) for c,r in SK]
SOI=re.compile(r'\bsoils?\b|potting|compost|\bmix(?:ture)?\b|medium|substrate|\bpH\b|drain|perlite|\bbark\b|peat',re.I)
PO=re.compile(r'(\d+(?:\.\d+)?)(?:\s?(?:-|–|to|or)\s?(\d+(?:\.\d+)?))?\s?-?(″|"|”|inch(?:es)?|in\.|cm|centimet\w+|gallons?|litres?|liters?|l\b)[- ]?(?:diameter|wide|deep|size[d]?|plastic|clay|round|grow|across|terra ?cotta|standard|ceramic|nursery)?[- ]?(?:\w+ )?(?:pots?|containers?|planters?|baskets?|tubs?)\b|(?:pots?|containers?|planters?|baskets?|tubs?)[^.;]{0,40}?(\d+(?:\.\d+)?)(?:\s?(?:-|–|to|or)\s?(\d+(?:\.\d+)?))?\s?-?(″|"|”|inch(?:es)?|cm|gallons?|litres?|liters?)(?! (?:larger|bigger|wider|of water|apart|deep soil|taller))',re.I)
PX=[('up1',r'(?:one|1|1-2|one to two|two|2|2-3|1 to 2|2 to 3)(?: pot)? ?(?:sizes?|inch(?:es)?|″|"|cm)[- ]?(?:\w+ )?(?:up|larger|bigger|wider)|(?:slightly|one size|next size|a size|a little|only a bit) (?:larger|bigger|up)|next size up|size up|\b5 ?cm (?:larger|bigger|wider)'),('snug',r'(?:slightly |a (?:little|bit) )?(?:pot|root)[- ]?bound|snug|crowded|tight(?:ly)? (?:in|pot)|small(?:er)? pots?|restricted'),('shallow',r'shallow (?:\w+ )?(?:pot|container|dish|bowl|root)|wide,? shallow|bulb pan'),('deep',r'deep (?:\w+ )?(?:pot|container)|tap ?root'),('hang',r'hanging (?:basket|pot|plant)'),('mount',r'mount(?:ed|ing)?\b|driftwood|slab|cork'),('heavy',r'heavy (?:\w+ )?(?:pot|container)|top[- ]heavy|tip(?:ping)? over')]
PX=[(c,re.compile(r,re.I)) for c,r in PX]
DIS={'rootrot':r'root[- ]?rots?|rot(?:ting|ted)? (?:of the )?roots?|roots? (?:to |will |can |may )?rot|pythium|rhizoctonia','crownrot':r'crown[- ]?rots?|rot(?:ting)? (?:of |at )?the crown','stemrot':r'(?:stem|basal|base|collar)[- ]?rots?|stem blight|rot(?:ting)? (?:at|of) the (?:base|stem)|ganoderma|butt rot','softrot':r'soft[- ]?rots?|erwinia|pectobacterium','bactspot':r'bacterial (?:leaf ?spot|blight|leaf|spot|disease|infection)|xanthomonas|pseudomonas','leafspot':r'leaf[- ]?spots?\b|leaf blotch|leaf streak|sigatoka|spots? on (?:the )?lea|cercospora|septoria|alternaria','pmildew':r'powdery mildews?','dmildew':r'downy mildews?','mildewany':r'\bmildews?\b','rust':r'\brusts?\b(?! (?:color|colour|brown|red|orange|mite))','botrytis':r'botrytis|gr[ae]y mou?lds?|tulip fire','anthrac':r'anthracnose','southern':r'southern (?:stem )?blight|sclerotium','virus':r'mosaic|\bvirus','ringspot':r'ring ?spot','fusarium':r'fusarium','vertic':r'verticillium','blackspot':r'black[- ]?spots?\b','fireblight':r'fire ?blight','canker':r'canker|dieback','scab':r'\bscab\b(?! lands)','clubroot':r'club ?root','lateblight':r'late blight|phytophthora infestans','blightany':r'\bblight','earlyblight':r'early blight','endrot':r'end[- ]rot','damping':r'damping[- ]?off','bulbrot':r'(?:bulb|corm|tuber|rhizome|basal|neck)s?[- ](?:\w+ )?rots?|rot(?:ting)? (?:of )?(?:the )?(?:bulb|corm|tuber|rhizome)|(?:bulb|corm|tuber|rhizome)s? (?:\w+ ){0,3}rot','nemat':r'nematode|eelworm','edema':r'o?edema','scorch':r'scorch|sunburn|leaf burn','needle':r'needle ?(?:cast|blight)','tipblight':r'(?:tip|twig|shoot) (?:blight|dieback)|diplodia|phomopsis','phytoph':r'phytophthora','smut':r'\bsmuts?\b','yellows':r'(?:aster )?yellows|phytoplasma|lethal (?:yellowing|bronzing)','curl':r'leaf curl','brownrot':r'brown rot','gall':r'crown gall|leaf gall|azalea gall','petal':r'(?:petal|flower|blossom) blight','chlorosis':r'chlorosis|chlorotic|iron deficiency','oakwilt':r'oak wilt','dutch':r'dutch elm','blackrot':r'black[- ]rot','blackleg':r'black ?leg','leafblight':r'leaf blight','bactwilt':r'bacterial wilt|ralstonia|stewart.?s wilt','clemwilt':r'clematis wilt|phoma clematidina|calophoma','boxblight':r'box(?:wood)? (?:leaf )?blight|cylindrocladium|calonectria|volutella','greening':r'huanglongbing|citrus greening|greening disease|\bHLB\b','mummy':r'mummy ?berr','blackknot':r'black knot','chestblight':r'chestnut blight|cryphonectria','tarspot':r'tar ?spot','redblotch':r'red (?:blotch|leaf blotch|leaf spot|scorch|fire)|stagonospora','blast':r'rice blast|pyricularia|magnaporthe|\bblast disease','ergot':r'\bergot\b','brownpatch':r'brown patch','dollarspot':r'dollar ?spot','snowmold':r'snow mou?ld','redthread':r'red thread','mould':r'\bmou?ld(?:s|y)?\b','pathogens':r'salmonella|\be\. ?coli','aspergillus':r'aspergillus','honeyfungus':r'honey fungus|armillaria|oak root fungus','pollution':r'(?:sensitive|susceptible|vulnerable|intolerant)[^.;]{0,30}(?:air )?pollut|indicators? of (?:good |clean |low )?air (?:quality|pollution)|air[- ]quality indicators?','sooty':r'sooty (?:black )?mou?ld|sooty blotch','pinkrot':r'pink rot|gliocladium|nalanthamala','cavity':r'cavity spot','commonscab':r'common scab|streptomyces','whitemold':r'white mou?ld|sclerotinia','noserious':r'no (?:serious|significant|major|known|particular) (?:insect|disease|pest|problem)|(?:generally|usually|relatively|largely|mostly|virtually) (?:pest|disease|trouble|problem)[- ](?:and disease[- ])?free|free (?:of|from) (?:\w+ ){0,3}(?:pest|disease)|(?:few|rarely|seldom) (?:\w+ ){0,3}(?:disease|pest|problem)|disease[- ]resistan'}
DIS={k:re.compile(v,re.I) for k,v in DIS.items()}
EZ=re.compile(r'easy[- ](?:to[- ])?(?:care|grow|going|keep|look after|maintain|plant)|\beasiest\b|beginner|low[- ]maintenance|undemanding|forgiving|unfussy|hard to kill|easy care|easily grown|tough|carefree|trouble-free|ranked it easy|relatively easy|very easy|fairly easy|easy to',re.I)
HD=re.compile(r'(?:is|are|be|can be|quite|very|more|notoriously|bit|somewhat|considered) (?:\w+ )?(?:difficult|challenging|fussy|finicky|demanding|tricky|temperamental)(?: to (?:grow|care|keep|maintain))?|not (?:for|suitable for|recommended for|ideal for) beginners|difficult to (?:grow|keep|cultivate|care)|experienced (?:grower|gardener)|ranked it (?:difficult|hard)|high[- ]maintenance',re.I)
HR=re.compile(r'(\d+|four|six|five|three|eight|two)(?:\s?(?:-|–|to|or)\s?(\d+|four|six|eight|five|three))?\s?(?:\+|or more|plus)? ?hours?(?: or more)?(?: (?:a|per|each) day)?(?: of)?(?: (?:direct|full|bright|strong|filtered|indirect|unfiltered|daily|good|morning|natural|uninterrupted))*[ ,-]*(?:sun|light)',re.I)
def page(t,uk):
    f=dict(W=[],WR={},F=[],FY=[],FT={},R=[],RS={},RK={},P={},PS={},PF={},TO=[],TM=[],S={},C=[],CX={},D={},E=[0,0,''],H=[])
    for l in t.split('\n'):
        if len(l)<18 or (len(l)>60 and l.count(' ')<len(l)/14): continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if not 15<len(s)<900: continue
            s=re.sub(r'\s+',' ',s).strip(); sn=s[:170]
            for k,r in DIS.items():
                n=len(r.findall(s))
                if n: f['D'][k]=f['D'].get(k,0)+n
            wt=WAT.search(s); fr=FER.search(s) and not NOTF.search(s); rp=REP.search(s); pr=PRU.search(s)
            if (wt or re.search(r'\bmoist|\bdry',s,re.I)) and not re.search(r'humidity|air dry',s,re.I):
                for c,r in DRY:
                    if c not in f['WR']:
                        m=r.search(s)
                        if m: f['WR'][c]=s[max(0,m.start()-40):m.end()+40]
            if re.search(r'chang\w* (?:out )?(?:the |their |its |your )?(?:old )?water|replac\w* (?:the |all the )?water|water changes?|refresh\w* the water|fresh water',s,re.I) and not re.search(r'cut flower|bouquet|cutting',s,re.I):
                for lo,hi,a,b in intervals(s):
                    if hi<=60: f.setdefault('WC',[]).append((lo,hi,s[max(0,a-60):b+50]))
            if re.search(r'\brins',s,re.I) and re.search(r'sprout|jar|drain',s,re.I):
                m=re.search(r'(twice|two|three|2|3|four|4)(?:\s?(?:-|–|to|or)\s?(three|four|five|3|4|5|6)(?: times)?)?(?: times)?[^.;]{0,16}(?:day|daily)|every (?:8|12|6|8-12|8 to 12)[^.;]{0,8}hours',s,re.I)
                if m: f.setdefault('RN',[]).append(m.group(0)[:40])
            if wt and not NOTW.search(s):
                for lo,hi,a,b in intervals(s):
                    if hi<=95: f['W'].append((season(s,a,b),lo,hi,1 if NEW.search(s) else 0,s[max(0,a-60):b+50]))
            if fr:
                iv=intervals(s); 
                for lo,hi,a,b in iv:
                    if 5<=lo and hi<=130: f['F'].append((lo,hi,season(s,a,b),s[max(0,a-60):b+50]))
                for m in re.finditer(r'\b(once|twice|(?:one|two|three|four|2|3|4) times?)(?:\s?(?:-|–|to|or)\s?(twice|(?:two|three|four|2|3|4)(?: times)?))?\s*(?:a|per|each|every|in(?: the| early| late)?|during(?: the)?|over the) (year|spring|growing season|season|summer|annum)|\b(annually|yearly)\b|every (year|spring)\b|\b(?:in|each|during) (?:early |late |mid-)?(spring|march|april)\b',s,re.I):
                    a,b,u,x,y,z=m.groups(); t1=lambda q:{'once':1,'twice':2}.get(q.lower(),num(q.lower().split()[0]))
                    if a: p=t1(a); q=t1(b) if b else p
                    else: p=q=1
                    if not (z and iv): f['FY'].append((min(p,q),max(p,q),s[max(0,m.start()-60):m.end()+50]))
                for c,r in FT:
                    if c not in f['FT'] and r.search(s): f['FT'][c]=sn
                mo,fl=seasons(s)
                for q in mo: f.setdefault('FM',{}); f['FM'][q]=f['FM'].get(q,0)+1
            if rp and not re.search(r'\bseed(?:s|ling)?\b',s,re.I):
                for lo,hi,a,b in years(s):
                    if hi<=20: f['R'].append((lo,hi,s[max(0,a-70):b+40]))
                mo,fl=seasons(s)
                for q in mo: f['RS'][q]=f['RS'].get(q,0)+1
                if re.search(r'\bdivi(?:de|sion|ding)',s,re.I): f['RK']['divide']=sn
                if re.search(r're-?pot',s,re.I): f['RK']['repot']=sn
                if re.search(r'(?:resent|dislike|do(?:es)? not (?:like|transplant)|difficult to transplant|hate)[^.;]{0,40}|taproot',s,re.I): f['RK']['dislikes']=sn
            if PLT.search(s) and not re.search(r'cutting|bloom|flower(?:s|ing)? in|prun|fertili|feed|water the',s,re.I):
                mo,fl=seasons(s)
                for q in mo: f.setdefault('SO',{}); f['SO'][q]=f['SO'].get(q,0)+1
            if pr and not re.search(r'\bseed(?:s|ling)\b',s,re.I):
                mo,fl=seasons(s)
                for q in mo: f['PS'][q]=f['PS'].get(q,0)+1
                for q in fl: f['PF'][q]=f['PF'].get(q,0)+1
                for c,r in PK:
                    if r.search(s): f['P'][c]=f['P'].get(c,0)+1
            if re.search(r'\d\s?(?:°|º|˚|degree|[FC]\b)',s) and not NOTT.search(s):
                ra,mi=temps(s,uk)
                for a,b,x,y in ra: f['TO'].append((a,b,s[max(0,x-50):y+30]))
                for a,x,y in mi: f['TM'].append((a,s[max(0,x-50):y+30]))
            if SOI.search(s):
                for c,r in SK:
                    if r.search(s): f['S'][c]=f['S'].get(c,0)+1
            if re.search(r'\bpots?\b|contain|planter|basket|\btub|root[- ]?bound|mount',s,re.I):
                for m in PO.finditer(s):
                    g=m.groups(); a=g[0] or g[3]; b=g[1] or g[4]; u=(g[2] or g[5] or '').lower()
                    if a: f['C'].append((float(a),float(b or a),'cm' if u.startswith('c') else 'l' if u[:1]=='l' else 'gal' if u.startswith('g') else 'in'))
                for c,r in PX:
                    if r.search(s): f['CX'][c]=f['CX'].get(c,0)+1
            if EZ.search(s) and not re.search(r'easy to (?:propagat|root|identify|spot|see|control|confuse|overwater|find|remove|kill|harvest|pull)',s,re.I): f['E'][0]+=1; f['E'][2]=f['E'][2] or sn
            if HD.search(s) and not re.search(r'control|identif|remove|diagnos|eradicat|manage',s,re.I): f['E'][1]+=1
            for m in HR.finditer(s):
                a=num(m.group(1)); b=num(m.group(2)) if m.group(2) else a
                if 0<a<=14: f['H'].append((a,b))
    for k in('W','F','FY','R','TO','TM','C','H'): f[k]=f[k][:24]
    return f
def work(a):
    d,k,u,t=a; return (d,k),dict(page(t,d in('ohp','plauk','rhs')),u=u)
def host(u):
    h=re.sub(r'^https?://','',u).split('/')[0].lower(); h=re.sub(r'^(www\d?|m|en|content)\.','',h)
    return {'gardeningknowhow.com':'gkh','almanac.com':'alm','hgic.clemson.edu':'clemson','bloomscape.com':'bloom','rhs.org.uk':'rhs','plantcaretoday.com':'pct','epicgardening.com':'epi','harvesttotable.com':'htt','gardeningsolutions.ifas.ufl.edu':'ifas','extension.umd.edu':'umd','thesill.com':'sill','ourhouseplants.com':'ohp','californiacarnivores.com':'calcarn','ucanr.edu':'uc','ipm.ucanr.edu':'uc','gardeningsg.nparks.gov.sg':'nparks','nparks.gov.sg':'nparks','ag.purdue.edu':'purdue','hort.purdue.edu':'purdue','botit.botany.wisc.edu':'wisc'}.get(h,h)
def build():
    P='facts.pkl'; F=pickle.load(open(P,'rb')) if os.path.exists(P) and '--full' not in sys.argv else {}
    J=[]
    for d in DIRS:
        p='cache/'+d
        if not os.path.isdir(p): continue
        fs=[f for f in os.listdir(p) if f.endswith('.txt')]
        if d not in MULTI and all((d,f[:-4]) in F for f in fs): continue
        T={}; c=collections.Counter()
        for f in fs:
            L=open(p+'/'+f,encoding='utf-8').read().split('\n'); T[f]=L; c.update(set(L))
        lim=10**9 if d=='fao' else max(4,len(fs)*0.06)
        for f,L in T.items():
            d2=host(L[0][4:]) if d in MULTI else d
            if (d2,f[:-4]) in F: continue
            J.append((d2,f[:-4],L[0][4:],'\n'.join(x for x in L[1:] if c[x]<=lim or len(x)>160)[:90000]))
    t=time.time()
    if J:
        with Pool(min(8,os.cpu_count() or 4)) as pool:
            for k,v in pool.imap_unordered(work,J,chunksize=24): F[k]=v
        pickle.dump(F,open(P,'wb'))
    print('pages with facts',len(F),'new',len(J),round(time.time()-t,1),'s'); return F
if __name__=='__main__': build()
