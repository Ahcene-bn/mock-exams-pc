# Examen blanc 01

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Le terminal de paiement du cinéma | `situation-1/` | 22 min | 4 |
| 2 | Les remontées du domaine skiable | `situation-2/` | 26 min | 4 |
| 3 | La location de vélos | `situation-3/` | 33 min | 6 |
| 4 | Les archives départementales | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Le terminal de paiement du cinéma

**Contexte.** Le cinéma Le Mélomane vend ses places avec un logiciel maison. Le guichet appelle `encaisser(montant)` en euros et attend un reçu. Le vieux terminal tombe en panne et perd les centimes ; il est remplacé par un terminal NordPay.

**Ce que dit l'équipe**

> — *Caissière* : « Le logiciel du guichet marche bien, on n'y touche pas. »
>
> — *Développeur* : « La bibliothèque NordPay est livrée compilée, en anglais. Elle veut des centimes et une devise, et elle répond par un code numérique. Nous, on parle en euros et en exceptions. Les deux ne sont pas compatibles. »
>
> — *Directrice* : « L'an prochain on changera peut-être encore de fournisseur. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | Le montant en euros est transmis en centimes, sans perte : 19,99 € donne 1999. |
| R2 | La devise est toujours `EUR`. |
| R3 | Code 0 : on rend un `Recu` avec la dernière référence NordPay et le montant en euros. |
| R4 | Code 51 : `PaiementRefuse("Fonds insuffisants")`. Code 91 : `PaiementRefuse("Terminal injoignable")`. Autre code : `PaiementRefuse("Erreur 5")`, avec le bon numéro. |
| R5 | Un montant nul ou négatif lève `IllegalArgumentException`, sans appeler NordPay. |

**Projet** `situation-1`, paquets `cinema` et `nordpay`. Non modifiables : `nordpay/NordPay.kt`, `cinema/billetterie/Guichet.kt`, `cinema/billetterie/Paiement.kt`.

**Scénario du diagramme de séquence.** Le guichet vend deux places à 9,95 €, NordPay accepte ; puis il vend quarante places et NordPay répond 51.

**Questions de justification (b)**

1. Votre classe peut **hériter** de `NordPay` ou garder un `NordPay` **dans un attribut**. Que choisissez-vous, et en quoi est-ce mieux ici ?
2. Un collègue propose d'appeler NordPay directement dans `Guichet` : « c'est dix lignes, on gagne du temps ». Que lui répondez-vous ?

---

# Situation 2 — Les remontées du domaine skiable

**Contexte.** La régie d'une station ouvre et ferme les pistes. À chaque changement, plusieurs services doivent être prévenus : le panneau lumineux, l'application mobile, les secours. Aujourd'hui, `RegieHistorique` les appelle un par un.

**Ce que dit l'équipe**

> — *Chef de régie* : « La radio locale veut recevoir les changements, mais seulement le week-end. Il faut pouvoir la brancher le samedi et la débrancher le dimanche, sans redémarrer. »
>
> — *Développeuse* : « À chaque nouveau service, je rouvre la régie. Elle connaît tout le monde. »
>
> — *Secours* : « Mardi le panneau était en panne : la régie a planté et nous n'avons rien reçu. »
>
> — *Utilisateur de l'application* : « J'ai reçu trois fois “Casserousse ouverte” alors que rien n'avait changé. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | Une piste jamais citée est `FERMEE`. |
| R2 | Un vrai changement est annoncé à tous les services branchés. Panneau : `Casserousse : OUVERTE`. Application : titre `Casserousse`, corps `OUVERTE`. |
| R3 | Si le statut demandé est déjà le bon, personne n'est prévenu. |
| R4 | Les secours ne réagissent qu'aux fermetures : `evacuer("Casserousse")`. |
| R5 | Un service en panne n'empêche pas les autres d'être prévenus. |
| R6 | Un service peut être branché ou débranché pendant que la régie tourne. |

**Contraintes.** La régie ne connaît aucun service concret. Ajouter un service ne modifie aucune classe existante, sauf `Configuration.kt`.

**Projet** `situation-2`, paquet `ski`. Non modifiables : `ski/materiel/Materiel.kt`, `ski/regie/Regie.kt`.

**Scénario du diagramme de séquence.** Le panneau est en panne. La régie ferme « Casserousse », qui était ouverte : tous les services branchés sont parcourus. Elle demande ensuite une seconde fois la fermeture.

**Questions de justification (b)**

1. Un service prévenu peut **recevoir** la piste et le statut en paramètres, ou recevoir la régie et **aller y lire** ce qu'il veut. Que choisissez-vous, et pourquoi est-ce mieux ici ?
2. Un collègue propose de prévenir chaque service dans un thread séparé plutôt que l'un après l'autre. Qu'y gagne-t-on, qu'y perd-on ?

---

# Situation 3 — La location de vélos

**Contexte.** Métrovélo loue des vélos avec des options. L'accueil affiche une description et un prix en centimes. Aujourd'hui, `LocationHistorique` reçoit une suite de booléens et additionne avec des `if`.

**Ce que dit l'équipe**

> — *Accueil* : « Une cliente veut deux antivols. Le logiciel ne sait pas faire. »
>
> — *Marketing* : « On prépare six nouvelles options pour le printemps, à combiner librement au moment de la location. Pas question d'écrire une classe par combinaison. »
>
> — *Accueil encore* : « Moi, je tape juste le nom d'une formule. Je ne veux pas savoir quels objets il y a derrière. »
>
> — *Développeur* : « La création des formules est recopiée dans la borne, le site et l'accueil. »

**Règles**

| Vélo ou option | Description | Prix |
|---|---|---|
| Vélo de ville | `Vélo de ville` | 1200 |
| Vélo électrique | `Vélo électrique` | 2500 |
| Siège enfant | ajoute ` + siège enfant` | + 300 |
| Antivol | ajoute ` + antivol` | + 150 |
| Assurance | ajoute ` + assurance` | + 10 % du prix de **tout ce qui a été choisi avant elle** |

| Formule | Contenu, dans l'ordre |
|---|---|
| `FAMILLE` | vélo de ville, siège enfant, antivol |
| `SERENITE` | vélo électrique, antivol, assurance |
| `BALADE` | vélo de ville, antivol, antivol, assurance |

Une formule inconnue lève `FormuleInconnue`.

**Contraintes.** Ajouter une option ne modifie ni les vélos ni les autres options. Un vélo avec options s'utilise exactement comme un vélo seul. L'accueil ne nomme aucune classe concrète.

**Projet** `situation-3`, paquet `velo`. Non modifiables : `velo/location/Location.kt`, `velo/accueil/Accueil.kt`.

**Scénario du diagramme de séquence.** L'accueil demande la formule `SERENITE`, puis son prix.

**Questions de justification (b)**

1. Un collègue propose une classe par combinaison : `VeloVilleAvecSiege`, `VeloVilleAvecSiegeEtAntivol`… Combien de classes faut-il pour 2 vélos et 3 options prises au plus une fois ? Et avec votre solution ? Concluez.
2. Une autre idée : une seule classe qui garde un vélo et une **liste d'options**, et fait la somme des prix. En quoi votre solution est-elle meilleure ? Dans quel cas la liste suffirait-elle ?

---

# Situation 4 — Les archives départementales

**Contexte.** Un fonds d'archives est un dossier. Un dossier contient des lettres, des photos et d'autres dossiers, sans limite de profondeur. Les services demandent des traitements sur tout le fonds. Aujourd'hui, `ArchivisteHistorique` les écrit tous et s'arrête au deuxième niveau.

**Ce que dit l'équipe**

> — *Archiviste* : « Le procès Perrin est rangé dans un dossier, lui-même dans un dossier. Il n'apparaît nulle part. »
>
> — *Responsable* : « Lettre, photo, dossier : la liste des types est fixée par une norme nationale, elle ne bougera plus. »
>
> — *Développeuse* : « Par contre, on me demande un nouveau traitement tous les mois : comptage, liste, export, bientôt la numérisation. Chaque fois j'ajoute une fonction dans toutes les classes. »
>
> — *Responsable* : « Une dernière modification des classes d'archives, d'accord. Ensuite elles sont gelées. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `pages()` : total des pages du fonds. Une photo compte pour une page, un dossier vide pour zéro. |
| R2 | `communicables(annee)` : titres des lettres et photos qui ont au moins 75 ans cette année-là, dans l'ordre du fonds. |
| R3 | `export()` : une ligne par élément, décalée de deux espaces par niveau : `[Usine]` pour un dossier, `Contrat (12 p.)` pour une lettre, `Atelier (photo)` pour une photo. |

**Contraintes.** Un traitement de plus ne modifie aucune classe d'archives. Aucun test de type (`is`, `when` sur le type). Un dossier se traite comme un document, à toute profondeur.

**Projet** `situation-4`, paquet `archives`. Non modifiable : `archives/service/Archiviste.kt`. Le fonds de démonstration est décrit dans `Donnees.kt` : reconstruisez le même avec vos classes, la hiérarchie complète est dans le commentaire.

**Scénario du diagramme de séquence.** Calcul de `pages()` sur un dossier qui contient une lettre et un sous-dossier avec une photo.

**Questions de justification (b)**

1. Kotlin permet de déclarer une interface `sealed` et d'écrire un `when` sur le type, vérifié par le compilateur. En quoi votre solution est-elle meilleure, ou moins bonne, dans ce contexte ?
2. Supposez l'inverse : la norme ajoute un type de document chaque mois, et les traitements ne changent jamais. Gardez-vous votre solution ? Pourquoi ?
