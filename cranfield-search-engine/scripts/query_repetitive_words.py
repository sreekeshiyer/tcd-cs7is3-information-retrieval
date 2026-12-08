with open('data/cran/cran.qry') as f:

    text= f.read()
# text = text.replace('.I', '')
# text = text.replace('.W', '')
text = text.replace('\n', '')

from collections import defaultdict
h = defaultdict(int)
for w in text.split(): h[w] += 1

t = [(k,v) for k,v in h.items()]
t = sorted(t, reverse=True, key=lambda x: x[1])

print(list(t[5:65]))