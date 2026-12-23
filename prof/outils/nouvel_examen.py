"""Crée un examen à 4 situations à partir d'un fichier source.
Usage (racine du dépôt) : python prof/outils/nouvel_examen.py <source.txt>
Source : lignes « @@ titres » (n° puis 4 titres), « @@ sujet », « @@ réponse », « @@ <n> <paquet/Fichier.kt> » (code de départ)."""
import io,os,re,shutil,sys
src=io.open(sys.argv[1],encoding='utf-8').read()
parts=re.split(r'^@@ (.+)\n',src,flags=re.M)[1:]
S=dict(zip([p.strip() for p in parts[::2]],parts[1::2]))
num,*titres=S.pop('titres').strip().split('\n'); assert len(titres)==4
d=f'examens/examen-{num}'
if os.path.exists(d): shutil.rmtree(d)
def w(p,t):
    os.makedirs(os.path.dirname(p),exist_ok=True); io.open(p,'w',encoding='utf-8',newline='\n').write(t.strip('\n')+'\n')
PTS=[4,4,6,6]; MIN=[22,26,33,34]
tab='\n'.join(f'| {i+1} | {t} | `situation-{i+1}/` | {MIN[i]} min | {PTS[i]} |' for i,t in enumerate(titres))
w(f'{d}/sujet.md',f'''# Examen blanc {num}

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
{tab}

Gardez 5 minutes pour vous relire. Les situations sont indépendantes et de difficulté croissante.

## Travail demandé, le même pour chaque situation

| | Question | Sur 4 | Sur 6 |
|---|---|---|---|
| **a** | **Patron(s).** Nommez le ou les patrons de conception (un ou deux) qui répondent au besoin. Expliquez pourquoi en citant les mots de l'énoncé, puis dites pourquoi un patron proche convient moins bien. | 0,75 | 1 |
| **b** | **Choix techniques.** Répondez aux questions de justification de la situation, en trois ou quatre lignes chacune : votre choix, ce qu'il apporte, en quoi il est meilleur que l'autre solution, ce qu'il coûte. | 0,75 | 1,25 |
| **c** | **Diagramme de classes** de votre solution, avec le rôle de chaque classe dans le patron. | 0,75 | 1,25 |
| **d** | **Diagramme de séquence** du scénario indiqué. | 0,5 | 0,75 |
| **e** | **Implémentation** en Kotlin. Les règles sont respectées et `Main.kt` fonctionne sans changement. | 0,75 | 1 |
| **f** | **Tests.** Écrivez vos tests dans `src/test/kotlin` : cas normal, cas limite, erreur. | 0,5 | 0,75 |

Dans chaque projet, le fichier `Configuration.kt` relie les objets : gardez la signature de ses fonctions et changez leur corps. Vous pouvez créer, modifier ou supprimer tout ce qui n'est pas indiqué comme non modifiable.

**Rendu** : réponses dans `copie.md`, diagrammes dans `uml/`, code et tests dans chaque projet.

---

{S.pop('sujet').strip()}''')
pad='.\n\n'*20
w(f'{d}/réponse.md',f'''# Corrigé — Examen blanc {num}

> **STOP.** Ce fichier contient toutes les solutions.
> Ne descends pas avant d'avoir terminé tes 2 heures.

{pad}## Comment te corriger

1. Compare ton analyse et tes diagrammes avec ceux d'ici. D'autres noms de classes sont acceptés si les rôles sont les mêmes.
2. Copie chaque `CorrectionTest.kt` dans `src/test/kotlin` du projet et lance-le : il n'utilise que `Configuration.kt` et le code fourni, il marche donc avec ta solution.
3. Note-toi avec le tableau du sujet. Dans une situation à deux patrons, chaque patron vaut la moitié de la question **a**.

{S.pop('réponse').strip()}''')
w(f'{d}/copie.md',f'# Ma copie — Examen blanc {num}\n\nHeure de début :\nHeure de fin :\n\n'+'\n\n'.join(f'## Situation {i+1} — {t}\n\n**a.** Patron(s), et pourquoi :\n\nPatron proche écarté, et pourquoi :\n\n**b.** Choix techniques\n\n1.\n\n2.\n\n**c.** Diagramme de classes : `uml/`\n\n**d.** Diagramme de séquence : `uml/`\n\n**e.** Remarques sur le code :\n\n**f.** Tests écrits :' for i,t in enumerate(titres)))
w(f'{d}/uml/.gitkeep','')
pkg={}
for k,v in S.items():
    n,f=k.split(' ',1); w(f'{d}/situation-{n}/src/main/kotlin/{f}',v)
    if f.endswith('/Main.kt'): pkg[n]=f[:-8].replace('/','.')
XM='''<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.jeux</groupId>
        <artifactId>%s</artifactId>
        <version>1.0-SNAPSHOT</version>
        <relativePath>%s</relativePath>
    </parent>

    <artifactId>%s</artifactId>
%s</project>'''
w(f'{d}/pom.xml',XM%('mock-exams-pc','../../pom.xml',f'examen-{num}','    <packaging>pom</packaging>\n\n    <modules>\n'+''.join(f'        <module>situation-{i}</module>\n' for i in (1,2,3,4))+'    </modules>\n'))
for i in '1234':
    w(f'{d}/situation-{i}/pom.xml',XM%(f'examen-{num}','../pom.xml',f'examen-{num}-situation-{i}',f'''
    <build>
        <sourceDirectory>src/main/kotlin</sourceDirectory>
        <testSourceDirectory>src/test/kotlin</testSourceDirectory>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <configuration>
                    <mainClass>{pkg[i]}.MainKt</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
'''))
    w(f'{d}/situation-{i}/src/test/kotlin/.gitkeep','')
t=io.open('pom.xml',encoding='utf-8').read(); m=f'        <module>examens/examen-{num}</module>\n'
if m not in t: t=t.replace('    </modules>',m+'    </modules>'); io.open('pom.xml','w',encoding='utf-8',newline='\n').write(t)
print(d,'créé')
