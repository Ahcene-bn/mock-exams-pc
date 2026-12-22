import re,io,collections
t=io.open('prof/NE-PAS-OUVRIR.md',encoding='utf-8').read()
sec=t.split('## 2. Répartition')[1].split('## 3.')[0]
P=['Singleton','Builder','Factory','Abstract Factory','Prototype','Adaptateur','Proxy','Composite','Décorateur','Commande','Itérateur','Observateur','État','Stratégie','Visiteur','Méthode']
seul=collections.Counter(); mix=collections.Counter(); ok=True
for l in re.findall(r'^\| \d .*',sec,re.M):
    c=[x.strip() for x in l.strip('|').split('|')]; allp=[p.strip() for x in c[1:] for p in x.split('+')]
    if len(set(allp))!=len(allp): ok=False; print('doublon examen',c[0])
    for x in c[1:3]: seul[x]+=1
    for x in c[3:]: mix.update(p.strip() for p in x.split('+'))
print('inconnus:',len([p for p in list(seul)+list(mix) if p not in P]))
print('chaque patron seul une fois:',all(seul[p]==1 for p in P),'| chaque patron en melange:',all(mix[p]>=1 for p in P),'| sans doublon:',ok)
