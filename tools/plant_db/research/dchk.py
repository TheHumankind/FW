"""checks the description files: every id known, no duplicates, two languages, length, and which groups are still missing"""
import sys,glob,re; sys.path.insert(0,'code'); import verify as v
D={}; bad=[]
for f in sorted(glob.glob(v.ROOT+'descriptions/*.txt')):
    for l in open(f,encoding='utf8'):
        if l.startswith('#') or not l.strip(): continue
        p=[x.strip() for x in l.rstrip('\n').split(' | ')]
        if len(p)!=3: bad.append(('parts',l[:60])); continue
        if p[0] in D: bad.append(('dup',p[0]))
        D[p[0]]=p[1:]
        if len(p[1].split())>48 or len(p[2].split())>48: bad.append(('long',p[0],len(p[1].split()),len(p[2].split())))
        if re.search(r'[А-Яа-я]',p[1]) or len(re.findall(r'[A-Za-z]{4,}',p[2]))>7: bad.append(('lang',p[0]))
        if '—' in l: bad.append(('dash',p[0]))
ids=[i for g in v.G.values() for i in g]
print('have',len(D),'of',len(ids),'unknown',[i for i in D if i not in ids],'problems',bad[:20])
miss={g:[i for i in x if i not in D] for g,x in v.G.items()}; print('partly missing',{g:m for g,m in miss.items() if m and len(m)<len(v.G[g])}); print('groups left',sum(1 for g,m in miss.items() if len(m)==len(v.G[g])))
