# Examen blanc 08

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | La machine à boissons | `situation-1/` | 22 min | 4 |
| 2 | Le devis de chantier | `situation-2/` | 26 min | 4 |
| 3 | La sortie du parking | `situation-3/` | 33 min | 6 |
| 4 | Le jeu de plateau en ligne | `situation-4/` | 34 min | 6 |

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

# Situation 1 — La machine à boissons

**Contexte.** Une entreprise programme des machines à boissons chaudes. Chaque boisson a sa recette dans `RecettesHistoriques.kt`. Les trois classes ont été écrites par copier-coller, puis modifiées chacune de leur côté.

**Ce que dit l'équipe**

> — *Inspectrice de l'hygiène* : « Rincer, chauffer, préparer, verser, sucrer, rincer. Cet ordre est obligatoire pour toutes les boissons. Votre chocolat ne rince pas à la fin ! »
>
> — *Développeur* : « Les recettes se ressemblent à 80 %. Seuls la température et la préparation changent vraiment. »
>
> — *Client* : « J'ai payé, la machine a chauffé, puis plus d'eau. »
>
> — *Cheffe de projet* : « On ajoute le potage et la chicorée. Celui qui écrit une recette ne doit pas pouvoir se tromper dans l'ordre, ni oublier le rinçage. »

**Règles**

| Boisson | Eau | Préparation | Volume | Sucre |
|---|---|---|---|---|
| `THE` | 80 degrés | ajouter `feuilles`, attendre 180 s | 250 ml | si demandé |
| `CAFE` | 92 degrés | ajouter `café moulu`, attendre 25 s | 40 ml | si demandé |
| `CHOCOLAT` | 70 degrés | ajouter `cacao`, ajouter `lait en poudre` | 250 ml | jamais, même si demandé |

| N° | Règle |
|----|-------|
| R1 | L'ordre est toujours : rincer, chauffer, préparer, verser, sucrer s'il le faut, rincer. |
| R2 | S'il reste moins d'eau que le volume de la boisson, `ReservoirVide` est levée avant toute action. |
| R3 | La plupart des futures boissons feront 250 ml et accepteront le sucre : leur recette ne doit pas avoir à le répéter. |

**Projet** `situation-1`, paquet `boisson`. Non modifiables : `boisson/machine/Machine.kt`, `boisson/recette/Recette.kt`.

**Scénario du diagramme de séquence.** Un client demande un café sucré.

**Questions de justification (b)**

1. Un collègue garde trois classes séparées et leur fait appeler deux fonctions partagées, `avant(machine)` et `apres(machine)`. En quoi votre solution est-elle meilleure ?
2. L'an prochain, le client réglera lui-même la température et la durée sur l'écran. Votre solution convient-elle encore ? Que changeriez-vous ?

---

# Situation 2 — Le devis de chantier

**Contexte.** Une entreprise de rénovation chiffre ses chantiers. Un devis contient des postes (carrelage, peinture…) rangés dans des lots. `DevisHistorique` a été écrit quand il n'y avait que deux niveaux.

**Ce que dit l'équipe**

> — *Métreuse* : « Dans la maison il y a l'étage, dans l'étage la salle de bain, dans la salle de bain les postes. Et demain, la maison sera dans un lotissement. »
>
> — *Commercial* : « J'accorde 10 % sur la cuisine, et encore 5 % sur toute la maison. Le logiciel oublie la remise de la cuisine. »
>
> — *Développeuse* : « L'écran demande un montant et des heures. Il voudrait le faire pour un poste, un lot ou le chantier entier sans se demander ce que c'est. »
>
> — *Stagiaire* : « J'ai mis la maison dans la cuisine, par erreur. Tout s'est figé. »

**Règles.** Montants en centimes.

| N° | Règle |
|----|-------|
| R1 | Un poste coûte sa quantité multipliée par son prix. Il a un nombre d'heures de travail. |
| R2 | Un lot coûte la somme de ce qu'il contient, moins sa remise en %, arrondie au centime inférieur : `total * (100 - remise) / 100`. Les remises des lots intérieurs s'appliquent d'abord. |
| R3 | Les heures d'un lot sont la somme des heures de ce qu'il contient. Un lot vide vaut 0 centime et 0 heure. |
| R4 | `placer(nom, lot)` lève `PlacementImpossible`, sans rien changer, si `lot` est un poste ou si un lot finirait par se contenir lui-même, même à travers d'autres lots. |

**Contraintes.** Le nombre de niveaux n'est pas limité. Ajouter les locations de matériel (un prix par jour, aucune heure) ne modifie pas les lots.

**Projet** `situation-2`, paquet `devis`. Non modifiable : `devis/chiffrage/Devis.kt`.

**Scénario du diagramme de séquence.** On demande le montant de `Maison`, qui contient le poste `Peinture` et le lot `Cuisine`, qui contient le poste `Carrelage`.

**Questions de justification (b)**

1. Le montant d'un lot est-il recalculé à chaque demande, ou gardé en mémoire ? Comparez les deux choix et défendez le vôtre.
2. Un collègue garde deux listes dans chaque lot : une pour les postes, une pour les sous-lots. En quoi votre solution est-elle meilleure ? Que devient la sienne avec les locations de matériel ?

---

# Situation 3 — La sortie du parking

**Contexte.** À la sortie d'un parking, une borne lit le ticket et demande un prix. Une application mobile affiche aussi le prix actuel et le prix dans une heure. Chacune a sa propre fonction de calcul.

**Ce que dit l'équipe**

> — *Automobiliste* : « L'application m'annonçait 4 euros, la borne m'en a pris 6. »
>
> — *Gérante* : « Il y a trois façons de calculer un prix, et j'en invente une par saison. Je veux pouvoir vérifier chaque formule toute seule. »
>
> — *Développeur* : « Pour savoir quel tarif s'applique, il faut lire la première lettre du ticket et parfois consulter les cartes annuelles. La borne et l'application ne devraient pas connaître ces détails. »
>
> — *Gérante encore* : « Les soirs de match, je veux imposer un prix unique à la borne pendant qu'elle fonctionne, puis revenir à la normale. »

**Règles.** Prix en centimes. `tranches(minutes, duree)` est fournie : elle compte les tranches commencées.

| Ticket | Tarif | Prix |
|---|---|---|
| `H-…` | horaire | gratuit jusqu'à 30 minutes comprises, sinon 200 par heure commencée depuis l'arrivée |
| `C-…` | carte annuelle | gratuit jusqu'à 600 minutes comprises, puis 100 par heure commencée au-delà |
| `R-…` | résident | 50 par demi-heure commencée, 800 au maximum |

| N° | Règle |
|----|-------|
| R1 | Un ticket `C` dont la carte n'est plus valide paie le tarif horaire. |
| R2 | Un ticket vide ou d'une autre lettre lève `TicketIllisible`. |
| R3 | L'application rend deux prix : maintenant, et avec 60 minutes de plus. Ils suivent les mêmes règles que la borne. |
| R4 | Pendant un match, la borne demande 1000 à tout le monde sans lire le ticket. L'application n'est pas concernée. |

**Projet** `situation-3`, paquet `parking`. Non modifiables : `parking/sortie/Parking.kt`, `parking/ticket/Tickets.kt`.

**Scénario du diagramme de séquence.** Le ticket `C-7`, dont la carte n'est plus valide, est présenté à la borne après 90 minutes.

**Questions de justification (b)**

1. Qui décide qu'une carte périmée paie le tarif horaire : le tarif des cartes, la borne, ou un autre objet ? Défendez votre choix.
2. Pour les soirs de match, un collègue ajoute `if (match) return 1000` au début de chaque formule. En quoi votre solution est-elle meilleure ?

---

# Situation 4 — Le jeu de plateau en ligne

**Contexte.** Un éditeur de jeux met ses plateaux en ligne. Un concepteur prépare un plateau, puis des centaines de joueurs lancent chacun leur partie à partir de lui. Il existe deux univers, `MEDIEVAL` et `ESPACE`. Tout est dans `AtelierHistorique.kt`.

**Ce que dit l'équipe**

> — *Joueur* : « J'ai lancé une partie toute neuve : les pions étaient déjà au milieu, et il ne restait plus de carburant. Quelqu'un jouait sur le même plateau ! »
>
> — *Joueuse* : « Un chevalier est arrivé en renfort dans ma bataille spatiale. »
>
> — *Conceptrice* : « Préparer un plateau me prend une heure. Je le fais une fois, et chaque partie doit commencer exactement comme je l'ai laissé. »
>
> — *Développeuse* : « Le carburant est caché dans le vaisseau, et c'est très bien. Mais alors, qui peut préparer un deuxième vaisseau identique ? »
>
> — *Directeur artistique* : « L'univers des pirates est presque prêt : ses pions, ses pièges, tout va ensemble. »

**Règles**

| | MEDIEVAL | ESPACE |
|---|---|---|
| Pion | `chevalier` : avance du nombre du dé | `vaisseau` : avance du double du dé et use 1 carburant ; il en a 2 au départ et ne bouge plus à 0 |
| Piège | `marais` : recule de 2 cases, sans passer sous 0 | `trou noir` : retour à la case 0 |

| N° | Règle |
|----|-------|
| R1 | Tous les pions et pièges d'un plateau sont de son univers, y compris ceux ajoutés pendant la partie. |
| R2 | `jouer(nom, de)` fait avancer le pion, puis le piège de sa case d'arrivée agit une seule fois. |
| R3 | `lancer(nom)` rend une partie identique au plateau préparé, tel qu'il est à ce moment : cases, carburant, pièges. Ensuite, plus rien ne les relie, et les parties ne se gênent pas entre elles. |
| R4 | Un univers ou un plateau inconnu lève `Inconnu`. |
| R5 | `texte()` donne les pions puis les pièges, dans l'ordre d'ajout : `vaisseau Max en 6 (carburant 1), trou noir en 8`. |

**Contraintes.** Ajouter un univers ne modifie ni l'atelier, ni le plateau.

**Projet** `situation-4`, paquet `plateau`. Non modifiable : `plateau/jeu/Jeu.kt`.

**Scénario du diagramme de séquence.** Le plateau préparé `Orion` contient un vaisseau et un trou noir. Un joueur lance une partie, puis joue 2 avec le vaisseau.

**Questions de justification (b)**

1. Entre le plateau préparé et une partie, quels objets peuvent être partagés et lesquels ne doivent surtout pas l'être ? Pourquoi ?
2. Un collègue retient la liste des gestes de la conceptrice et les refait au début de chaque partie. En quoi votre solution est-elle meilleure, en quoi est-elle moins bonne ?
