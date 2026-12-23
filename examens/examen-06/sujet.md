# Examen blanc 06

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | Les contrats de travail | `situation-1/` | 22 min | 4 |
| 2 | L'export des fichiers | `situation-2/` | 26 min | 4 |
| 3 | L'éditeur de sondages | `situation-3/` | 33 min | 6 |
| 4 | La salle des ventes | `situation-4/` | 34 min | 6 |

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

# Situation 1 — Les contrats de travail

**Contexte.** Le service des ressources humaines a préparé des contrats types : CDI d'ingénieur, CDD de vendeur, stage. Pour embaucher, on part d'un contrat type, puis on change le salaire ou quelques clauses. `ModelesHistorique` recopie les informations une par une.

**Ce que dit l'équipe**

> — *Juriste* : « J'ai modifié une clause dans le contrat de Léa. Elle a changé dans le contrat type, et dans celui de Karim ! »
>
> — *Responsable RH* : « Le stage de Tom est ressorti en CDI. »
>
> — *Développeuse* : « Un CDD a une durée privée, un stage a une école. De l'extérieur, je ne peux pas tout recopier, et je dois connaître toutes les sortes de contrats. »
>
> — *Responsable RH encore* : « Quand un contrat est réussi, je veux l'enregistrer comme nouveau contrat type, quelle que soit sa sorte. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `nouveau(nom)` rend un contrat identique au contrat type, mais indépendant : changer son salaire, ajouter une clause ou modifier le texte d'une clause ne change rien d'autre. |
| R2 | La sorte du contrat et ses informations propres (durée, école) sont gardées. |
| R3 | Le nouveau contrat n'a pas encore de salarié : `salarie` est vide. |
| R4 | `enregistrer(nom, contrat)` ajoute un contrat type. Modifier ensuite le contrat d'origine ne le change pas. |
| R5 | Un nom inconnu lève `ModeleInconnu`. |

**Contraintes.** `Modeles` ne connaît aucune sorte de contrat. Ajouter l'alternance ne modifie aucune classe existante.

**Projet** `situation-1`, paquet `contrat`. Non modifiable : `contrat/rh/Modeles.kt`. Dans `Contrats.kt`, gardez les noms des propriétés.

**Scénario du diagramme de séquence.** On demande un nouveau `CDD-VENDEUR`, dont le contrat type a deux clauses, puis on modifie la première clause.

**Questions de justification (b)**

1. En Kotlin, une `data class` offre `copy()`. Suffit-elle ici ? Qu'apporte votre solution en plus ?
2. Qui doit savoir recopier un contrat : `Modeles` ou le contrat lui-même ? En quoi est-ce mieux ?

---

# Situation 2 — L'export des fichiers

**Contexte.** Un logiciel de paie écrit des textes sur un disque à travers l'interface `Sortie`. Selon le client, le texte doit être réduit, chiffré, signé, ou plusieurs à la fois. `SortieHistorique` reçoit trois booléens.

**Ce que dit l'équipe**

> — *Client A* : « Il me faut réduire puis chiffrer. »
>
> — *Client B* : « Moi chiffrer, puis signer, et signer encore une fois avec la deuxième clé. »
>
> — *Développeur* : « L'ordre est écrit en dur, et on ne peut pas faire deux fois la même chose. »
>
> — *Développeuse* : « Le reste du logiciel ne connaît que `Sortie`. Il ne doit pas savoir combien de traitements il y a derrière. »
>
> — *Commerciale* : « Chaque nouveau client invente un traitement. »

**Règles**

| Réglage | Effet sur le texte reçu |
|---|---|
| `REDUIRE` | `reduire(texte)` |
| `CHIFFRER` | `decaler(texte)` |
| `SIGNER` | ajoute `#` et la longueur du texte reçu : `abc` devient `abc#3` |

| N° | Règle |
|----|-------|
| R1 | `creerSortie(disque, reglages)` applique les réglages **dans l'ordre de la liste**, puis écrit sur le disque. |
| R2 | Un même réglage peut apparaître plusieurs fois. Une liste vide écrit le texte tel quel. |
| R3 | Un réglage inconnu lève `IllegalArgumentException` dès la création. |

**Contraintes.** Ajouter un traitement ne modifie ni l'écriture sur le disque, ni les autres traitements.

**Projet** `situation-2`, paquet `export`. Non modifiables : `export/sortie/Sortie.kt`, `export/sortie/Outils.kt`, `export/sortie/Disque.kt`.

**Scénario du diagramme de séquence.** Écriture de `a b` avec les réglages `REDUIRE` puis `SIGNER`.

**Questions de justification (b)**

1. Un collègue garde une liste de fonctions `(String) -> String` et les applique dans une boucle. En quoi votre solution est-elle meilleure, en quoi est-elle moins bonne ?
2. L'équipe sécurité veut interdire de chiffrer avant de réduire. Où mettez-vous cette règle, et pourquoi pas dans les traitements eux-mêmes ?

---

# Situation 3 — L'éditeur de sondages

**Contexte.** Dans un éditeur en ligne, l'utilisateur prépare un sondage pas à pas : il ouvre une section, ajoute des questions, ouvre une section à l'intérieur, la ferme… À la fin, il publie. `EditeurHistorique` écrit directement du texte.

**Ce que dit l'équipe**

> — *Utilisatrice* : « J'ai publié un sondage avec une section vide et une autre jamais fermée. Personne ne m'a prévenue. »
>
> — *Développeur* : « Je ne sais pas calculer la durée : il ne reste que du texte. Il me faudrait demander sa durée à une question, à une section ou à tout le sondage, de la même manière. »
>
> — *Statisticien* : « Un sondage publié ne doit plus jamais changer, même si l'utilisateur continue à travailler dans l'éditeur. »
>
> — *Utilisatrice encore* : « Mes sections ont des sous-sections, qui en ont aussi. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `section(titre)` ouvre une section dans la section en cours, `fin()` ferme la dernière ouverte. |
| R2 | `SondageInvalide` est levée par `fin()` si la section est vide ou si aucune n'est ouverte, et par `publier()` si une section reste ouverte ou s'il n'y a aucune question. |
| R3 | Une question obligatoire dure 2 minutes, une facultative 1 minute. `minutes()` et `questions()` portent sur tout le sondage. |
| R4 | `texte()` : une ligne par élément, `Titre :` pour une section et `- question` pour une question, décalées de deux espaces par niveau. Le premier niveau n'est pas décalé. |
| R5 | Un sondage publié ne change plus. L'éditeur peut continuer et publier un deuxième sondage plus long. |

**Projet** `situation-3`, paquet `sondage`. Non modifiable : `sondage/edition/Editeur.kt`.

**Scénario du diagramme de séquence.** Ouvrir la section `Accueil`, ajouter une question obligatoire, fermer, publier, puis demander la durée du sondage.

**Questions de justification (b)**

1. L'éditeur pourrait créer lui-même les sections et les remplir au fur et à mesure. Qu'apporte votre solution en plus ?
2. Comment garantissez-vous qu'un sondage publié ne change plus ? Que coûte ce choix ?

---

# Situation 4 — La salle des ventes

**Contexte.** Une maison d'enchères met ses ventes en ligne. Le commissaire donne des coups de marteau, et la vente ne réagit pas de la même façon selon le moment. Les écrans utilisent l'interface `Vente`. Tout est dans `VenteHistorique`.

**Ce que dit l'équipe**

> — *Commissaire* : « Après mon premier coup de marteau, c'est le dernier appel : il faut alors ajouter au moins 100 euros, et la vente repart. Au deuxième coup, c'est fini. »
>
> — *Huissier* : « Le déroulement de la vente est certifié. Je ne veux y voir aucune histoire de compte client ou de carte bancaire. »
>
> — *Service des fraudes* : « Des comptes non vérifiés ont enchéri, et quelqu'un d'autre que le commissaire a donné le coup de marteau. Il faut un contrôle avant chaque action, et une trace, sans changer les écrans. »
>
> — *Développeur* : « Un nouveau moment, la pause, est prévu. »

**Règles**

| Action | OUVERTE | DERNIER APPEL | CLOSE |
|---|---|---|---|
| `encherir(nom, montant)` | accepté si montant > prix | accepté si montant ≥ prix + 100, → OUVERTE | lève `VenteClose` |
| `sonner(nom)` | → DERNIER APPEL | → CLOSE | rien |

| N° | Règle |
|----|-------|
| R1 | Un montant trop bas lève `OffreRefusee`, rien ne change. |
| R2 | `gagnant()` rend le nom de la dernière offre acceptée, `null` s'il n'y en a pas. |
| R3 | Pour enchérir, le compte doit être vérifié et le montant ne doit pas dépasser son plafond. Seul `commissaire` peut sonner. Sinon : `AccesRefuse`. |
| R4 | Chaque tentative est notée dans le journal avant tout contrôle : `Léa ENCHERIR 500`, `Max SONNER`. |

**Projet** `situation-4`, paquet `enchere`. Non modifiables : `enchere/vente/Vente.kt`, `enchere/comptes/Comptes.kt`.

**Scénario du diagramme de séquence.** Prix à 500, dernier appel. Zoé, non vérifiée, propose 700 ; puis Léa, vérifiée, propose 600.

**Questions de justification (b)**

1. « Pas plus que son plafond » et « plus que le prix actuel » sont deux contrôles sur le montant. Les mettez-vous au même endroit ? Pourquoi ?
2. Un collègue remplace les trois moments par un compteur de coups de marteau : 0, 1 ou 2. En quoi votre solution est-elle meilleure ? Que devient la sienne quand la pause arrive ?
