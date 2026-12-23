# Corrigé — Examen blanc 02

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

# Situation 1 — Stratégie

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Le client choisit un mode, peut en changer autant de fois qu'il veut » | algorithmes interchangeables à l'exécution |
| trois formules pour calculer **la même chose** | une famille d'algorithmes |
| « Le tarif d'un mode se teste sans panier » | placer chaque algorithme dans sa propre classe |

**Justification.** La Stratégie définit une famille d'algorithmes, les place dans des classes séparées et rend leurs objets interchangeables. Le panier (contexte) délègue le calcul au mode choisi.

**Patrons proches écartés**
- *État* : le schéma est presque le même, mais dans l'État l'objet change **tout seul** au fil des actions. Ici c'est le client qui choisit, et les modes ne se connaissent pas.
- *Méthode* : elle ferait varier le calcul par héritage du panier, donc on ne pourrait pas changer de mode sur un panier existant.

```mermaid
classDiagram
    class Panier { <<interface>> }
    class PanierModes { -modes List -choisi Mode +choisir(code) +frais() Int +comparer() Map }
    class Mode { <<interface>> +code String +possible(envoi) Boolean +frais(envoi) Int }
    class Relais
    class Velo
    class Camion
    Panier <|.. PanierModes
    PanierModes o--> "*" Mode
    Mode <|.. Relais
    Mode <|.. Velo
    Mode <|.. Camion
    Mode ..> Envoi
```

Rôles : `PanierModes` = Contexte, `Mode` = Stratégie, `Relais`/`Velo`/`Camion` = Stratégies concrètes.

```mermaid
sequenceDiagram
    actor C as Client
    participant P as PanierModes
    participant V as Velo
    participant K as Camion
    C->>P: choisir("VELO")
    C->>P: frais()
    P->>V: possible(envoi)
    V-->>P: true
    P->>V: frais(envoi)
    V-->>P: montant
    P-->>C: montant
    C->>P: ajouter(12)
    C->>P: frais()
    P->>V: possible(envoi)
    V-->>P: false
    P--xC: LivraisonImpossible
    C->>P: choisir("CAMION")
    C->>P: frais()
    P->>K: possible(envoi)
    K-->>P: true
    P->>K: frais(envoi)
    K-->>P: montant
    P-->>C: montant
```

Fichiers à supprimer : `situation-1/boutique/panier/PanierHistorique.kt`

```kotlin
// fichier : situation-1/boutique/livraison/Modes.kt
package boutique.livraison

interface Mode {
    val code: String
    fun possible(envoi: Envoi): Boolean = true
    fun frais(envoi: Envoi): Int
}

class Relais : Mode {
    override val code = "RELAIS"
    override fun frais(envoi: Envoi) = if (envoi.poidsKg <= 5) 350 else 600
}

class Velo : Mode {
    override val code = "VELO"
    override fun possible(envoi: Envoi) = envoi.poidsKg <= 10 && envoi.distanceKm <= 15
    override fun frais(envoi: Envoi) = 400 + 50 * envoi.distanceKm
}

class Camion : Mode {
    override val code = "CAMION"
    override fun frais(envoi: Envoi) = 800 + 20 * envoi.distanceKm + 10 * envoi.poidsKg
}
```

```kotlin
// fichier : situation-1/boutique/panier/PanierModes.kt
package boutique.panier

import boutique.livraison.Envoi
import boutique.livraison.LivraisonImpossible
import boutique.livraison.Mode
import boutique.livraison.ModeInconnu

class PanierModes(distanceKm: Int, private val modes: List<Mode>) : Panier {
    private var envoi = Envoi(0, distanceKm)
    private var choisi = modes.first()

    override fun ajouter(poidsKg: Int) {
        envoi = Envoi(envoi.poidsKg + poidsKg, envoi.distanceKm)
    }

    override fun choisir(code: String) {
        choisi = modes.find { it.code == code } ?: throw ModeInconnu(code)
    }

    override fun frais(): Int {
        if (!choisi.possible(envoi)) throw LivraisonImpossible(choisi.code)
        return choisi.frais(envoi)
    }

    override fun comparer(): Map<String, Int> =
        modes.filter { it.possible(envoi) }.associate { it.code to it.frais(envoi) }
}
```

```kotlin
// fichier : situation-1/boutique/configuration/Configuration.kt
package boutique.configuration

import boutique.livraison.Camion
import boutique.livraison.Relais
import boutique.livraison.Velo
import boutique.panier.Panier
import boutique.panier.PanierModes

fun creerPanier(distanceKm: Int): Panier = PanierModes(distanceKm, listOf(Relais(), Velo(), Camion()))
```

```kotlin
// test : situation-1/boutique/CorrectionTest.kt
package boutique

import boutique.configuration.creerPanier
import boutique.livraison.LivraisonImpossible
import boutique.livraison.ModeInconnu
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val panier = creerPanier(10)

    @Test
    fun `le relais est le mode par defaut et change de prix apres 5 kg`() {
        panier.ajouter(5)
        assertEquals(350, panier.frais())
        panier.ajouter(1)
        assertEquals(600, panier.frais())
    }

    @Test
    fun `le velo refuse plus de 10 kg`() {
        panier.choisir("VELO")
        panier.ajouter(10)
        assertEquals(900, panier.frais())
        panier.ajouter(1)
        assertThrows<LivraisonImpossible> { panier.frais() }
    }

    @Test
    fun `un code inconnu garde le choix precedent`() {
        panier.choisir("CAMION")
        assertThrows<ModeInconnu> { panier.choisir("FUSEE") }
        assertEquals(1000, panier.frais())
    }

    @Test
    fun `le comparatif ignore les modes impossibles et ne change rien`() {
        panier.ajouter(12)
        assertEquals(mapOf("RELAIS" to 600, "CAMION" to 1120), panier.comparer())
        assertEquals(600, panier.frais())
    }
}
```

**b. Choix techniques**

1. Une fonction suffirait si un mode n'était qu'un calcul : moins de fichiers, ajout très rapide. Ici un mode a aussi un **code** et une **restriction** : avec des fonctions, il faudrait trois listes parallèles, et on retrouve l'oubli décrit par le développeur. La classe garde tout ce qui concerne un mode au même endroit et porte un nom clair dans les diagrammes.
2. **Le mode.** La limite de 10 kg fait partie de la définition du vélo : si le panier la vérifie, il doit connaître chaque mode et être modifié pour chaque nouveau. Le panier garde seulement la décision commune : si c'est impossible, il lève l'exception.

**Pièges.** Le comparatif ne doit pas passer par `choisir`. Un mode impossible peut être choisi, c'est au moment des frais qu'il est refusé (R2).

---

# Situation 2 — État

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « la borne ne réagit pas pareil selon le moment » | le comportement dépend de l'état interne |
| le tableau actions × colonnes, avec des flèches | un automate : états et transitions |
| « Trois booléens, huit combinaisons » | état implicite à rendre explicite |

**Justification.** L'État modifie le comportement d'un objet quand son état interne change, comme si l'objet changeait de classe. Chaque colonne du tableau devient une classe ; la borne délègue à l'état courant.

**Patrons proches écartés**
- *Stratégie* : même structure, mais une stratégie est **choisie de l'extérieur** et ne connaît pas les autres. Ici personne ne choisit « en charge » : la borne y arrive par ses actions, et un état en déclenche un autre.
- *Commande* : on ne cherche pas à garder ni à annuler les actions.

```mermaid
classDiagram
    class Borne { <<interface>> }
    class BorneEtats { ~etat Etat +badger(carte) String +brancher() String +panne() +reparer() }
    class Etat { <<abstract>> +nom String +badger(b, carte) String +brancher(b) String +panne(b) +reparer(b) }
    class Libre
    class Identifiee { -carte }
    class EnCharge { -carte }
    class HorsService
    Borne <|.. BorneEtats
    BorneEtats o--> "1" Etat : état courant
    Etat <|-- Libre
    Etat <|-- Identifiee
    Etat <|-- EnCharge
    Etat <|-- HorsService
    Etat ..> BorneEtats : change l'état
```

Rôles : `BorneEtats` = Contexte, `Etat` = État, les quatre classes = États concrets.

```mermaid
sequenceDiagram
    actor U as Usager
    participant B as BorneEtats
    participant L as Libre
    participant I as Identifiee
    participant E as EnCharge
    U->>B: badger("A")
    B->>L: badger(b, "A")
    L->>B: etat = Identifiee("A")
    L-->>B: "Branchez le câble"
    B-->>U: "Branchez le câble"
    U->>B: brancher()
    B->>I: brancher(b)
    I->>B: etat = EnCharge("A")
    B-->>U: "Charge en cours"
    U->>B: badger("B")
    B->>E: badger(b, "B")
    E-->>B: "Carte refusée"
    B-->>U: "Carte refusée"
    U->>B: badger("A")
    B->>E: badger(b, "A")
    E->>B: etat = Libre
    B-->>U: "Charge terminée"
```

Fichiers à supprimer : `situation-2/recharge/borne/BorneHistorique.kt`

```kotlin
// fichier : situation-2/recharge/borne/BorneEtats.kt
package recharge.borne

class BorneEtats : Borne {
    internal var etat: Etat = Libre()

    override fun badger(carte: String) = etat.badger(this, carte)
    override fun brancher() = etat.brancher(this)
    override fun panne() = etat.panne(this)
    override fun reparer() = etat.reparer(this)
    override fun affichage() = etat.nom
}

abstract class Etat(val nom: String) {
    abstract fun badger(b: BorneEtats, carte: String): String
    abstract fun brancher(b: BorneEtats): String
    open fun panne(b: BorneEtats) { b.etat = HorsService() }
    open fun reparer(b: BorneEtats) {}
}

class Libre : Etat("LIBRE") {
    override fun badger(b: BorneEtats, carte: String): String {
        b.etat = Identifiee(carte)
        return "Branchez le câble"
    }
    override fun brancher(b: BorneEtats) = "Badgez d'abord"
}

class Identifiee(private val carte: String) : Etat("IDENTIFIEE") {
    override fun badger(b: BorneEtats, carte: String) = "Déjà identifié"
    override fun brancher(b: BorneEtats): String {
        b.etat = EnCharge(carte)
        return "Charge en cours"
    }
}

class EnCharge(private val carte: String) : Etat("EN CHARGE") {
    override fun badger(b: BorneEtats, carte: String): String {
        if (carte != this.carte) return "Carte refusée"
        b.etat = Libre()
        return "Charge terminée"
    }
    override fun brancher(b: BorneEtats) = "Câble déjà branché"
}

class HorsService : Etat("HORS SERVICE") {
    override fun badger(b: BorneEtats, carte: String) = "Borne hors service"
    override fun brancher(b: BorneEtats) = "Borne hors service"
    override fun panne(b: BorneEtats) {}
    override fun reparer(b: BorneEtats) { b.etat = Libre() }
}
```

```kotlin
// fichier : situation-2/recharge/configuration/Configuration.kt
package recharge.configuration

import recharge.borne.Borne
import recharge.borne.BorneEtats

fun creerBorne(): Borne = BorneEtats()
```

```kotlin
// test : situation-2/recharge/CorrectionTest.kt
package recharge

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import recharge.configuration.creerBorne

class CorrectionTest {
    private val borne = creerBorne()

    @Test
    fun `une charge complete revient a libre`() {
        assertEquals("Branchez le câble", borne.badger("A"))
        assertEquals("Déjà identifié", borne.badger("A"))
        assertEquals("Charge en cours", borne.brancher())
        assertEquals("EN CHARGE", borne.affichage())
        assertEquals("Charge terminée", borne.badger("A"))
        assertEquals("LIBRE", borne.affichage())
    }

    @Test
    fun `une autre carte ne peut pas arreter la charge`() {
        borne.badger("A")
        borne.brancher()
        assertEquals("Carte refusée", borne.badger("B"))
        assertEquals("Câble déjà branché", borne.brancher())
        assertEquals("EN CHARGE", borne.affichage())
    }

    @Test
    fun `on ne branche pas sans badger`() {
        assertEquals("Badgez d'abord", borne.brancher())
        assertEquals("LIBRE", borne.affichage())
    }

    @Test
    fun `apres une panne pendant la charge la borne repart libre`() {
        borne.badger("A")
        borne.brancher()
        borne.panne()
        assertEquals("Borne hors service", borne.badger("A"))
        borne.reparer()
        assertEquals("LIBRE", borne.affichage())
        assertEquals("Branchez le câble", borne.badger("B"))
    }

    @Test
    fun `reparer une borne qui marche ne change rien`() {
        borne.badger("A")
        borne.reparer()
        assertEquals("IDENTIFIEE", borne.affichage())
    }
}
```

**b. Choix techniques**

1. **L'état courant.** Il connaît la règle (« en charge + même carte → libre »), donc la transition est au même endroit que la réaction, et la borne reste une simple délégation. Coût : les états se connaissent entre eux. Laisser la borne décider regroupe toutes les transitions, mais ramène un `when` à relire à chaque ajout.
2. Avec l'`enum`, ajouter « réservée » oblige à modifier **chaque** `when`, et la carte reste un attribut de la borne qui n'a de sens que dans deux cas sur quatre. Avec les classes, on ajoute une classe et on change la transition qui y mène ; la carte n'existe que dans les états qui en ont besoin, c'est ce qui corrige le défaut du technicien. L'`enum` suffit avec peu d'états, peu d'actions et des règles qui ne bougent plus.

**Pièges.** La carte passe d'un état à l'autre par le constructeur : pas de valeur oubliée. Le `if (carte != this.carte)` est permis, il ne teste pas l'état.

---

# Situation 3 — Composite + Itérateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Une aile contient des salles et parfois d'autres ailes » | arborescence → Composite |
| « on doit pouvoir lui demander sa durée de la même façon » | traiter le groupe comme l'individu → Composite |
| « veut juste l'œuvre suivante », « n'a pas à savoir s'il y a des listes » | parcourir sans connaître la représentation interne → Itérateur |
| « elles se volent les œuvres » | la position doit être dans un objet séparé → Itérateur |
| « d'autres façons de parcourir » | un itérateur par parcours → Itérateur |

**Justification.** Le Composite agence œuvres, salles et ailes en arbre derrière une interface unique. L'Itérateur sort le parcours de la structure et garde sa propre position.

**Patrons proches écartés**
- *Visiteur* : il applique un **traitement** par type d'élément à toute la structure d'un coup. Ici c'est l'appelant qui avance, pas à pas.
- *Décorateur* : une aile contient plusieurs enfants, elle n'enrichit pas un seul objet.

```mermaid
classDiagram
    class Element { <<interface>> +duree() Int +oeuvres() Iterator }
    class Oeuvre { +titre +minutes }
    class Lieu { -nom -passage Int -contenu List +ajouter(e) Lieu }
    class Iterator { <<interface>> +hasNext() Boolean +next() Oeuvre }
    class ParcoursLieu { -rang Int -courant Iterator }
    class ParcoursExpress { -source Iterator -prochaine Oeuvre }
    class MuseePlan { -racine Element +audioguide(parcours) Audioguide }
    Element <|.. Oeuvre
    Element <|.. Lieu
    Lieu o--> "*" Element
    Iterator <|.. ParcoursLieu
    Iterator <|.. ParcoursExpress
    Lieu ..> ParcoursLieu : crée
    ParcoursExpress o--> Iterator
    MuseePlan --> Element
```

Rôles : `Element` = Composant et Collection, `Oeuvre` = Feuille, `Lieu` = Composite et Collection concrète, `Iterator` = Itérateur, `ParcoursLieu`/`ParcoursExpress` = Itérateurs concrets. Écrire deux classes `Aile` et `Salle` est accepté, tout comme une interface d'itérateur à toi.

```mermaid
sequenceDiagram
    participant G as Audioguide
    participant PA as parcoursAile
    participant S as salle
    participant PS as parcoursSalle
    G->>PA: hasNext()
    PA->>S: oeuvres()
    S->>PS: new
    S-->>PA: parcoursSalle
    PA->>PS: hasNext()
    PS-->>PA: true
    PA-->>G: true
    G->>PA: next()
    PA->>PS: next()
    PS-->>PA: Vénus
    PA-->>G: Vénus
    G->>PA: hasNext()
    PA->>PS: hasNext()
    PS-->>PA: true
    PA-->>G: true
    G->>PA: next()
    PA->>PS: next()
    PS-->>PA: Portrait
    PA-->>G: Portrait
```

Fichiers à supprimer : `situation-3/musee/accueil/MuseeHistorique.kt`

```kotlin
// fichier : situation-3/musee/plan/Plan.kt
package musee.plan

interface Element {
    fun duree(): Int
    fun oeuvres(): Iterator<Oeuvre>
}

class Oeuvre(val titre: String, val minutes: Int) : Element {
    override fun duree() = minutes
    override fun oeuvres() = listOf(this).iterator()
}

/** Musée, aile ou salle : seul le temps de marche change. */
open class Lieu(val nom: String, private val passage: Int) : Element {
    private val contenu = mutableListOf<Element>()

    fun ajouter(e: Element): Lieu {
        contenu.add(e)
        return this
    }

    override fun duree() = passage + contenu.sumOf { it.duree() }
    override fun oeuvres(): Iterator<Oeuvre> = ParcoursLieu(contenu)
}

class Salle(nom: String) : Lieu(nom, 1)

class Aile(nom: String) : Lieu(nom, 2)
```

```kotlin
// fichier : situation-3/musee/plan/Parcours.kt
package musee.plan

/** Enchaîne les parcours de chaque élément contenu. */
class ParcoursLieu(private val contenu: List<Element>) : Iterator<Oeuvre> {
    private var rang = 0
    private var courant = listOf<Oeuvre>().iterator()

    override fun hasNext(): Boolean {
        while (!courant.hasNext() && rang < contenu.size) {
            courant = contenu[rang].oeuvres()
            rang++
        }
        return courant.hasNext()
    }

    override fun next(): Oeuvre {
        if (!hasNext()) throw NoSuchElementException()
        return courant.next()
    }
}

/** Saute les œuvres trop longues. */
class ParcoursExpress(private val source: Iterator<Oeuvre>) : Iterator<Oeuvre> {
    private var prochaine: Oeuvre? = null

    override fun hasNext(): Boolean {
        while (prochaine == null && source.hasNext()) {
            val o = source.next()
            if (o.minutes <= 3) prochaine = o
        }
        return prochaine != null
    }

    override fun next(): Oeuvre {
        if (!hasNext()) throw NoSuchElementException()
        val o = prochaine!!
        prochaine = null
        return o
    }
}
```

```kotlin
// fichier : situation-3/musee/plan/Donnees.kt
package musee.plan

fun planDuMusee(): Element {
    val dessins = Aile("Dessins").ajouter(Salle("2").ajouter(Oeuvre("Étude", 1)))
    val salle1 = Salle("1").ajouter(Oeuvre("Vénus", 4)).ajouter(Oeuvre("Portrait", 2))
    return Lieu("Musée", 0)
        .ajouter(Aile("Renaissance").ajouter(salle1).ajouter(dessins))
        .ajouter(Salle("Accueil").ajouter(Oeuvre("Fresque", 8)))
        .ajouter(Salle("Travaux"))
}
```

```kotlin
// fichier : situation-3/musee/accueil/MuseePlan.kt
package musee.accueil

import musee.plan.Element
import musee.plan.Oeuvre
import musee.plan.ParcoursExpress

class MuseePlan(private val racine: Element) : Musee {
    override fun duree() = racine.duree()

    override fun audioguide(parcours: String): Audioguide = when (parcours) {
        "PLAN" -> Guide(racine.oeuvres())
        "EXPRESS" -> Guide(ParcoursExpress(racine.oeuvres()))
        else -> throw IllegalArgumentException("Parcours inconnu : $parcours")
    }
}

class Guide(private val oeuvres: Iterator<Oeuvre>) : Audioguide {
    override fun suivante(): String? = if (oeuvres.hasNext()) oeuvres.next().titre else null
}
```

```kotlin
// fichier : situation-3/musee/configuration/Configuration.kt
package musee.configuration

import musee.accueil.Musee
import musee.accueil.MuseePlan
import musee.plan.planDuMusee

fun creerMusee(): Musee = MuseePlan(planDuMusee())
```

```kotlin
// test : situation-3/musee/CorrectionTest.kt
package musee

import kotlin.test.assertEquals
import kotlin.test.assertNull
import musee.configuration.creerMusee
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val musee = creerMusee()

    @Test
    fun `la duree additionne oeuvres salles et ailes`() {
        assertEquals(23, musee.duree())
    }

    @Test
    fun `le parcours complet suit le plan et finit par null`() {
        val guide = musee.audioguide("PLAN")
        assertEquals(listOf("Vénus", "Portrait", "Étude", "Fresque"), List(4) { guide.suivante() })
        assertNull(guide.suivante())
        assertNull(guide.suivante())
    }

    @Test
    fun `le parcours express saute les oeuvres longues`() {
        val guide = musee.audioguide("EXPRESS")
        assertEquals(listOf("Portrait", "Étude", null), List(3) { guide.suivante() })
    }

    @Test
    fun `deux audioguides avancent separement`() {
        val a = musee.audioguide("PLAN")
        val b = musee.audioguide("PLAN")
        a.suivante()
        assertEquals("Portrait", a.suivante())
        assertEquals("Vénus", b.suivante())
    }

    @Test
    fun `un parcours inconnu est refuse`() {
        assertThrows<IllegalArgumentException> { musee.audioguide("NUIT") }
    }
}
```

**b. Choix techniques**

1. La liste est plus simple et suffit pour un petit musée figé. Mais elle recopie toutes les œuvres dès le départ, elle devient fausse si le plan change, et chaque parcours demande une nouvelle liste. L'itérateur calcule l'œuvre suivante à la demande et ajoute un parcours sans toucher au plan. Coût : un code plus délicat, surtout `hasNext`.
2. **Dans l'itérateur.** Chaque audioguide a le sien, donc deux parcours simultanés ne se gênent pas. Dans le musée ou dans l'aile, la position serait partagée : c'est le défaut actuel.

**Pièges.** `hasNext()` peut être appelé plusieurs fois sans avancer. Une salle vide au milieu ou à la fin ne doit pas arrêter le parcours. Détail du calcul : 15 min d'œuvres + 4 salles + 2 ailes × 2 = 23.

---

# Situation 4 — Abstract Factory + Singleton

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « trois morceaux », « aux couleurs du pays » | les constituants d'un objet, en familles → Abstract Factory |
| « doivent toujours aller ensemble », « impossible de mélanger » | cohérence d'une famille → Abstract Factory |
| « L'Italie et le Portugal arrivent » | ajouter une famille entière → Abstract Factory |
| « le même pour toute la mairie, quel que soit le guichet » | une seule instance → Singleton |
| « même si on ouvre un guichet au milieu de la journée » | accessible partout, sans la transmettre → Singleton |

**Justification.** L'Abstract Factory coordonne la création d'objets d'une même famille : on choisit une fabrique par pays, et tous les morceaux viennent d'elle. Le Singleton garantit que tous les guichets utilisent la même instance du registre.

**Patrons proches écartés**
- *Factory* : elle crée **un** type d'objet à la fois. Avec trois factories séparées (en-têtes, corps, cachets), rien n'empêche de demander un en-tête espagnol et un cachet français.
- *Builder* : il monte un objet complexe **étape par étape**. Ici les étapes sont fixes, c'est la famille des morceaux qui varie.
- *Prototype* : aucun certificat existant n'est copié.

```mermaid
classDiagram
    class FabriqueCertificat { <<interface>> +entete() Entete +corps(nom) Corps +cachet(numero) Cachet }
    class FabriqueFrance
    class FabriqueAllemagne
    class FabriqueEspagne
    class Entete { <<interface>> +texte() String }
    class Corps { <<interface>> +texte() String }
    class Cachet { <<interface>> +texte() String }
    class GuichetCertificats { -fabriques Map +delivrer(pays, nom) String }
    class Registre { <<singleton>> -numero Int +suivant() Int }
    FabriqueCertificat <|.. FabriqueFrance
    FabriqueCertificat <|.. FabriqueAllemagne
    FabriqueCertificat <|.. FabriqueEspagne
    GuichetCertificats o--> "*" FabriqueCertificat
    GuichetCertificats ..> Registre
    FabriqueAllemagne ..> EnteteAllemand : crée
    FabriqueAllemagne ..> CorpsAllemand : crée
    FabriqueAllemagne ..> CachetAllemand : crée
    Entete <|.. EnteteAllemand
    Corps <|.. CorpsAllemand
    Cachet <|.. CachetAllemand
```

(Les produits français et espagnols suivent le même modèle.)

Rôles : `FabriqueCertificat` = Fabrique abstraite, fabriques par pays = Fabriques concrètes, `Entete`/`Corps`/`Cachet` = Produits abstraits, `GuichetCertificats` = Client, `Registre` = Singleton.

```mermaid
sequenceDiagram
    actor A as Agent
    participant G as GuichetCertificats
    participant F as FabriqueAllemagne
    participant R as Registre
    A->>G: delivrer("DE", "Léa")
    G->>G: choisit la fabrique "DE"
    G->>F: entete()
    F-->>G: EnteteAllemand
    G->>F: corps("Léa")
    F-->>G: CorpsAllemand
    G->>R: suivant()
    R-->>G: 12
    G->>F: cachet(12)
    F-->>G: CachetAllemand
    G->>G: texte() de chaque morceau
    G-->>A: certificat complet
```

Fichiers à supprimer : `situation-4/mairie/guichet/GuichetHistorique.kt`

```kotlin
// fichier : situation-4/mairie/certificat/Fabriques.kt
package mairie.certificat

interface Entete { fun texte(): String }
interface Corps { fun texte(): String }
interface Cachet { fun texte(): String }

interface FabriqueCertificat {
    fun entete(): Entete
    fun corps(nom: String): Corps
    fun cachet(numero: Int): Cachet
}

class EnteteFrancais : Entete { override fun texte() = "RÉPUBLIQUE FRANÇAISE" }
class CorpsFrancais(private val nom: String) : Corps { override fun texte() = "Je certifie que $nom réside ici." }
class CachetFrancais(private val numero: Int) : Cachet { override fun texte() = "Cachet n° $numero" }

class FabriqueFrance : FabriqueCertificat {
    override fun entete() = EnteteFrancais()
    override fun corps(nom: String) = CorpsFrancais(nom)
    override fun cachet(numero: Int) = CachetFrancais(numero)
}

class EnteteAllemand : Entete { override fun texte() = "BUNDESREPUBLIK DEUTSCHLAND" }
class CorpsAllemand(private val nom: String) : Corps { override fun texte() = "Hiermit wird bescheinigt: $nom wohnt hier." }
class CachetAllemand(private val numero: Int) : Cachet { override fun texte() = "Siegel Nr. $numero" }

class FabriqueAllemagne : FabriqueCertificat {
    override fun entete() = EnteteAllemand()
    override fun corps(nom: String) = CorpsAllemand(nom)
    override fun cachet(numero: Int) = CachetAllemand(numero)
}

class EnteteEspagnol : Entete { override fun texte() = "REINO DE ESPAÑA" }
class CorpsEspagnol(private val nom: String) : Corps { override fun texte() = "Certifico que $nom reside aquí." }
class CachetEspagnol(private val numero: Int) : Cachet { override fun texte() = "Sello núm. $numero" }

class FabriqueEspagne : FabriqueCertificat {
    override fun entete() = EnteteEspagnol()
    override fun corps(nom: String) = CorpsEspagnol(nom)
    override fun cachet(numero: Int) = CachetEspagnol(numero)
}
```

```kotlin
// fichier : situation-4/mairie/guichet/GuichetCertificats.kt
package mairie.guichet

import mairie.certificat.FabriqueCertificat

object Registre {
    private var numero = 0

    @Synchronized
    fun suivant(): Int {
        numero++
        return numero
    }
}

class GuichetCertificats(private val fabriques: Map<String, FabriqueCertificat>) : Guichet {
    override fun delivrer(pays: String, nom: String): String {
        val fabrique = fabriques[pays] ?: throw PaysInconnu(pays)
        val entete = fabrique.entete()
        val corps = fabrique.corps(nom)
        val cachet = fabrique.cachet(Registre.suivant())
        return "${entete.texte()}\n${corps.texte()}\n${cachet.texte()}"
    }
}
```

```kotlin
// fichier : situation-4/mairie/configuration/Configuration.kt
package mairie.configuration

import mairie.certificat.FabriqueAllemagne
import mairie.certificat.FabriqueEspagne
import mairie.certificat.FabriqueFrance
import mairie.guichet.Guichet
import mairie.guichet.GuichetCertificats

fun creerGuichet(): Guichet = GuichetCertificats(
    mapOf("FR" to FabriqueFrance(), "DE" to FabriqueAllemagne(), "ES" to FabriqueEspagne())
)
```

```kotlin
// test : situation-4/mairie/CorrectionTest.kt
package mairie

import java.util.Collections
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import mairie.configuration.creerGuichet
import mairie.guichet.Guichet
import mairie.guichet.PaysInconnu
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private fun numero(g: Guichet) = g.delivrer("FR", "Léa").substringAfterLast(" ").toInt()

    @Test
    fun `les trois morceaux viennent du meme pays`() {
        val lignes = creerGuichet().delivrer("ES", "Léa").split("\n")
        assertEquals(3, lignes.size)
        assertEquals("REINO DE ESPAÑA", lignes[0])
        assertEquals("Certifico que Léa reside aquí.", lignes[1])
        assertTrue(lignes[2].startsWith("Sello núm. "))
    }

    @Test
    fun `deux guichets partagent la meme numerotation`() {
        val premier = numero(creerGuichet())
        assertEquals(premier + 1, numero(creerGuichet()))
    }

    @Test
    fun `un pays inconnu ne consomme pas de numero`() {
        val guichet = creerGuichet()
        val avant = numero(guichet)
        assertThrows<PaysInconnu> { guichet.delivrer("IT", "Léa") }
        assertEquals(avant + 1, numero(guichet))
    }

    @Test
    fun `aucun doublon quand les guichets travaillent en parallele`() {
        val numeros = Collections.synchronizedList(mutableListOf<Int>())
        val fils = List(8) { thread { val g = creerGuichet(); repeat(500) { numeros.add(numero(g)) } } }
        for (f in fils) f.join()
        assertEquals(4000, numeros.toSet().size)
    }
}
```

**b. Choix techniques**

1. Le Singleton (`object`) garantit l'unicité : personne ne peut créer un second registre par erreur, et on n'a rien à transmettre. Mais la dépendance est **cachée** dans le code, et l'état reste d'un test à l'autre : on ne peut pas supposer que le premier numéro est 1, il faut comparer deux numéros. Passer l'objet au constructeur rend la dépendance visible et permet un registre neuf par test, mais rien n'empêche alors d'en créer deux. Les deux réponses sont défendables ; l'important est de citer les tests.
2. Un pays : quatre classes nouvelles (trois morceaux, une fabrique) et une ligne dans `Configuration.kt`, aucune classe existante modifiée. Une signature : l'interface de la fabrique **et toutes** les fabriques changent. Conclusion : l'Abstract Factory est un bon choix quand on ajoute des **familles**, un mauvais quand on ajoute souvent des **types de produits**.

**Pièges.** Demander le numéro **après** avoir vérifié le pays (R3). Sans `@Synchronized`, `numero++` perd des numéros quand deux guichets travaillent ensemble.
