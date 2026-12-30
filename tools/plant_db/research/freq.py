"""explicit watering intervals found in the corpus: page -> sentence fragments"""
import json,re,sys
C=json.load(open('corpus.json',encoding='utf-8'))
N=r'(?:\d+|one|two|three|four|five|six|seven|ten|other|few|couple(?: of)?)'
RX=re.compile(r'(?:every '+N+r'(?:\s?(?:-|–|to|or)\s?'+N+r')? (?:days?|weeks?|months?)|every (?:other )?(?:day|week|month)|(?:once|twice|one|two|three times)(?: or (?:twice|two|three))?(?: times)? (?:a|per|each|every) (?:day|week|month)|once every '+N+r'[^.]{0,18}(?:days|weeks|months)|weekly|biweekly|daily|monthly|'+N+r'(?:\s?(?:-|–|to|or)\s?'+N+r')? times (?:a|per) (?:week|month|day))',re.I)
out={}
for d,k,u,t in C:
    r=[]
    for l in t.split('\n'):
        if len(l)<20: continue
        for s in re.split(r'(?<=[.!?])\s+(?=[A-Z0-9])',l):
            if re.search(r'\bwater(?:ed|ing|s)?\b|irrigat|soak|mist\b|rinse',s,re.I) and RX.search(s) and not re.search(r'fertiliz|feed',s,re.I): r.append(re.sub(r'\s+',' ',s)[:260])
    if r: out[d+'/'+k]=r[:5]
json.dump(out,open('freq.json','w',encoding='utf-8'),ensure_ascii=False)
print(len(out)); 
import collections
print(collections.Counter(k.split('/')[0] for k in out))
for k,v in out.items():
    if k.startswith('ncsu/'): print(k[5:],'::',v[0][:150])
