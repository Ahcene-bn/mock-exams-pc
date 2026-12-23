# Examen blanc 02

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Les frais de livraison d'une boutique | `situation-1/` | 22 min | 4 |
| 2 | La borne de recharge du campus | `situation-2/` | 26 min | 4 |
| 3 | Le plan du musée | `situation-3/` | 33 min | 6 |
| 4 | Les certificats de la mairie | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Les frais de livraison d'une boutique

**Contexte.** Belledonne Market vend en ligne des produits de producteurs isérois. Le client choisit un mode de livraison, peut en changer autant de fois qu'il veut, et voit le prix se mettre à jour. Le calcul se trouve dans `PanierHistorique`.

**Ce que dit l'équipe**

> — *Marketing* : « Pour Noël, on lance la livraison en traîneau, dix jours seulement. Et on retire le point relais en août. »
>
> — *Développeur* : « Le `when` des frais et celui du comparatif se ressemblent. J'en corrige un, j'oublie l'autre. »
>
> — *Testeuse* : « Pour vérifier un tarif, je dois construire un panier complet. »
>
> — *Cliente* : « J'ai regardé le comparatif, et mon mode de livraison a changé tout seul. »

**Règles.** Montants en centimes, le poids est le poids total du panier.

| Code | Frais | Restriction |
|------|-------|-------------|
| `RELAIS` | 350 jusqu'à 5 kg inclus, 600 au-delà | aucune |
| `VELO` | 400 + 50 par km | 10 kg et 15 km maximum |
| `CAMION` | 800 + 20 par km + 10 par kg | aucune |

| N° | Règle |
|----|-------|
| R1 | Le mode par défaut est `RELAIS`. |
| R2 | Demander les frais d'un mode impossible pour ce panier lève `LivraisonImpossible`. |
| R3 | Choisir un code inconnu lève `ModeInconnu` et garde le choix précédent. |
| R4 | Le comparatif donne les frais des modes possibles, sans changer le mode choisi. |

**Contraintes.** Ajouter ou retirer un mode ne modifie pas la classe du panier. Le tarif d'un mode se teste sans panier.

**Projet** `situation-1`, paquet `boutique`. Non modifiables : `boutique/panier/Panier.kt`, `boutique/livraison/Envoi.kt`.

**Scénario du diagramme de séquence.** Le client choisit `VELO`, demande les frais, ajoute 12 kg, redemande les frais (refus), puis choisit `CAMION`.

**Questions de justification (b)**

1. En Kotlin, chaque mode pourrait être une simple fonction `(Envoi) -> Int` au lieu d'une classe. Que choisissez-vous, et en quoi est-ce mieux ici ?
2. Qui doit vérifier la restriction de poids : le panier ou le mode de livraison ? Défendez votre choix.

---

# Situation 2 — La borne de recharge du campus

**Contexte.** Une borne recharge les voitures électriques. Les actions sont toujours les mêmes (badger, brancher, signaler une panne, réparer), mais la borne ne réagit pas pareil selon le moment. `BorneHistorique` gère cela avec trois booléens et des `if` imbriqués.

**Ce que dit l'équipe**

> — *Technicien* : « J'ai réparé une borne tombée en panne pendant une charge. Au redémarrage, elle croyait que la voiture était toujours branchée. »
>
> — *Développeuse* : « Trois booléens, cela fait huit combinaisons, et la moitié n'a aucun sens. »
>
> — *Responsable* : « Bientôt une borne pourra être réservée. Je ne veux pas qu'on relise tous les `if` pour cela. »

**Règles.** Chaque case donne le message rendu et, après la flèche, ce que la borne devient.

| Action | LIBRE | IDENTIFIEE | EN CHARGE | HORS SERVICE |
|---|---|---|---|---|
| `badger(carte)` | `Branchez le câble` → IDENTIFIEE | `Déjà identifié` | même carte : `Charge terminée` → LIBRE ; autre carte : `Carte refusée` | `Borne hors service` |
| `brancher()` | `Badgez d'abord` | `Charge en cours` → EN CHARGE | `Câble déjà branché` | `Borne hors service` |
| `panne()` | → HORS SERVICE | → HORS SERVICE | → HORS SERVICE | rien |
| `reparer()` | rien | rien | rien | → LIBRE |

`affichage()` rend le titre de la colonne. Après une réparation, la borne a oublié la carte.

**Contraintes.** Aucun `if` ni `when` qui teste où en est la borne. Ajouter « réservée » ne doit pas obliger à relire toutes les autres règles.

**Projet** `situation-2`, paquet `recharge`. Non modifiable : `recharge/borne/Borne.kt`.

**Scénario du diagramme de séquence.** Borne libre : la carte A badge, le câble est branché, la carte B badge (refus), la carte A badge.

**Questions de justification (b)**

1. Qui décide du passage d'une case à l'autre dans votre solution : la borne, ou l'objet qui représente le moment présent ? Pourquoi est-ce mieux ici ?
2. Un collègue propose un `enum` avec un `when` dans chaque méthode de la borne : « quatre valeurs, quatre `when`, c'est lisible ». En quoi votre solution est-elle meilleure ? Quand la sienne suffirait-elle ?

---

# Situation 3 — Le plan du musée

**Contexte.** Un musée est fait d'ailes et de salles. Une aile contient des salles et parfois d'autres ailes ; une salle contient des œuvres. Le site affiche la durée du parcours, et l'audioguide annonce les œuvres une par une. `MuseeHistorique` mélange tout cela.

**Ce que dit l'équipe**

> — *Conservatrice* : « L'aile des dessins est à l'intérieur de l'aile Renaissance. Le logiciel ne sait pas la représenter. Pour moi, une salle ou une aile, on doit pouvoir lui demander sa durée de la même façon. »
>
> — *Accueil* : « Dès que deux personnes prennent un audioguide, elles se volent les œuvres : l'une entend la première, l'autre la deuxième. »
>
> — *Fournisseur des audioguides* : « Mon appareil veut juste l'œuvre suivante. Il n'a pas à savoir s'il y a des ailes, des listes ou des tableaux. »
>
> — *Conservatrice encore* : « On ajoutera d'autres façons de parcourir le musée : pour enfants, par siècle… »

**Règles**

| N° | Règle |
|----|-------|
| R1 | La durée d'une œuvre est donnée en minutes. Une salle ajoute 1 minute de marche, une aile 2 minutes, même vides. Le musée lui-même n'ajoute rien. |
| R2 | `audioguide("PLAN")` annonce toutes les œuvres dans l'ordre du plan. |
| R3 | `audioguide("EXPRESS")` fait de même, mais saute les œuvres de plus de 3 minutes. |
| R4 | Chaque audioguide avance seul, sans gêner les autres. `suivante()` rend `null` à la fin, autant de fois qu'on l'appelle. |
| R5 | Un autre nom de parcours lève `IllegalArgumentException`. |

**Contraintes.** Aucun test de type. Ajouter un parcours ne modifie ni les ailes, ni les salles, ni les œuvres.

**Projet** `situation-3`, paquet `musee`. Non modifiable : `musee/accueil/Musee.kt`. Le plan complet est dans le commentaire de `Donnees.kt` : reconstruisez-le avec vos classes.

**Scénario du diagramme de séquence.** Un audioguide `PLAN` demande deux fois l'œuvre suivante dans une aile qui contient une salle avec deux œuvres.

**Questions de justification (b)**

1. Un collègue propose de calculer une fois la liste de toutes les œuvres et de la donner à chaque audioguide. En quoi votre solution est-elle meilleure, et que coûte-t-elle ?
2. Où gardez-vous la position courante : dans le musée, dans l'aile, ailleurs ? Pourquoi est-ce le bon endroit ?

---

# Situation 4 — Les certificats de la mairie

**Contexte.** La mairie de Grenoble délivre des certificats de résidence aux couleurs du pays qui les demande. Un certificat a trois morceaux : un en-tête, un corps et un cachet. Plusieurs guichets travaillent en même temps. Tout est dans `GuichetHistorique`.

**Ce que dit l'équipe**

> — *Consulat d'Espagne* : « Vous nous avez envoyé un certificat avec un en-tête espagnol et un cachet français. Il n'est pas valable. »
>
> — *Développeur* : « Il y a trois `when` sur le pays. J'ai ajouté l'Espagne dans deux d'entre eux. »
>
> — *Maire* : « L'Italie et le Portugal arrivent le mois prochain. Les morceaux d'un même pays doivent toujours aller ensemble. »
>
> — *Archiviste* : « Deux certificats portent le numéro 1 ! Le registre des numéros doit être le même pour toute la mairie, quel que soit le guichet, même si on ouvre un guichet au milieu de la journée. »

**Règles**

| Pays | En-tête | Corps | Cachet |
|---|---|---|---|
| `FR` | `RÉPUBLIQUE FRANÇAISE` | `Je certifie que Léa réside ici.` | `Cachet n° 12` |
| `DE` | `BUNDESREPUBLIK DEUTSCHLAND` | `Hiermit wird bescheinigt: Léa wohnt hier.` | `Siegel Nr. 12` |
| `ES` | `REINO DE ESPAÑA` | `Certifico que Léa reside aquí.` | `Sello núm. 12` |

| N° | Règle |
|----|-------|
| R1 | Un certificat est formé des trois morceaux, un par ligne. |
| R2 | Les numéros se suivent de un en un pour toute la mairie, même si deux guichets délivrent au même instant. |
| R3 | Un pays inconnu lève `PaysInconnu` et ne consomme aucun numéro. |

**Contraintes.** Ajouter un pays ne modifie aucune classe existante, sauf `Configuration.kt`. Il doit être impossible de mélanger les morceaux de deux pays.

**Projet** `situation-4`, paquet `mairie`. Non modifiable : `mairie/guichet/Guichet.kt`.

**Scénario du diagramme de séquence.** Un guichet délivre un certificat allemand à Léa, jusqu'au texte final.

**Questions de justification (b)**

1. Pour le registre des numéros, un collègue propose de créer un seul objet dans `main` et de le passer au constructeur de chaque guichet. En quoi votre solution est-elle meilleure, en quoi est-elle moins bonne, en particulier pour les tests ?
2. Que faut-il créer ou modifier pour ajouter un pays ? Et pour ajouter un quatrième morceau, la signature ? Qu'en concluez-vous sur votre choix ?
