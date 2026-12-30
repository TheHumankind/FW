"""robotsfull.py host: prints the robots.txt groups that concern us, in full"""
import sys,urllib.request
UA="Mozilla/5.0 (compatible; plant-care-research/1.0)"
for h in sys.argv[1:]:
    t=urllib.request.urlopen(urllib.request.Request(f'https://{h}/robots.txt',headers={'User-Agent':UA}),timeout=20).read().decode('utf8','replace')
    print('=====',h); print(t[:6000])
