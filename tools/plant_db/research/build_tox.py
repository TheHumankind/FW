import re,json,collections
S='pdf_tox/'
uc={}
for l in open(S+'u1t.txt',encoding='utf-8',errors='replace'):
    m=re.match(r"^\s{4,}(.+?)\s{2,}(×?\s*[A-Z][a-z\-]+(?: (?:spp\.?|sp\.|x|×|[a-z\-\.']+))*.*?)\s{2,}([1-4](?:,\s?[1-4])*)\s*$",l)
    if m: uc.setdefault(m.group(2).strip().lower(),[m.group(1),[]])[1].extend(int(x) for x in re.findall('[1-4]',m.group(3)))
uc={k:[v[0],sorted(set(v[1]))] for k,v in uc.items()}
t2={}
for l in open(S+'u2t.txt',encoding='utf-8',errors='replace'):
    if not re.match(r'^[A-Z][a-z]+ ',l): continue
    p=re.split(r'\s{2,}',l.strip())
    if len(p)>=5 and re.match(r'^[A-Z][a-z]+ (spp|[a-z\-]+)',p[0]): t2[re.sub(r'\d+$','',p[0]).lower()]=dict(name=p[1],part=p[-3],toxin=p[-2],effect=p[-1])
asp=collections.defaultdict(dict)
for an in('cats','dogs','horses'):
    st=None
    for l in open('cache/aspca/'+an+'.txt',encoding='utf-8'):
        if re.match(r'Plants Toxic to',l): st='T'
        elif re.match(r'Plants Non-Toxic to',l): st='N'
        m=re.match(r'(.+?) \((.*?)\) \| Scientific Names: (.*?) \| Family',l)
        if m and st:
            for s in re.split(r',|;| and ',m.group(3)):
                s=re.sub(r'\s+',' ',s.strip().lower())
                if s: asp[s].setdefault(an,set()).add(st); asp[s].setdefault('names',set()).add(m.group(1))
asp={k:{a:(sorted(b) if a!='names' else sorted(b)[:3]) for a,b in v.items()} for k,v in asp.items()}
po={'T':[],'N':[]}; st=None; L=open(S+'poisonorg.txt',encoding='utf-8').read().split('\n')
for a,b in zip(L,L[1:]):
    if a=='Poisonous plants': st='T'
    if a=='Non-poisonous plants': st='N'
    if st and re.match(r'^[A-Z][a-z]+( [a-z]+)?( spp\.| spp)?$',b) and len(a)<45: po[st].append((a,b.lower()))
json.dump(dict(uc=uc,uc2=t2,aspca=asp,po=po),open('tox.json','w',encoding='utf-8'),ensure_ascii=False)
print('uc classes',len(uc),'| uc8560',len(t2),'| aspca taxa',len(asp),'| poison.org',len(po['T']),len(po['N']))
print([ (k,v[1]) for k,v in list(uc.items())[:8]]); print(list(t2.items())[5:8]); print(asp.get('aloe vera'),asp.get('chlorophytum comosum'))
