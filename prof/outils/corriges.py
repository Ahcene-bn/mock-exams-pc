import re,io,os,shutil,sys
dst=sys.argv[1]
if os.path.exists(dst): shutil.rmtree(dst)
shutil.copytree('.',dst,ignore=shutil.ignore_patterns('.git','target','.idea','annales','node_modules'))
PK={'01':'ski','02':'boutique','03':'evasion','04':'assurance','05':'clinique','06':'recharge'}
for n,pk in PK.items():
    d=f'{dst}/examens/examen-{n}'; t=io.open(f'{d}/réponse.md',encoding='utf-8').read()
    k=f'kotlin/fr/uga/miage/m1/{pk}/'
    m=re.search(r'Fichiers à supprimer : (.*)',t)
    for f in re.findall(r'`([^`]+)`',m[1]) if m else []: os.remove(f'{d}/src/main/{k}{f}')
    for kind,f,body in re.findall(r'```kotlin\n// (fichier|test): (\S+)\n(.*?)```',t,re.S):
        q=f"{d}/src/{'main' if kind=='fichier' else 'test'}/{k}{f}"
        os.makedirs(os.path.dirname(q),exist_ok=True); io.open(q,'w',encoding='utf-8',newline='\n').write(body)
