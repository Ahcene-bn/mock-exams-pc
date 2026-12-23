# Examen blanc 07

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Le fil d'actualité | `situation-1/` | 22 min | 4 |
| 2 | Les salles d'évasion | `situation-2/` | 26 min | 4 |
| 3 | Les plans de table | `situation-3/` | 33 min | 6 |
| 4 | Le prix des billets d'avion | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Le fil d'actualité

**Contexte.** Une application affiche des messages. Le serveur les livre par pages, et chaque page demandée prend du temps et de la batterie. Les écrans, eux, affichent les messages un par un quand l'utilisateur fait défiler. `FilHistorique` charge tout au démarrage.

**Ce que dit l'équipe**

> — *Utilisateur* : « L'application met dix secondes à démarrer, alors que je lis trois messages. »
>
> — *Développeuse des écrans* : « Je veux juste le message suivant. Qu'il y ait des pages, une liste ou autre chose derrière, cela ne me regarde pas. »
>
> — *Testeur* : « Le fil et le petit widget avancent ensemble : ce que l'un a lu, l'autre ne le voit plus. »
>
> — *Chef de produit* : « On veut plusieurs façons de lire : tout, seulement l'important, et bientôt seulement les amis. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `lecture("TOUT")` donne tous les messages dans l'ordre du serveur, `lecture("IMPORTANT")` seulement ceux qui sont importants. Un autre nom lève `IllegalArgumentException`. |
| R2 | Aucune page n'est demandée avant le premier `suivant()`. La page suivante n'est demandée que si on en a besoin. |
| R3 | Le serveur rend `null` quand il n'y a plus de page. Une page peut être vide sans être la dernière. |
| R4 | À la fin, `suivant()` rend `null`, autant de fois qu'on l'appelle, sans redemander de page au serveur. |
| R5 | Deux lectures avancent sans se gêner. |

**Projet** `situation-1`, paquet `fil`. Non modifiables : `fil/serveur/Serveur.kt`, `fil/lecture/Fil.kt`.

**Scénario du diagramme de séquence.** Lecture `TOUT` : premier `suivant()`, puis un deuxième alors que la première page n'avait qu'un message.

**Questions de justification (b)**

1. Quand demander la page suivante : dès que la dernière ligne d'une page est lue, ou au moment où l'on veut le message d'après ? Comparez les deux choix.
2. Pour la lecture `IMPORTANT`, ajoutez-vous un booléen à votre classe de lecture, ou une autre classe ? En quoi est-ce mieux ?

---

# Situation 2 — Les salles d'évasion

**Contexte.** Mystère & Cie organise des jeux d'évasion à thème. Une partie a besoin d'une énigme, d'une porte et d'indices. La porte est réglée pour comprendre la réponse à l'énigme de son thème. `OrganisateurHistorique` choisit chaque élément avec un `when`.

**Ce que dit l'équipe**

> — *Joueuse* : « Dans la station spatiale, j'avais la bonne réponse, et la porte n'a pas bougé. C'était la porte des pharaons ! »
>
> — *Maître du jeu* : « Et mes indices parlaient de papyrus, dans l'espace. Tout doit venir du même thème, du début à la fin de la partie. »
>
> — *Créatrice* : « Le thème pirates arrive en juin, le thème polar en septembre. »
>
> — *Développeur* : « La partie se moque du thème : elle pose une question, essaie d'ouvrir une porte et donne des indices. »

**Règles**

| | PHARAON | STATION |
|---|---|---|
| Énigme | `Quel animal garde les pyramides ?` | `Distance Terre-Lune, en milliers de km ?` |
| Porte | s'ouvre avec `sphinx`, majuscules ou non | s'ouvre avec un nombre entre 379 et 389 |
| Indice n° 1, 2, 3 | `Papyrus 1 : corps de lion` | `Hologramme 1 : moins de 400` |

| N° | Règle |
|----|-------|
| R1 | Tous les éléments d'une partie viennent du même thème, y compris les indices demandés en cours de jeu. |
| R2 | Trois indices au maximum, numérotés à partir de 1. Ensuite : `PlusDIndice`. Le texte après le numéro est toujours le même. |
| R3 | Une réponse qui n'a pas de sens pour la porte (un mot pour le sas) ne l'ouvre pas, sans erreur. |
| R4 | Un thème inconnu lève `ThemeInconnu`. |

**Contraintes.** Ajouter un thème ne modifie ni la partie, ni l'organisateur, ni les autres thèmes.

**Projet** `situation-2`, paquet `evasion`. Non modifiable : `evasion/jeu/Jeu.kt`.

**Scénario du diagramme de séquence.** Préparation d'une partie `STATION`, demande d'un indice, puis réponse `384`.

**Questions de justification (b)**

1. Un collègue propose trois classes de création : une pour les énigmes, une pour les portes, une pour les indices, qui reçoivent chacune le nom du thème. Quel bug de la joueuse reste possible ? Pourquoi pas dans votre solution ?
2. Un autre propose une seule classe `Theme(question, solution, nomIndice)` avec des valeurs différentes. Dans quel cas suffirait-elle ? Pourquoi pas ici ?

---

# Situation 3 — Les plans de table

**Contexte.** Un traiteur prépare des plans de table pour des mariages. L'utilisateur assoit des invités, vide des tables, change d'avis. Il existe des tables rondes et une table d'honneur, qui garde toujours son président. `EditeurHistorique` essaie de tout défaire à la main.

**Ce que dit l'équipe**

> — *Traiteur* : « J'ai vidé la table 2 par erreur. “Annuler” m'a rendu une table ronde vide à la place de la table d'honneur. »
>
> — *Mariée* : « Je voudrais essayer une autre version du plan, sans perdre la première. Vous me faites un double et je m'amuse avec. »
>
> — *Développeuse* : « Dans le double, quand je déplace quelqu'un, il bouge aussi dans l'original. »
>
> — *Développeur* : « On prévoit la table des enfants et une dizaine d'actions nouvelles. Chaque action doit pouvoir s'annuler, dans l'ordre inverse, autant qu'on veut. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `asseoir(nom, table)` ajoute un invité à la fin de la table. Si elle est pleine : `TableComplete`, et il n'y a rien à annuler. |
| R2 | `vider(table)` retire tous les invités. La table d'honneur garde son président. |
| R3 | `annuler()` remet la table exactement comme avant la dernière action : même sorte, mêmes invités, même ordre. S'il n'y a rien à annuler, il ne se passe rien. |
| R4 | `variante()` rend un éditeur avec un plan identique et indépendant. Son historique est vide. |

**Contraintes.** L'éditeur ne connaît pas les sortes de tables. Ajouter une action ne modifie pas l'annulation des autres.

**Projet** `situation-3`, paquet `banquet`. Non modifiable : `banquet/edition/Editeur.kt`. Dans `Tables.kt`, `texte()` doit garder le même résultat.

**Scénario du diagramme de séquence.** L'utilisateur vide la table d'honneur, puis annule.

**Questions de justification (b)**

1. Avant de modifier une table, un collègue écrit `val avant = table`, et remet `avant` quand on annule. Que se passe-t-il, et pourquoi ?
2. Pour pouvoir annuler, faut-il mettre de côté tout le plan ou seulement la table touchée ? Comparez.

---

# Situation 4 — Le prix des billets d'avion

**Contexte.** Une compagnie calcule le prix d'un billet à partir du vol, puis ajoute les options du passager. `VolHistorique` calcule tout dans une seule fonction.

**Ce que dit l'équipe**

> — *Service des prix* : « Sur un vol déjà en vente, on passe du calcul à la distance au calcul au remplissage, puis au forfait la dernière semaine. Sans toucher aux billets. »
>
> — *Vendeuse* : « Un passager veut trois bagages et une assurance sur le tout. L'écran ne propose qu'un bagage. »
>
> — *Marketing* : « Repas, wifi, salon… les options se cumulent comme le passager veut, et il y en aura d'autres. »
>
> — *Développeur* : « La fonction de prix fait deux cents lignes, avec un `if` par option dans chaque mode de calcul. »

**Règles.** Prix en centimes. Un `Trajet` donne la distance en km et le remplissage en %.

| Mode de calcul | Prix du vol |
|---|---|
| `DISTANCE` (par défaut) | 10 par km |
| `REMPLISSAGE` | 5000 + 100 par % de remplissage |
| `FORFAIT` | 9900 |

| Option | Détail | Prix |
|---|---|---|
| `BAGAGE` | ajoute ` + bagage` | + 3000 |
| `SIEGE` | ajoute ` + siège` | + 1500 |
| `ASSURANCE` | ajoute ` + assurance` | + 5 % de tout ce qui précède dans la liste |

| N° | Règle |
|----|-------|
| R1 | `billet(options)` applique les options dans l'ordre de la liste, même répétées. `detail()` commence par `Vol`. |
| R2 | Quand le vol change de mode de calcul, le prix des billets déjà créés suit. |
| R3 | Un mode ou une option inconnus lèvent `IllegalArgumentException`. Le mode précédent est gardé. |

**Contraintes.** Ajouter un mode ne modifie aucune option, ajouter une option ne modifie aucun mode.

**Projet** `situation-4`, paquet `vol`. Non modifiable : `vol/vente/Vol.kt`.

**Scénario du diagramme de séquence.** Un billet avec un bagage et une assurance : on demande son prix, le vol passe à `FORFAIT`, on redemande le prix.

**Questions de justification (b)**

1. Un collègue propose de traiter le bagage comme un nouveau mode de calcul, `DISTANCE_AVEC_BAGAGE`. Pourquoi est-ce une mauvaise idée ? Que devient le nombre de modes ?
2. R2 dit que le prix suit le vol. Comment votre solution le permet-elle ? Que changeriez-vous pour figer le prix une fois le billet payé ?
