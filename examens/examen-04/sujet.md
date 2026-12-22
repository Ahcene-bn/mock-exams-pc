# Examen blanc 04 — Le portefeuille de Vercors Assurances

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

Vercors Assurances vend trois types de contrats : **auto**, **habitation** et **santé**. Ces trois types n'ont pas changé depuis douze ans, et la loi n'en prévoit pas d'autre. En revanche, chaque service de l'entreprise réclame sans cesse de nouveaux traitements sur ces contrats.

> **Demandes reçues ce trimestre**
>
> — *Comptabilité* : « Il nous faut la prime annuelle totale d'un portefeuille. »
>
> — *Partenaires* : « Il nous faut un export texte, avec un format propre à chaque type de contrat. »
>
> — *Conformité* : « Il nous faut la liste des anomalies. Les contrôles n'ont rien à voir d'un type de contrat à l'autre. »
>
> — *Conformité, trois jours plus tard* : « Il y aura aussi un contrôle RGPD, un calcul de réserve et des statistiques. »
>
> — *Architecte* : « Les classes de contrats sont partagées par neuf applications. J'accepte de les faire évoluer **une fois**, pas à chaque demande. Et je ne veux ni format d'export ni règle comptable dedans. »
>
> — *Développeuse* : « Dans `TraitementsHistoriques`, j'ai une cascade de `is`. J'avais oublié la santé, et rien ne me l'a signalé à la compilation. »

## 2. Règles de gestion

Tous les montants sont en **centimes** (`Int`).

| Contrat | Prime annuelle | Ligne d'export | Anomalie |
|---------|----------------|----------------|----------|
| Auto | 30000 + 2000 par cheval fiscal ; le tout majoré de 50 % si jeune conducteur | `AUTO;numero;immatriculation;chevaux` | puissance ≤ 0 : `numero : puissance invalide` |
| Habitation | 150 par m² ; 5000 de plus s'il y a une piscine | `HAB;numero;surface` | surface < 9 : `numero : surface sous le minimum légal` |
| Santé | 48000 par bénéficiaire | `SANTE;numero;nombre de bénéficiaires` | aucun bénéficiaire : `numero : aucun bénéficiaire` |

| N° | Règle |
|----|-------|
| R1 | L'export contient une ligne par contrat, dans l'ordre d'ajout, séparées par `\n`. |
| R2 | L'export santé ne contient **jamais** le nom des bénéficiaires. |
| R3 | Un portefeuille vide a une prime de 0, un export vide et aucune anomalie. |

**Contraintes techniques**

- Chaque classe de contrat peut recevoir **une seule** nouvelle méthode, qui servira à tous les traitements présents et futurs.
- Pas de `is`, pas de conversion de type, pas de `when` sur le type du contrat.
- Si un traitement oublie un type de contrat, le code ne doit **pas compiler**.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.assurance`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `contrats` | bibliothèque partagée, à faire évoluer dans la limite fixée |
| `lecture` | lecture du fichier `contrats.csv`, non modifiable |
| `traitements` | `TraitementsHistoriques` **à refaire** |
| `portefeuille` | `Portefeuille` (interface à conserver) et `PortefeuilleHistorique` **à refaire** |
| `configuration` | `creerPortefeuille`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Qu'est-ce qui est stable et qu'est-ce qui change dans ce système ? En quoi le code actuel s'y prend-il mal ? **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**. **(1,5 pt)**
3. Pourquoi ne pas mettre `prime()`, `exporter()` et `controler()` dans l'interface `Contrat` ? **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** avec les trois contrats et les trois traitements, et le rôle de chaque classe dans le patron. **(4,5 pts)**
5. **Diagramme de séquence** : calcul de la prime d'un portefeuille contenant un contrat auto puis un contrat santé. Montrez clairement comment la bonne règle est atteinte pour chaque contrat. **(3,5 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution. Vous pouvez modifier les classes de contrats dans la limite fixée ci-dessus. L'ancien code doit disparaître, `creerPortefeuille` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer.

### Partie D — Évolution (2 pts)

7. Finalement, une loi crée le contrat **cyber**. Que faut-il modifier ? Que pensez-vous alors de votre choix ? **(1 pt)**
8. Kotlin propose les `sealed interface` avec un `when` exhaustif. Répondrait-on ainsi aux contraintes de l'architecte ? Donnez un avantage et une limite. **(1 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
