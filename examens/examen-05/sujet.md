# Examen blanc 05

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Les badges du campus | `situation-1/` | 22 min | 4 |
| 2 | Le logiciel de retouche photo | `situation-2/` | 26 min | 4 |
| 3 | La recherche d'adresses | `situation-3/` | 33 min | 6 |
| 4 | Les sauvegardes de l'entreprise | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Les badges du campus

**Contexte.** Le campus délivre des badges d'accès pour les invités, les étudiants et le personnel. On peut les demander à une borne ou au secrétariat. Chacun des deux crée lui-même les badges, avec son propre `when`.

**Ce que dit l'équipe**

> — *Étudiante en chimie* : « Mon badge fait à la borne ouvre le laboratoire. Celui de mon amie, fait au secrétariat, ne l'ouvre pas. »
>
> — *Développeur* : « Préparer un badge demande des informations différentes selon le type : la liste de la scolarité, un code du coffre… C'est recopié à chaque guichet. »
>
> — *Directeur* : « L'an prochain on ajoute les anciens étudiants, et une application mobile qui délivre aussi des badges. »
>
> — *Développeuse* : « La borne et le secrétariat devraient demander un badge par son type, et ne connaître que l'interface `Badge`. »

**Règles**

| Type | Durée | Zones | Préparation |
|---|---|---|---|
| `INVITE` | 1 jour | hall | rien |
| `ETUDIANT` | 365 jours | hall, bibliothèque, et laboratoire s'il est inscrit en chimie | demander à `Scolarite` |
| `PERSONNEL` | 1095 jours | hall, bibliothèque, bureaux | prendre un nouveau code dans `Coffre` |

| N° | Règle |
|----|-------|
| R1 | Pour la même demande, la borne et le secrétariat donnent un badge équivalent. |
| R2 | Un type inconnu lève `TypeInconnu`, sans prendre de code. |
| R3 | Chaque badge du personnel a un code différent. |

**Contraintes.** Ajouter un type ne modifie ni la borne, ni le secrétariat, ni les autres badges.

**Projet** `situation-1`, paquet `campus`. Non modifiables : `campus/badge/Badges.kt`, `campus/services/Services.kt`, `campus/guichet/Guichet.kt`.

**Scénario du diagramme de séquence.** Léa, inscrite en chimie, demande un badge `ETUDIANT` à la borne.

**Questions de justification (b)**

1. Une seule classe avec un `when` sur le type, ou une petite classe de création par type ? Que choisissez-vous, et en quoi est-ce mieux ici ?
2. Un collègue propose de mettre ces règles dans les constructeurs : `BadgeEtudiant(nom)` appellerait lui-même `Scolarite`. Que lui répondez-vous ?

---

# Situation 2 — Le logiciel de retouche photo

**Contexte.** Un logiciel applique des opérations à une photo en niveaux de gris : éclaircir, passer en négatif, retourner en miroir. L'utilisateur veut annuler et rétablir ses opérations. `EditeurHistorique` essaie de le faire avec un `when`.

**Ce que dit l'équipe**

> — *Photographe* : « J'éclaircis, j'annule… et ma photo n'est plus la même qu'avant ! »
>
> — *Photographe encore* : « Je veux annuler dix fois de suite, puis tout rétablir, et voir la liste de ce que j'ai fait. »
>
> — *Développeuse* : « Une opération, c'est un nom, un réglage, une façon de la faire et une façon de la défaire. Aujourd'hui tout cela est éparpillé. »
>
> — *Chef de produit* : « On ajoutera vingt opérations, et un bouton par opération. L'éditeur ne doit pas grossir à chaque fois. »

**Règles**

| Opération | Effet sur chaque point (0 = noir, 255 = blanc) |
|---|---|
| `ECLAIRCIR` | ajoute la valeur, sans dépasser 255 |
| `NEGATIF` | 255 − point |
| `MIROIR` | inverse l'ordre des points |

| N° | Règle |
|----|-------|
| R1 | `annuler()` remet la photo exactement comme avant la dernière opération. On peut l'appeler plusieurs fois. |
| R2 | `retablir()` refait la dernière opération annulée. |
| R3 | Une nouvelle opération efface celles qui attendaient d'être rétablies. |
| R4 | Annuler ou rétablir quand il n'y a rien à faire ne fait rien. |
| R5 | `historique()` donne les opérations actives : `[ECLAIRCIR 60, MIROIR]`. Un nom inconnu lève `IllegalArgumentException`. |

**Contraintes.** Ajouter une opération ne modifie pas l'éditeur.

**Projet** `situation-2`, paquet `photo`. Non modifiables : `photo/image/Photo.kt`, `photo/editeur/Editeur.kt`.

**Scénario du diagramme de séquence.** L'utilisateur éclaircit de 60, annule, puis rétablit.

**Questions de justification (b)**

1. Pour défaire `ECLAIRCIR 60`, un collègue enlève 60 à chaque point : « pas besoin de garder quoi que ce soit ». Que lui répondez-vous ? Votre solution est-elle meilleure pour les trois opérations ?
2. Comment gardez-vous les opérations faites et annulées : deux piles, une liste avec une position, autre chose ? Comparez deux solutions.

---

# Situation 3 — La recherche d'adresses

**Contexte.** Une application de covoiturage transforme des adresses en positions sur une carte. Les écrans utilisent l'interface `Geocodeur`. L'entreprise vient d'acheter l'accès à WorldMap, un service en ligne américain facturé à l'appel.

**Ce que dit l'équipe**

> — *Développeur* : « WorldMap répond par un tableau de deux nombres, longitude d'abord, et par `null` quand il ne trouve pas. Nos écrans attendent une `Position` ou une exception. »
>
> — *Conductrice* : « On m'a envoyée dans l'océan Indien. Latitude et longitude étaient inversées. »
>
> — *Comptable* : « Campus, gare, campus, gare… On paie cent fois la même question. »
>
> — *Cheffe de projet* : « Au-delà du nombre d'appels prévu par jour, on ne doit plus appeler du tout. Et les écrans ne doivent rien remarquer : ils demandent une position, c'est tout. »
>
> — *Développeur encore* : « L'an prochain, on passera peut-être chez un concurrent. Les règles sur les appels resteront les mêmes. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | WorldMap rend `[longitude, latitude]`. Une `Position` a la latitude d'abord. |
| R2 | Une adresse introuvable lève `AdresseInconnue`. Elle compte comme un appel et n'est pas retenue. |
| R3 | Une adresse déjà trouvée n'est pas redemandée. Majuscules et espaces autour ne comptent pas : ` Gare ` et `gare` sont la même adresse. |
| R4 | Quand le nombre d'appels du jour est atteint, une nouvelle adresse lève `QuotaAtteint` sans appeler WorldMap. Les adresses déjà trouvées répondent toujours. |

**Projet** `situation-3`, paquets `carte` et `worldmap`. Non modifiables : `worldmap/WorldMapClient.kt`, `carte/recherche/Geocodeur.kt`.

**Scénario du diagramme de séquence.** Un écran demande deux fois la gare, avec un quota d'un appel, puis demande la mairie.

**Questions de justification (b)**

1. Dans quel ordre vos objets s'appellent-ils, de l'écran jusqu'à WorldMap ? L'ordre inverse est-il possible, et serait-il moins bon ?
2. Un collègue met tout dans une seule classe : « quarante lignes, une seule responsabilité, trouver une adresse ». Qu'y gagne-t-il, qu'y perd-il le jour où l'on change de fournisseur ?

---

# Situation 4 — Les sauvegardes de l'entreprise

**Contexte.** Chaque nuit, un logiciel sauvegarde une base de données et un dossier de fichiers dans un coffre. Le contenu est compressé avant d'être déposé. `SauvegardesHistoriques.kt` contient deux fonctions presque identiques, chacune avec un `when` sur la compression.

**Ce que dit l'équipe**

> — *Auditeur* : « Ouvrir, lire, compresser, déposer, fermer : cette procédure est certifiée. Une nouvelle source de données remplit ses propres étapes, mais ne touche pas à la procédure. »
>
> — *Administratrice* : « Hier le coffre était plein. La sauvegarde a échoué et la connexion à la base est restée ouverte toute la journée. »
>
> — *Administratrice encore* : « En semaine je veux la compression rapide, le dimanche la plus forte. Je dois pouvoir changer entre deux lancements, sans recréer la sauvegarde. »
>
> — *Développeur* : « Trois sources et quatre compressions l'an prochain. Je ne veux pas douze classes. »

**Règles**

| Source | Ouvrir et fermer | Contenu lu |
|---|---|---|
| Base | `connecter()` puis `deconnecter()` | les tables, sauf celles qui commencent par `tmp_` |
| Dossier | rien à ouvrir ni à fermer | tous les fichiers |

| Compression | Effet |
|---|---|
| `AUCUNE` (par défaut) | le texte tel quel |
| `ESPACES` | `sansEspaces(texte)` |
| `REPETITIONS` | `repetitions(texte)` |

| N° | Règle |
|----|-------|
| R1 | Étapes : ouvrir, lire, assembler les noms avec `;`, compresser, déposer, fermer. `lancer()` rend le texte déposé. |
| R2 | On ferme toujours, même si le dépôt échoue. L'erreur remonte quand même à l'appelant. |
| R3 | `compression(nom)` change la compression des lancements suivants. Un nom inconnu lève `IllegalArgumentException` et garde l'ancienne. |

**Projet** `situation-4`, paquet `sauvegarde`. Non modifiables : `sauvegarde/materiel/Materiel.kt`, `sauvegarde/materiel/Algorithmes.kt`, `sauvegarde/plan/Sauvegarde.kt`.

**Scénario du diagramme de séquence.** Sauvegarde de la base avec la compression `ESPACES`, alors que le coffre est plein.

**Questions de justification (b)**

1. Deux choses varient : la source et la compression. Avez-vous utilisé la même technique pour les deux ? Pourquoi ?
2. Combien de classes votre solution demande-t-elle pour trois sources et quatre compressions ? Et si tout passait par l'héritage ? Concluez.
