# Fichier du correcteur

> **STOP.** Ce fichier liste les patrons cachés de tous les examens à venir.
> Si tu le lis, tes simulations ne servent plus à rien. Ferme-le.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

.

## 1. Format visé

- 8 examens de 2 h, sans aucun document.
- 4 mises en situation par examen, de difficulté croissante.
- Pour **chacune** des 4 situations : patron justifié, diagramme de classes, diagramme de séquence, implémentation Kotlin et tests écrits par l'étudiant.
- Conditions : IntelliJ sans autocomplétion, aucun test fourni.
- Aucun vrai sujet trouvé : la forme des questions et le barème sont des choix personnels.

| Situation | Contenu | Temps | Points |
|-----------|---------|-------|--------|
| S1 | un patron, signaux clairs | 22 min | 4 |
| S2 | un patron, avec un faux ami plausible | 26 min | 4 |
| S3 | deux patrons | 33 min | 6 |
| S4 | deux patrons, besoin exprimé seulement en termes métier | 34 min | 6 |

Reste 5 min de relecture.

## 2. Répartition

Chaque patron à savoir apparaît **une fois seul** (S1 ou S2) et **au moins une fois en mélange** (S3 ou S4). Aucun patron n'est utilisé deux fois dans un même examen.

| Examen | S1 | S2 | S3 | S4 |
|--------|----|----|----|----|
| 1 | Adaptateur | Observateur | Décorateur + Factory | Composite + Visiteur |
| 2 | Stratégie | État | Composite + Itérateur | Abstract Factory + Singleton |
| 3 | Builder | Proxy | Méthode + Factory | Commande + Composite |
| 4 | Singleton | Visiteur | État + Observateur | Adaptateur + Décorateur |
| 5 | Factory | Commande | Adaptateur + Proxy | Méthode + Stratégie |
| 6 | Prototype | Décorateur | Builder + Composite | État + Proxy |
| 7 | Itérateur | Abstract Factory | Commande + Prototype | Décorateur + Stratégie |
| 8 | Méthode | Composite | Stratégie + Factory | Prototype + Abstract Factory |

**Mise à jour du 23 décembre 2026** : l'étudiant demande **un ou deux** patrons par situation, jamais trois. Le tableau ci-dessus fait foi ; dans la section 3, retirer le troisième patron des S4. Barème 4 / 4 / 6 / 6, temps 22 / 26 / 33 / 34 min. L'étudiant se sent faible en Abstract Factory et moyen sur les structurels. Chaque corrigé doit avoir un tableau « mots-clés de l'énoncé ».

## 3. Idées de situations

**Les 8 examens sont écrits** : les énoncés et `réponse.md` font foi, cette section n'est gardée que pour mémoire.

### Examen 1

- **S1 Adaptateur — Terminal de paiement.** La billetterie d'un cinéma attend `encaisser(montantEuros)`. Le nouveau terminal parle en centimes et renvoie des codes numériques. Bibliothèque fermée. *Faux ami : Façade.*
- **S2 Observateur — Domaine skiable.** Reprise condensée de l'ancien examen 01. *Faux ami : Médiateur.*
- **S3 Décorateur + Factory — Location de vélos.** Un vélo de base, des options cumulables (siège enfant, assurance, antivol) qui changent prix et description ; l'accueil propose des formules toutes prêtes par leur nom. *Lien : le TP Étiquettes demande pourquoi la fabrique va bien avec le décorateur.*
- **S4 Composite + Visiteur + Itérateur — Archives départementales.** Fonds, dossiers, pièces ; traitements qui changent sans cesse (volume, communicabilité, export) ; parcours page par page sans révéler la structure.

### Examen 2

- **S1 Stratégie — Frais de livraison.** Reprise condensée de l'ancien examen 02. *Faux ami : État.*
- **S2 État — Borne de recharge.** Reprise condensée de l'ancien examen 06. *Faux ami : Stratégie.*
- **S3 Composite + Itérateur — Plan de musée.** Ailes, salles, œuvres ; durée de visite calculée à tout niveau ; audioguide qui avance œuvre par œuvre, dans deux ordres possibles.
- **S4 Abstract Factory + Builder + Singleton — Actes d'état civil.** Chaque pays impose en-tête, corps et cachet assortis ; un acte se compose par étapes avec mentions facultatives et validation finale ; le registre des numéros est unique pour toute la mairie.

### Examen 3

- **S1 Builder — Ordonnance médicale.** Constructeur à douze paramètres, la moitié à `null` ; objet immuable, contrôlé à la fin. *Prévoir la question « pourquoi pas les arguments nommés de Kotlin ? ».*
- **S2 Proxy — Dossiers médicaux.** Reprise condensée de l'ancien examen 05. *Faux ami : Décorateur.*
- **S3 Méthode + Factory — Import de relevés bancaires.** Même déroulé pour chaque banque (ouvrir, lire, contrôler, enregistrer), seules deux étapes changent ; le bon import est choisi selon le fichier.
- **S4 Commande + Composite + Observateur — Régie de théâtre.** Effets de lumière et de son mis en file, rejoués, annulés ; une « conduite » regroupe des effets et d'autres conduites ; les pupitres sont prévenus à chaque effet.

### Examen 4

- **S1 Singleton — Numéros de ticket à la préfecture.** Deux guichets distribuent le même numéro. *Demander la version sûre entre threads et le `object` de Kotlin, plus un inconvénient pour les tests.*
- **S2 Visiteur — Portefeuille d'assurances.** Reprise condensée de l'ancien examen 04. *Faux ami : Stratégie.*
- **S3 État + Observateur — Atelier de réparation.** Un appareil déposé passe par des étapes (diagnostic, devis, réparation, retrait) avec des actions interdites selon le moment ; client, atelier et comptabilité sont prévenus de chaque passage. *Piège : ne pas prévenir en cas d'action refusée.*
- **S4 Adaptateur + Composite + Décorateur — Catalogue de formations.** Cours venus de deux fournisseurs aux formats différents ; parcours qui contiennent cours et parcours ; options cumulables (certificat, tutorat) sur un cours **ou** un parcours.

### Examen 5

- **S1 Factory — Badges d'accès.** L'écran d'accueil instancie lui-même visiteur, étudiant, personnel. *Faux ami : Abstract Factory.*
- **S2 Commande — Retouche de photos.** Annuler, rétablir, rejouer une suite d'opérations. *Faux ami : Mémento, « en plus » dans le cours.*
- **S3 Adaptateur + Proxy — Géocodage d'adresses.** API externe en anglais, coordonnées inversées, payante à l'appel et limitée. *Point noté : qui enveloppe qui, et pourquoi.*
- **S4 Méthode + Stratégie + Observateur — Sauvegardes d'entreprise.** Déroulé fixe avec étapes propres au type de source ; compression choisie à l'exécution ; services prévenus de l'avancement. *Point noté : distinguer variation par héritage et par composition, une remarque du cours.*

### Examen 6

- **S1 Prototype — Modèles de contrats de travail.** Copier un modèle complexe puis le personnaliser. *Piège : copie superficielle des listes, y compris avec `copy()` d'une `data class`.*
- **S2 Décorateur — Flux de fichiers.** Chiffrer, compresser, signer, dans un ordre qui compte. *Faux ami : Proxy.*
- **S3 Builder + Composite — Questionnaires en ligne.** Sections imbriquées et questions ; construction par étapes avec contrôle final (pas de section vide).
- **S4 État + Observateur + Proxy — Enchères.** Vente ouverte, dernière minute, close ; enchérisseurs prévenus ; accès contrôlé (compte vérifié, trace) sans modifier la vente.

### Examen 7

- **S1 Itérateur — Playlist.** Parcours normal, inversé et aléatoire sans exposer la liste. *Faux ami : Visiteur. Prévoir le lien avec `Iterable` de Kotlin, en rappelant sa signature dans l'énoncé.*
- **S2 Abstract Factory — Salles d'évasion.** Reprise condensée de l'ancien examen 03. *Faux ami : Factory.*
- **S3 Commande + Prototype — Éditeur de plans de table.** Annuler une action qui a modifié plusieurs tables : la commande garde une copie des objets touchés.
- **S4 Décorateur + Stratégie + Factory — Tarifs d'une compagnie aérienne.** Calcul de base choisi selon le contrat ; suppléments cumulables ; profils créés par leur code. *Point noté : « la peau et les tripes ».*

### Examen 8

- **S1 Méthode — Recettes d'une machine à boissons.** Mêmes étapes, deux qui changent, une facultative. *Faux ami : Stratégie.*
- **S2 Composite — Devis de chantier.** Lots, sous-lots, postes ; remise à tout niveau. *Pièges : cycles, lot vide.*
- **S3 Stratégie + Factory — Parking.** Calcul du prix selon l'abonnement, choisi à partir du ticket.
- **S4 Prototype + Abstract Factory + Commande — Décors de jeu de plateau.** Univers cohérents (terrain, pions, dés) ; plateaux préparés que l'on duplique ; coups joués, annulés, rejoués.

## 4. Combinaisons confirmées par Refactoring Guru

- Composite avec Itérateur, Visiteur, Décorateur, Builder, Chaîne de responsabilité, Prototype.
- Méthode avec Factory Method (la création est une étape).
- Commande avec Prototype (copies dans l'historique) ou Mémento.
- Abstract Factory, Builder et Prototype peuvent être des Singletons.
- Factory Method avec Itérateur.

Les autres mélanges du tableau (État + Observateur, Adaptateur + Proxy, etc.) sont des choix personnels : vérifier que chaque patron y répond à un besoin réel de l'énoncé.

## 5. Confusions à travailler

| Paire | Question qui tranche |
|-------|----------------------|
| État / Stratégie | L'objet change-t-il seul, ou quelqu'un choisit-il ? |
| Décorateur / Proxy | Ajouter et combiner, ou contrôler l'accès ? |
| Adaptateur / Proxy / Décorateur | Interface différente, identique, ou enrichie ? |
| Composite / Décorateur | Plusieurs enfants dont on additionne le résultat, ou un seul enveloppé ? |
| Stratégie / Commande | Plusieurs façons de faire la même chose, ou une demande à garder ? |
| Méthode / Stratégie | Héritage et statique, ou composition et dynamique ? |
| Factory / Abstract Factory | Un produit, ou une famille assortie ? |
| Abstract Factory / Builder | Produit rendu tout de suite, ou après plusieurs étapes ? |
| Observateur / Médiateur | Sens unique et abonnements, ou échanges croisés via un centre ? |

## 6. Règles de rédaction

- Aucun nom de patron ni vocabulaire révélateur dans l'énoncé, le code, les tests, les paquets, les commits.
- L'énoncé se suffit à lui-même : rappeler toute formule ou signature nécessaire, ne jamais renvoyer au cours.
- S4 : ne pas dire combien de patrons sont attendus.
- Code à écrire : 25 à 50 lignes par situation, tests compris. Il y a 8 diagrammes à faire en 2 h : fournir tout le code qui n'apprend rien (données, matériel, affichage).
- Ne pas fournir de tests ni dire quoi tester. L'énoncé donne des règles vérifiables ; le barème note les tests (cas normal, cas limite, erreur).
- Dans `réponse.md` : un exemple de tests attendus, plus des tests de correction à copier après l'épreuve pour vérifier sa solution.
- Sans autocomplétion : préférer des noms courts et une bibliothèque standard simple.
- Diagrammes attendus avec les rôles des schémas du cours (repris de Refactoring Guru).
- Séquences : le cours en montre avec `loop` et `alt`, en demander qui les exigent.
- Corrigé : exécuter tous les tests sur le corrigé avant de publier.
- Éviter les domaines des TP : thermostat, polygones, messagerie, colis, notifications, médiathèque, formes, transaction, météo, drone.
