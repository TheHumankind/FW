import re,glob,json,collections,time
t=time.time(); U=set()
for f in glob.glob('idx/rhs/sitemap-*.xml'):
    U.update(re.findall(r'<loc>([^<]+)</loc>',open(f,encoding='utf-8',errors='replace').read()))
U=sorted(U); open('idx/rhs_all.txt','w',encoding='utf-8').write('\n'.join(U))
print(len(U),'urls',round(time.time()-t,1),'s')
G=[u for u in U if 'growing-guide' in u]; print('growing guides',len(G),G[:4])
c=collections.Counter(re.sub(r'\d+','N','/'.join(u.split('/')[3:5])) for u in U); print(c.most_common(25))
for k in('monstera-deliciosa','ficus-elastica','rosa-knock','hedera-helix'): print(k,[u for u in U if '/'+k in u][:3])
