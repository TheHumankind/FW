"""dump all WebSearch results of the session transcript into wsdump.txt (query + text)"""
import json,sys,re
T='C:/Users/Longs/.claude/projects/C--Users-Longs-Desktop-FlowerWorld--claude-worktrees-working-branches-claude-folder-82be1f/0f9abe42-4d0e-41b5-9781-a4798554a7ec.jsonl'
out=[];n=0
for l in open(T,encoding='utf8'):
    if 'Web search results for query' not in l: continue
    try: j=json.loads(l)
    except Exception: continue
    def walk(x):
        if isinstance(x,str):
            if x.startswith('Web search results for query'): yield x
        elif isinstance(x,dict):
            for k,v in x.items():
                if k in('toolUseResult',): continue
                yield from walk(v)
        elif isinstance(x,list):
            for v in x: yield from walk(v)
    for t in walk(j.get('message',{})):
        out.append(t); n+=1
seen=set(); o=[]
for t in out:
    if t in seen: continue
    seen.add(t); o.append(t.split('\nREMINDER:')[0].strip())
open('wsdump.txt','w',encoding='utf8').write('\n\n=====\n'.join(o))
print(n,len(o))
for i,t in enumerate(o): print(i,re.search(r'query: "(.*)"',t).group(1)[:150] if re.search(r'query: "(.*)"',t) else t[:80])
