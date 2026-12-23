# Examen blanc 04

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Les connexions à la base de données | `situation-1/` | 22 min | 4 |
| 2 | Le portefeuille de contrats d'assurance | `situation-2/` | 26 min | 4 |
| 3 | L'atelier de réparation | `situation-3/` | 33 min | 6 |
| 4 | Le catalogue de formations | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Les connexions à la base de données

**Contexte.** Un logiciel de gestion a payé une licence pour **trois** connexions en même temps à sa base de données. Chaque écran, chaque service, chaque tâche de nuit demande une connexion quand il en a besoin, puis la rend. Aujourd'hui, `obtenirConnexions()` crée un nouveau gestionnaire à chaque appel.

**Ce que dit l'équipe**

> — *Éditeur de la base* : « Vous avez ouvert douze connexions hier. Votre licence en autorise trois pour tout le logiciel. »
>
> — *Développeuse* : « Chaque écran a son gestionnaire, et chacun croit qu'il a trois connexions pour lui. »
>
> — *Administrateur* : « Ouvrir la session du serveur prend deux secondes. Qu'on l'ouvre une fois, et seulement si quelqu'un en a besoin. »
>
> — *Développeur* : « Au démarrage, plusieurs tâches partent exactement en même temps. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | Tout le logiciel partage les mêmes trois connexions, numérotées de 1 à 3. |
| R2 | `prendre()` rend le plus petit numéro libre, ou lève `PlusDeConnexion`. |
| R3 | `rendre(numero)` libère une connexion. Rendre une connexion qui n'est pas prise lève `IllegalArgumentException`. |
| R4 | `ouvrirSession()` est appelée une seule fois, à la première demande, même si plusieurs tâches demandent en même temps. |

**Contraintes.** Personne d'autre ne doit pouvoir créer un second gestionnaire, même par erreur.

**Projet** `situation-1`, paquet `connexion`. Non modifiables : `connexion/serveur/Serveur.kt`, `connexion/gestion/Connexions.kt`.

**Scénario du diagramme de séquence.** Un écran demande une connexion alors que rien n'existe encore ; puis une tâche de nuit en demande une autre.

**Questions de justification (b)**

1. Kotlin permet plusieurs écritures pour garantir R1 et R4. Citez-en deux, dites laquelle vous choisissez et en quoi elle est meilleure.
2. L'an prochain, l'entreprise aura deux bases, une en France et une en Suisse, avec trois connexions chacune. Votre choix tient-il encore ? Que changeriez-vous ?

---

# Situation 2 — Le portefeuille de contrats d'assurance

**Contexte.** Vercors Assurances gère trois sortes de contrats : auto, habitation, voyage. Elle fait des calculs sur tout le portefeuille : primes, provisions, courriers. `PortefeuilleHistorique` teste le type de chaque contrat dans chaque calcul.

**Ce que dit l'équipe**

> — *Actuaire* : « La provision des contrats voyage vaut zéro depuis six mois. Personne n'a vu l'oubli. »
>
> — *Direction* : « Trois sortes de contrats depuis 1987. Cela ne changera pas. »
>
> — *Développeuse* : « Mais chaque trimestre, la loi demande un calcul de plus sur ces contrats. »
>
> — *Équipe Contrats* : « Nos classes servent à dix applications. Vous pouvez y ajouter une chose, une fois. Ensuite, plus rien. »

**Règles.** Montants en euros.

| | Auto | Habitation | Voyage |
|---|---|---|---|
| Prime | 4 % de la valeur, + 200 si jeune conducteur | 3 par m², doublé en zone inondable | 5 par jour, 8 hors d'Europe |
| Provision | 10 % de la valeur | 50 par m² | 100 |
| Courrier | `AB-123 : contrôle technique à envoyer` | `12 rue Haute : attestation jointe` | `Japon : carte d'assistance jointe` |

`primes()` et `provisions()` rendent le total du portefeuille, `courriers()` une ligne par contrat, dans l'ordre.

**Contraintes.** Aucun test de type. Ajouter un calcul ne modifie aucune classe de contrat. Oublier une sorte de contrat dans un calcul doit être une erreur de compilation.

**Projet** `situation-2`, paquet `assurance`. Non modifiable : `assurance/bureau/Portefeuille.kt`. Le portefeuille de démonstration est dans `Donnees.kt`.

**Scénario du diagramme de séquence.** Calcul de `primes()` sur un portefeuille qui contient un contrat auto et un contrat voyage.

**Questions de justification (b)**

1. Un collègue propose d'écrire `prime()`, `provision()` et `courrier()` dans chaque classe de contrat. En quoi votre solution est-elle meilleure ici ? Dans quel contexte aurait-il raison ?
2. Un autre écrit trois fonctions `calculer(a: Auto)`, `calculer(h: Habitation)`, `calculer(v: Voyage)`, puis appelle `calculer(contrat)` dans une boucle sur une `List<Contrat>`. Cela marche-t-il ? Pourquoi ?

---

# Situation 3 — L'atelier de réparation

**Contexte.** Un atelier répare des téléphones. Un appareil passe par plusieurs étapes, et les actions permises dépendent de l'étape. À chaque passage, plusieurs services sont mis au courant : SMS au client, facturation, tableau de l'atelier. Tout est mélangé dans `ReparationHistorique`.

**Ce que dit l'équipe**

> — *Réparateur* : « J'ai pu terminer une réparation que le client n'avait pas acceptée. Le logiciel aurait dû dire non. »
>
> — *Cliente* : « J'ai reçu “Appareil prêt” alors que l'action avait échoué. »
>
> — *Gérante* : « En janvier, le programme de fidélité voudra aussi suivre les réparations. Et l'étape “en attente de pièce” arrive au printemps. »
>
> — *Développeur* : « Chaque méthode commence par trois `if` sur l'étape et finit par trois appels aux services. »

**Règles**

| Action | DEPOSE | DEVIS | EN REPARATION | PRET |
|---|---|---|---|---|
| `diagnostiquer(prix)` | → DEVIS | interdit | interdit | interdit |
| `accepter()` | interdit | → EN REPARATION | interdit | interdit |
| `refuser()` | interdit | → PRET, le prix devient 20 | interdit | interdit |
| `terminer()` | interdit | interdit | → PRET | interdit |

| N° | Règle |
|----|-------|
| R1 | Une action interdite lève `ActionInterdite`. L'étape ne change pas et **aucun** service n'est mis au courant. |
| R2 | SMS : `Devis : 80 euros` à l'étape DEVIS, `Appareil prêt, à payer : 80 euros` à l'étape PRET. |
| R3 | Facturation : le prix, à l'étape PRET seulement. |
| R4 | Tableau : le nom de chaque nouvelle étape. |

**Contraintes.** Ajouter un service ne modifie ni la réparation ni les étapes. Ajouter une étape ne modifie pas les services.

**Projet** `situation-3`, paquet `atelier`. Non modifiables : `atelier/suivi/Reparation.kt`, `atelier/services/Services.kt`.

**Scénario du diagramme de séquence.** Appareil déposé : on appelle `terminer()` (interdit), puis `diagnostiquer(80)`.

**Questions de justification (b)**

1. Qui met les services au courant : chaque étape, ou la réparation au moment où l'étape change ? Que choisissez-vous, et en quoi est-ce mieux ?
2. Pour les actions interdites, on peut écrire le refus une seule fois comme comportement par défaut, ou obliger chaque étape à écrire ses quatre actions. Défendez votre choix.

---

# Situation 4 — Le catalogue de formations

**Contexte.** Une école vend des formations venues de deux fournisseurs. Sa page web affiche des objets `Cours` : un titre, un nombre d'heures, un prix en centimes d'euro. `CoursHistorique` reçoit un objet de n'importe quel type et trois booléens.

**Ce que dit l'équipe**

> — *Développeur* : « OpenLearn compte en minutes et en centimes de dollar, Campus en jours et en euros par jour. Ce sont leurs classes, livrées dans leurs bibliothèques : on ne peut pas les changer. »
>
> — *Page web* : « Moi, je ne veux voir que des `Cours`. »
>
> — *Commerciale* : « Certificat, tutorat, tarif étudiant : tout doit pouvoir s'ajouter à n'importe quel cours, dans l'ordre où on le vend, et même s'ajouter à un cours qui a déjà une option. »
>
> — *Commerciale encore* : « On en invente une nouvelle à chaque rentrée. »

**Règles**

| Fournisseur | Titre | Heures | Prix en centimes d'euro |
|---|---|---|---|
| OpenLearn | `name` | minutes converties en heures, arrondies au-dessus | centimes de dollar × 90 / 100 |
| Campus | `libelle` | 7 par jour | euros par jour × jours × 100 |

| Option | Titre | Prix |
|---|---|---|
| Certificat | ajoute ` + certificat` | + 4900 |
| Tutorat | ajoute ` + tutorat` | + 500 par heure de cours |
| Tarif étudiant | ajoute ` (étudiant)` | − 20 % sur tout ce qui a été ajouté avant |

Le catalogue à rendre est décrit dans `Configuration.kt`.

**Contraintes.** Aucun test de type. Ajouter une option ou un fournisseur = une nouvelle classe, sans toucher aux autres.

**Projet** `situation-4`, paquets `formation`, `openlearn` et `campus`. Non modifiables : `openlearn/OnlineCourse.kt`, `campus/Module.kt`, `formation/page/Page.kt`, `formation/cours/Cours.kt`.

**Scénario du diagramme de séquence.** La page demande le prix d'un cours OpenLearn avec certificat, puis tarif étudiant.

**Questions de justification (b)**

1. Dans votre solution, plusieurs classes gardent un autre objet dans un attribut et lui délèguent le travail. Ont-elles toutes le même but ? Expliquez la différence.
2. Certificat puis tarif étudiant, ou l'inverse : le prix change-t-il ? Qui garantit le bon ordre dans votre solution, et est-ce le meilleur endroit ?
