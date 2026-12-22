# Examen blanc 05 — Les dossiers médicaux de la clinique des Alpes

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

La clinique des Alpes stocke ses dossiers patients chez un hébergeur de santé agréé. Une bibliothèque fournie par l'hébergeur, `DossiersDistants`, permet de les lire et d'y ajouter des notes. Une quinzaine d'écrans utilisent déjà l'interface `Dossiers`.

L'audit annuel vient de tomber.

> **Conclusions de l'audit**
>
> 1. « N'importe quel employé connecté peut ouvrir n'importe quel dossier. »
> 2. « Aucune trace ne permet de savoir qui a consulté quoi, ni qui a **essayé** de le faire. »
> 3. « Un même dossier est téléchargé jusqu'à quarante fois en cinq minutes. Chaque appel est facturé par l'hébergeur. »
> 4. « La connexion chiffrée est ouverte au démarrage de chaque poste, même si personne ne consulte de dossier. »

> **Échanges avec l'équipe**
>
> — *Hébergeur* : « Notre bibliothèque est certifiée. Si vous la modifiez, vous perdez l'agrément. »
>
> — *Cheffe de projet* : « Il n'est pas question de reprendre les quinze écrans. »
>
> — *Direction* : « Un écran ne doit même pas pouvoir savoir que ces contrôles existent. »

## 2. Règles de gestion

| N° | Règle |
|----|-------|
| R1 | Un `MEDECIN` peut lire et écrire. Un `INFIRMIER` peut lire. Un `ADMINISTRATIF` n'a aucun accès. Un accès interdit lève `AccesRefuse`. |
| R2 | Un accès interdit ne provoque **aucun** appel à l'hébergeur, ni ouverture de connexion. |
| R3 | Un dossier lu reste valable 5 minutes. Pendant ce temps, une nouvelle lecture n'appelle pas l'hébergeur. À 5 minutes exactement, il est périmé. |
| R4 | Les droits sont vérifiés à chaque lecture, même si le dossier est déjà disponible localement. |
| R5 | Après l'ajout d'une note, la lecture suivante du dossier concerné rappelle l'hébergeur. Les autres dossiers ne sont pas touchés. |
| R6 | Toute demande est tracée **avant** d'être exécutée : `LECTURE dossier=12 par=Dr Roux : OK` ou `ECRITURE dossier=12 par=M. Petit : REFUSE`. |
| R7 | La connexion est ouverte au premier appel réellement nécessaire, une seule fois. |

**Contraintes techniques**

- `Dossiers` et `DossiersDistants` ne doivent pas être modifiées.
- L'heure est lue par la fonction `maintenant` (en millisecondes), pour que les tests maîtrisent le temps.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.clinique`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `dossiers` | `Dossiers`, l'interface utilisée par les écrans, non modifiable |
| `hebergeur` | bibliothèque certifiée, non modifiable |
| `ecrans` | deux des quinze écrans, non modifiables |
| `personnel` | employés et rôles |
| `audit` | journal de traçabilité |
| `configuration` | `creerDossiers`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Quel est le point commun entre les quatre conclusions de l'audit ? Pourquoi ne pas traiter le problème dans les écrans, ni dans la bibliothèque ? **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**. Le cours et la littérature en distinguent plusieurs variantes : lesquelles reconnaissez-vous ici ? **(1,5 pt)**
3. Citez un patron dont le diagramme de classes est presque identique et expliquez ce qui les distingue. **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** de votre solution, avec le rôle de chaque classe dans le patron. **(4 pts)**
5. **Diagramme de séquence** : un médecin lit le dossier 12, un administratif tente de le lire, puis un infirmier le lit une minute plus tard. **(4 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution. `creerDossiers` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer.

### Partie D — Évolution (2 pts)

7. Avez-vous regroupé droits, traçabilité et conservation locale dans une seule classe ? Défendez votre choix et décrivez l'autre option. **(1 pt)**
8. Vous séparez ces trois responsabilités en trois objets qui s'appellent l'un l'autre. Dans quel ordre les placer, et quelle règle serait violée si la conservation locale passait en premier ? **(1 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
