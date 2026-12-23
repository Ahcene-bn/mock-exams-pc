# Corrigé — Examen blanc 08

> **STOP.** Ce fichier contient toutes les solutions.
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

## Comment te corriger

1. Compare ton analyse et tes diagrammes avec ceux d'ici. D'autres noms de classes sont acceptés si les rôles sont les mêmes.
2. Copie chaque `CorrectionTest.kt` dans `src/test/kotlin` du projet et lance-le : il n'utilise que `Configuration.kt` et le code fourni, il marche donc avec ta solution.
3. Note-toi avec le tableau du sujet. Dans une situation à deux patrons, chaque patron vaut la moitié de la question **a**.

# Situation 1 — Méthode (Template Method)

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Cet ordre est obligatoire pour toutes les boissons » | un squelette d'algorithme fixe, dans la classe mère |
| « Seuls la température et la préparation changent » | quelques étapes redéfinies par les classes filles |
| R3 : 250 ml et sucre « ne doit pas avoir à le répéter » | étapes facultatives, avec une valeur par défaut |
| « ne doit pas pouvoir se tromper dans l'ordre » | la méthode principale est verrouillée |

**Justification.** Le patron de Méthode met le squelette de l'algorithme dans la classe mère et laisse les classes filles redéfinir certaines étapes sans changer la structure. Le code commun n'est écrit qu'une fois.

**Patrons proches écartés**
- *Stratégie* : elle remplace **tout** un algorithme par composition, à l'exécution. Ici l'ordre est commun et une recette ne change pas en cours de route. Le cours résume : Méthode = hiérarchie et statique, Stratégie = composition et dynamique.
- *Builder* : les étapes y sont appelées par quelqu'un d'autre et produisent un objet ; ici la recette déroule elle-même ses étapes.

```mermaid
classDiagram
    class Recette { <<interface>> +servir(machine, sucre) }
    class BoissonChaude { <<abstract>> +servir(machine, sucre) #degres()* Int #preparer(machine)* #volume() Int #sucrable() Boolean }
    class The
    class Cafe
    class Chocolat
    class Machine
    Recette <|.. BoissonChaude
    BoissonChaude <|-- The
    BoissonChaude <|-- Cafe
    BoissonChaude <|-- Chocolat
    BoissonChaude ..> Machine : pilote
```

Rôles : `BoissonChaude` = Classe abstraite, `servir` = patron de méthode (`final`), `degres` et `preparer` = étapes abstraites, `volume` et `sucrable` = étapes facultatives, `The`/`Cafe`/`Chocolat` = Classes concrètes.

```mermaid
sequenceDiagram
    actor C as Client
    participant R as Cafe
    participant M as Machine
    C->>R: servir(machine, true)
    R->>R: volume() = 40
    R->>M: eau
    M-->>R: assez
    R->>M: rincer()
    R->>R: degres() = 92
    R->>M: chauffer(92)
    R->>R: preparer(machine)
    R->>M: ajouter("café moulu")
    R->>M: attendre(25)
    R->>M: verser(40)
    opt sucre demandé et sucrable()
        R->>M: ajouter("sucre")
    end
    R->>M: rincer()
```

Fichiers à supprimer : `situation-1/boisson/recette/RecettesHistoriques.kt`

```kotlin
// fichier : situation-1/boisson/recette/BoissonChaude.kt
package boisson.recette

import boisson.machine.Machine

abstract class BoissonChaude : Recette {
    /** L'ordre imposé : `final`, aucune recette ne peut le redéfinir. */
    final override fun servir(machine: Machine, sucre: Boolean) {
        if (machine.eau < volume()) throw ReservoirVide()
        machine.rincer()
        machine.chauffer(degres())
        preparer(machine)
        machine.verser(volume())
        if (sucre && sucrable()) machine.ajouter("sucre")
        machine.rincer()
    }

    protected abstract fun degres(): Int
    protected abstract fun preparer(machine: Machine)
    protected open fun volume() = 250
    protected open fun sucrable() = true
}

class The : BoissonChaude() {
    override fun degres() = 80
    override fun preparer(machine: Machine) {
        machine.ajouter("feuilles")
        machine.attendre(180)
    }
}

class Cafe : BoissonChaude() {
    override fun degres() = 92
    override fun volume() = 40
    override fun preparer(machine: Machine) {
        machine.ajouter("café moulu")
        machine.attendre(25)
    }
}

class Chocolat : BoissonChaude() {
    override fun degres() = 70
    override fun sucrable() = false
    override fun preparer(machine: Machine) {
        machine.ajouter("cacao")
        machine.ajouter("lait en poudre")
    }
}
```

```kotlin
// fichier : situation-1/boisson/configuration/Configuration.kt
package boisson.configuration

import boisson.recette.Cafe
import boisson.recette.Chocolat
import boisson.recette.Recette
import boisson.recette.The

fun creerRecette(nom: String): Recette = when (nom) {
    "THE" -> The()
    "CAFE" -> Cafe()
    "CHOCOLAT" -> Chocolat()
    else -> throw IllegalArgumentException("Boisson inconnue : $nom")
}
```

```kotlin
// test : situation-1/boisson/CorrectionTest.kt
package boisson

import boisson.configuration.creerRecette
import boisson.machine.Machine
import boisson.recette.ReservoirVide
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private fun servir(nom: String, sucre: Boolean): List<String> {
        val machine = Machine(1000)
        creerRecette(nom).servir(machine, sucre)
        return machine.journal
    }

    @Test
    fun `un the sans sucre suit les etapes`() {
        assertEquals(
            listOf("rincer", "chauffer 80", "ajouter feuilles", "attendre 180", "verser 250", "rincer"),
            servir("THE", false)
        )
    }

    @Test
    fun `un cafe sucre est verse avant le sucre`() {
        assertEquals(
            listOf("rincer", "chauffer 92", "ajouter café moulu", "attendre 25", "verser 40", "ajouter sucre", "rincer"),
            servir("CAFE", true)
        )
    }

    @Test
    fun `le chocolat n est jamais sucre`() {
        assertEquals(
            listOf("rincer", "chauffer 70", "ajouter cacao", "ajouter lait en poudre", "verser 250", "rincer"),
            servir("CHOCOLAT", true)
        )
    }

    @Test
    fun `sans assez d eau rien ne se passe`() {
        val machine = Machine(40)
        assertThrows<ReservoirVide> { creerRecette("THE").servir(machine, false) }
        assertEquals(listOf<String>(), machine.journal)
        creerRecette("CAFE").servir(machine, false)
        assertEquals(0, machine.eau)
    }
}
```

**b. Choix techniques**

1. Avec `avant` et `apres`, chaque recette doit **penser** à les appeler, au bon moment : l'oubli du chocolat reste possible, et rien n'empêche de verser après le rinçage. Dans notre solution, c'est la classe mère qui appelle les étapes (« ne nous appelez pas, nous vous appellerons ») : une recette ne peut ni changer l'ordre ni oublier. Coût : toutes les recettes dépendent d'une classe mère, et la modifier les touche toutes.
2. Non, pas telle quelle : l'héritage fixe la température dans la classe, à la compilation. Si seules des **valeurs** changent, il suffit de les passer en paramètres à une seule classe de recette. Si la **façon** de préparer change à l'exécution, on donne à la boisson un objet « préparation » interchangeable : c'est la Stratégie. L'ordre imposé, lui, peut rester dans une méthode `final`.

**Pièges.** Vérifier l'eau avant le premier rinçage, avec le volume **de la boisson**. Sans `final`, une recette pourrait redéfinir `servir` (en Kotlin, un `override` reste redéfinissable).

---

# Situation 2 — Composite

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Dans la maison il y a l'étage, dans l'étage la salle de bain… » | objets rangés en arborescence |
| « pour un poste, un lot ou le chantier entier sans se demander ce que c'est » | traiter pareil un objet simple et un groupe |
| « Le nombre de niveaux n'est pas limité » | récursivité |

**Justification.** Le Composite dispose les objets en arbre et permet de les manipuler comme des objets individuels. Un lot demande leur montant à ses éléments sans savoir s'il s'agit de postes ou de lots.

**Patrons proches écartés**
- *Décorateur* pour la remise : il n'enveloppe qu'**un** objet. Un lot en contient plusieurs et fait leur somme.
- *Visiteur* : utile si les calculs changeaient sans cesse. Ici il y en a deux, stables, et ce sont les sortes d'éléments qui s'ajoutent.
- *Itérateur* : personne ne demande de parcourir les postes un par un.

```mermaid
classDiagram
    class Devis { <<interface>> }
    class DevisChantier { -elements Map }
    class Element { <<interface>> +montant() Int +heures() Int +contient(autre) Boolean }
    class Poste { -quantite -prix -heures }
    class Lot { -remise -contenu List +ajouter(element) }
    Devis <|.. DevisChantier
    DevisChantier o--> "*" Element
    Element <|.. Poste
    Element <|.. Lot
    Lot o--> "*" Element : contenu
```

Rôles : `Element` = Composant, `Poste` = Feuille, `Lot` = Composite, `DevisChantier` = Client.

```mermaid
sequenceDiagram
    actor E as Ecran
    participant D as DevisChantier
    participant M as Maison
    participant P as Peinture
    participant C as Cuisine
    participant K as Carrelage
    E->>D: montant("Maison")
    D->>M: montant()
    loop pour chaque élément du lot
        M->>P: montant()
        P-->>M: 20000
        M->>C: montant()
        loop pour chaque élément du lot
            C->>K: montant()
            K-->>C: 30000
        end
        C->>C: retire 10 %
        C-->>M: 27000
    end
    M->>M: retire 5 %
    M-->>D: 44650
    D-->>E: 44650
```

Fichiers à supprimer : `situation-2/devis/chiffrage/DevisHistorique.kt`

```kotlin
// fichier : situation-2/devis/chiffrage/Elements.kt
package devis.chiffrage

interface Element {
    fun montant(): Int
    fun heures(): Int
    fun contient(autre: Element): Boolean
}

class Poste(private val quantite: Int, private val prix: Int, private val heures: Int) : Element {
    override fun montant() = quantite * prix
    override fun heures() = heures
    override fun contient(autre: Element) = autre === this
}

class Lot(private val remise: Int) : Element {
    private val contenu = mutableListOf<Element>()

    fun ajouter(element: Element) {
        contenu.add(element)
    }

    override fun montant() = contenu.sumOf { it.montant() } * (100 - remise) / 100
    override fun heures() = contenu.sumOf { it.heures() }
    override fun contient(autre: Element): Boolean = autre === this || contenu.any { it.contient(autre) }
}
```

```kotlin
// fichier : situation-2/devis/chiffrage/DevisChantier.kt
package devis.chiffrage

class DevisChantier : Devis {
    private val elements = mutableMapOf<String, Element>()

    override fun lot(nom: String, remise: Int) {
        elements[nom] = Lot(remise)
    }

    override fun poste(nom: String, quantite: Int, prix: Int, heures: Int) {
        elements[nom] = Poste(quantite, prix, heures)
    }

    override fun placer(nom: String, lot: String) {
        val element = elements.getValue(nom)
        val cible = elements.getValue(lot)
        if (cible !is Lot || element.contient(cible)) throw PlacementImpossible(nom, lot)
        cible.ajouter(element)
    }

    override fun montant(nom: String) = elements.getValue(nom).montant()
    override fun heures(nom: String) = elements.getValue(nom).heures()
}
```

```kotlin
// fichier : situation-2/devis/configuration/Configuration.kt
package devis.configuration

import devis.chiffrage.Devis
import devis.chiffrage.DevisChantier

fun creerDevis(): Devis = DevisChantier()
```

```kotlin
// test : situation-2/devis/CorrectionTest.kt
package devis

import devis.chiffrage.PlacementImpossible
import devis.configuration.creerDevis
import kotlin.test.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val devis = creerDevis()

    @BeforeEach
    fun preparer() {
        devis.lot("Maison", 5)
        devis.lot("Étage", 0)
        devis.lot("Bain", 10)
        devis.poste("Peinture", 4, 5000, 6)
        devis.poste("Carrelage", 10, 3000, 8)
        devis.placer("Peinture", "Maison")
        devis.placer("Étage", "Maison")
        devis.placer("Bain", "Étage")
        devis.placer("Carrelage", "Bain")
    }

    @Test
    fun `un poste seul a son montant et ses heures`() {
        assertEquals(30000, devis.montant("Carrelage"))
        assertEquals(8, devis.heures("Carrelage"))
    }

    @Test
    fun `les remises se cumulent sur trois niveaux`() {
        assertEquals(27000, devis.montant("Étage"))
        assertEquals(44650, devis.montant("Maison"))
        assertEquals(14, devis.heures("Maison"))
    }

    @Test
    fun `un lot vide vaut zero et l arrondi se fait en dessous`() {
        devis.lot("Vide", 20)
        assertEquals(0, devis.montant("Vide"))
        assertEquals(0, devis.heures("Vide"))
        devis.lot("Petit", 50)
        devis.poste("Vis", 1, 99, 0)
        devis.placer("Vis", "Petit")
        assertEquals(49, devis.montant("Petit"))
    }

    @Test
    fun `un lot ne peut pas se contenir et un poste ne contient rien`() {
        assertThrows<PlacementImpossible> { devis.placer("Maison", "Bain") }
        assertThrows<PlacementImpossible> { devis.placer("Maison", "Maison") }
        devis.poste("Lavabo", 1, 20000, 2)
        assertThrows<PlacementImpossible> { devis.placer("Lavabo", "Carrelage") }
        assertEquals(44650, devis.montant("Maison"))
    }
}
```

**b. Choix techniques**

1. **Recalculé** : toujours juste, rien à tenir à jour, et un devis a peu d'éléments. **Gardé en mémoire** : réponse immédiate, utile avec des milliers d'éléments très consultés, mais chaque ajout doit prévenir le lot parent, puis son parent… il faut donc un lien vers le parent, et un oubli donne un montant faux. Ici, recalculer est le meilleur choix.
2. Avec deux listes, chaque calcul demande deux boucles, et le lot connaît toutes les sortes d'éléments. Les locations ajoutent une troisième liste et une troisième boucle dans `montant`, `heures`, `contient`… Avec une seule liste d'`Element`, on écrit une classe `Location` et **aucun** lot ne change.

**Pièges.** Le contrôle se fait dans le bon sens : c'est l'élément placé qui ne doit pas déjà contenir la cible. `placer("Maison", "Maison")` doit aussi être refusé.

---

# Situation 3 — Stratégie + Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « trois façons de calculer un prix, et j'en invente une par saison » | famille d'algorithmes → Stratégie |
| « vérifier chaque formule toute seule » | une classe par algorithme → Stratégie |
| « imposer un prix unique à la borne pendant qu'elle fonctionne » | algorithme remplacé à l'exécution → Stratégie |
| « Pour savoir quel tarif s'applique, il faut lire… et parfois consulter » | logique de création → Factory |
| « ne devraient pas connaître ces détails » | cacher les classes concrètes derrière une interface de création → Factory |

**Justification.** La Stratégie met chaque formule dans une classe et les rend interchangeables : la borne et l'application calculent avec un `Tarif`, sans savoir lequel. La Factory encapsule le choix et la création du bon tarif à partir du ticket : ce choix n'est plus écrit deux fois.

**Patrons proches écartés**
- *État* : un tarif ne passe pas tout seul à un autre au fil des actions. Le match est décidé par la gérante.
- *Abstract Factory* : on crée un seul objet, pas une famille assortie.
- *Méthode* : les trois formules n'ont pas d'étapes communes, et le tarif de la borne change pendant qu'elle fonctionne.

```mermaid
classDiagram
    class Tarif { <<interface>> +prix(minutes) Int }
    class TarifHoraire
    class TarifCarte
    class TarifResident
    class TarifUnique
    class FabriqueTarif { <<interface>> +pour(ticket) Tarif }
    class FabriqueParLettre { -cartes Cartes }
    class BorneTarifs { -fabrique -impose Tarif }
    class ApplicationTarifs { -fabrique }
    Tarif <|.. TarifHoraire
    Tarif <|.. TarifCarte
    Tarif <|.. TarifResident
    Tarif <|.. TarifUnique
    FabriqueTarif <|.. FabriqueParLettre
    FabriqueParLettre ..> Tarif : crée
    FabriqueParLettre --> Cartes
    BorneTarifs --> FabriqueTarif
    ApplicationTarifs --> FabriqueTarif
    BorneTarifs o--> "0..1" Tarif : imposé
    ApplicationTarifs ..> Tarif
```

Rôles : `Tarif` = Stratégie **et** Produit, les quatre tarifs = Stratégies concrètes, `BorneTarifs` et `ApplicationTarifs` = Contextes et Clients, `FabriqueTarif` = Créateur, `FabriqueParLettre` = Créateur concret.

```mermaid
sequenceDiagram
    actor A as Automobiliste
    participant B as BorneTarifs
    participant F as FabriqueParLettre
    participant C as Cartes
    participant T as TarifHoraire
    A->>B: aPayer(ticket C-7, 90 min)
    B->>F: pour(ticket)
    F->>C: valide("C-7")
    C-->>F: false
    alt carte valide
        F->>F: new TarifCarte
    else carte périmée
        F->>T: new
    end
    F-->>B: tarif
    B->>T: prix(90)
    T-->>B: 400
    B-->>A: 400
```

Fichiers à supprimer : `situation-3/parking/sortie/BorneHistorique.kt`, `situation-3/parking/sortie/ApplicationHistorique.kt`

```kotlin
// fichier : situation-3/parking/tarif/Tarifs.kt
package parking.tarif

import parking.ticket.Cartes
import parking.ticket.Ticket
import parking.ticket.TicketIllisible
import parking.ticket.tranches

interface Tarif {
    fun prix(minutes: Int): Int
}

class TarifHoraire : Tarif {
    override fun prix(minutes: Int) = if (minutes <= 30) 0 else 200 * tranches(minutes, 60)
}

class TarifCarte : Tarif {
    override fun prix(minutes: Int) = if (minutes <= 600) 0 else 100 * tranches(minutes - 600, 60)
}

class TarifResident : Tarif {
    override fun prix(minutes: Int) = minOf(800, 50 * tranches(minutes, 30))
}

class TarifUnique(private val montant: Int) : Tarif {
    override fun prix(minutes: Int) = montant
}

interface FabriqueTarif {
    fun pour(ticket: Ticket): Tarif
}

class FabriqueParLettre(private val cartes: Cartes) : FabriqueTarif {
    override fun pour(ticket: Ticket): Tarif = when (ticket.code.firstOrNull()) {
        'H' -> TarifHoraire()
        'C' -> if (cartes.valide(ticket.code)) TarifCarte() else TarifHoraire()
        'R' -> TarifResident()
        else -> throw TicketIllisible(ticket.code)
    }
}
```

```kotlin
// fichier : situation-3/parking/sortie/Sorties.kt
package parking.sortie

import parking.tarif.FabriqueTarif
import parking.tarif.Tarif
import parking.tarif.TarifUnique
import parking.ticket.Ticket

class BorneTarifs(private val fabrique: FabriqueTarif) : Borne {
    private var impose: Tarif? = null

    override fun match(enCours: Boolean) {
        impose = if (enCours) TarifUnique(1000) else null
    }

    override fun aPayer(ticket: Ticket): Int {
        val tarif = impose ?: fabrique.pour(ticket)
        return tarif.prix(ticket.minutes)
    }
}

class ApplicationTarifs(private val fabrique: FabriqueTarif) : Application {
    override fun prix(ticket: Ticket): List<Int> {
        val tarif = fabrique.pour(ticket)
        return listOf(tarif.prix(ticket.minutes), tarif.prix(ticket.minutes + 60))
    }
}
```

```kotlin
// fichier : situation-3/parking/configuration/Configuration.kt
package parking.configuration

import parking.sortie.Application
import parking.sortie.ApplicationTarifs
import parking.sortie.Borne
import parking.sortie.BorneTarifs
import parking.tarif.FabriqueParLettre
import parking.ticket.Cartes

fun creerBorne(cartes: Cartes): Borne = BorneTarifs(FabriqueParLettre(cartes))

fun creerApplication(cartes: Cartes): Application = ApplicationTarifs(FabriqueParLettre(cartes))
```

```kotlin
// test : situation-3/parking/CorrectionTest.kt
package parking

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import parking.configuration.creerApplication
import parking.configuration.creerBorne
import parking.ticket.Cartes
import parking.ticket.Ticket
import parking.ticket.TicketIllisible

class CorrectionTest {
    private val cartes = Cartes(setOf("C-1"))
    private val borne = creerBorne(cartes)
    private val application = creerApplication(cartes)

    private fun borne(code: String, minutes: Int) = borne.aPayer(Ticket(code, minutes))

    @Test
    fun `chaque tarif respecte ses limites`() {
        assertEquals(listOf(0, 200, 200, 400), listOf(30, 31, 60, 61).map { borne("H-1", it) })
        assertEquals(listOf(0, 100, 200), listOf(600, 601, 661).map { borne("C-1", it) })
        assertEquals(listOf(50, 100, 800, 800), listOf(30, 31, 480, 2000).map { borne("R-1", it) })
    }

    @Test
    fun `une carte perimee paie le tarif horaire`() {
        assertEquals(400, borne("C-7", 90))
        assertEquals(listOf(400, 600), application.prix(Ticket("C-7", 90)))
    }

    @Test
    fun `l application suit les memes regles que la borne`() {
        for (code in listOf("H-1", "C-1", "R-1")) {
            for (minutes in listOf(10, 30, 45, 580, 700)) {
                val attendu = listOf(borne(code, minutes), borne(code, minutes + 60))
                assertEquals(attendu, application.prix(Ticket(code, minutes)))
            }
        }
    }

    @Test
    fun `un ticket illisible est refuse partout`() {
        for (code in listOf("X-1", "")) {
            assertThrows<TicketIllisible> { borne(code, 10) }
            assertThrows<TicketIllisible> { application.prix(Ticket(code, 10)) }
        }
    }

    @Test
    fun `le match impose un prix a la borne puis tout redevient normal`() {
        borne.match(true)
        assertEquals(1000, borne("H-1", 10))
        assertEquals(1000, borne("X-1", 10))
        assertEquals(listOf(0, 400), application.prix(Ticket("H-1", 10)))
        borne.match(false)
        assertEquals(0, borne("H-1", 10))
    }
}
```

**b. Choix techniques**

1. **Un autre objet : la fabrique.** Si `TarifCarte` le décidait, il devrait connaître le registre **et** le tarif horaire, et ne se testerait plus seul. Si la borne le décidait, l'application devrait le refaire : c'est l'origine des deux prix différents. La fabrique est le seul endroit qui répond à « quel tarif pour ce ticket ? ».
2. Le `if` serait recopié dans chaque formule, présente et future, et chaque tarif devrait savoir s'il y a un match. L'application, qui utilise les mêmes formules, serait touchée elle aussi, ce qu'interdit R4. Dans notre solution, seule la borne remplace son tarif, avec une classe de plus et aucune formule modifiée.

**Pièges.** `ticket.code[0]` plante sur un code vide : `firstOrNull()` respecte R2. Pendant un match, il ne faut pas appeler la fabrique, sinon un ticket illisible est refusé.

---

# Situation 4 — Prototype + Abstract Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « chaque partie doit commencer exactement comme je l'ai laissé » | créer à partir d'un objet existant → Prototype |
| « Le carburant est caché dans le vaisseau… qui peut préparer un deuxième vaisseau identique ? » | seul l'objet peut se copier, champs privés compris → Prototype |
| « Quelqu'un jouait sur le même plateau ! » | copie profonde → Prototype |
| « ses pions, ses pièges, tout va ensemble » | famille d'objets assortis → Abstract Factory |
| « Un chevalier est arrivé en renfort dans ma bataille spatiale » | mélange de familles à empêcher → Abstract Factory |

**Justification.** L'Abstract Factory garantit que tout ce qui est **neuf** sur un plateau vient du même univers, y compris les renforts. Le Prototype fabrique une partie à partir d'un plateau **déjà rempli**, sans connaître les classes des pions ni ouvrir leurs champs privés.

**Patrons proches écartés**
- *Builder* : la conceptrice remplit bien le plateau petit à petit, mais il est utilisable à tout moment et rien n'est contrôlé à la fin.
- *Factory* : une fabrique par sorte d'objet laisserait mélanger les univers.
- *Commande* : refaire les gestes, c'est la proposition de la question b2.

```mermaid
classDiagram
    class Atelier { <<interface>> }
    class AtelierUnivers { -univers Map -plateaux Map }
    class Plateau { <<interface>> }
    class PlateauUnivers { -univers Univers -pions List -pieges List +copier() PlateauUnivers }
    class Univers { <<interface>> +pion(nom) Pion +piege(case) Piege }
    class Medieval
    class Espace
    class Pion { <<abstract>> +nom +case +avancer(de)* +copier()* Pion }
    class Chevalier
    class Vaisseau { -carburant }
    class Piege { <<abstract>> +case +agir(pion)* }
    class Marais
    class TrouNoir
    Atelier <|.. AtelierUnivers
    Plateau <|.. PlateauUnivers
    AtelierUnivers o--> "*" PlateauUnivers : préparés
    AtelierUnivers o--> "*" Univers
    PlateauUnivers --> Univers
    PlateauUnivers *--> "*" Pion
    PlateauUnivers o--> "*" Piege
    Univers <|.. Medieval
    Univers <|.. Espace
    Pion <|-- Chevalier
    Pion <|-- Vaisseau
    Piege <|-- Marais
    Piege <|-- TrouNoir
    Medieval ..> Chevalier
    Medieval ..> Marais
    Espace ..> Vaisseau
    Espace ..> TrouNoir
```

Rôles : `Univers` = Fabrique abstraite, `Medieval`/`Espace` = Fabriques concrètes, `Pion`/`Piege` = Produits abstraits, `PlateauUnivers` = Client de la fabrique ; `Pion` = Prototype, `Chevalier`/`Vaisseau` = Prototypes concrets, `PlateauUnivers` = Prototype lui aussi, `AtelierUnivers` = Registre de prototypes.

```mermaid
sequenceDiagram
    actor J as Joueur
    participant A as AtelierUnivers
    participant O as orionPrepare
    participant V as vaisseauPrepare
    participant W as vaisseauCopie
    participant P as partie
    participant T as TrouNoir
    J->>A: lancer("Orion")
    A->>O: copier()
    O->>P: new (même univers)
    loop pour chaque pion
        O->>V: copier()
        V->>W: new, même case, même carburant
        V-->>O: vaisseauCopie
        O->>P: ajoute vaisseauCopie
    end
    O->>P: ajoute les pièges, partagés
    O-->>A: partie
    A-->>J: partie
    J->>P: jouer("Max", 2)
    P->>W: avancer(2)
    W->>W: carburant - 1, case + 4
    opt un piège sur la case d'arrivée
        P->>T: agir(vaisseauCopie)
    end
```

Fichiers à supprimer : `situation-4/plateau/jeu/AtelierHistorique.kt`

```kotlin
// fichier : situation-4/plateau/univers/Univers.kt
package plateau.univers

abstract class Pion(val nom: String) {
    var case = 0
    abstract fun avancer(de: Int)
    abstract fun copier(): Pion
    abstract fun texte(): String
}

abstract class Piege(val case: Int) {
    abstract fun agir(pion: Pion)
    abstract fun texte(): String
}

interface Univers {
    fun pion(nom: String): Pion
    fun piege(case: Int): Piege
}

class Chevalier(nom: String) : Pion(nom) {
    override fun avancer(de: Int) { case += de }
    override fun texte() = "chevalier $nom en $case"
    override fun copier(): Pion {
        val copie = Chevalier(nom)
        copie.case = case
        return copie
    }
}

class Marais(case: Int) : Piege(case) {
    override fun agir(pion: Pion) { pion.case = maxOf(0, pion.case - 2) }
    override fun texte() = "marais en $case"
}

class Medieval : Univers {
    override fun pion(nom: String) = Chevalier(nom)
    override fun piege(case: Int) = Marais(case)
}

class Vaisseau(nom: String) : Pion(nom) {
    private var carburant = 2
    override fun avancer(de: Int) {
        if (carburant == 0) return
        carburant--
        case += 2 * de
    }
    override fun texte() = "vaisseau $nom en $case (carburant $carburant)"
    override fun copier(): Pion {
        val copie = Vaisseau(nom)
        copie.case = case
        copie.carburant = carburant
        return copie
    }
}

class TrouNoir(case: Int) : Piege(case) {
    override fun agir(pion: Pion) { pion.case = 0 }
    override fun texte() = "trou noir en $case"
}

class Espace : Univers {
    override fun pion(nom: String) = Vaisseau(nom)
    override fun piege(case: Int) = TrouNoir(case)
}
```

```kotlin
// fichier : situation-4/plateau/jeu/PlateauUnivers.kt
package plateau.jeu

import plateau.univers.Piege
import plateau.univers.Pion
import plateau.univers.Univers

class PlateauUnivers(private val univers: Univers) : Plateau {
    private val pions = mutableListOf<Pion>()
    private val pieges = mutableListOf<Piege>()

    override fun pion(nom: String) { pions.add(univers.pion(nom)) }
    override fun piege(case: Int) { pieges.add(univers.piege(case)) }

    override fun jouer(nom: String, de: Int) {
        val pion = pions.first { it.nom == nom }
        pion.avancer(de)
        val piege = pieges.firstOrNull { it.case == pion.case }
        if (piege != null) piege.agir(pion)
    }

    override fun texte() = (pions.map { it.texte() } + pieges.map { it.texte() }).joinToString(", ")

    fun copier(): PlateauUnivers {
        val copie = PlateauUnivers(univers)
        for (p in pions) copie.pions.add(p.copier())
        copie.pieges.addAll(pieges)
        return copie
    }
}

class AtelierUnivers(private val univers: Map<String, Univers>) : Atelier {
    private val plateaux = mutableMapOf<String, PlateauUnivers>()

    override fun preparer(nom: String, univers: String): Plateau {
        val plateau = PlateauUnivers(this.univers[univers] ?: throw Inconnu(univers))
        plateaux[nom] = plateau
        return plateau
    }

    override fun lancer(nom: String): Plateau {
        val prepare = plateaux[nom] ?: throw Inconnu(nom)
        return prepare.copier()
    }
}
```

```kotlin
// fichier : situation-4/plateau/configuration/Configuration.kt
package plateau.configuration

import plateau.jeu.Atelier
import plateau.jeu.AtelierUnivers
import plateau.univers.Espace
import plateau.univers.Medieval

fun creerAtelier(): Atelier = AtelierUnivers(mapOf("MEDIEVAL" to Medieval(), "ESPACE" to Espace()))
```

```kotlin
// test : situation-4/plateau/CorrectionTest.kt
package plateau

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import plateau.configuration.creerAtelier
import plateau.jeu.Inconnu

class CorrectionTest {
    private val atelier = creerAtelier()

    @Test
    fun `le marais fait reculer sans passer sous zero`() {
        val p = atelier.preparer("Forêt", "MEDIEVAL")
        p.pion("Léa")
        p.piege(1)
        p.piege(5)
        p.jouer("Léa", 1)
        assertEquals("chevalier Léa en 0, marais en 1, marais en 5", p.texte())
        p.jouer("Léa", 5)
        assertEquals("chevalier Léa en 3, marais en 1, marais en 5", p.texte())
    }

    @Test
    fun `le vaisseau use son carburant et craint le trou noir`() {
        val p = atelier.preparer("Orion", "ESPACE")
        p.pion("Max")
        p.piege(8)
        p.jouer("Max", 3)
        assertEquals("vaisseau Max en 6 (carburant 1), trou noir en 8", p.texte())
        p.jouer("Max", 1)
        p.jouer("Max", 5)
        assertEquals("vaisseau Max en 0 (carburant 0), trou noir en 8", p.texte())
    }

    @Test
    fun `une partie commence comme le plateau prepare puis s en detache`() {
        val prepare = atelier.preparer("Orion", "ESPACE")
        prepare.pion("Max")
        prepare.jouer("Max", 1)
        val depart = "vaisseau Max en 2 (carburant 1)"
        val a = atelier.lancer("Orion")
        val b = atelier.lancer("Orion")
        assertEquals(depart, a.texte())
        a.jouer("Max", 4)
        a.piege(20)
        assertEquals("vaisseau Max en 10 (carburant 0), trou noir en 20", a.texte())
        assertEquals(depart, b.texte())
        assertEquals(depart, prepare.texte())
        prepare.piege(3)
        assertEquals(depart, b.texte())
        assertEquals("$depart, trou noir en 3", atelier.lancer("Orion").texte())
    }

    @Test
    fun `les renforts viennent du bon univers`() {
        atelier.preparer("Orion", "ESPACE")
        atelier.preparer("Forêt", "MEDIEVAL")
        val espace = atelier.lancer("Orion")
        espace.pion("Zoé")
        val foret = atelier.lancer("Forêt")
        foret.pion("Tom")
        assertEquals("vaisseau Zoé en 0 (carburant 2)", espace.texte())
        assertEquals("chevalier Tom en 0", foret.texte())
    }

    @Test
    fun `les noms inconnus sont refuses`() {
        assertThrows<Inconnu> { atelier.preparer("Récif", "PIRATES") }
        assertThrows<Inconnu> { atelier.lancer("Récif") }
    }
}
```

**b. Choix techniques**

1. **Partagés** : l'univers (il n'a aucun attribut) et les pièges (leur case est un `val`, ils ne changent jamais). **Jamais partagés** : les pions, dont la case et le carburant changent, et les **listes** elles-mêmes, sinon un renfort apparaîtrait chez tout le monde. La règle : on peut partager ce qui est immuable. Copier aussi les pièges est accepté : c'est plus prudent si un piège devient un jour modifiable, mais cela crée des objets inutiles.
2. Refaire les gestes évite d'écrire une méthode de copie dans chaque pion, et garde l'histoire du plateau. Mais c'est plus lent (une heure de gestes pour chaque joueur), et le résultat dépend des règles du moment : si le marais recule un jour de 3 cases, les anciens plateaux changent. Notre solution reproduit exactement le résultat, en une passe. Son défaut : un nouveau champ oublié dans `copier()` donne un bug discret.

**Pièges.** `copie.pions.addAll(pions)` copie la liste mais partage les pions : c'est le bug du joueur. La partie doit garder l'univers pour créer ses renforts.
