"""Cherche les mots qui trahiraient une solution dans les fichiers visibles. Usage : python prof/outils/mots.py [n°...]"""
import glob,io,re,sys
R=r"(?i)adapt|observ|décor|decor|fabri|factory|composite|visit|strat[ée]g|\b[ée]tats?\b|proxy|command|it[ée]r|iterator|builder|monteur|protot|clon|singleton|abonn|souscri|subscri|notif|wrapper|envelopp|patron de|template|squelette|m[ée]mento|m[ée]diat|fa[çc]ade|mandataire|interchangeab|famille d"
for n in sys.argv[1:] or [f'{i:02}' for i in range(1,9)]:
    for f in [f'examens/examen-{n}/sujet.md',f'examens/examen-{n}/copie.md']+glob.glob(f'examens/examen-{n}/situation-*/src/main/**/*.kt',recursive=True):
        for i,l in enumerate(io.open(f,encoding='utf-8'),1):
            if 'patrons de conception (un ou deux)' in l: continue
            for m in re.finditer(R,l): print(f"{f.replace(chr(92),'/')}:{i}: …{l[max(0,m.start()-25):m.end()+15].strip()}…")
