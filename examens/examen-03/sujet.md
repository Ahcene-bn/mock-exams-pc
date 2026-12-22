# Examen blanc 03 — Les salles d'évasion de Mystère & Cie

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

Mystère & Cie exploite des salles d'évasion. Chaque salle a un **thème** et se compose toujours de trois éléments : un **décor**, une **énigme** et une **serrure**. Le logiciel prépare la salle avant l'arrivée des joueurs. Quand les joueurs donnent la bonne réponse, la serrure s'ouvre.

Le thème Pharaon est en service. Le thème Espace doit ouvrir le mois prochain, et la direction veut un nouveau thème par trimestre.

> **Courriels de la semaine**
>
> — *Gérant* : « Hier, les joueurs étaient dans un tombeau égyptien, et le coffre leur a annoncé que le sas était dépressurisé. On a dû rembourser. »
>
> — *Développeur* : « J'ai trouvé : dans `PreparateurHistorique`, le choix du thème est écrit trois fois, et l'un des trois tests est faux. »
>
> — *Conceptrice des salles* : « Mes éléments n'ont de sens qu'ensemble. Un thème, c'est un lot complet, jamais une pièce prise au hasard. »
>
> — *Gérant* : « Le reste du logiciel n'a pas à savoir dans quel thème on joue. »

## 2. Règles de gestion

| N° | Règle |
|----|-------|
| R1 | Les trois éléments d'une salle viennent toujours du même thème. La conception doit rendre un mélange difficile, et pas seulement le vérifier après coup. |
| R2 | `ambiance()` renvoie la description du décor suivie de ` — ` puis de l'énoncé de l'énigme. |
| R3 | `tenter(reponse)` renvoie le message d'ouverture de la serrure si la réponse est juste, `Mauvaise réponse` sinon. |
| R4 | Un thème inconnu lève `ThemeInconnu`. |
| R5 | Deux salles préparées sont indépendantes. |

**Éléments du thème Espace**

| Élément | Comportement |
|---------|--------------|
| Décor | `Une station orbitale silencieuse` |
| Énigme | énoncé `Quelle planète est surnommée la planète rouge ?`, réponse `mars` (majuscules et espaces autour ignorés) |
| Serrure | `Le sas se dépressurise et s'ouvre` |

**Contraintes techniques**

- Les interfaces `Decor`, `Enigme`, `Serrure` et les classes du thème Pharaon sont fournies.
- La classe qui représente une salle ne doit dépendre d'aucune classe concrète d'un thème.
- Le choix du thème ne doit apparaître qu'à **un seul** endroit.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.evasion`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `elements` | interfaces des trois éléments |
| `pharaon` | éléments du thème Pharaon |
| `salle` | `Salle` et `Organisateur` (interfaces à conserver), `PreparateurHistorique` **à refaire** |
| `partie` | déroulement d'une partie, non modifiable |
| `configuration` | `creerOrganisateur`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Expliquez l'origine de l'incident du tombeau et pourquoi il se reproduira avec ce code. **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**. **(1,5 pt)**
3. Citez un patron proche et expliquez pourquoi il ne suffit pas ici. **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** complet pour les deux thèmes, avec le rôle de chaque classe dans le patron. **(5 pts)**
5. **Diagramme de séquence** : préparation d'une salle Espace, puis une mauvaise et une bonne réponse. **(3 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution, thème Espace compris. L'ancien code doit disparaître, `creerOrganisateur` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer.

### Partie D — Évolution (2 pts)

7. Comparez le coût de ces deux évolutions dans votre conception : ajouter le thème Pirates ; ajouter une **bande-son** à toutes les salles. Laquelle est la plus chère, et pourquoi ? **(1,5 pt)**
8. Combien d'exemplaires de vos objets de création faut-il dans l'application ? Quel autre patron du cours cela évoque-t-il ? **(0,5 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
