# Corrigé — Examen blanc 06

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

## Patron attendu : État (State)

## Partie A — Analyse (4 pts)

**1. Combinaisons (1,5 pt)**

Quatre booléens donnent 2⁴ = 16 combinaisons, alors que cinq situations seulement ont un sens : libre, en attente de badge, en charge, terminée, hors service. Les onze autres sont des bugs possibles :

- **#47** : `enPanne` et `badgee` vrais en même temps ;
- **#52** : `badgee` vrai alors que `branchee` est faux ;
- **#58** : chaque correction ajoute un `if` qui interagit avec tous les autres.

**2. Patron (1,5 pt)**

L'État modifie le comportement d'un objet quand son état interne change, comme si l'objet changeait de classe. Chaque situation devient une classe, et la borne délègue à sa situation courante. Indices décisifs : la même action (`badger`) a des effets différents selon le moment, et les situations s'enchaînent selon un cycle de vie.

**3. Patron proche (1 pt)**

La **Stratégie** : même diagramme, un contexte qui délègue à une interface. Mais elle est choisie de l'extérieur, et les stratégies ne se connaissent pas. Ici, personne ne « choisit » l'état : il résulte des actions, et un état mène au suivant.

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (4 pts)**

```mermaid
classDiagram
    class BorneRecharge {
        <<contexte>>
        -etat : EtatBorne
        +changer(e : EtatBorne)
        +brancher()
        +badger(badge : String)
        +fournir(wh : Int)
        +debrancher()
        +signalerPanne()
        +reinitialiser()
        +afficheur() String
    }
    class EtatBorne {
        <<abstract>>
        +afficheur() String*
        +brancher(b : BorneRecharge)
        +badger(b : BorneRecharge, badge : String)
        +fournir(b : BorneRecharge, wh : Int)
        +debrancher(b : BorneRecharge)
        +signalerPanne(b : BorneRecharge)
        +reinitialiser(b : BorneRecharge)
    }
    class EnCharge {
        -badgeInitial : String
        -energieWh : Int
    }
    class Terminee {
        -energieWh : Int
    }
    BorneRecharge o--> "1" EtatBorne : état courant
    EtatBorne <|-- Libre
    EtatBorne <|-- AttenteBadge
    EtatBorne <|-- EnCharge
    EtatBorne <|-- Terminee
    EtatBorne <|-- HorsService
    EtatBorne ..> BorneRecharge
```

| Critère | Points |
|---------|--------|
| Type abstrait d'état avec les opérations | 1 |
| Cinq états concrets | 1 |
| Le contexte référence **un** état courant et délègue | 1 |
| Moyen de changer d'état | 0,5 |
| Rôles indiqués | 0,5 |

Un diagramme d'états-transitions en complément est apprécié :

```mermaid
stateDiagram-v2
    [*] --> Libre
    Libre --> AttenteBadge : brancher
    AttenteBadge --> Libre : debrancher
    AttenteBadge --> EnCharge : badger [valide]
    EnCharge --> EnCharge : fournir
    EnCharge --> Terminee : badger [même badge]
    Terminee --> Libre : debrancher
    Libre --> HorsService : signalerPanne
    AttenteBadge --> HorsService : signalerPanne
    EnCharge --> HorsService : signalerPanne
    Terminee --> HorsService : signalerPanne
    HorsService --> Libre : reinitialiser
```

**5. Diagramme de séquence (4 pts)**

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant B as BorneRecharge
    participant L as Libre
    participant A as AttenteBadge
    participant E as EnCharge
    participant T as Terminee
    U->>B: brancher()
    B->>L: brancher(borne)
    L->>B: changer(AttenteBadge)
    U->>B: badger("UGA-1")
    B->>A: badger(borne, "UGA-1")
    A->>E: «create» ("UGA-1")
    A->>B: changer(enCharge)
    Note over U,B: le compteur électrique appelle la borne
    U->>B: fournir(1500)
    B->>E: fournir(borne, 1500)
    U->>B: badger("UGA-1")
    B->>E: badger(borne, "UGA-1")
    E->>T: «create» (1500)
    E->>B: changer(terminee)
```

Points : délégation à l'état courant (1,5), transitions déclenchées et visibles (1,5), ordre correct et énergie transmise (1).

## Partie C — Implémentation (6 pts)

Fichiers à supprimer : `borne/BorneHistorique.kt`.

```kotlin
// fichier: borne/Etats.kt
package fr.uga.miage.m1.recharge.borne

/**
 * Rôle : état. Par défaut, toute action est refusée (R1) :
 * chaque état ne redéfinit que ce qu'il autorise.
 */
abstract class EtatBorne {
    abstract fun afficheur(): String

    open fun brancher(borne: BorneRecharge): Unit = refuser("brancher")
    open fun badger(borne: BorneRecharge, badge: String): Unit = refuser("badger")
    open fun fournir(borne: BorneRecharge, wh: Int): Unit = refuser("fournir")
    open fun debrancher(borne: BorneRecharge): Unit = refuser("débrancher")
    open fun reinitialiser(borne: BorneRecharge): Unit = refuser("réinitialiser")

    /** Une panne peut survenir à tout moment. */
    open fun signalerPanne(borne: BorneRecharge) = borne.changer(HorsService)

    protected fun refuser(action: String): Nothing =
        throw ActionRefusee("Impossible de $action : ${afficheur()}")
}

object Libre : EtatBorne() {
    override fun afficheur() = "Branchez votre véhicule"
    override fun brancher(borne: BorneRecharge) = borne.changer(AttenteBadge)
}

object AttenteBadge : EtatBorne() {
    override fun afficheur() = "Présentez votre badge"

    override fun badger(borne: BorneRecharge, badge: String) {
        if (!badge.startsWith("UGA-")) refuser("badger")
        borne.changer(EnCharge(badge))
    }

    override fun debrancher(borne: BorneRecharge) = borne.changer(Libre)
}

/** Porte des données propres à une charge : un nouvel objet à chaque fois, donc compteur à zéro. */
class EnCharge(private val badgeInitial: String) : EtatBorne() {
    private var energieWh = 0

    override fun afficheur() = "Charge en cours : $energieWh Wh"

    override fun fournir(borne: BorneRecharge, wh: Int) {
        energieWh += wh
    }

    override fun badger(borne: BorneRecharge, badge: String) {
        if (badge != badgeInitial) refuser("badger")
        borne.changer(Terminee(energieWh))
    }
}

class Terminee(private val energieWh: Int) : EtatBorne() {
    override fun afficheur() = "Terminé : $energieWh Wh, débranchez"
    override fun debrancher(borne: BorneRecharge) = borne.changer(Libre)
}

object HorsService : EtatBorne() {
    override fun afficheur() = "Hors service"
    override fun signalerPanne(borne: BorneRecharge) = Unit
    override fun reinitialiser(borne: BorneRecharge) = borne.changer(Libre)
}
```

```kotlin
// fichier: borne/BorneRecharge.kt
package fr.uga.miage.m1.recharge.borne

/** Rôle : contexte. Ne décide de rien, délègue tout à l'état courant. */
class BorneRecharge : Borne {
    private var etat: EtatBorne = Libre

    internal fun changer(nouvelEtat: EtatBorne) {
        etat = nouvelEtat
    }

    override fun brancher() = etat.brancher(this)
    override fun badger(badge: String) = etat.badger(this, badge)
    override fun fournir(wh: Int) = etat.fournir(this, wh)
    override fun debrancher() = etat.debrancher(this)
    override fun signalerPanne() = etat.signalerPanne(this)
    override fun reinitialiser() = etat.reinitialiser(this)
    override fun afficheur() = etat.afficheur()
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.recharge.configuration

import fr.uga.miage.m1.recharge.borne.Borne
import fr.uga.miage.m1.recharge.borne.BorneRecharge

fun creerBorne(): Borne = BorneRecharge()
```

Les états sans donnée sont des `object` (Singleton) : un exemplaire suffit pour toutes les bornes. Créer un nouvel objet à chaque fois est aussi accepté.

Points : contexte qui délègue sans condition sur la situation (2), états et transitions (2), tests verts (1,5), lisibilité (0,5).

## Partie D — Évolution (2 pts)

**7.** Créer `Reservee(badge)` : `brancher` mène à une attente liée à ce badge, par exemple `AttenteBadgeReserve(badge)`, qui n'accepte que lui. Modifier : une opération `reserver(badge)` dans `Borne`, `BorneRecharge` et `EtatBorne` (refusée par défaut), et sa redéfinition dans `Libre`. `EnCharge`, `Terminee` et `HorsService` ne changent pas.

**8.** Ce sont les états qui décident. Avantage : chaque règle de passage se trouve à côté du comportement concerné, et la borne reste simple. Inconvénient : les états se connaissent entre eux, et il faut lire plusieurs classes pour voir tout le cycle. L'autre choix (la borne décide) centralise les passages, mais ramène des conditions dans la borne.

## Erreurs fréquentes

- Tester la situation dans la borne (`if (etat is EnCharge)`) : le patron ne sert plus à rien.
- Laisser l'énergie dans un `object` : elle serait partagée entre toutes les bornes et jamais remise à zéro.
- Oublier que signaler une panne deux fois est sans effet, et non une erreur.
- Rendre la panne impossible dans l'un des états.

## À savoir de tête

- **Phrase** : un objet change de comportement quand son état interne change, comme s'il changeait de classe.
- **Signaux dans un énoncé** : cycle de vie, « à ce moment-là, on ne peut pas », plusieurs booléens qui se contredisent.
- **Squelette** : `Contexte` référence `1` `Etat { action(contexte) }`, et l'état concret appelle `contexte.changer(...)`.
- **À ne pas confondre** : la Stratégie est choisie de l'extérieur, l'État évolue de lui-même.
