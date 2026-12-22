# Examen blanc 06 — Les bornes de recharge du campus

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

L'université installe des bornes de recharge pour voitures électriques. Vous reprenez le logiciel embarqué écrit par un prestataire (`BorneHistorique`). Il repose sur une série de booléens.

> **Tickets ouverts**
>
> — **#41** « J'ai pu débrancher la voiture d'un collègue pendant sa charge. »
>
> — **#47** « La borne affichait *Hors service* et *Charge en cours* en alternance. »
>
> — **#52** « J'ai badgé sans être branché. La borne a compté ma charge sur le véhicule suivant. »
>
> — **#58** *Développeur* : « Pour corriger le #41, j'ai ajouté un `if` dans `debrancher()`. J'ai cassé le débranchement après une panne. Je ne sais plus quelles combinaisons de booléens sont possibles. »
>
> — **#60** *Services généraux* : « L'an prochain, il faudra pouvoir réserver une borne. »

## 2. Notice de fonctionnement

Une borne inutilisée affiche `Branchez votre véhicule`. On branche le véhicule, et elle affiche `Présentez votre badge`. À ce moment, on peut encore débrancher pour renoncer.

Un badge valide commence par `UGA-`. Il lance la charge et verrouille le câble. L'afficheur indique `Charge en cours : 0 Wh`, et le nombre augmente avec l'énergie fournie. Un badge non valide est refusé, sans autre conséquence.

Pour arrêter, l'utilisateur présente **le même badge** qu'au départ. Tout autre badge est refusé. L'afficheur indique alors `Terminé : 1500 Wh, débranchez`. Une fois le véhicule débranché, la borne est prête pour le suivant et son compteur repart de zéro.

Une panne peut survenir à tout moment. La borne affiche `Hors service`, libère le câble, et refuse tout sauf la réinitialisation par un technicien, qui la remet dans sa situation de départ. Signaler une panne sur une borne déjà en panne est sans effet.

| N° | Règle |
|----|-------|
| R1 | Toute action qui n'a pas de sens au moment où elle est demandée lève `ActionRefusee` et ne change rien. |
| R2 | La réinitialisation n'est possible que sur une borne en panne. |
| R3 | L'énergie n'est comptée que pendant une charge. |

**Contraintes techniques**

- Aucun booléen ni énumération pour représenter la situation de la borne.
- Pas de `when` ni de cascade de `if` sur cette situation.
- Ajouter une nouvelle situation ne doit pas obliger à relire toutes les méthodes de la borne.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.recharge`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `borne` | `Borne` (interface à conserver) et `BorneHistorique` **à refaire** |
| `compteur` | compteur électrique, non modifiable |
| `configuration` | `creerBorne`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Avec quatre booléens, combien de combinaisons sont possibles ? Combien ont un sens ? Reliez votre réponse aux tickets. **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**. **(1,5 pt)**
3. Citez un patron dont le diagramme de classes est presque identique et expliquez ce qui les distingue. **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** de votre solution, avec le rôle de chaque classe dans le patron. **(4 pts)**
5. **Diagramme de séquence** : branchement, badge valide, 1500 Wh fournis, arrêt avec le même badge. Faites apparaître les changements d'objet. **(4 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution. L'ancien code doit disparaître, `creerBorne` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer.

### Partie D — Évolution (2 pts)

7. Ajoutez la réservation (ticket #60) sur le papier : une borne inutilisée peut être réservée par un badge, et seul ce badge pourra lancer la charge. Que créez-vous, que modifiez-vous ? **(1 pt)**
8. Qui décide du passage d'une situation à la suivante dans votre solution ? Donnez un avantage et un inconvénient de ce choix. **(1 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
