# Examen blanc 03

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

IntelliJ sans autocomplétion, StarUML pour les diagrammes. N'ouvrez pas `réponse.md` avant la fin.

| Situation | Titre | Projet | Temps conseillé | Points |
|---|---|---|---|---|
| 1 | L'assistant de réservation de séjours | `situation-1/` | 22 min | 4 |
| 2 | Les dossiers de la clinique | `situation-2/` | 26 min | 4 |
| 3 | L'import des relevés bancaires | `situation-3/` | 33 min | 6 |
| 4 | La régie du théâtre | `situation-4/` | 34 min | 6 |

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

# Situation 1 — L'assistant de réservation de séjours

**Contexte.** Sur le site d'une agence de voyages, un assistant pose des questions et le client répond dans l'ordre qu'il veut, en sautant celles qui ne l'intéressent pas. À la fin, l'assistant produit un `Sejour`. `AssistantHistorique` garde tout dans des variables puis appelle un constructeur à six paramètres.

**Ce que dit l'équipe**

> — *Développeur* : « `Sejour("Rome", 3, null, null, false, liste)`… J'ai inversé l'hôtel et le vol, le compilateur n'a rien dit. »
>
> — *Service client* : « On a vendu un petit déjeuner sans hôtel. Personne ne vérifie que le séjour est cohérent avant de l'enregistrer. »
>
> — *Développeuse* : « Et quand le client modifie ses réponses pour un deuxième séjour, le premier change aussi ! »
>
> — *Chef de projet* : « Un séjour se compose petit à petit, mais une fois terminé il ne doit plus bouger. »

**Règles**

| Question | Réponse | Obligatoire |
|---|---|---|
| `destination` | texte | oui |
| `nuits` | nombre de 1 à 30 | oui |
| `hotel`, `vol` | texte | non |
| `petitdej` | `oui` ou `non` | non, `non` par défaut |
| `activite` | texte, autant de fois qu'on veut | non |

| N° | Règle |
|----|-------|
| R1 | Les réponses arrivent dans n'importe quel ordre. Répondre deux fois remplace la réponse, sauf `activite` qui ajoute. |
| R2 | `terminer()` lève `SejourInvalide` s'il manque une réponse obligatoire, si `nuits` est hors limites, ou s'il y a un petit déjeuner sans hôtel. |
| R3 | Un séjour terminé ne change plus, même si l'assistant reçoit d'autres réponses et en termine un deuxième. |
| R4 | Une question inconnue lève `IllegalArgumentException`. |

**Contraintes.** Aucun appel de constructeur avec une suite de `null`. Le code qui lit les réponses du site ne connaît pas les règles de cohérence.

**Projet** `situation-1`, paquet `sejour`. Non modifiable : `sejour/site/Assistant.kt`. Dans `Sejour`, gardez les noms des propriétés.

**Scénario du diagramme de séquence.** Le client répond `petitdej`, `destination`, `nuits`, termine (refus), répond `hotel`, puis termine (accepté).

**Questions de justification (b)**

1. Kotlin a les arguments nommés et les valeurs par défaut : `Sejour(destination = "Rome", nuits = 3)`. En quoi votre solution est-elle meilleure **ici** ? Quand les arguments nommés suffiraient-ils ?
2. Où contrôlez-vous la cohérence : à chaque réponse, à la fin, ou dans `Sejour` ? Défendez votre choix.

---

# Situation 2 — Les dossiers de la clinique

**Contexte.** Les écrans de la clinique des Alpes lisent et écrivent les dossiers des patients dans une archive centrale, à travers l'interface `Dossiers`. L'archive est lente et facturée à chaque lecture.

**Ce que dit l'équipe**

> — *Directrice* : « Un infirmier de pédiatrie a lu un dossier de cardiologie. La loi exige un contrôle avant chaque accès, et une trace de chaque tentative. »
>
> — *Développeur* : « L'archive appartient à un prestataire, je ne peux pas la modifier. Et il y a trente écrans : hors de question de les reprendre un par un. »
>
> — *Comptable* : « Le même dossier est chargé dix fois dans la matinée. On paie dix fois. »

**Règles.** Le service d'un dossier est le début de son numéro : `CARDIO-12` appartient à `CARDIO`.

| N° | Règle |
|----|-------|
| R1 | Lire : l'agent doit être du même service que le dossier. |
| R2 | Écrire : il doit en plus être médecin. |
| R3 | Un accès interdit lève `AccesRefuse`, et l'archive n'est pas appelée. |
| R4 | Chaque tentative est notée dans le journal : `Roy LIRE CARDIO-12 OK` ou `Roy ECRIRE CARDIO-12 REFUSE`. |
| R5 | Un dossier déjà lu n'est pas relu dans l'archive, tant qu'il n'a pas été écrit. |

**Contraintes.** Ni l'archive ni les écrans ne changent. Les écrans ne savent pas que quelque chose a changé.

**Projet** `situation-2`, paquet `clinique`. Non modifiables : `clinique/dossiers/Dossiers.kt`, `clinique/dossiers/ArchiveCentrale.kt`, `clinique/ecran/Ecran.kt`.

**Scénario du diagramme de séquence.** Roy, médecin en cardiologie, lit deux fois `CARDIO-12` ; puis Blanc, infirmier en pédiatrie, tente de le lire.

**Questions de justification (b)**

1. Contrôle, trace et mémoire des dossiers lus : une seule classe ou plusieurs ? Que choisissez-vous, et en quoi est-ce mieux ?
2. Un collègue propose d'ajouter le contrôle dans la classe `Ecran`, commune à tous les écrans. En quoi votre solution est-elle meilleure ?

---

# Situation 3 — L'import des relevés bancaires

**Contexte.** Un logiciel de comptabilité importe les relevés de plusieurs banques. Chaque banque a son format, mais l'import suit toujours les mêmes étapes. Aujourd'hui, `ImportateurHistorique` contient un bloc recopié par banque.

**Ce que dit l'équipe**

> — *Commissaire aux comptes* : « Nettoyer, convertir, contrôler, enregistrer : l'ordre des étapes est imposé. Aucune banque ne doit pouvoir le changer ni sauter le contrôle. »
>
> — *Développeuse* : « Les deux blocs sont identiques à 80 %. J'ai corrigé un bug dans l'un, pas dans l'autre. »
>
> — *Comptable* : « Un relevé avec une erreur à la dernière ligne a été enregistré à moitié. »
>
> — *Chef de projet* : « Trois banques arrivent cette année. L'écran d'import ne doit connaître aucune banque : il donne un nom de fichier, et on lui trouve le bon import. »

**Règles**

| Banque | Nom du fichier | Exemple de ligne | Particularité |
|---|---|---|---|
| Crédit des Alpes | commence par `alpes_` | `2027-01-05;Loyer;-650,00` | la première ligne est un titre à ignorer |
| Banque du Nord | commence par `nord_` | <code>05/01/2027&#124;-65000&#124;Loyer</code> | montants déjà en centimes |

| N° | Règle |
|----|-------|
| R1 | Étapes : retirer les lignes vides, retirer le titre s'il y en a un, convertir chaque ligne en `Operation`, contrôler, enregistrer. |
| R2 | La date d'une `Operation` est au format `2027-01-05`, le montant en centimes. |
| R3 | Contrôle : une opération à zéro centime lève `ReleveInvalide`, et **rien** n'est enregistré. |
| R4 | L'import rend un `Bilan` : nombre d'opérations et total. |
| R5 | Un nom de fichier inconnu lève `FormatInconnu`. |

**Contraintes.** Ajouter une banque = écrire seulement ce qui lui est propre, plus une ligne dans le choix de l'import.

**Projet** `situation-3`, paquet `banque`. Non modifiables : `banque/compta/Comptabilite.kt`, `banque/importation/Importateur.kt`.

**Scénario du diagramme de séquence.** Import du fichier `alpes_janvier.csv` avec un titre et deux opérations valides.

**Questions de justification (b)**

1. On pourrait écrire une seule classe d'import et lui donner un objet « convertisseur » différent par banque. En quoi votre solution est-elle meilleure ou moins bonne ?
2. Où placez-vous le choix de la banque d'après le nom du fichier, et pourquoi pas dans l'écran d'import ?

---

# Situation 4 — La régie du théâtre

**Contexte.** Pendant un spectacle, le régisseur appuie sur « GO » pour lancer l'effet suivant : un réglage de lumière ou un son. En répétition, il appuie sur « RETOUR » pour revenir en arrière. `RegieHistorique` contient un `when` sur le numéro de l'effet.

**Ce que dit l'équipe**

> — *Régisseur* : « RETOUR met la lumière à zéro. Je veux retrouver exactement ce qu'il y avait avant, puis pouvoir relancer le même effet. »
>
> — *Metteuse en scène* : « La suite des effets se prépare la semaine d'avant et change tous les jours. »
>
> — *Régisseur encore* : « L'orage, c'est plusieurs effets d'un coup : un seul GO, un seul RETOUR. Et dans l'orage il y a l'éclair, qui est lui-même un groupe. Je veux ranger un groupe dans la liste comme n'importe quel effet. »

**Règles**

| N° | Règle |
|----|-------|
| R1 | `go()` lance l'effet suivant. À la fin de la liste, il ne fait rien. |
| R2 | `retour()` défait le dernier effet lancé et remet exactement les valeurs d'avant. S'il n'y a rien à défaire, il ne fait rien. |
| R3 | Après un `retour()`, `go()` relance l'effet défait. |
| R4 | Un groupe lance ses effets dans l'ordre et les défait dans l'ordre **inverse**. Il peut contenir d'autres groupes. |

**Contraintes.** La régie ne connaît ni la lumière, ni le son, ni les groupes. Ajouter un type d'effet (fumée) ne modifie pas la régie.

**Projet** `situation-4`, paquet `theatre`. Non modifiables : `theatre/materiel/Console.kt`, `theatre/regie/Regie.kt`. La liste des effets est dans le commentaire de `Configuration.kt`.

**Scénario du diagramme de séquence.** `go()` puis `retour()` sur un groupe qui contient une lumière et un son.

**Questions de justification (b)**

1. Pour revenir en arrière, on peut retenir l'ancienne valeur dans chaque effet, ou photographier toute la console avant chaque GO. Que choisissez-vous, et en quoi est-ce mieux ici ?
2. En Kotlin, un effet pourrait être une simple paire de fonctions `() -> Unit` : une pour lancer, une pour défaire. Qu'y gagne-t-on, qu'y perd-on ?
