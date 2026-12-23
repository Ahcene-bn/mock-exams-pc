# Corrigé — Examen blanc 06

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

# Situation 1 — Prototype

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « on part d'un contrat type, puis on change » | créer un objet à partir d'un objet existant |
| « Un CDD a une durée privée… De l'extérieur, je ne peux pas tout recopier » | la copie doit se faire **depuis l'objet lui-même** |
| « quelle que soit sa sorte » | copier sans connaître la classe concrète |
| « identique […] mais indépendant » | copie profonde |

**Justification.** Le Prototype clone un objet depuis lui-même, pour garantir une copie complète, champs privés compris. Le registre `Modeles` ne manipule que `Contrat`.

**Patrons proches écartés**
- *Factory* : elle crée un objet neuf selon un type. Ici on veut garder un contenu existant (salaire, clauses), y compris celui d'un contrat enregistré en cours de route.
- *Builder* : on ne monte pas le contrat étape par étape, il est déjà complet.

```mermaid
classDiagram
    class Contrat { <<abstract>> +salarie +salaire +clauses List +copier() Contrat #vide()* Contrat }
    class Cdi
    class Cdd { -mois }
    class Stage { -ecole }
    class Clause { +texte }
    class Modeles { <<interface>> +nouveau(nom) Contrat +enregistrer(nom, contrat) }
    class ModelesCopies { -types Map }
    Contrat <|-- Cdi
    Contrat <|-- Cdd
    Contrat <|-- Stage
    Contrat *--> "*" Clause
    Modeles <|.. ModelesCopies
    ModelesCopies o--> "*" Contrat : contrats types
```

Rôles : `Contrat` = Prototype, `Cdi`/`Cdd`/`Stage` = Prototypes concrets, `ModelesCopies` = Registre de prototypes et Client.

```mermaid
sequenceDiagram
    actor R as RH
    participant M as ModelesCopies
    participant T as typeCdd
    participant N as copieCdd
    participant C as nouvelleClause1
    R->>M: nouveau("CDD-VENDEUR")
    M->>T: copier()
    T->>N: new Cdd(salaire, mois)
    loop pour chaque clause
        T->>N: ajoute Clause(texte)
    end
    T-->>M: copieCdd
    M-->>R: copieCdd
    R->>C: texte = "35 heures, sauf le lundi"
    Note over T: le contrat type garde sa clause
```

Fichiers à supprimer : `situation-1/contrat/rh/ModelesHistorique.kt`

```kotlin
// fichier : situation-1/contrat/modele/Contrats.kt
package contrat.modele

class Clause(var texte: String)

abstract class Contrat(var salaire: Int) {
    var salarie = ""
    val clauses = mutableListOf<Clause>()

    protected abstract fun titre(): String

    /** Un contrat de la même sorte, avec ses informations propres. */
    protected abstract fun vide(): Contrat

    fun copier(): Contrat {
        val copie = vide()
        for (c in clauses) copie.clauses.add(Clause(c.texte))
        return copie
    }

    fun resume(): String = "$salarie : ${titre()}, $salaire euros, ${clauses.map { it.texte }}"
}

class Cdi(salaire: Int) : Contrat(salaire) {
    override fun titre() = "CDI"
    override fun vide() = Cdi(salaire)
}

class Cdd(salaire: Int, private val mois: Int) : Contrat(salaire) {
    override fun titre() = "CDD de $mois mois"
    override fun vide() = Cdd(salaire, mois)
}

class Stage(salaire: Int, private val ecole: String) : Contrat(salaire) {
    override fun titre() = "Stage ($ecole)"
    override fun vide() = Stage(salaire, ecole)
}
```

```kotlin
// fichier : situation-1/contrat/rh/ModelesCopies.kt
package contrat.rh

import contrat.modele.Contrat

class ModelesCopies : Modeles {
    private val types = mutableMapOf<String, Contrat>()

    override fun enregistrer(nom: String, contrat: Contrat) {
        types[nom] = contrat.copier()
    }

    override fun nouveau(nom: String): Contrat {
        val type = types[nom] ?: throw ModeleInconnu(nom)
        return type.copier()
    }
}
```

```kotlin
// fichier : situation-1/contrat/configuration/Configuration.kt
package contrat.configuration

import contrat.modele.Cdd
import contrat.modele.Cdi
import contrat.modele.Clause
import contrat.modele.Stage
import contrat.rh.Modeles
import contrat.rh.ModelesCopies

fun creerModeles(): Modeles {
    val cdi = Cdi(3000)
    cdi.clauses.add(Clause("Forfait jours"))
    val cdd = Cdd(1900, 8)
    cdd.clauses.add(Clause("35 heures"))
    cdd.clauses.add(Clause("Travail le samedi"))
    val stage = Stage(700, "MIAGE Grenoble")
    stage.clauses.add(Clause("Un tuteur"))

    val modeles = ModelesCopies()
    modeles.enregistrer("CDI-INGENIEUR", cdi)
    modeles.enregistrer("CDD-VENDEUR", cdd)
    modeles.enregistrer("STAGE", stage)
    return modeles
}
```

```kotlin
// test : situation-1/contrat/CorrectionTest.kt
package contrat

import contrat.configuration.creerModeles
import contrat.modele.Clause
import contrat.rh.ModeleInconnu
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val modeles = creerModeles()
    private val typeCdd = " : CDD de 8 mois, 1900 euros, [35 heures, Travail le samedi]"

    @Test
    fun `la sorte et les informations propres sont gardees`() {
        assertEquals(typeCdd, modeles.nouveau("CDD-VENDEUR").resume())
        assertEquals(" : Stage (MIAGE Grenoble), 700 euros, [Un tuteur]", modeles.nouveau("STAGE").resume())
    }

    @Test
    fun `changer une copie ne change ni le type ni les autres copies`() {
        val a = modeles.nouveau("CDD-VENDEUR")
        val b = modeles.nouveau("CDD-VENDEUR")
        a.salaire = 2500
        a.clauses[0].texte = "autre"
        a.clauses.add(Clause("prime"))
        assertEquals(typeCdd, b.resume())
        assertEquals(typeCdd, modeles.nouveau("CDD-VENDEUR").resume())
    }

    @Test
    fun `un contrat enregistre devient un type independant et sans salarie`() {
        val c = modeles.nouveau("STAGE")
        c.salarie = "Tom"
        c.salaire = 900
        modeles.enregistrer("STAGE-LONG", c)
        c.clauses.clear()
        val nouveau = modeles.nouveau("STAGE-LONG")
        assertEquals("", nouveau.salarie)
        assertEquals(" : Stage (MIAGE Grenoble), 900 euros, [Un tuteur]", nouveau.resume())
    }

    @Test
    fun `un nom inconnu est refuse`() {
        assertThrows<ModeleInconnu> { modeles.nouveau("ALTERNANCE") }
    }
}
```

**b. Choix techniques**

1. **Non.** `copy()` est une copie **superficielle** : la nouvelle instance partage la même liste de clauses, c'est exactement le bug de la juriste. De plus, `copy()` n'existe pas sur le type abstrait `Contrat` : il faudrait connaître la classe concrète. Notre `copier()` est polymorphe et recopie aussi les clauses. `copy()` suffit pour une classe seule dont tous les champs sont immuables.
2. **Le contrat lui-même.** Lui seul voit ses champs privés et connaît sa classe. Si `Modeles` copiait, il lui faudrait un `when` sur toutes les sortes, et rendre publiques la durée et l'école. Coût : chaque nouvelle classe doit écrire sa copie, et on peut y oublier un champ.

**Pièges.** Copier la liste **et** chaque `Clause`, car leur texte est modifiable. Copier aussi à l'enregistrement (R4).

---

# Situation 2 — Décorateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « ou plusieurs à la fois », « signer encore une fois » | comportements cumulables |
| « L'ordre est écrit en dur » | composition choisie à l'exécution |
| « ne connaît que `Sortie`. Il ne doit pas savoir combien de traitements » | des enveloppes avec la même interface |
| « Chaque nouveau client invente un traitement » | ajouter sans modifier l'existant |

**Justification.** Le Décorateur ajoute dynamiquement des comportements à un objet en le plaçant dans des enveloppes qui implémentent la même interface.

**Patrons proches écartés**
- *Proxy* : même forme, mais il **contrôle** l'accès à un objet et gère souvent lui-même sa vie. Ici on ajoute des traitements que l'appelant combine.
- *Stratégie* : elle remplacerait **un** traitement par un autre. Le cours dit : le décorateur change la peau, la stratégie change les tripes.
- *Composite* : chaque enveloppe n'a qu'un seul enfant et n'additionne rien.

```mermaid
classDiagram
    class Sortie { <<interface>> +ecrire(texte) }
    class Disque { +lignes List }
    class Traitement { <<abstract>> -suite Sortie +ecrire(texte) #transformer(texte)* String }
    class Reduction
    class Chiffrement
    class Signature
    Sortie <|.. Disque
    Sortie <|.. Traitement
    Traitement o--> "1" Sortie : suite
    Traitement <|-- Reduction
    Traitement <|-- Chiffrement
    Traitement <|-- Signature
```

Rôles : `Sortie` = Composant, `Disque` = Composant concret, `Traitement` = Décorateur de base, les trois traitements = Décorateurs concrets.

```mermaid
sequenceDiagram
    participant L as Logiciel
    participant R as Reduction
    participant S as Signature
    participant D as Disque
    L->>R: ecrire("a b")
    R->>R: transformer = "ab"
    R->>S: ecrire("ab")
    S->>S: transformer = "ab#35;2"
    S->>D: ecrire("ab#35;2")
    D-->>S: ok
    S-->>R: ok
    R-->>L: ok
```

Fichiers à supprimer : `situation-2/export/sortie/SortieHistorique.kt`

```kotlin
// fichier : situation-2/export/sortie/Traitements.kt
package export.sortie

abstract class Traitement(private val suite: Sortie) : Sortie {
    override fun ecrire(texte: String) = suite.ecrire(transformer(texte))

    protected abstract fun transformer(texte: String): String
}

class Reduction(suite: Sortie) : Traitement(suite) {
    override fun transformer(texte: String) = reduire(texte)
}

class Chiffrement(suite: Sortie) : Traitement(suite) {
    override fun transformer(texte: String) = decaler(texte)
}

class Signature(suite: Sortie) : Traitement(suite) {
    override fun transformer(texte: String) = "$texte#${texte.length}"
}
```

```kotlin
// fichier : situation-2/export/configuration/Configuration.kt
package export.configuration

import export.sortie.Chiffrement
import export.sortie.Disque
import export.sortie.Reduction
import export.sortie.Signature
import export.sortie.Sortie

fun creerSortie(disque: Disque, reglages: List<String>): Sortie {
    var sortie: Sortie = disque
    // Le dernier traitement est collé au disque : on part de la fin.
    for (reglage in reglages.reversed()) {
        sortie = when (reglage) {
            "REDUIRE" -> Reduction(sortie)
            "CHIFFRER" -> Chiffrement(sortie)
            "SIGNER" -> Signature(sortie)
            else -> throw IllegalArgumentException("Réglage inconnu : $reglage")
        }
    }
    return sortie
}
```

```kotlin
// test : situation-2/export/CorrectionTest.kt
package export

import export.configuration.creerSortie
import export.sortie.Disque
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val disque = Disque()

    private fun ecrire(texte: String, vararg reglages: String): String {
        creerSortie(disque, reglages.toList()).ecrire(texte)
        return disque.lignes.last()
    }

    @Test
    fun `sans reglage le texte est ecrit tel quel`() {
        assertEquals("a b", ecrire("a b"))
    }

    @Test
    fun `les reglages s appliquent dans l ordre de la liste`() {
        assertEquals("ab#2", ecrire("a b", "REDUIRE", "SIGNER"))
        assertEquals("ab#3", ecrire("a b", "SIGNER", "REDUIRE"))
        assertEquals("bc", ecrire("a b", "REDUIRE", "CHIFFRER"))
    }

    @Test
    fun `un reglage peut etre repete`() {
        assertEquals("abc#3#5", ecrire("abc", "SIGNER", "SIGNER"))
        assertEquals(1, disque.lignes.size)
    }

    @Test
    fun `un reglage inconnu est refuse des la creation`() {
        assertThrows<IllegalArgumentException> { creerSortie(disque, listOf("REDUIRE", "PLIER")) }
    }
}
```

**b. Choix techniques**

1. La liste de fonctions est plus courte et l'ordre y est plus naturel ; si tous les traitements sont de simples transformations de texte, c'est un bon choix en Kotlin. Le Décorateur est meilleur dès qu'un traitement doit faire autre chose : écrire deux fois, ne rien écrire, garder un compteur, agir **après** l'écriture. Une fonction `(String) -> String` ne voit pas la sortie, une enveloppe oui.
2. À l'endroit où l'on **assemble** : `creerSortie`, ou une classe dédiée à l'assemblage. Un traitement ne connaît que `suite`, de type `Sortie` : pour vérifier ce qu'il y a autour de lui, il devrait tester des classes concrètes, et les traitements ne seraient plus indépendants.

**Pièges.** L'enveloppe la plus **extérieure** agit en premier : il faut assembler la liste à l'envers.

---

# Situation 3 — Builder + Composite

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « prépare un sondage pas à pas », « À la fin, il publie » | construction par étapes, résultat final → Builder |
| « Personne ne m'a prévenue » | contrôle avant de rendre l'objet → Builder |
| « Un sondage publié ne doit plus jamais changer » | produit séparé du constructeur → Builder |
| « Mes sections ont des sous-sections, qui en ont aussi » | arborescence → Composite |
| « à une question, à une section ou à tout le sondage, de la même manière » | interface commune → Composite |

**Justification.** Le Composite représente le sondage en arbre : une section répond comme une question. Le Builder connaît les étapes de composition et ne rend l'arbre qu'une fois complet et contrôlé. Refactoring Guru cite ce mélange : un Builder est pratique pour construire un arbre Composite complexe.

**Patrons proches écartés**
- *Prototype* : on ne copie pas un sondage existant.
- *Abstract Factory* : les étapes comptent, elle rendrait les objets tout de suite.
- *Itérateur* : personne ne demande de parcourir les questions une à une.

```mermaid
classDiagram
    class Editeur { <<interface>> +section(titre) +question(texte, obligatoire) +fin() +publier() Sondage }
    class MonteurSondage { -ouvertes List }
    class Brouillon { +titre +contenu List }
    class Sondage { <<interface>> }
    class SondagePublie { -racine List }
    class Element { <<interface>> +questions() Int +minutes() Int +lignes(marge) List }
    class Question { -texte -obligatoire }
    class Section { -titre -contenu List }
    Editeur <|.. MonteurSondage
    MonteurSondage o--> "*" Brouillon : pile
    MonteurSondage ..> SondagePublie : construit
    Sondage <|.. SondagePublie
    SondagePublie o--> "*" Element
    Element <|.. Question
    Element <|.. Section
    Section o--> "*" Element
```

Rôles : `Editeur` = Builder, `MonteurSondage` = Builder concret, `SondagePublie` = Produit, l'écran = Directeur ; `Element` = Composant, `Question` = Feuille, `Section` = Composite.

```mermaid
sequenceDiagram
    actor U as Utilisatrice
    participant M as MonteurSondage
    participant S as Section
    participant P as SondagePublie
    participant Q as Question
    U->>M: section("Accueil")
    M->>M: empile un brouillon
    U->>M: question("Votre âge ?", true)
    M->>Q: new
    U->>M: fin()
    M->>M: dépile, vérifie qu'il n'est pas vide
    M->>S: new ("Accueil", contenu)
    U->>M: publier()
    M->>M: vérifie que tout est fermé
    M->>P: new (copie du contenu)
    M-->>U: sondage
    U->>P: minutes()
    P->>S: minutes()
    S->>Q: minutes()
    Q-->>S: 2
    S-->>P: 2
    P-->>U: 2
```

Fichiers à supprimer : `situation-3/sondage/edition/EditeurHistorique.kt`

```kotlin
// fichier : situation-3/sondage/edition/Elements.kt
package sondage.edition

interface Element {
    fun questions(): Int
    fun minutes(): Int
    fun lignes(marge: String): List<String>
}

class Question(private val texte: String, private val obligatoire: Boolean) : Element {
    override fun questions() = 1
    override fun minutes() = if (obligatoire) 2 else 1
    override fun lignes(marge: String) = listOf("$marge- $texte")
}

class Section(private val titre: String, private val contenu: List<Element>) : Element {
    override fun questions() = contenu.sumOf { it.questions() }
    override fun minutes() = contenu.sumOf { it.minutes() }
    override fun lignes(marge: String) = listOf("$marge$titre :") + contenu.flatMap { it.lignes("$marge  ") }
}

class SondagePublie(private val contenu: List<Element>) : Sondage {
    override fun texte() = contenu.flatMap { it.lignes("") }.joinToString("\n")
    override fun questions() = contenu.sumOf { it.questions() }
    override fun minutes() = contenu.sumOf { it.minutes() }
}
```

```kotlin
// fichier : situation-3/sondage/edition/MonteurSondage.kt
package sondage.edition

class MonteurSondage : Editeur {
    private class Brouillon(val titre: String) {
        val contenu = mutableListOf<Element>()
    }

    /** Le premier brouillon est le sondage lui-même, le dernier est la section en cours. */
    private val ouvertes = mutableListOf(Brouillon("racine"))

    override fun section(titre: String) {
        ouvertes.add(Brouillon(titre))
    }

    override fun question(texte: String, obligatoire: Boolean) {
        ouvertes.last().contenu.add(Question(texte, obligatoire))
    }

    override fun fin() {
        if (ouvertes.size == 1) throw SondageInvalide("aucune section ouverte")
        val section = ouvertes.last()
        if (section.contenu.isEmpty()) throw SondageInvalide("section vide : ${section.titre}")
        ouvertes.removeAt(ouvertes.size - 1)
        ouvertes.last().contenu.add(Section(section.titre, section.contenu.toList()))
    }

    override fun publier(): Sondage {
        if (ouvertes.size > 1) throw SondageInvalide("section non fermée : ${ouvertes.last().titre}")
        val contenu = ouvertes.first().contenu
        if (contenu.isEmpty()) throw SondageInvalide("aucune question")
        return SondagePublie(contenu.toList())
    }
}
```

```kotlin
// fichier : situation-3/sondage/configuration/Configuration.kt
package sondage.configuration

import sondage.edition.Editeur
import sondage.edition.MonteurSondage

fun creerEditeur(): Editeur = MonteurSondage()
```

```kotlin
// test : situation-3/sondage/CorrectionTest.kt
package sondage

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import sondage.configuration.creerEditeur
import sondage.edition.SondageInvalide

class CorrectionTest {
    private val editeur = creerEditeur()

    @Test
    fun `un sondage imbrique donne son texte et sa duree`() {
        editeur.question("Âge ?", true)
        editeur.section("Séjour")
        editeur.question("Accueil ?", false)
        editeur.section("Chambre")
        editeur.question("Propre ?", true)
        editeur.fin()
        editeur.fin()
        val s = editeur.publier()
        assertEquals("- Âge ?\nSéjour :\n  - Accueil ?\n  Chambre :\n    - Propre ?", s.texte())
        assertEquals(3, s.questions())
        assertEquals(5, s.minutes())
    }

    @Test
    fun `une section vide ou non fermee est refusee`() {
        assertThrows<SondageInvalide> { editeur.publier() }
        assertThrows<SondageInvalide> { editeur.fin() }
        editeur.section("A")
        assertThrows<SondageInvalide> { editeur.fin() }
        editeur.question("B ?", true)
        assertThrows<SondageInvalide> { editeur.publier() }
        editeur.fin()
        assertEquals(1, editeur.publier().questions())
    }

    @Test
    fun `un sondage publie ne change plus`() {
        editeur.question("A ?", true)
        val premier = editeur.publier()
        editeur.question("B ?", true)
        val second = editeur.publier()
        assertEquals(1, premier.questions())
        assertEquals(2, second.questions())
    }
}
```

**b. Choix techniques**

1. Si l'éditeur manipule directement des sections, celles-ci doivent être modifiables, et un arbre incomplet (section vide, jamais fermée) circule dans le logiciel. Le Builder garde l'inachevé chez lui : dehors, il n'existe que des sondages complets et contrôlés. Les étapes (`section`, `fin`) sont aussi plus simples que la gestion des parents par l'écran. Coût : une classe de plus et une pile à gérer.
2. `Question`, `Section` et `SondagePublie` n'ont que des `val` et aucune méthode qui modifie, et le monteur leur donne une **copie** de ses listes (`toList()`). Coût : une copie de liste à chaque publication, et l'impossibilité de corriger un sondage publié ; il faut en publier un autre. C'est ce que demande le statisticien.

**Pièges.** Sans `toList()`, le premier sondage grandit avec l'éditeur. La pile contient des brouillons, pas des `Section` à moitié remplies.

---

# Situation 4 — État + Proxy

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « ne réagit pas de la même façon selon le moment » | comportement selon l'état interne → État |
| le tableau avec des flèches, « la vente repart » | transitions → État |
| « Un nouveau moment, la pause, est prévu » | ajouter un état sans tout relire → État |
| « un contrôle avant chaque action, et une trace » | agir avant l'objet réel → Proxy |
| « sans changer les écrans », « aucune histoire de compte client » dans la vente | substitut avec la même interface → Proxy |

**Justification.** L'État gère le déroulement certifié de la vente. Le Proxy, placé devant avec la même interface `Vente`, note et contrôle chaque demande, et peut ne pas la transmettre.

**Patrons proches écartés**
- *Stratégie* pour les moments : personne ne choisit « dernier appel », la vente y arrive par ses actions.
- *Décorateur* pour le contrôle : il transmet toujours et sert à enrichir ; ici on bloque.
- *Observateur* : la trace doit être écrite **avant** l'action, même si elle est refusée ; ce n'est pas une réaction à un changement.

```mermaid
classDiagram
    class Vente { <<interface>> +encherir(nom, montant) +sonner(nom) +prix() Int +gagnant() String +moment() String }
    class VenteControlee { -vente Vente -comptes Comptes -journal Journal }
    class VenteEncheres { ~prix Int ~gagnant String ~moment Moment ~accepter(nom, montant) }
    class Moment { <<abstract>> +nom String +encherir(v, nom, montant)* +sonner(v)* }
    class Ouverte
    class DernierAppel
    class Close
    Vente <|.. VenteControlee
    Vente <|.. VenteEncheres
    VenteControlee o--> "1" Vente : objet réel
    VenteEncheres o--> "1" Moment : courant
    Moment <|-- Ouverte
    Moment <|-- DernierAppel
    Moment <|-- Close
    VenteControlee --> Comptes
    VenteControlee --> Journal
```

Rôles : `Vente` = Interface du service, `VenteEncheres` = Service réel **et** Contexte, `VenteControlee` = Proxy, `Moment` = État, `Ouverte`/`DernierAppel`/`Close` = États concrets.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant P as VenteControlee
    participant J as Journal
    participant V as VenteEncheres
    participant D as DernierAppel
    E->>P: encherir("Zoé", 700)
    P->>J: noter("Zoé ENCHERIR 700")
    P->>P: compte non vérifié
    P--xE: AccesRefuse
    E->>P: encherir("Léa", 600)
    P->>J: noter("Léa ENCHERIR 600")
    P->>P: compte vérifié, plafond suffisant
    P->>V: encherir("Léa", 600)
    V->>D: encherir(v, "Léa", 600)
    alt montant >= prix + 100
        D->>V: accepter("Léa", 600)
        D->>V: moment = Ouverte
    else trop bas
        D--xV: OffreRefusee
    end
    V-->>P: ok
    P-->>E: ok
```

Fichiers à supprimer : `situation-4/enchere/vente/VenteHistorique.kt`

```kotlin
// fichier : situation-4/enchere/vente/VenteEncheres.kt
package enchere.vente

class VenteEncheres : Vente {
    internal var prix = 0
    internal var gagnant: String? = null
    internal var moment: Moment = Ouverte()

    internal fun accepter(nom: String, montant: Int) {
        prix = montant
        gagnant = nom
    }

    override fun encherir(nom: String, montant: Int) = moment.encherir(this, nom, montant)
    override fun sonner(nom: String) = moment.sonner(this)
    override fun prix() = prix
    override fun gagnant() = gagnant
    override fun moment() = moment.nom
}

abstract class Moment(val nom: String) {
    abstract fun encherir(v: VenteEncheres, nom: String, montant: Int)
    abstract fun sonner(v: VenteEncheres)
}

class Ouverte : Moment("OUVERTE") {
    override fun encherir(v: VenteEncheres, nom: String, montant: Int) {
        if (montant <= v.prix) throw OffreRefusee(montant)
        v.accepter(nom, montant)
    }
    override fun sonner(v: VenteEncheres) { v.moment = DernierAppel() }
}

class DernierAppel : Moment("DERNIER APPEL") {
    override fun encherir(v: VenteEncheres, nom: String, montant: Int) {
        if (montant < v.prix + 100) throw OffreRefusee(montant)
        v.accepter(nom, montant)
        v.moment = Ouverte()
    }
    override fun sonner(v: VenteEncheres) { v.moment = Close() }
}

class Close : Moment("CLOSE") {
    override fun encherir(v: VenteEncheres, nom: String, montant: Int) { throw VenteClose() }
    override fun sonner(v: VenteEncheres) {}
}
```

```kotlin
// fichier : situation-4/enchere/comptes/VenteControlee.kt
package enchere.comptes

import enchere.vente.Vente

class VenteControlee(
    private val vente: Vente,
    private val comptes: Comptes,
    private val journal: Journal
) : Vente {
    override fun encherir(nom: String, montant: Int) {
        journal.noter("$nom ENCHERIR $montant")
        if (!comptes.verifie(nom) || montant > comptes.plafond(nom)) throw AccesRefuse(nom)
        vente.encherir(nom, montant)
    }

    override fun sonner(nom: String) {
        journal.noter("$nom SONNER")
        if (nom != "commissaire") throw AccesRefuse(nom)
        vente.sonner(nom)
    }

    override fun prix() = vente.prix()
    override fun gagnant() = vente.gagnant()
    override fun moment() = vente.moment()
}
```

```kotlin
// fichier : situation-4/enchere/configuration/Configuration.kt
package enchere.configuration

import enchere.comptes.Comptes
import enchere.comptes.Journal
import enchere.comptes.VenteControlee
import enchere.vente.Vente
import enchere.vente.VenteEncheres

fun creerVente(comptes: Comptes, journal: Journal): Vente = VenteControlee(VenteEncheres(), comptes, journal)
```

```kotlin
// test : situation-4/enchere/CorrectionTest.kt
package enchere

import enchere.comptes.AccesRefuse
import enchere.comptes.Comptes
import enchere.comptes.Journal
import enchere.configuration.creerVente
import enchere.vente.OffreRefusee
import enchere.vente.VenteClose
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val journal = Journal()
    private val vente = creerVente(Comptes(mapOf("Léa" to 1000, "Max" to 5000)), journal)

    @Test
    fun `une offre doit depasser le prix`() {
        vente.encherir("Léa", 500)
        assertThrows<OffreRefusee> { vente.encherir("Max", 500) }
        assertEquals("Léa", vente.gagnant())
        vente.encherir("Max", 501)
        assertEquals(501, vente.prix())
    }

    @Test
    fun `au dernier appel il faut 100 euros de plus et la vente repart`() {
        vente.encherir("Léa", 500)
        vente.sonner("commissaire")
        assertEquals("DERNIER APPEL", vente.moment())
        assertThrows<OffreRefusee> { vente.encherir("Max", 599) }
        assertEquals("DERNIER APPEL", vente.moment())
        vente.encherir("Max", 600)
        assertEquals("OUVERTE", vente.moment())
    }

    @Test
    fun `deux coups de marteau ferment la vente`() {
        vente.sonner("commissaire")
        vente.sonner("commissaire")
        vente.sonner("commissaire")
        assertEquals("CLOSE", vente.moment())
        assertThrows<VenteClose> { vente.encherir("Max", 900) }
        assertNull(vente.gagnant())
    }

    @Test
    fun `les acces interdits sont notes mais ne changent rien`() {
        assertThrows<AccesRefuse> { vente.encherir("Zoé", 300) }
        assertThrows<AccesRefuse> { vente.encherir("Léa", 1001) }
        assertThrows<AccesRefuse> { vente.sonner("Max") }
        assertEquals(0, vente.prix())
        assertEquals("OUVERTE", vente.moment())
        assertEquals(listOf("Zoé ENCHERIR 300", "Léa ENCHERIR 1001", "Max SONNER"), journal.lignes)
    }
}
```

**b. Choix techniques**

1. **Non.** Le plafond dépend du **client** : c'est un droit d'accès, il va dans le proxy. « Plus que le prix » dépend du **moment** de la vente (strictement plus, ou 100 de plus) : c'est une règle du déroulement certifié, elle va dans l'état. Les mélanger obligerait l'huissier à certifier du code sur les comptes.
2. Le compteur marche pour trois moments en ligne droite, avec un `if` sur 0, 1 ou 2 dans chaque méthode. La pause casse l'idée : ce n'est pas un coup de marteau, on y entre et on en sort depuis plusieurs moments, il n'y a pas de nombre qui la représente. Avec les états, la pause est une classe de plus, qui peut retenir le moment à reprendre.

**Pièges.** La trace s'écrit avant le contrôle, même en cas de refus. Un refus au dernier appel ne relance pas la vente.
