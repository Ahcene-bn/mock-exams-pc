# Corrigé — Examen blanc 04

> **STOP.** Ce fichier contient la solution complète.
> Ne descends pas avant d'avoir terminé tes 2 heures.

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

## Patron attendu : Visiteur (Visitor)

## Partie A — Analyse (4 pts)

**1. Stable et variable (1,5 pt)**

Stable : les trois types de contrats, inchangés depuis douze ans. Variable : les traitements, avec plusieurs demandes par trimestre. Le code actuel teste le type avec des `is` : chaque traitement recopie la cascade, et un type oublié tombe dans le `return 0` sans erreur de compilation. C'est ce qui est arrivé à la santé.

**2. Patron (1,5 pt)**

Le Visiteur sépare les algorithmes des objets sur lesquels ils opèrent. Un traitement devient une classe, avec une méthode par type de contrat. Les contrats reçoivent une seule méthode, `accepter`, qui sert à tous les traitements. Indices décisifs : « j'accepte de les faire évoluer une fois » et une hiérarchie stable avec des opérations nombreuses.

**3. Pourquoi pas dans `Contrat` ? (1 pt)**

Chaque demande modifierait l'interface et les trois classes, donc les neuf applications. Les contrats mélangeraient des règles comptables, d'export et de conformité (responsabilité unique). L'architecte le refuse explicitement.

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (4,5 pts)**

```mermaid
classDiagram
    class Contrat {
        <<interface>>
        +numero : String
        +accepter(v : VisiteurContrat~R~) R
    }
    class VisiteurContrat~R~ {
        <<interface>>
        +visiterAuto(c : ContratAuto) R
        +visiterHabitation(c : ContratHabitation) R
        +visiterSante(c : ContratSante) R
    }
    class PortefeuilleContrats {
        <<structure d'objets>>
        +ajouter(c : Contrat)
        +primeTotaleCentimes() Int
        +exporter() String
        +anomalies() List~String~
    }
    Contrat <|.. ContratAuto
    Contrat <|.. ContratHabitation
    Contrat <|.. ContratSante
    VisiteurContrat <|.. CalculPrime
    VisiteurContrat <|.. ExportTexte
    VisiteurContrat <|.. ControleConformite
    PortefeuilleContrats o--> "0..*" Contrat
    PortefeuilleContrats ..> VisiteurContrat : utilise
    Contrat ..> VisiteurContrat
    VisiteurContrat ..> ContratAuto
    VisiteurContrat ..> ContratHabitation
    VisiteurContrat ..> ContratSante
```

| Critère | Points |
|---------|--------|
| Interface de visiteur avec une méthode **par type** de contrat | 1,5 |
| `accepter` dans l'interface et les trois contrats | 1 |
| Trois visiteurs concrets | 1 |
| Portefeuille qui agrège des `Contrat` | 0,5 |
| Rôles indiqués | 0,5 |

**5. Diagramme de séquence (3,5 pts)**

```mermaid
sequenceDiagram
    actor C as Comptable
    participant P as PortefeuilleContrats
    participant A as ContratAuto
    participant S as ContratSante
    participant V as CalculPrime
    C->>P: primeTotaleCentimes()
    P->>A: accepter(calculPrime)
    A->>V: visiterAuto(this)
    V-->>A: prime auto
    A-->>P: prime auto
    P->>S: accepter(calculPrime)
    S->>V: visiterSante(this)
    V-->>S: prime santé
    S-->>P: prime santé
    P-->>C: total
```

Points : appel de `accepter` sur le contrat et non sur le visiteur (1), rappel `visiterX(this)` (1,5), addition et retour (1).

C'est le **double aiguillage** (*double dispatch*) : le premier appel choisit selon le type du contrat, le second selon le type du traitement.

## Partie C — Implémentation (6 pts)

Fichiers à supprimer : `traitements/TraitementsHistoriques.kt`, `portefeuille/PortefeuilleHistorique.kt`.

```kotlin
// fichier: contrats/VisiteurContrat.kt
package fr.uga.miage.m1.assurance.contrats

/** Rôle : visiteur. Une méthode par type de contrat : un oubli ne compile pas. */
interface VisiteurContrat<R> {
    fun visiterAuto(contrat: ContratAuto): R
    fun visiterHabitation(contrat: ContratHabitation): R
    fun visiterSante(contrat: ContratSante): R
}
```

```kotlin
// fichier: contrats/Contrat.kt
package fr.uga.miage.m1.assurance.contrats

/** Rôle : élément. */
interface Contrat {
    val numero: String
    fun <R> accepter(visiteur: VisiteurContrat<R>): R
}
```

```kotlin
// fichier: contrats/ContratAuto.kt
package fr.uga.miage.m1.assurance.contrats

class ContratAuto(
    override val numero: String,
    val immatriculation: String,
    val chevauxFiscaux: Int,
    val jeuneConducteur: Boolean,
) : Contrat {
    override fun <R> accepter(visiteur: VisiteurContrat<R>): R = visiteur.visiterAuto(this)
}
```

```kotlin
// fichier: contrats/ContratHabitation.kt
package fr.uga.miage.m1.assurance.contrats

class ContratHabitation(
    override val numero: String,
    val surfaceM2: Int,
    val piscine: Boolean,
) : Contrat {
    override fun <R> accepter(visiteur: VisiteurContrat<R>): R = visiteur.visiterHabitation(this)
}
```

```kotlin
// fichier: contrats/ContratSante.kt
package fr.uga.miage.m1.assurance.contrats

class ContratSante(
    override val numero: String,
    val beneficiaires: List<String>,
) : Contrat {
    override fun <R> accepter(visiteur: VisiteurContrat<R>): R = visiteur.visiterSante(this)
}
```

```kotlin
// fichier: traitements/Traitements.kt
package fr.uga.miage.m1.assurance.traitements

import fr.uga.miage.m1.assurance.contrats.ContratAuto
import fr.uga.miage.m1.assurance.contrats.ContratHabitation
import fr.uga.miage.m1.assurance.contrats.ContratSante
import fr.uga.miage.m1.assurance.contrats.VisiteurContrat

class CalculPrime : VisiteurContrat<Int> {
    override fun visiterAuto(contrat: ContratAuto): Int {
        val base = 30000 + 2000 * contrat.chevauxFiscaux
        return if (contrat.jeuneConducteur) base * 3 / 2 else base
    }

    override fun visiterHabitation(contrat: ContratHabitation) =
        150 * contrat.surfaceM2 + if (contrat.piscine) 5000 else 0

    override fun visiterSante(contrat: ContratSante) = 48000 * contrat.beneficiaires.size
}

class ExportTexte : VisiteurContrat<String> {
    override fun visiterAuto(contrat: ContratAuto) =
        "AUTO;${contrat.numero};${contrat.immatriculation};${contrat.chevauxFiscaux}"

    override fun visiterHabitation(contrat: ContratHabitation) =
        "HAB;${contrat.numero};${contrat.surfaceM2}"

    // Le nombre seulement, jamais les noms (R2)
    override fun visiterSante(contrat: ContratSante) =
        "SANTE;${contrat.numero};${contrat.beneficiaires.size}"
}

/** Renvoie l'anomalie du contrat, ou null s'il est conforme. */
class ControleConformite : VisiteurContrat<String?> {
    override fun visiterAuto(contrat: ContratAuto) =
        "${contrat.numero} : puissance invalide".takeIf { contrat.chevauxFiscaux <= 0 }

    override fun visiterHabitation(contrat: ContratHabitation) =
        "${contrat.numero} : surface sous le minimum légal".takeIf { contrat.surfaceM2 < 9 }

    override fun visiterSante(contrat: ContratSante) =
        "${contrat.numero} : aucun bénéficiaire".takeIf { contrat.beneficiaires.isEmpty() }
}
```

```kotlin
// fichier: portefeuille/PortefeuilleContrats.kt
package fr.uga.miage.m1.assurance.portefeuille

import fr.uga.miage.m1.assurance.contrats.Contrat
import fr.uga.miage.m1.assurance.traitements.CalculPrime
import fr.uga.miage.m1.assurance.traitements.ControleConformite
import fr.uga.miage.m1.assurance.traitements.ExportTexte

class PortefeuilleContrats : Portefeuille {
    private val contrats = mutableListOf<Contrat>()

    override fun ajouter(contrat: Contrat) {
        contrats += contrat
    }

    override fun primeTotaleCentimes(): Int {
        val calcul = CalculPrime()
        return contrats.sumOf { it.accepter(calcul) }
    }

    override fun exporter(): String {
        val export = ExportTexte()
        return contrats.joinToString("\n") { it.accepter(export) }
    }

    override fun anomalies(): List<String> {
        val controle = ControleConformite()
        return contrats.mapNotNull { it.accepter(controle) }
    }
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.assurance.configuration

import fr.uga.miage.m1.assurance.portefeuille.Portefeuille
import fr.uga.miage.m1.assurance.portefeuille.PortefeuilleContrats

fun creerPortefeuille(): Portefeuille = PortefeuilleContrats()
```

Le type générique `R` n'est pas exigé. La version classique renvoie `Unit` et accumule le résultat dans un attribut du visiteur : il faut alors un **nouveau** visiteur à chaque calcul, sinon le second total est faux.

Points : double aiguillage correct (3), trois traitements justes et tests verts (2), une seule méthode par contrat et aucun `is` (1).

## Partie D — Évolution (2 pts)

**7.** Il faut créer `ContratCyber`, ajouter `visiterCyber` à l'interface, puis modifier **tous** les traitements. C'est la limite du patron : ajouter une opération est facile, ajouter un type est cher. Le choix reste bon, car les types changent très rarement, et le compilateur signale chaque oubli.

**8.** Avantage : un `when` exhaustif sur une `sealed interface`, utilisé comme expression, ne compile pas s'il manque un type, et les contrats n'ont besoin d'aucune méthode. Limite : toutes les classes doivent être dans le même module et le même paquet que l'interface, et le sujet interdit le `when` sur le type. Hors examen, c'est une vraie alternative en Kotlin.

## Erreurs fréquentes

- Appeler directement `visiteur.visiterAuto(contrat)` depuis le portefeuille : il faudrait connaître le type, donc un `is`.
- Mettre un corps par défaut dans l'interface du visiteur : un oubli compile à nouveau.
- Confondre avec la Stratégie : elle remplace *un* algorithme, sans varier selon le type d'une famille d'objets.

## À savoir de tête

- **Phrase** : ajouter des opérations à une hiérarchie stable, sans modifier ses classes.
- **Signaux dans un énoncé** : « types figés », « toujours de nouveaux traitements », une cascade de `is`.
- **Squelette** : `Element { accepter(v) }`, `Visiteur { visiterA, visiterB }`, et `accepter` appelle `v.visiterA(this)`.
