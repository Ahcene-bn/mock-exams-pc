# Corrigé — Examen blanc 07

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

# Situation 1 — Itérateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Je veux juste le message suivant » | parcourir élément par élément |
| « Qu'il y ait des pages, une liste ou autre chose, cela ne me regarde pas » | sans connaître la représentation interne |
| « ce que l'un a lu, l'autre ne le voit plus » | la position doit être propre à chaque parcours |
| « plusieurs façons de lire » | plusieurs itérateurs sur la même collection |

**Justification.** L'Itérateur parcourt une collection sans dévoiler sa représentation interne. La position et le chargement des pages vivent dans l'itérateur, pas dans le fil.

**Patrons proches écartés**
- *Proxy* : le chargement à la demande y fait penser, mais il garde la même interface que l'objet réel. Ici on transforme des pages en suite de messages.
- *Visiteur* : il applique un traitement à toute la structure ; ici c'est l'écran qui avance quand il veut.
- *Observateur* : le serveur ne prévient personne, c'est l'écran qui demande.

```mermaid
classDiagram
    class Fil { <<interface>> +lecture(mode) Lecture }
    class FilServeur { -serveur Serveur }
    class Lecture { <<interface>> +suivant() Message }
    class LectureTout { -serveur -numero Int -page List -position Int -finie Boolean }
    class LectureImportant { -source Lecture }
    Fil <|.. FilServeur
    Lecture <|.. LectureTout
    Lecture <|.. LectureImportant
    FilServeur ..> Lecture : crée
    LectureTout --> Serveur
    LectureImportant o--> Lecture : source
```

Rôles : `Fil` = Collection, `FilServeur` = Collection concrète, `Lecture` = Itérateur, `LectureTout`/`LectureImportant` = Itérateurs concrets. Utiliser en plus `Iterator<Message>` de Kotlin est accepté.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant F as FilServeur
    participant L as LectureTout
    participant S as Serveur
    E->>F: lecture("TOUT")
    F->>L: new
    F-->>E: lecture
    E->>L: suivant()
    L->>S: page(0)
    S-->>L: [message 1]
    L-->>E: message 1
    E->>L: suivant()
    loop tant que la page est finie
        L->>S: page(1)
        S-->>L: [message 2, message 3]
    end
    L-->>E: message 2
```

Fichiers à supprimer : `situation-1/fil/lecture/FilHistorique.kt`

```kotlin
// fichier : situation-1/fil/lecture/Lectures.kt
package fil.lecture

import fil.serveur.Message
import fil.serveur.Serveur

class FilServeur(private val serveur: Serveur) : Fil {
    override fun lecture(mode: String): Lecture = when (mode) {
        "TOUT" -> LectureTout(serveur)
        "IMPORTANT" -> LectureImportant(LectureTout(serveur))
        else -> throw IllegalArgumentException("Mode inconnu : $mode")
    }
}

class LectureTout(private val serveur: Serveur) : Lecture {
    private var numero = 0
    private var page = listOf<Message>()
    private var position = 0
    private var finie = false

    override fun suivant(): Message? {
        while (!finie && position == page.size) {
            val nouvelle = serveur.page(numero)
            if (nouvelle == null) {
                finie = true
            } else {
                page = nouvelle
                position = 0
                numero++
            }
        }
        if (finie) return null
        val message = page[position]
        position++
        return message
    }
}

class LectureImportant(private val source: Lecture) : Lecture {
    override fun suivant(): Message? {
        var message = source.suivant()
        while (message != null && !message.important) message = source.suivant()
        return message
    }
}
```

```kotlin
// fichier : situation-1/fil/configuration/Configuration.kt
package fil.configuration

import fil.lecture.Fil
import fil.lecture.FilServeur
import fil.serveur.Serveur

fun creerFil(serveur: Serveur): Fil = FilServeur(serveur)
```

```kotlin
// test : situation-1/fil/CorrectionTest.kt
package fil

import fil.configuration.creerFil
import fil.serveur.Message
import fil.serveur.Serveur
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val a = Message("a", false)
    private val b = Message("b", true)
    private val c = Message("c", true)
    private val serveur = Serveur(listOf(listOf(a, b), listOf(), listOf(c)))
    private val fil = creerFil(serveur)

    @Test
    fun `les pages ne sont demandees qu au besoin`() {
        val l = fil.lecture("TOUT")
        assertEquals(0, serveur.demandes)
        l.suivant()
        l.suivant()
        assertEquals(1, serveur.demandes)
        assertEquals(c, l.suivant())
        assertEquals(3, serveur.demandes)
    }

    @Test
    fun `la fin rend null sans redemander`() {
        val l = fil.lecture("TOUT")
        assertEquals(listOf(a, b, c), List(3) { l.suivant() })
        assertNull(l.suivant())
        assertNull(l.suivant())
        assertEquals(4, serveur.demandes)
    }

    @Test
    fun `la lecture importante saute les autres messages`() {
        val l = fil.lecture("IMPORTANT")
        assertEquals(listOf(b, c, null), List(3) { l.suivant() })
    }

    @Test
    fun `deux lectures sont independantes`() {
        val l1 = fil.lecture("TOUT")
        val l2 = fil.lecture("TOUT")
        l1.suivant()
        assertEquals(b, l1.suivant())
        assertEquals(a, l2.suivant())
    }

    @Test
    fun `un mode inconnu est refuse`() {
        assertThrows<IllegalArgumentException> { fil.lecture("AMIS") }
    }
}
```

**b. Choix techniques**

1. **Au moment où l'on veut le message d'après** : aucune page inutile si l'utilisateur s'arrête, c'est ce que demande R2. Charger dès la dernière ligne lue rend le défilement plus fluide (la page est prête), mais dépense une demande qui ne servira peut-être jamais. Le premier choix économise, le second anticipe.
2. **Une autre classe.** Avec un booléen, puis un deuxième pour les amis, la boucle déjà délicate des pages se remplit de cas. `LectureImportant` ne connaît pas le serveur : elle se teste avec une fausse source et se combine avec d'autres filtres. Coût : un petit objet de plus. Cette classe ressemble à un Décorateur, le remarquer est un plus.

**Pièges.** Une page vide au milieu demande une **boucle**, pas un `if`. Il faut retenir que c'est fini pour ne pas redemander (R4).

---

# Situation 2 — Abstract Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « une énigme, une porte et des indices » | plusieurs types de produits |
| « Tout doit venir du même thème » | une **famille** d'objets assortis |
| « Le thème pirates arrive en juin » | ajouter une famille entière |
| « La partie se moque du thème » | le client ne connaît que des interfaces |

**Justification.** L'Abstract Factory se focalise sur la création d'objets de la même famille. La partie reçoit **une** fabrique et lui demande tous ses éléments, maintenant et plus tard : le mélange devient impossible.

**Patrons proches écartés**
- *Factory* : elle ne crée qu'un type d'objet à la fois. Voir la question b1.
- *Builder* : on ne monte pas un objet unique étape par étape. Il rend l'objet à la fin ; ici chaque élément est rendu tout de suite.
- *Stratégie* : le thème ne change pas une façon de calculer, il fournit des objets.

```mermaid
classDiagram
    class FabriqueTheme { <<interface>> +enigme() Enigme +porte() Porte +indice(numero) Indice }
    class FabriquePharaon
    class FabriqueStation
    class Enigme { <<interface>> +question() String }
    class Porte { <<interface>> +ouvrir(reponse) Boolean }
    class Indice { <<interface>> +texte() String }
    class PartieTheme { -fabrique FabriqueTheme -enigme -porte -indices Int }
    class OrganisateurThemes { -themes Map }
    FabriqueTheme <|.. FabriquePharaon
    FabriqueTheme <|.. FabriqueStation
    Enigme <|.. EnigmePharaon
    Enigme <|.. EnigmeStation
    Porte <|.. PortePierre
    Porte <|.. Sas
    Indice <|.. Papyrus
    Indice <|.. Hologramme
    FabriquePharaon ..> EnigmePharaon
    FabriquePharaon ..> PortePierre
    FabriquePharaon ..> Papyrus
    FabriqueStation ..> EnigmeStation
    FabriqueStation ..> Sas
    FabriqueStation ..> Hologramme
    PartieTheme --> FabriqueTheme
    OrganisateurThemes o--> "*" FabriqueTheme
```

Rôles : `FabriqueTheme` = Fabrique abstraite, `FabriquePharaon`/`FabriqueStation` = Fabriques concrètes, `Enigme`/`Porte`/`Indice` = Produits abstraits, les six autres = Produits concrets, `PartieTheme` = Client.

```mermaid
sequenceDiagram
    actor J as Joueuse
    participant O as OrganisateurThemes
    participant P as PartieTheme
    participant F as FabriqueStation
    participant S as Sas
    participant H as Hologramme
    J->>O: preparer("STATION")
    O->>P: new (fabriqueStation)
    P->>F: enigme()
    F-->>P: EnigmeStation
    P->>F: porte()
    F->>S: new
    F-->>P: sas
    O-->>J: partie
    J->>P: indice()
    P->>F: indice(1)
    F->>H: new (1)
    F-->>P: hologramme
    P->>H: texte()
    H-->>P: "Hologramme 1 : moins de 400"
    P-->>J: "Hologramme 1 : moins de 400"
    J->>P: repondre("384")
    P->>S: ouvrir("384")
    S-->>P: true
    P-->>J: true
```

Fichiers à supprimer : `situation-2/evasion/jeu/OrganisateurHistorique.kt`

```kotlin
// fichier : situation-2/evasion/themes/Themes.kt
package evasion.themes

interface Enigme { fun question(): String }
interface Porte { fun ouvrir(reponse: String): Boolean }
interface Indice { fun texte(): String }

interface FabriqueTheme {
    fun enigme(): Enigme
    fun porte(): Porte
    fun indice(numero: Int): Indice
}

class EnigmePharaon : Enigme { override fun question() = "Quel animal garde les pyramides ?" }
class PortePierre : Porte { override fun ouvrir(reponse: String) = reponse.lowercase() == "sphinx" }
class Papyrus(private val numero: Int) : Indice { override fun texte() = "Papyrus $numero : corps de lion" }

class FabriquePharaon : FabriqueTheme {
    override fun enigme() = EnigmePharaon()
    override fun porte() = PortePierre()
    override fun indice(numero: Int) = Papyrus(numero)
}

class EnigmeStation : Enigme { override fun question() = "Distance Terre-Lune, en milliers de km ?" }
class Sas : Porte {
    override fun ouvrir(reponse: String): Boolean {
        val nombre = reponse.toIntOrNull() ?: return false
        return nombre in 379..389
    }
}
class Hologramme(private val numero: Int) : Indice { override fun texte() = "Hologramme $numero : moins de 400" }

class FabriqueStation : FabriqueTheme {
    override fun enigme() = EnigmeStation()
    override fun porte() = Sas()
    override fun indice(numero: Int) = Hologramme(numero)
}
```

```kotlin
// fichier : situation-2/evasion/jeu/PartieTheme.kt
package evasion.jeu

import evasion.themes.FabriqueTheme

class PartieTheme(private val fabrique: FabriqueTheme) : Partie {
    private val enigme = fabrique.enigme()
    private val porte = fabrique.porte()
    private var indices = 0

    override fun question() = enigme.question()
    override fun repondre(reponse: String) = porte.ouvrir(reponse)

    override fun indice(): String {
        if (indices == 3) throw PlusDIndice()
        indices++
        return fabrique.indice(indices).texte()
    }
}

class OrganisateurThemes(private val themes: Map<String, FabriqueTheme>) : Organisateur {
    override fun preparer(theme: String): Partie = PartieTheme(themes[theme] ?: throw ThemeInconnu(theme))
}
```

```kotlin
// fichier : situation-2/evasion/configuration/Configuration.kt
package evasion.configuration

import evasion.jeu.Organisateur
import evasion.jeu.OrganisateurThemes
import evasion.themes.FabriquePharaon
import evasion.themes.FabriqueStation

fun creerOrganisateur(): Organisateur =
    OrganisateurThemes(mapOf("PHARAON" to FabriquePharaon(), "STATION" to FabriqueStation()))
```

```kotlin
// test : situation-2/evasion/CorrectionTest.kt
package evasion

import evasion.configuration.creerOrganisateur
import evasion.jeu.PlusDIndice
import evasion.jeu.ThemeInconnu
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val organisateur = creerOrganisateur()

    @Test
    fun `la porte du pharaon comprend un mot`() {
        val partie = organisateur.preparer("PHARAON")
        assertTrue(partie.repondre("SPHINX"))
        assertFalse(partie.repondre("384"))
    }

    @Test
    fun `le sas comprend un nombre avec une tolerance`() {
        val partie = organisateur.preparer("STATION")
        assertEquals("Distance Terre-Lune, en milliers de km ?", partie.question())
        assertTrue(partie.repondre("379"))
        assertTrue(partie.repondre("389"))
        assertFalse(partie.repondre("390"))
        assertFalse(partie.repondre("sphinx"))
    }

    @Test
    fun `les indices restent dans le theme et s arretent a trois`() {
        val partie = organisateur.preparer("STATION")
        assertEquals("Hologramme 1 : moins de 400", partie.indice())
        partie.indice()
        assertEquals("Hologramme 3 : moins de 400", partie.indice())
        assertThrows<PlusDIndice> { partie.indice() }
        assertEquals("Papyrus 1 : corps de lion", organisateur.preparer("PHARAON").indice())
    }

    @Test
    fun `un theme inconnu est refuse`() {
        assertThrows<ThemeInconnu> { organisateur.preparer("PIRATES") }
    }
}
```

**b. Choix techniques**

1. Il suffit qu'un des trois appels reçoive un autre nom, ou qu'une des trois classes oublie le thème, pour obtenir l'énigme de la station avec la porte des pharaons : rien ne lie les trois choix. Dans notre solution, le thème est choisi **une seule fois**, en donnant une fabrique à la partie. Elle n'a plus aucun moyen de demander un élément d'un autre thème, même pour un indice créé dix minutes plus tard.
2. Elle suffirait si les thèmes ne différaient que par des **valeurs** (textes, réponse exacte). Ici les portes ont un **comportement** différent : l'une ignore les majuscules, l'autre accepte un intervalle. On devrait ajouter des paramètres et des `if` à chaque thème original.

**Pièges.** `"beaucoup".toInt()` lève une exception : `toIntOrNull` respecte R3. La partie garde la fabrique, car des indices sont créés plus tard.

---

# Situation 3 — Commande + Prototype

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Chaque action doit pouvoir s'annuler, dans l'ordre inverse, autant qu'on veut » | actions gardées dans un historique → Commande |
| « une dizaine d'actions nouvelles » | une classe par action → Commande |
| « exactement comme avant : même sorte » | garder une copie de la table, avec sa classe → Prototype |
| « Vous me faites un double » | créer à partir d'un objet existant → Prototype |
| « il bouge aussi dans l'original » | copie superficielle à éviter → Prototype |

**Justification.** La Commande fait de chaque action un objet autonome que l'on annule. Le Prototype permet de copier une table sans connaître sa classe : la commande garde un clone avant d'agir, et la variante est un clone du plan. Refactoring Guru cite ce mélange : le Prototype aide à sauvegarder des copies dans l'historique des commandes.

**Patrons proches écartés**
- *Mémento* (en plus dans le cours) : c'est l'autre façon d'enregistrer l'état. Le cours précise que le Prototype peut le remplacer quand l'objet est simple à copier, ce qui est le cas. Il reste une réponse acceptable pour l'annulation, mais pas pour la variante.
- *Factory* : on ne crée pas une table neuve, on duplique une table existante avec ses invités.

```mermaid
classDiagram
    class Editeur { <<interface>> }
    class EditeurPlan { -plan Plan -faites List +executer(action) }
    class Action { <<abstract>> #plan Plan #numero Int -avant Table +faire() +defaire() #modifier(table)* }
    class Asseoir { -nom }
    class Vider
    class Plan { -tables Map +table(numero) Table +remplacer(numero, table) +copier() Plan }
    class Table { <<abstract>> +invites List +copier() Table #neuve()* Table }
    class Ronde
    class Honneur { -president }
    Editeur <|.. EditeurPlan
    EditeurPlan o--> "*" Action : historique
    EditeurPlan --> Plan
    Action <|-- Asseoir
    Action <|-- Vider
    Action --> Plan
    Action o--> "0..1" Table : copie d'avant
    Plan *--> "*" Table
    Table <|-- Ronde
    Table <|-- Honneur
```

Rôles : `EditeurPlan` = Demandeur, `Action` = Commande, `Asseoir`/`Vider` = Commandes concrètes, `Plan` = Récepteur ; `Table` = Prototype, `Ronde`/`Honneur` = Prototypes concrets (`Plan` se copie aussi).

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant E as EditeurPlan
    participant V as Vider
    participant P as Plan
    participant T as tableHonneur
    U->>E: vider(2)
    E->>V: new (plan, 2)
    E->>V: faire()
    V->>P: table(2)
    P-->>V: tableHonneur
    V->>T: copier()
    T-->>V: copie d'avant
    V->>T: vider()
    E->>E: ajoute à l'historique
    U->>E: annuler()
    E->>V: defaire()
    V->>P: remplacer(2, copie d'avant)
```

Fichiers à supprimer : `situation-3/banquet/edition/EditeurHistorique.kt`

```kotlin
// fichier : situation-3/banquet/salle/Tables.kt
package banquet.salle

abstract class Table(val places: Int) {
    val invites = mutableListOf<String>()

    open fun vider() {
        invites.clear()
    }

    abstract fun texte(): String

    /** Une table de la même sorte, sans se soucier des invités. */
    protected abstract fun neuve(): Table

    fun copier(): Table {
        val copie = neuve()
        copie.invites.clear()
        copie.invites.addAll(invites)
        return copie
    }
}

class Ronde(places: Int) : Table(places) {
    override fun texte() = "ronde $invites"
    override fun neuve() = Ronde(places)
}

class Honneur(places: Int, private val president: String) : Table(places) {
    init {
        invites.add(president)
    }

    override fun vider() {
        invites.clear()
        invites.add(president)
    }

    override fun texte() = "honneur $invites, présidée par $president"
    override fun neuve() = Honneur(places, president)
}

class Plan(private val tables: MutableMap<Int, Table>) {
    fun table(numero: Int): Table = tables.getValue(numero)

    fun remplacer(numero: Int, table: Table) {
        tables[numero] = table
    }

    fun copier(): Plan {
        val copies = mutableMapOf<Int, Table>()
        for ((numero, table) in tables) copies[numero] = table.copier()
        return Plan(copies)
    }

    fun texte(): String = tables.map { (numero, table) -> "$numero ${table.texte()}" }.joinToString(" | ")
}
```

```kotlin
// fichier : situation-3/banquet/edition/Actions.kt
package banquet.edition

import banquet.salle.Plan
import banquet.salle.Table

abstract class Action(private val plan: Plan, protected val numero: Int) {
    private var avant: Table? = null

    fun faire() {
        val table = plan.table(numero)
        val copie = table.copier()
        modifier(table)
        avant = copie
    }

    fun defaire() {
        val copie = avant
        if (copie != null) plan.remplacer(numero, copie)
    }

    protected abstract fun modifier(table: Table)
}

class Asseoir(plan: Plan, numero: Int, private val nom: String) : Action(plan, numero) {
    override fun modifier(table: Table) {
        if (table.invites.size >= table.places) throw TableComplete(numero)
        table.invites.add(nom)
    }
}

class Vider(plan: Plan, numero: Int) : Action(plan, numero) {
    override fun modifier(table: Table) = table.vider()
}
```

```kotlin
// fichier : situation-3/banquet/edition/EditeurPlan.kt
package banquet.edition

import banquet.salle.Plan

class EditeurPlan(private val plan: Plan) : Editeur {
    private val faites = mutableListOf<Action>()

    private fun executer(action: Action) {
        action.faire()
        faites.add(action)
    }

    override fun asseoir(nom: String, table: Int) = executer(Asseoir(plan, table, nom))
    override fun vider(table: Int) = executer(Vider(plan, table))

    override fun annuler() {
        if (faites.isEmpty()) return
        faites.removeAt(faites.size - 1).defaire()
    }

    override fun variante(): Editeur = EditeurPlan(plan.copier())
    override fun plan(): String = plan.texte()
}
```

```kotlin
// fichier : situation-3/banquet/configuration/Configuration.kt
package banquet.configuration

import banquet.edition.Editeur
import banquet.edition.EditeurPlan
import banquet.salle.Honneur
import banquet.salle.Plan
import banquet.salle.Ronde

fun creerEditeur(): Editeur = EditeurPlan(Plan(mutableMapOf(1 to Ronde(2), 2 to Honneur(4, "Mamie"))))
```

```kotlin
// test : situation-3/banquet/CorrectionTest.kt
package banquet

import banquet.configuration.creerEditeur
import banquet.edition.TableComplete
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val editeur = creerEditeur()
    private val depart = "1 ronde [] | 2 honneur [Mamie], présidée par Mamie"

    @Test
    fun `annuler rend la table d honneur avec ses invites dans l ordre`() {
        editeur.asseoir("Zoé", 2)
        editeur.asseoir("Ali", 2)
        editeur.vider(2)
        assertEquals(depart, editeur.plan())
        editeur.annuler()
        assertEquals("1 ronde [] | 2 honneur [Mamie, Zoé, Ali], présidée par Mamie", editeur.plan())
    }

    @Test
    fun `on annule tout dans l ordre inverse et rien de plus`() {
        editeur.asseoir("Ali", 1)
        editeur.asseoir("Zoé", 2)
        editeur.vider(1)
        editeur.asseoir("Tom", 1)
        repeat(3) { editeur.annuler() }
        assertEquals("1 ronde [Ali] | 2 honneur [Mamie], présidée par Mamie", editeur.plan())
        repeat(3) { editeur.annuler() }
        assertEquals(depart, editeur.plan())
    }

    @Test
    fun `une table complete refuse et ne laisse rien a annuler`() {
        editeur.asseoir("Ali", 1)
        editeur.asseoir("Zoé", 1)
        assertThrows<TableComplete> { editeur.asseoir("Tom", 1) }
        editeur.annuler()
        assertEquals("1 ronde [Ali] | 2 honneur [Mamie], présidée par Mamie", editeur.plan())
    }

    @Test
    fun `une variante est independante dans les deux sens`() {
        editeur.asseoir("Ali", 1)
        val variante = editeur.variante()
        val copie = variante.plan()
        variante.annuler()
        assertEquals(copie, variante.plan())
        variante.asseoir("Tom", 1)
        assertEquals(copie, editeur.plan())
        editeur.vider(1)
        assertEquals("1 ronde [Ali, Tom] | 2 honneur [Mamie], présidée par Mamie", variante.plan())
    }
}
```

**b. Choix techniques**

1. `val avant = table` ne copie rien : les deux noms désignent **le même objet** en mémoire. La modification se voit donc aussi dans `avant`, et annuler remet la table… déjà modifiée. Il faut un nouvel objet, avec sa propre liste d'invités.
2. **La table touchée** : copie légère, même avec cent tables et mille actions. **Tout le plan** : plus simple et sûr si une action modifie plusieurs tables (échanger deux invités), mais la mémoire grandit vite. Avec cette solution, une action sur deux tables garderait deux copies.

**Pièges.** L'exception `TableComplete` doit partir **avant** l'ajout à l'historique. `Honneur` ajoute son président à la création : la copie doit vider la liste avant de la remplir, sinon il apparaît deux fois.

---

# Situation 4 — Décorateur + Stratégie

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « on passe du calcul à la distance au calcul au remplissage » | un algorithme remplacé par un autre, à l'exécution → Stratégie |
| trois formules pour le même prix | famille d'algorithmes → Stratégie |
| « trois bagages et une assurance sur le tout » | ajouts empilables, dont l'ordre compte → Décorateur |
| « les options se cumulent comme le passager veut » | composition dynamique → Décorateur |

**Justification.** La Stratégie change **le cœur** du calcul : un seul mode à la fois. Le Décorateur ajoute des **couches** autour du billet, autant qu'on veut. Le cours le résume : la stratégie représente les tripes de l'objet, le décorateur sa peau.

**Patrons proches écartés**
- *État* : le mode ne change pas tout seul au fil des actions, le service des prix le choisit.
- *Composite* : une option n'a qu'un seul billet à l'intérieur.
- *Méthode* : elle fixerait le mode par héritage, impossible à changer sur un vol en vente.

```mermaid
classDiagram
    class Vol { <<interface>> }
    class VolEnVente { -trajet Trajet -tarif Tarif +prixDeBase() Int }
    class Tarif { <<interface>> +calculer(trajet) Int }
    class TarifDistance
    class TarifRemplissage
    class TarifForfait
    class Billet { <<interface>> +detail() String +prix() Int }
    class BilletSimple { -vol VolEnVente }
    class OptionBillet { <<abstract>> #base Billet }
    class Bagage
    class Siege
    class Assurance
    Vol <|.. VolEnVente
    VolEnVente o--> "1" Tarif : actuel
    Tarif <|.. TarifDistance
    Tarif <|.. TarifRemplissage
    Tarif <|.. TarifForfait
    Billet <|.. BilletSimple
    Billet <|.. OptionBillet
    BilletSimple --> VolEnVente
    OptionBillet o--> "1" Billet : enveloppe
    OptionBillet <|-- Bagage
    OptionBillet <|-- Siege
    OptionBillet <|-- Assurance
```

Rôles : `VolEnVente` = Contexte, `Tarif` = Stratégie, les trois tarifs = Stratégies concrètes ; `Billet` = Composant, `BilletSimple` = Composant concret, `OptionBillet` = Décorateur de base, les options = Décorateurs concrets.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant A as Assurance
    participant B as Bagage
    participant S as BilletSimple
    participant V as VolEnVente
    participant T as Tarif
    E->>A: prix()
    A->>B: prix()
    B->>S: prix()
    S->>V: prixDeBase()
    V->>T: calculer(trajet)
    Note over T: TarifDistance
    T-->>V: 8000
    V-->>S: 8000
    S-->>B: 8000
    B-->>A: 11000
    A-->>E: 11550
    E->>V: calcul("FORFAIT")
    V->>V: remplace le tarif
    E->>A: prix()
    A->>B: prix()
    B->>S: prix()
    S->>V: prixDeBase()
    V->>T: calculer(trajet)
    Note over T: TarifForfait
    T-->>V: 9900
    V-->>S: 9900
    S-->>B: 9900
    B-->>A: 12900
    A-->>E: 13545
```

Fichiers à supprimer : `situation-4/vol/vente/VolHistorique.kt`

```kotlin
// fichier : situation-4/vol/vente/Tarifs.kt
package vol.vente

interface Tarif {
    fun calculer(trajet: Trajet): Int
}

class TarifDistance : Tarif {
    override fun calculer(trajet: Trajet) = 10 * trajet.km
}

class TarifRemplissage : Tarif {
    override fun calculer(trajet: Trajet) = 5000 + 100 * trajet.remplissage
}

class TarifForfait : Tarif {
    override fun calculer(trajet: Trajet) = 9900
}
```

```kotlin
// fichier : situation-4/vol/vente/Billets.kt
package vol.vente

class BilletSimple(private val vol: VolEnVente) : Billet {
    override fun detail() = "Vol"
    override fun prix() = vol.prixDeBase()
}

abstract class OptionBillet(protected val base: Billet) : Billet

class Bagage(base: Billet) : OptionBillet(base) {
    override fun detail() = base.detail() + " + bagage"
    override fun prix() = base.prix() + 3000
}

class Siege(base: Billet) : OptionBillet(base) {
    override fun detail() = base.detail() + " + siège"
    override fun prix() = base.prix() + 1500
}

class Assurance(base: Billet) : OptionBillet(base) {
    override fun detail() = base.detail() + " + assurance"
    override fun prix() = base.prix() * 105 / 100
}
```

```kotlin
// fichier : situation-4/vol/vente/VolEnVente.kt
package vol.vente

class VolEnVente(private val trajet: Trajet) : Vol {
    private val tarifs = mapOf(
        "DISTANCE" to TarifDistance(),
        "REMPLISSAGE" to TarifRemplissage(),
        "FORFAIT" to TarifForfait()
    )
    private var tarif: Tarif = TarifDistance()

    fun prixDeBase(): Int = tarif.calculer(trajet)

    override fun calcul(mode: String) {
        tarif = tarifs[mode] ?: throw IllegalArgumentException("Mode inconnu : $mode")
    }

    override fun billet(options: List<String>): Billet {
        var billet: Billet = BilletSimple(this)
        for (option in options) {
            billet = when (option) {
                "BAGAGE" -> Bagage(billet)
                "SIEGE" -> Siege(billet)
                "ASSURANCE" -> Assurance(billet)
                else -> throw IllegalArgumentException("Option inconnue : $option")
            }
        }
        return billet
    }
}
```

```kotlin
// fichier : situation-4/vol/configuration/Configuration.kt
package vol.configuration

import vol.vente.Trajet
import vol.vente.Vol
import vol.vente.VolEnVente

fun creerVol(trajet: Trajet): Vol = VolEnVente(trajet)
```

```kotlin
// test : situation-4/vol/CorrectionTest.kt
package vol

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import vol.configuration.creerVol
import vol.vente.Trajet

class CorrectionTest {
    private val vol = creerVol(Trajet(800, 60))

    @Test
    fun `chaque mode calcule le prix du vol`() {
        val billet = vol.billet(listOf())
        assertEquals("Vol", billet.detail())
        assertEquals(8000, billet.prix())
        vol.calcul("REMPLISSAGE")
        assertEquals(11000, billet.prix())
        vol.calcul("FORFAIT")
        assertEquals(9900, billet.prix())
    }

    @Test
    fun `les options se cumulent dans l ordre`() {
        val avant = vol.billet(listOf("ASSURANCE", "BAGAGE"))
        val apres = vol.billet(listOf("BAGAGE", "ASSURANCE"))
        assertEquals(11400, avant.prix())
        assertEquals(11550, apres.prix())
        assertEquals("Vol + bagage + bagage + siège", vol.billet(listOf("BAGAGE", "BAGAGE", "SIEGE")).detail())
    }

    @Test
    fun `un billet deja cree suit le changement de mode`() {
        val billet = vol.billet(listOf("BAGAGE", "ASSURANCE"))
        vol.calcul("FORFAIT")
        assertEquals(13545, billet.prix())
    }

    @Test
    fun `les noms inconnus sont refuses et le mode reste`() {
        assertThrows<IllegalArgumentException> { vol.calcul("GRATUIT") }
        assertThrows<IllegalArgumentException> { vol.billet(listOf("SALON")) }
        assertEquals(8000, vol.billet(listOf()).prix())
    }
}
```

**b. Choix techniques**

1. Le bagage n'est pas une **autre façon** de calculer le prix du vol, c'est un **ajout** qui marche avec toutes les façons. En faire un mode oblige à écrire chaque combinaison : 3 modes × 2 (avec ou sans bagage) = 6, puis 12 avec le siège, 24 avec l'assurance, sans compter les bagages multiples. En séparant, on a 3 modes + 3 options.
2. Le billet ne garde pas de prix : il garde le **vol**, et lui redemande le prix de base à chaque fois. Le vol utilise le mode du moment. Pour figer : au paiement, calculer une fois `prix()` et garder ce nombre dans un objet `BilletPaye(detail, prix)`. Variante : donner au billet le tarif au moment de sa création au lieu du vol, mais cela contredirait R2.

**Pièges.** Le premier de la liste est l'enveloppe la plus **proche** du billet : ici on assemble dans l'ordre normal. Un billet qui stocke son prix à la création ne respecte pas R2.
