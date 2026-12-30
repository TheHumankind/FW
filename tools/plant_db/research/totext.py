import sys,re,html
from html.parser import HTMLParser
class P(HTMLParser):
    BL={'p','div','li','tr','h1','h2','h3','h4','h5','dt','dd','br','table','section','ul','ol','td','th'}
    def __init__(s): super().__init__(convert_charrefs=True); s.o=[]; s.skip=0
    def handle_starttag(s,t,a):
        if t in('script','style','noscript','svg','head'): s.skip+=1
        elif t in s.BL: s.o.append('\n')
    def handle_endtag(s,t):
        if t in('script','style','noscript','svg','head'): s.skip=max(0,s.skip-1)
        elif t in s.BL: s.o.append('\n')
    def handle_data(s,d):
        if not s.skip: s.o.append(d)
def totext(h):
    p=P(); p.feed(h); t=''.join(p.o)
    return '\n'.join(x for x in (re.sub(r'[ \t\xa0\r]+',' ',l).strip() for l in t.split('\n')) if x)
if __name__=='__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    print(totext(open(sys.argv[1],encoding='utf-8',errors='replace').read()))
