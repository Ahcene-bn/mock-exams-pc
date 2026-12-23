# Corrigé — Examen blanc 01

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

# Situation 1 — Adaptateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Les deux ne sont pas compatibles » | deux interfaces existantes à faire collaborer |
| « livrée compilée », « on n'y touche pas » | on ne peut modifier aucun des deux côtés |
| euros / centimes, exceptions / codes | il faut **traduire** les données dans les deux sens |

**Justification.** L'Adaptateur fait collaborer deux interfaces incompatibles en transformant les données de l'une pour l'autre. Le guichet garde `Paiement`, NordPay reste tel quel, et changer de fournisseur revient à écrire un autre adaptateur.

**Patrons proches écartés**
- *Façade* : elle offre une interface **nouvelle et simplifiée** devant un ensemble de classes. Ici l'interface attendue existe déjà.
- *Proxy* : il garde **la même** interface que l'objet réel. Ici elles sont différentes.

```mermaid
classDiagram
    class Guichet { +vendre(places) String }
    class Paiement { <<interface>> +encaisser(montant) Recu }
    class PaiementNordPay { -terminal NordPay +encaisser(montant) Recu }
    class NordPay { +startTransaction(cents, currency) Int +lastReference() String }
    Guichet --> Paiement
    Paiement <|.. PaiementNordPay
    PaiementNordPay --> NordPay : délègue
```

Rôles : `Guichet` = Client, `Paiement` = Interface cible, `PaiementNordPay` = Adaptateur (version objet), `NordPay` = Service adapté.

```mermaid
sequenceDiagram
    actor C as Caissière
    participant G as Guichet
    participant A as PaiementNordPay
    participant N as NordPay
    C->>G: vendre(2)
    G->>A: encaisser(19.90)
    A->>N: startTransaction(1990, "EUR")
    N-->>A: 0
    A->>N: lastReference()
    N-->>A: "NP-1"
    A-->>G: Recu("NP-1", 19.90)
    G-->>C: "2 place(s), reçu NP-1"
    C->>G: vendre(40)
    G->>A: encaisser(398.0)
    A->>N: startTransaction(39800, "EUR")
    N-->>A: 51
    A--xG: PaiementRefuse("Fonds insuffisants")
    G-->>C: "paiement refusé"
```

Fichiers à supprimer : `situation-1/cinema/billetterie/AncienTerminal.kt`

```kotlin
// fichier : situation-1/cinema/billetterie/PaiementNordPay.kt
package cinema.billetterie

import kotlin.math.roundToLong
import nordpay.NordPay

class PaiementNordPay(private val terminal: NordPay) : Paiement {

    override fun encaisser(montant: Double): Recu {
        require(montant > 0) { "Montant invalide : $montant" }
        val code = terminal.startTransaction((montant * 100).roundToLong(), "EUR")
        return when (code) {
            0 -> Recu(terminal.lastReference(), montant)
            51 -> throw PaiementRefuse("Fonds insuffisants")
            91 -> throw PaiementRefuse("Terminal injoignable")
            else -> throw PaiementRefuse("Erreur $code")
        }
    }
}
```

```kotlin
// fichier : situation-1/cinema/configuration/Configuration.kt
package cinema.configuration

import cinema.billetterie.Paiement
import cinema.billetterie.PaiementNordPay
import nordpay.NordPay

fun creerPaiement(terminal: NordPay): Paiement = PaiementNordPay(terminal)
```

```kotlin
// test : situation-1/cinema/CorrectionTest.kt
package cinema

import cinema.billetterie.PaiementRefuse
import cinema.billetterie.Recu
import cinema.configuration.creerPaiement
import kotlin.test.assertEquals
import nordpay.NordPay
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val terminal = NordPay()
    private val paiement = creerPaiement(terminal)

    @Test
    fun `le montant arrive en centimes et sans perte`() {
        assertEquals(Recu("NP-1", 19.99), paiement.encaisser(19.99))
        assertEquals(listOf("1999 EUR"), terminal.journal)
    }

    @Test
    fun `les codes deviennent des refus lisibles`() {
        assertEquals("Fonds insuffisants", assertThrows<PaiementRefuse> { paiement.encaisser(400.0) }.message)
        assertEquals("Erreur 5", assertThrows<PaiementRefuse> { paiement.encaisser(1000.0) }.message)
        terminal.online = false
        assertEquals("Terminal injoignable", assertThrows<PaiementRefuse> { paiement.encaisser(10.0) }.message)
    }

    @Test
    fun `un montant nul est refuse sans appeler le terminal`() {
        assertThrows<IllegalArgumentException> { paiement.encaisser(0.0) }
        assertEquals(0, terminal.journal.size)
    }
}
```

**b. Choix techniques**

1. **Attribut (composition).** On peut brancher n'importe quel objet `NordPay`, y compris un faux dans les tests, et on n'expose pas `startTransaction` au guichet. L'héritage lie la classe à une seule implémentation, impossible si la classe est finale (cas par défaut en Kotlin). Coût : une ligne de délégation par appel.
2. Le guichet dépendrait d'une bibliothèque externe : au prochain fournisseur, il faudrait modifier et retester un code qui marche. Les centimes et les codes seraient aussi recopiés partout où l'on encaisse. Sa proposition est plus courte, mais seulement tant qu'il n'y a qu'un fournisseur et un seul appel.

**Pièges.** `(19.99 * 100).toLong()` donne 1998 : il faut arrondir. Le `when` sur les codes est normal ici, c'est la traduction elle-même.

---

# Situation 2 — Observateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « À chaque changement, plusieurs services doivent être prévenus » | un objet change, plusieurs réagissent |
| « brancher le samedi et la débrancher le dimanche » | un mécanisme de souscription, à l'exécution |
| « Elle connaît tout le monde » | il faut couper la dépendance vers les classes concrètes |

**Justification.** L'Observateur met en place un mécanisme de souscription pour que plusieurs objets soient notifiés des changements d'un autre. La régie ne garde qu'une liste d'`Abonne`.

**Patrons proches écartés**
- *Médiateur* : il organise des échanges **croisés** entre des objets qui se parlent. Ici l'information va dans un seul sens.
- *État* : « ouverte / fermée » est une simple valeur, le comportement de la régie ne change pas selon le statut.

```mermaid
classDiagram
    class Regie { <<interface>> +statut(piste) Statut +changer(piste, nouveau) }
    class RegieCentrale { -statuts Map -abonnes List +abonner(a) +desabonner(a) +changer(piste, nouveau) }
    class Abonne { <<interface>> +changement(piste, statut) }
    class AbonnePanneau
    class AbonneAppli
    class AbonneSecours
    Regie <|.. RegieCentrale
    RegieCentrale o--> "*" Abonne
    Abonne <|.. AbonnePanneau
    Abonne <|.. AbonneAppli
    Abonne <|.. AbonneSecours
    AbonnePanneau --> Panneau
    AbonneAppli --> Appli
    AbonneSecours --> Secours
```

Rôles : `RegieCentrale` = Diffuseur (sujet), `Abonne` = Observateur, `AbonneX` = Observateurs concrets.

```mermaid
sequenceDiagram
    actor O as Opérateur
    participant R as RegieCentrale
    participant A as Abonne
    O->>R: changer("Casserousse", FERMEE)
    R->>R: statut("Casserousse") = OUVERTE
    loop pour chaque abonné
        R->>A: changement("Casserousse", FERMEE)
        alt service en panne
            A--xR: exception
            R->>R: note la panne et continue
        else service disponible
            A-->>R: ok
        end
    end
    O->>R: changer("Casserousse", FERMEE)
    R->>R: statut identique, rien à faire
```

Fichiers à supprimer : `situation-2/ski/regie/RegieHistorique.kt`

```kotlin
// fichier : situation-2/ski/regie/RegieCentrale.kt
package ski.regie

interface Abonne {
    fun changement(piste: String, statut: Statut)
}

class RegieCentrale : Regie {
    private val statuts = mutableMapOf<String, Statut>()
    private val abonnes = mutableListOf<Abonne>()

    fun abonner(abonne: Abonne) {
        if (abonne !in abonnes) abonnes.add(abonne)
    }

    fun desabonner(abonne: Abonne) {
        abonnes.remove(abonne)
    }

    override fun statut(piste: String): Statut = statuts[piste] ?: Statut.FERMEE

    override fun changer(piste: String, nouveau: Statut) {
        if (statut(piste) == nouveau) return
        statuts[piste] = nouveau
        for (abonne in abonnes.toList()) {
            try {
                abonne.changement(piste, nouveau)
            } catch (e: Exception) {
                println("Service ignoré : ${e.message}")
            }
        }
    }
}
```

```kotlin
// fichier : situation-2/ski/regie/Abonnes.kt
package ski.regie

import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours

class AbonnePanneau(private val panneau: Panneau) : Abonne {
    override fun changement(piste: String, statut: Statut) = panneau.afficher("$piste : $statut")
}

class AbonneAppli(private val appli: Appli) : Abonne {
    override fun changement(piste: String, statut: Statut) = appli.pousser(piste, "$statut")
}

class AbonneSecours(private val secours: Secours) : Abonne {
    override fun changement(piste: String, statut: Statut) {
        if (statut == Statut.FERMEE) secours.evacuer(piste)
    }
}
```

```kotlin
// fichier : situation-2/ski/configuration/Configuration.kt
package ski.configuration

import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours
import ski.regie.AbonneAppli
import ski.regie.AbonnePanneau
import ski.regie.AbonneSecours
import ski.regie.Regie
import ski.regie.RegieCentrale

fun creerRegie(panneau: Panneau, appli: Appli, secours: Secours): Regie {
    val regie = RegieCentrale()
    regie.abonner(AbonnePanneau(panneau))
    regie.abonner(AbonneAppli(appli))
    regie.abonner(AbonneSecours(secours))
    return regie
}
```

```kotlin
// test : situation-2/ski/CorrectionTest.kt
package ski

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import ski.configuration.creerRegie
import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours
import ski.regie.Statut

class CorrectionTest {
    private val panneau = Panneau()
    private val appli = Appli()
    private val secours = Secours()
    private val regie = creerRegie(panneau, appli, secours)

    @Test
    fun `une ouverture previent le panneau et l appli mais pas les secours`() {
        regie.changer("Olympique", Statut.OUVERTE)
        assertEquals(listOf("Olympique : OUVERTE"), panneau.lignes)
        assertEquals(listOf("Olympique/OUVERTE"), appli.messages)
        assertEquals(0, secours.evacuations.size)
    }

    @Test
    fun `sans vrai changement personne n est prevenu`() {
        regie.changer("Olympique", Statut.FERMEE)
        regie.changer("Olympique", Statut.OUVERTE)
        regie.changer("Olympique", Statut.OUVERTE)
        assertEquals(1, appli.messages.size)
    }

    @Test
    fun `un panneau en panne ne bloque pas les secours`() {
        regie.changer("Olympique", Statut.OUVERTE)
        panneau.enPanne = true
        regie.changer("Olympique", Statut.FERMEE)
        assertEquals(listOf("Olympique"), secours.evacuations)
        assertEquals(Statut.FERMEE, regie.statut("Olympique"))
    }
}
```

Test attendu en plus, avec les noms de ce corrigé (à adapter aux tiens) :

```kotlin
// test : situation-2/ski/BranchementTest.kt
package ski

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import ski.materiel.Radio
import ski.regie.Abonne
import ski.regie.RegieCentrale
import ski.regie.Statut

class BranchementTest {
    @Test
    fun `la radio debranchee ne recoit plus rien`() {
        val radio = Radio()
        val abonne = object : Abonne {
            override fun changement(piste: String, statut: Statut) = radio.annoncer(piste)
        }
        val regie = RegieCentrale()
        regie.abonner(abonne)
        regie.changer("Olympique", Statut.OUVERTE)
        regie.desabonner(abonne)
        regie.changer("Olympique", Statut.FERMEE)
        assertEquals(listOf("Olympique"), radio.annonces)
    }
}
```

**b. Choix techniques**

1. **Paramètres (mode « push »).** Les services ont tous besoin des deux mêmes informations, ils ne dépendent pas de la régie et se testent seuls. Aller lire (« pull ») est meilleur si chaque service a besoin de données différentes, mais il couple les services à la régie et peut lire un statut déjà changé.
2. On gagne : un service lent ne retarde pas les secours. On perd : l'ordre n'est plus garanti (« fermée » peut arriver avant « ouverte »), les erreurs sont plus dures à suivre, les tests aussi. Avec trois services rapides, l'appel simple suffit.

**Pièges.** Le `if` sur `FERMEE` va dans l'abonné des secours, pas dans la régie. On parcourt une copie de la liste pour supporter un débranchement pendant l'annonce.

---

# Situation 3 — Décorateur + Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « à combiner librement au moment de la location » | ajouter des comportements **dynamiquement** → Décorateur |
| « pas une classe par combinaison », « deux antivols » | empiler des enveloppes plutôt qu'hériter → Décorateur |
| « s'utilise exactement comme un vélo seul » | même interface que l'objet enveloppé → Décorateur |
| « Je ne veux pas savoir quels objets il y a derrière » | cacher les classes concrètes → Factory |
| « La création est recopiée » | un seul endroit pour créer → Factory |

**Justification.** Le Décorateur place le vélo dans des enveloppes qui implémentent la même interface et ajoutent chacune leur prix. La Factory encapsule l'assemblage : l'accueil donne un nom et reçoit une `Location`. Les deux vont bien ensemble, car empiler des décorateurs à la main est long et facile à rater.

**Patrons proches écartés**
- *Composite* : lui aussi contient des objets du même type, mais **plusieurs** enfants. Une option n'enveloppe qu'**un seul** objet et ajoute quelque chose.
- *Builder* : il construit étape par étape un objet dont l'appelant choisit les morceaux. Ici l'accueil ne choisit rien, il donne un nom.
- *Abstract Factory* : il n'y a pas de famille de produits assortis, un seul type d'objet est créé.

```mermaid
classDiagram
    class Location { <<interface>> +description() String +prix() Int }
    class VeloVille
    class VeloElectrique
    class Option { <<abstract>> #base Location }
    class SiegeEnfant
    class Antivol
    class Assurance
    class CatalogueFormules { +creer(formule) Location }
    Location <|.. VeloVille
    Location <|.. VeloElectrique
    Location <|.. Option
    Option o--> "1" Location : enveloppe
    Option <|-- SiegeEnfant
    Option <|-- Antivol
    Option <|-- Assurance
    Accueil --> CatalogueFormules
    CatalogueFormules ..> Location : crée
```

Rôles : `Location` = Composant (et Produit), vélos = Composants concrets, `Option` = Décorateur de base, options = Décorateurs concrets, `CatalogueFormules` = Factory. La forme « Factory Method », avec une classe créatrice par formule, est acceptée aussi.

```mermaid
sequenceDiagram
    participant A as Accueil
    participant F as CatalogueFormules
    participant S as Assurance
    participant V as Antivol
    participant E as VeloElectrique
    A->>F: creer("SERENITE")
    F->>E: new
    F->>V: new (électrique)
    F->>S: new (antivol)
    F-->>A: Location
    A->>S: prix()
    S->>V: prix()
    V->>E: prix()
    E-->>V: 2500
    V-->>S: 2650
    S-->>A: 2915
```

Fichiers à supprimer : `situation-3/velo/location/LocationHistorique.kt`

```kotlin
// fichier : situation-3/velo/location/Velos.kt
package velo.location

class VeloVille : Location {
    override fun description() = "Vélo de ville"
    override fun prix() = 1200
}

class VeloElectrique : Location {
    override fun description() = "Vélo électrique"
    override fun prix() = 2500
}
```

```kotlin
// fichier : situation-3/velo/location/Options.kt
package velo.location

abstract class Option(protected val base: Location) : Location

class SiegeEnfant(base: Location) : Option(base) {
    override fun description() = base.description() + " + siège enfant"
    override fun prix() = base.prix() + 300
}

class Antivol(base: Location) : Option(base) {
    override fun description() = base.description() + " + antivol"
    override fun prix() = base.prix() + 150
}

class Assurance(base: Location) : Option(base) {
    override fun description() = base.description() + " + assurance"
    override fun prix() = base.prix() + base.prix() * 10 / 100
}
```

```kotlin
// fichier : situation-3/velo/location/CatalogueFormules.kt
package velo.location

class CatalogueFormules {
    fun creer(formule: String): Location = when (formule) {
        "FAMILLE" -> Antivol(SiegeEnfant(VeloVille()))
        "SERENITE" -> Assurance(Antivol(VeloElectrique()))
        "BALADE" -> Assurance(Antivol(Antivol(VeloVille())))
        else -> throw FormuleInconnue(formule)
    }
}
```

```kotlin
// fichier : situation-3/velo/configuration/Configuration.kt
package velo.configuration

import velo.location.CatalogueFormules
import velo.location.Location

fun creerLocation(formule: String): Location = CatalogueFormules().creer(formule)
```

```kotlin
// test : situation-3/velo/CorrectionTest.kt
package velo

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import velo.configuration.creerLocation
import velo.location.FormuleInconnue

class CorrectionTest {
    @Test
    fun `les options s ajoutent dans l ordre`() {
        assertEquals("Vélo de ville + siège enfant + antivol", creerLocation("FAMILLE").description())
        assertEquals(1650, creerLocation("FAMILLE").prix())
    }

    @Test
    fun `l assurance porte sur tout ce qui precede`() {
        assertEquals(2915, creerLocation("SERENITE").prix())
    }

    @Test
    fun `une option peut etre prise deux fois`() {
        assertEquals("Vélo de ville + antivol + antivol + assurance", creerLocation("BALADE").description())
        assertEquals(1650, creerLocation("BALADE").prix())
    }

    @Test
    fun `une formule inconnue est refusee`() {
        assertThrows<FormuleInconnue> { creerLocation("TANDEM") }
    }
}
```

**b. Choix techniques**

1. 2 × 2³ = **16 classes**, et le double à chaque nouvelle option. Avec le décorateur : 2 vélos + 3 options + 1 classe de base = **6**, et une seule de plus par option. L'héritage est figé à la compilation, la composition se choisit à l'exécution.
2. La liste suffirait si chaque option ajoutait un montant fixe. Mais l'assurance dépend de **tout ce qui la précède** : la classe unique devrait connaître ce cas particulier et donc être modifiée à chaque option originale. Avec le décorateur, chaque option décide elle-même de son calcul. Coût : beaucoup de petits objets, et un ordre d'empilement à respecter.

**Pièges.** L'ordre des enveloppes compte : l'assurance doit être **à l'extérieur**. Le `when` sur le nom est à sa place dans la factory, et nulle part ailleurs.

---

# Situation 4 — Composite + Visiteur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « contient […] d'autres dossiers, sans limite de profondeur » | arborescence → Composite |
| « Un dossier se traite comme un document » | même interface pour la feuille et le conteneur → Composite |
| « la liste des types […] ne bougera plus » | structure stable, condition pour utiliser le Visiteur |
| « un nouveau traitement tous les mois », classes « gelées » | sortir les algorithmes des objets → Visiteur |
| « Aucun test de type » | double répartition par `accepter` → Visiteur |

**Justification.** Le Composite agence les archives en arbre et permet de les traiter comme des objets individuels. Le Visiteur sépare les algorithmes des objets sur lesquels ils opèrent : un traitement de plus = une classe de plus.

**Patrons proches écartés**
- *Stratégie* : elle remplace **une** façon de faire par une autre dans un contexte. Ici chaque traitement a un code différent **par type** d'élément.
- *Itérateur* : il parcourt les éléments un par un, mais ne règle ni la distinction des types ni l'indentation de l'export.
- *Décorateur* : pas d'ajout de comportement autour d'un seul objet.

```mermaid
classDiagram
    class Archive { <<interface>> +accepter(v Visiteur) }
    class Lettre { +titre +annee +pages }
    class Photo { +titre +annee }
    class Dossier { +titre +contenu List +ajouter(a) Dossier }
    class Visiteur { <<interface>> +lettre(l) +photo(p) +dossier(d) }
    class Comptage { +pages Int }
    class Communication { +titres List }
    class Export { +texte() String }
    Archive <|.. Lettre
    Archive <|.. Photo
    Archive <|.. Dossier
    Dossier o--> "*" Archive : contenu
    Archive ..> Visiteur
    Visiteur <|.. Comptage
    Visiteur <|.. Communication
    Visiteur <|.. Export
```

Rôles : `Archive` = Composant **et** Élément, `Lettre`/`Photo` = Feuilles, `Dossier` = Composite, `Visiteur` = Visiteur, les trois traitements = Visiteurs concrets.

```mermaid
sequenceDiagram
    participant S as ArchivisteVisiteur
    participant D as Dossier
    participant V as Comptage
    participant L as Lettre
    participant D2 as sousDossier
    participant P as Photo
    S->>V: new
    S->>D: accepter(comptage)
    D->>V: dossier(this)
    V->>L: accepter(this)
    L->>V: lettre(this)
    Note over V: pages += l.pages
    V->>D2: accepter(this)
    D2->>V: dossier(this)
    V->>P: accepter(this)
    P->>V: photo(this)
    Note over V: pages += 1
    S->>V: pages
    V-->>S: total
```

Fichiers à supprimer : `situation-4/archives/service/ArchivisteHistorique.kt`

```kotlin
// fichier : situation-4/archives/fonds/Fonds.kt
package archives.fonds

interface Visiteur {
    fun lettre(l: Lettre)
    fun photo(p: Photo)
    fun dossier(d: Dossier)
}

interface Archive {
    fun accepter(v: Visiteur)
}

class Lettre(val titre: String, val annee: Int, val pages: Int) : Archive {
    override fun accepter(v: Visiteur) = v.lettre(this)
}

class Photo(val titre: String, val annee: Int) : Archive {
    override fun accepter(v: Visiteur) = v.photo(this)
}

class Dossier(val titre: String) : Archive {
    private val elements = mutableListOf<Archive>()
    val contenu: List<Archive> get() = elements

    fun ajouter(a: Archive): Dossier {
        elements.add(a)
        return this
    }

    override fun accepter(v: Visiteur) = v.dossier(this)
}
```

```kotlin
// fichier : situation-4/archives/service/Traitements.kt
package archives.service

import archives.fonds.Dossier
import archives.fonds.Lettre
import archives.fonds.Photo
import archives.fonds.Visiteur

class Comptage : Visiteur {
    var pages = 0

    override fun lettre(l: Lettre) { pages += l.pages }
    override fun photo(p: Photo) { pages += 1 }
    override fun dossier(d: Dossier) { for (a in d.contenu) a.accepter(this) }
}

class Communication(private val annee: Int) : Visiteur {
    val titres = mutableListOf<String>()

    override fun lettre(l: Lettre) { if (annee - l.annee >= 75) titres.add(l.titre) }
    override fun photo(p: Photo) { if (annee - p.annee >= 75) titres.add(p.titre) }
    override fun dossier(d: Dossier) { for (a in d.contenu) a.accepter(this) }
}

class Export : Visiteur {
    private val lignes = mutableListOf<String>()
    private var niveau = 0

    fun texte(): String = lignes.joinToString("\n")
    private fun ligne(texte: String) { lignes.add("  ".repeat(niveau) + texte) }

    override fun lettre(l: Lettre) = ligne("${l.titre} (${l.pages} p.)")
    override fun photo(p: Photo) = ligne("${p.titre} (photo)")
    override fun dossier(d: Dossier) {
        ligne("[${d.titre}]")
        niveau++
        for (a in d.contenu) a.accepter(this)
        niveau--
    }
}

class ArchivisteVisiteur(private val fonds: Dossier) : Archiviste {
    override fun pages(): Int {
        val v = Comptage()
        fonds.accepter(v)
        return v.pages
    }

    override fun communicables(annee: Int): List<String> {
        val v = Communication(annee)
        fonds.accepter(v)
        return v.titres
    }

    override fun export(): String {
        val v = Export()
        fonds.accepter(v)
        return v.texte()
    }
}
```

```kotlin
// fichier : situation-4/archives/fonds/Donnees.kt
package archives.fonds

fun fondsPerrin(): Dossier {
    val proces = Dossier("Procès").ajouter(Lettre("Jugement", 1938, 40)).ajouter(Photo("Façade", 1970))
    val usine = Dossier("Usine").ajouter(Lettre("Contrat", 1965, 12)).ajouter(Photo("Atelier", 1931)).ajouter(proces)
    return Dossier("Famille Perrin").ajouter(Lettre("Lettre de 1912", 1912, 3)).ajouter(usine).ajouter(Dossier("Divers"))
}
```

```kotlin
// fichier : situation-4/archives/configuration/Configuration.kt
package archives.configuration

import archives.fonds.fondsPerrin
import archives.service.Archiviste
import archives.service.ArchivisteVisiteur

fun creerArchiviste(): Archiviste = ArchivisteVisiteur(fondsPerrin())
```

```kotlin
// test : situation-4/archives/CorrectionTest.kt
package archives

import archives.configuration.creerArchiviste
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class CorrectionTest {
    private val archiviste = creerArchiviste()

    @Test
    fun `toutes les profondeurs sont comptees`() {
        assertEquals(57, archiviste.pages())
    }

    @Test
    fun `la limite de 75 ans est incluse`() {
        assertEquals(listOf("Lettre de 1912", "Atelier", "Jugement"), archiviste.communicables(2027))
        assertEquals(listOf("Lettre de 1912"), archiviste.communicables(1987))
        assertEquals(listOf<String>(), archiviste.communicables(1986))
    }

    @Test
    fun `l export decale chaque niveau`() {
        val attendu = """
            [Famille Perrin]
              Lettre de 1912 (3 p.)
              [Usine]
                Contrat (12 p.)
                Atelier (photo)
                [Procès]
                  Jugement (40 p.)
                  Façade (photo)
              [Divers]
        """.trimIndent()
        assertEquals(attendu, archiviste.export())
    }
}
```

**b. Choix techniques**

1. Le `when` sur un type `sealed` est plus court et le compilateur signale un type oublié. Mais il exige que tous les types soient dans le même module, et chaque traitement répète le même `when`. Le visiteur donne une méthode nommée par type, un objet qui peut garder un état (total, niveau d'indentation), et il marche même si les classes viennent d'une bibliothèque gelée. Répondre « `sealed` me suffirait en Kotlin » est accepté si c'est argumenté.
2. **Non.** Chaque nouveau type obligerait à modifier l'interface `Visiteur` et tous les visiteurs. On garderait le Composite, avec les opérations `pages()` et `export()` écrites directement dans chaque classe : un type de plus = une seule classe à écrire.

**Pièges.** `accepter` n'est pas un parcours : c'est le visiteur qui décide de descendre dans un dossier. Si la liste des types changeait souvent, le Visiteur serait un mauvais choix, car chaque nouveau type modifie tous les visiteurs.
