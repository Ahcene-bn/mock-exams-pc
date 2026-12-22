# Examen blanc 01 — Le domaine skiable de Chamrousse

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

Vous rejoignez l'équipe informatique d'un domaine skiable. Une station météo installée au sommet produit un relevé (vent, neige fraîche) toutes les quelques minutes. Ce relevé intéresse plusieurs équipements :

- l'**écran des caisses**, qui affiche tous les relevés ;
- la **passerelle SMS**, qui prévient les pisteurs quand le risque est fort ;
- la **sirène**, qui sonne tant que le risque est fort.

La première version a été écrite en une après-midi : la classe `StationMeteo` appelle elle-même chaque équipement. Depuis, les ennuis s'accumulent.

> **Extrait du compte rendu de la réunion d'exploitation**
>
> — *Responsable caisses* : « L'écran de la caisse sud est éteint le mardi. Il faut redémarrer tout le logiciel pour le retirer. »
>
> — *Chef des pisteurs* : « Samedi, l'opérateur SMS était en panne. La sirène n'a pas sonné non plus ! »
>
> — *Directrice* : « L'office du tourisme veut recevoir les relevés sur son site. Puis ce sera l'application mobile, puis les remontées mécaniques. »
>
> — *Développeuse* : « À chaque demande, je modifie `StationMeteo`, et je dois re-tester toute la station. »

## 2. Règles de gestion

| N° | Règle |
|----|-------|
| R1 | Un équipement peut être mis en service ou retiré pendant que le logiciel tourne. |
| R2 | Un équipement mis en service ne reçoit que les relevés suivants. Le mettre en service deux fois n'a pas d'effet supplémentaire. |
| R3 | Si un relevé est identique au précédent, aucun équipement n'est sollicité. |
| R4 | La panne d'un équipement ne doit jamais empêcher les autres de recevoir le relevé. |
| R5 | L'écran affiche chaque relevé. La passerelle envoie `Risque FORT : fermeture des pistes` à chaque relevé de risque `FORT`. |
| R6 | La sirène se déclenche au passage en risque `FORT` et s'arrête quand le risque n'est plus `FORT`. Elle n'est pas redéclenchée si elle sonne déjà. |
| R7 | Les équipements sont servis dans leur ordre de mise en service. |

**Contraintes techniques**

- `EcranCaisse`, `PasserelleSms` et `Sirene` sont fournies par des prestataires : **interdiction de les modifier**.
- `StationMeteo` peut être réécrite. À la fin, elle ne doit plus connaître aucun type d'équipement concret.
- L'ajout du site de l'office du tourisme ne doit pas modifier `StationMeteo`.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.ski`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `meteo` | relevés, lecture du fichier `samedi.csv`, `StationMeteo` **à refaire** |
| `materiel` | matériel des prestataires, non modifiable |
| `exploitation` | `Regie` (interface à conserver) et `RegieProvisoire` **à refaire** |
| `journal` | trace de ce que fait le matériel |
| `configuration` | `creerRegie`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Quels défauts de conception présente le code actuel ? Reliez chacun à une phrase de la réunion. **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**, pas seulement par sa structure. **(1,5 pt)**
3. Citez un autre patron qui pourrait sembler convenir et expliquez pourquoi vous l'écartez. **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** de votre solution, équipements des prestataires compris. Indiquez le rôle de chaque classe dans le patron. **(4,5 pts)**
5. **Diagramme de séquence** : l'écran, la passerelle SMS et la sirène sont en service ; un relevé de risque `FORT` arrive alors que la passerelle SMS est en panne. **(3,5 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution. L'ancien code doit disparaître, `creerRegie` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer.

### Partie D — Évolution (2 pts)

7. Un équipement peut demander son propre retrait **pendant** qu'il traite un relevé. Quel problème technique cela peut-il causer, et comment votre code s'en protège-t-il ? **(1 pt)**
8. Faut-il transmettre le relevé à l'équipement, ou laisser l'équipement venir le lire dans la station ? Comparez les deux choix. **(1 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
