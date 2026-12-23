# Corrigé — Examen blanc 04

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

# Situation 1 — Singleton

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Tout le logiciel partage les mêmes trois connexions » | une ressource unique → une seule instance |
| « Personne d'autre ne doit pouvoir créer un second gestionnaire » | constructeur privé |
| « seulement si quelqu'un en a besoin », « à la première demande » | création au premier appel, puis même instance |
| « Chaque écran, chaque service, chaque tâche » | point d'accès global |

**Justification.** Le Singleton force une seule instance : le premier appel la crée, les suivants renvoient la même. Le compteur des connexions n'a de sens que s'il est commun à tout le logiciel.

**Patrons proches écartés**
- *Factory* : elle cache la création, mais rien ne garantit qu'elle rende toujours le **même** objet.
- *Proxy* : il pourrait limiter l'accès à la base, mais avec un proxy par écran, on aurait toujours plusieurs compteurs.

```mermaid
classDiagram
    class Connexions { <<interface>> +prendre() Int +rendre(numero) +libres() Int }
    class Reservoir { <<singleton>> -instance Reservoir$ -prises Set -Reservoir() +instance()$ Reservoir +prendre() Int +rendre(numero) +libres() Int }
    Connexions <|.. Reservoir
    Reservoir --> Reservoir : instance unique
    Ecran ..> Connexions
```

Rôle : `Reservoir` = Singleton. Comme le dit le cours, le patron tient en une seule classe, sans interaction avec d'autres.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant T as TacheDeNuit
    participant R as Reservoir
    participant S as Serveur
    E->>R: instance()
    alt première demande
        R->>S: ouvrirSession()
        S-->>R: ok
        R->>R: crée l'instance
    end
    R-->>E: instance
    E->>R: prendre()
    R-->>E: 1
    T->>R: instance()
    R-->>T: la même instance
    T->>R: prendre()
    R-->>T: 2
```

Fichiers à supprimer : `situation-1/connexion/gestion/ConnexionsHistorique.kt`

```kotlin
// fichier : situation-1/connexion/gestion/Reservoir.kt
package connexion.gestion

import connexion.serveur.ouvrirSession

object Reservoir : Connexions {
    private val prises = mutableSetOf<Int>()

    init {
        ouvrirSession()
    }

    @Synchronized
    override fun prendre(): Int {
        for (numero in 1..3) {
            if (numero !in prises) {
                prises.add(numero)
                return numero
            }
        }
        throw PlusDeConnexion()
    }

    @Synchronized
    override fun rendre(numero: Int) {
        require(numero in prises) { "Connexion $numero non prise" }
        prises.remove(numero)
    }

    @Synchronized
    override fun libres(): Int = 3 - prises.size
}
```

```kotlin
// fichier : situation-1/connexion/configuration/Configuration.kt
package connexion.configuration

import connexion.gestion.Connexions
import connexion.gestion.Reservoir

fun obtenirConnexions(): Connexions = Reservoir
```

La version classique, à savoir écrire aussi :

```kotlin
class Reservoir private constructor() : Connexions {
    companion object {
        private var instance: Reservoir? = null

        @Synchronized
        fun instance(): Reservoir {
            val existante = instance ?: Reservoir()
            instance = existante
            return existante
        }
    }
}
```

```kotlin
// test : situation-1/connexion/CorrectionTest.kt
package connexion

import connexion.configuration.obtenirConnexions
import connexion.gestion.PlusDeConnexion
import connexion.serveur.ouvertures
import java.util.Collections
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    /** L'instance survit d'un test à l'autre : il faut tout rendre. */
    @AfterEach
    fun toutRendre() {
        for (numero in 1..3) {
            try {
                obtenirConnexions().rendre(numero)
            } catch (e: IllegalArgumentException) {
                // déjà libre
            }
        }
    }

    @Test
    fun `tous les appels partagent les trois connexions`() {
        assertEquals(1, obtenirConnexions().prendre())
        assertEquals(2, obtenirConnexions().prendre())
        assertEquals(3, obtenirConnexions().prendre())
        assertThrows<PlusDeConnexion> { obtenirConnexions().prendre() }
        assertEquals(0, obtenirConnexions().libres())
    }

    @Test
    fun `le plus petit numero libre est redonne`() {
        repeat(3) { obtenirConnexions().prendre() }
        obtenirConnexions().rendre(2)
        assertEquals(2, obtenirConnexions().prendre())
    }

    @Test
    fun `rendre une connexion libre est refuse`() {
        assertThrows<IllegalArgumentException> { obtenirConnexions().rendre(1) }
    }

    @Test
    fun `des taches simultanees n ouvrent qu une session et ne partagent aucun numero`() {
        val numeros = Collections.synchronizedList(mutableListOf<Int>())
        val taches = List(10) {
            thread {
                try {
                    numeros.add(obtenirConnexions().prendre())
                } catch (e: PlusDeConnexion) {
                    // normal après la troisième
                }
            }
        }
        for (t in taches) t.join()
        assertEquals(listOf(1, 2, 3), numeros.sorted())
        assertEquals(1, ouvertures)
    }
}
```

**b. Choix techniques**

1. **`object`** : une ligne, création au premier accès et sûre entre threads, garanties par la JVM. **Constructeur privé + `companion object`** : plus long, il faut penser à `@Synchronized`, mais on peut passer un paramètre à la création. Autre écriture : `val instance by lazy { … }`. `object` est meilleur ici, car il n'y a aucun paramètre et aucun risque d'oublier la synchronisation. Attention : `object` protège la **création**, pas les méthodes ; `prendre()` doit être synchronisée à part.
2. **Non.** Le Singleton suppose qu'il n'en faut qu'un pour toujours. Avec deux bases, il faut une instance **par base** : une classe normale, créée deux fois au démarrage et transmise à ceux qui en ont besoin, ou un registre unique qui range un gestionnaire par pays. C'est la grande faiblesse du Singleton : revenir en arrière oblige à modifier tous les appelants. Passer par `obtenirConnexions()` limite les dégâts.

**Pièges.** Ne pas ouvrir la session au démarrage du programme. Les tests partagent l'instance : il faut la remettre à zéro.

---

# Situation 2 — Visiteur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « Trois sortes de contrats depuis 1987. Cela ne changera pas. » | structure stable, condition du Visiteur |
| « chaque trimestre, la loi demande un calcul de plus » | on ajoute des **opérations**, pas des types |
| « y ajouter une chose, une fois » | la seule méthode `accepter` |
| « Aucun test de type », « erreur de compilation » | une méthode abstraite par type |

**Justification.** Le Visiteur sépare les algorithmes des objets sur lesquels ils opèrent. Chaque calcul devient une classe ; les contrats sont gelés après l'ajout d'`accepter`.

**Patrons proches écartés**
- *Stratégie* : elle rend interchangeables plusieurs façons de faire **la même chose** sur **un** type d'objet. Ici le calcul change selon le type de contrat.
- *Itérateur* : la liste se parcourt déjà très bien, le problème est ce qu'on fait de chaque élément.
- *Composite* : un contrat n'en contient pas d'autres.

```mermaid
classDiagram
    class Contrat { <<interface>> +accepter(v Visiteur) }
    class Auto
    class Habitation
    class Voyage
    class Visiteur { <<interface>> +auto(a) +habitation(h) +voyage(v) }
    class CalculPrimes { +total Int }
    class CalculProvisions { +total Int }
    class Courriers { +lignes List }
    class PortefeuilleVisite { -contrats List }
    Contrat <|.. Auto
    Contrat <|.. Habitation
    Contrat <|.. Voyage
    Contrat ..> Visiteur
    Visiteur <|.. CalculPrimes
    Visiteur <|.. CalculProvisions
    Visiteur <|.. Courriers
    PortefeuilleVisite o--> "*" Contrat
    PortefeuilleVisite ..> Visiteur : crée
```

Rôles : `Contrat` = Élément, les trois contrats = Éléments concrets, `Visiteur` = Visiteur, les trois calculs = Visiteurs concrets, `PortefeuilleVisite` = Client.

```mermaid
sequenceDiagram
    participant P as PortefeuilleVisite
    participant A as Auto
    participant V as Voyage
    participant C as CalculPrimes
    P->>C: new
    loop pour chaque contrat
        alt contrat auto
            P->>A: accepter(calcul)
            A->>C: auto(this)
            C->>C: total += 4 % de la valeur
        else contrat voyage
            P->>V: accepter(calcul)
            V->>C: voyage(this)
            C->>C: total += jours × tarif
        end
    end
    P->>C: total
    C-->>P: somme des primes
```

(Le cadre `alt` montre le polymorphisme : il n'y a aucun `if` dans le code.)

Fichiers à supprimer : `situation-2/assurance/bureau/PortefeuilleHistorique.kt`

```kotlin
// fichier : situation-2/assurance/contrats/Contrats.kt
package assurance.contrats

interface Visiteur {
    fun auto(a: Auto)
    fun habitation(h: Habitation)
    fun voyage(v: Voyage)
}

interface Contrat {
    fun accepter(v: Visiteur)
}

class Auto(val plaque: String, val valeur: Int, val jeune: Boolean) : Contrat {
    override fun accepter(v: Visiteur) = v.auto(this)
}

class Habitation(val adresse: String, val surface: Int, val inondable: Boolean) : Contrat {
    override fun accepter(v: Visiteur) = v.habitation(this)
}

class Voyage(val pays: String, val jours: Int, val europe: Boolean) : Contrat {
    override fun accepter(v: Visiteur) = v.voyage(this)
}
```

```kotlin
// fichier : situation-2/assurance/bureau/Calculs.kt
package assurance.bureau

import assurance.contrats.Auto
import assurance.contrats.Contrat
import assurance.contrats.Habitation
import assurance.contrats.Visiteur
import assurance.contrats.Voyage

class CalculPrimes : Visiteur {
    var total = 0
    override fun auto(a: Auto) { total += a.valeur * 4 / 100 + (if (a.jeune) 200 else 0) }
    override fun habitation(h: Habitation) { total += h.surface * 3 * (if (h.inondable) 2 else 1) }
    override fun voyage(v: Voyage) { total += v.jours * (if (v.europe) 5 else 8) }
}

class CalculProvisions : Visiteur {
    var total = 0
    override fun auto(a: Auto) { total += a.valeur * 10 / 100 }
    override fun habitation(h: Habitation) { total += h.surface * 50 }
    override fun voyage(v: Voyage) { total += 100 }
}

class Courriers : Visiteur {
    val lignes = mutableListOf<String>()
    override fun auto(a: Auto) { lignes.add("${a.plaque} : contrôle technique à envoyer") }
    override fun habitation(h: Habitation) { lignes.add("${h.adresse} : attestation jointe") }
    override fun voyage(v: Voyage) { lignes.add("${v.pays} : carte d'assistance jointe") }
}

class PortefeuilleVisite(private val contrats: List<Contrat>) : Portefeuille {
    override fun primes(): Int {
        val calcul = CalculPrimes()
        for (c in contrats) c.accepter(calcul)
        return calcul.total
    }

    override fun provisions(): Int {
        val calcul = CalculProvisions()
        for (c in contrats) c.accepter(calcul)
        return calcul.total
    }

    override fun courriers(): List<String> {
        val courriers = Courriers()
        for (c in contrats) c.accepter(courriers)
        return courriers.lignes
    }
}
```

```kotlin
// fichier : situation-2/assurance/configuration/Configuration.kt
package assurance.configuration

import assurance.bureau.Portefeuille
import assurance.bureau.PortefeuilleVisite
import assurance.contrats.demonstration

fun creerPortefeuille(): Portefeuille = PortefeuilleVisite(demonstration)
```

```kotlin
// test : situation-2/assurance/CorrectionTest.kt
package assurance

import assurance.configuration.creerPortefeuille
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class CorrectionTest {
    private val portefeuille = creerPortefeuille()

    @Test
    fun `les primes suivent les regles de chaque contrat`() {
        // 600 + 240 + 80 + 300 + 20
        assertEquals(1240, portefeuille.primes())
    }

    @Test
    fun `les provisions n oublient pas les voyages`() {
        // 1000 + 4000 + 100 + 2500 + 100
        assertEquals(7700, portefeuille.provisions())
    }

    @Test
    fun `un courrier par contrat dans l ordre`() {
        val attendu = listOf(
            "AB-123 : contrôle technique à envoyer",
            "12 rue Haute : attestation jointe",
            "Japon : carte d'assistance jointe",
            "3 quai Bas : attestation jointe",
            "Italie : carte d'assistance jointe"
        )
        assertEquals(attendu, portefeuille.courriers())
    }

    @Test
    fun `appeler deux fois donne le meme resultat`() {
        portefeuille.primes()
        assertEquals(1240, portefeuille.primes())
    }
}
```

**b. Choix techniques**

1. C'est du polymorphisme simple, plus facile à lire. Mais chaque nouveau calcul modifierait les trois classes de contrat, partagées avec dix applications qui n'en ont pas besoin. Le Visiteur regroupe un calcul entier dans **une** classe. Le collègue aurait raison si les **types** changeaient souvent et les calculs jamais.
2. **Non, cela ne compile pas.** La surcharge est choisie à la **compilation**, d'après le type déclaré : ici `Contrat`, et il n'existe pas de `calculer(c: Contrat)`. Seule une méthode redéfinie est choisie à l'**exécution**. `contrat.accepter(v)` trouve le vrai type, qui rappelle la bonne méthode du visiteur : c'est la double répartition.

**Pièges.** Créer un visiteur neuf à chaque calcul, sinon le total s'accumule d'un appel à l'autre.

---

# Situation 3 — État + Observateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « les actions permises dépendent de l'étape » | comportement selon l'état interne → État |
| tableau actions × étapes avec des flèches | automate → État |
| « Chaque méthode commence par trois `if` sur l'étape » | conditions à remplacer par des classes → État |
| « À chaque passage, plusieurs services sont mis au courant » | réagir aux changements d'un objet → Observateur |
| « le programme de fidélité voudra aussi suivre » | souscription, sans modifier le sujet → Observateur |

**Justification.** L'État modifie le comportement de la réparation quand son étape change. L'Observateur prévient des services inconnus d'elle. Les deux se rencontrent en **un seul point** : le changement d'étape.

**Patrons proches écartés**
- *Stratégie* : personne ne choisit l'étape de l'extérieur, elle découle des actions.
- *Médiateur* : les services ne se parlent pas entre eux, l'information va dans un seul sens.
- *Commande* : on ne garde ni n'annule les actions.

```mermaid
classDiagram
    class Reparation { <<interface>> }
    class ReparationSuivie { ~prix Int -etape Etape -abonnes List +abonner(a) ~passerA(e) }
    class Etape { <<abstract>> +nom String +diagnostiquer(r, prix) +accepter(r) +refuser(r) +terminer(r) }
    class Depose
    class Devis
    class EnReparation
    class Pret
    class Abonne { <<interface>> +etapeChangee(nom, prix) }
    class AbonneSms
    class AbonneFacturation
    class AbonneTableau
    Reparation <|.. ReparationSuivie
    ReparationSuivie o--> "1" Etape : courante
    ReparationSuivie o--> "*" Abonne
    Etape <|-- Depose
    Etape <|-- Devis
    Etape <|-- EnReparation
    Etape <|-- Pret
    Abonne <|.. AbonneSms
    Abonne <|.. AbonneFacturation
    Abonne <|.. AbonneTableau
```

Rôles : `ReparationSuivie` = Contexte **et** Diffuseur, `Etape` = État, ses quatre filles = États concrets, `Abonne` = Observateur, `AbonneX` = Observateurs concrets.

```mermaid
sequenceDiagram
    actor T as Technicien
    participant R as ReparationSuivie
    participant D as Depose
    participant A as Abonne
    T->>R: terminer()
    R->>D: terminer(r)
    D--xR: ActionInterdite
    R--xT: ActionInterdite
    Note over R,A: aucun service prévenu
    T->>R: diagnostiquer(80)
    R->>D: diagnostiquer(r, 80)
    D->>R: prix = 80
    D->>R: passerA(Devis)
    loop pour chaque abonné
        R->>A: etapeChangee("DEVIS", 80)
    end
```

Fichiers à supprimer : `situation-3/atelier/suivi/ReparationHistorique.kt`

```kotlin
// fichier : situation-3/atelier/suivi/ReparationSuivie.kt
package atelier.suivi

interface Abonne {
    fun etapeChangee(nom: String, prix: Int)
}

class ReparationSuivie : Reparation {
    internal var prix = 0
    private var etape: Etape = Depose()
    private val abonnes = mutableListOf<Abonne>()

    fun abonner(a: Abonne) {
        abonnes.add(a)
    }

    internal fun passerA(nouvelle: Etape) {
        etape = nouvelle
        for (a in abonnes) a.etapeChangee(nouvelle.nom, prix)
    }

    override fun diagnostiquer(prix: Int) = etape.diagnostiquer(this, prix)
    override fun accepter() = etape.accepter(this)
    override fun refuser() = etape.refuser(this)
    override fun terminer() = etape.terminer(this)
    override fun etape() = etape.nom
}

abstract class Etape(val nom: String) {
    open fun diagnostiquer(r: ReparationSuivie, prix: Int) { throw ActionInterdite("diagnostiquer", nom) }
    open fun accepter(r: ReparationSuivie) { throw ActionInterdite("accepter", nom) }
    open fun refuser(r: ReparationSuivie) { throw ActionInterdite("refuser", nom) }
    open fun terminer(r: ReparationSuivie) { throw ActionInterdite("terminer", nom) }
}

class Depose : Etape("DEPOSE") {
    override fun diagnostiquer(r: ReparationSuivie, prix: Int) {
        r.prix = prix
        r.passerA(Devis())
    }
}

class Devis : Etape("DEVIS") {
    override fun accepter(r: ReparationSuivie) = r.passerA(EnReparation())
    override fun refuser(r: ReparationSuivie) {
        r.prix = 20
        r.passerA(Pret())
    }
}

class EnReparation : Etape("EN REPARATION") {
    override fun terminer(r: ReparationSuivie) = r.passerA(Pret())
}

class Pret : Etape("PRET")
```

```kotlin
// fichier : situation-3/atelier/suivi/Abonnes.kt
package atelier.suivi

import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau

class AbonneSms(private val sms: Sms) : Abonne {
    override fun etapeChangee(nom: String, prix: Int) {
        if (nom == "DEVIS") sms.envoyer("Devis : $prix euros")
        if (nom == "PRET") sms.envoyer("Appareil prêt, à payer : $prix euros")
    }
}

class AbonneFacturation(private val facturation: Facturation) : Abonne {
    override fun etapeChangee(nom: String, prix: Int) {
        if (nom == "PRET") facturation.facturer(prix)
    }
}

class AbonneTableau(private val tableau: Tableau) : Abonne {
    override fun etapeChangee(nom: String, prix: Int) = tableau.noter(nom)
}
```

```kotlin
// fichier : situation-3/atelier/configuration/Configuration.kt
package atelier.configuration

import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau
import atelier.suivi.AbonneFacturation
import atelier.suivi.AbonneSms
import atelier.suivi.AbonneTableau
import atelier.suivi.Reparation
import atelier.suivi.ReparationSuivie

fun creerReparation(sms: Sms, facturation: Facturation, tableau: Tableau): Reparation {
    val reparation = ReparationSuivie()
    reparation.abonner(AbonneSms(sms))
    reparation.abonner(AbonneFacturation(facturation))
    reparation.abonner(AbonneTableau(tableau))
    return reparation
}
```

```kotlin
// test : situation-3/atelier/CorrectionTest.kt
package atelier

import atelier.configuration.creerReparation
import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau
import atelier.suivi.ActionInterdite
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val sms = Sms()
    private val facturation = Facturation()
    private val tableau = Tableau()
    private val reparation = creerReparation(sms, facturation, tableau)

    @Test
    fun `une reparation acceptee previent chaque service au bon moment`() {
        reparation.diagnostiquer(80)
        reparation.accepter()
        assertEquals(0, facturation.montants.size)
        reparation.terminer()
        assertEquals("PRET", reparation.etape())
        assertEquals(listOf("Devis : 80 euros", "Appareil prêt, à payer : 80 euros"), sms.envoyes)
        assertEquals(listOf(80), facturation.montants)
        assertEquals(listOf("DEVIS", "EN REPARATION", "PRET"), tableau.etapes)
    }

    @Test
    fun `un devis refuse coute 20 euros`() {
        reparation.diagnostiquer(80)
        reparation.refuser()
        assertEquals(listOf(20), facturation.montants)
        assertEquals(listOf("DEVIS", "PRET"), tableau.etapes)
    }

    @Test
    fun `une action interdite ne change rien et ne previent personne`() {
        assertThrows<ActionInterdite> { reparation.terminer() }
        assertThrows<ActionInterdite> { reparation.accepter() }
        assertEquals("DEPOSE", reparation.etape())
        assertEquals(0, sms.envoyes.size + tableau.etapes.size)
        reparation.diagnostiquer(80)
        assertThrows<ActionInterdite> { reparation.diagnostiquer(90) }
        reparation.accepter()
        assertThrows<ActionInterdite> { reparation.refuser() }
        reparation.terminer()
        assertEquals(listOf(80), facturation.montants)
    }
}
```

**b. Choix techniques**

1. **La réparation, dans `passerA`.** Un seul endroit : impossible d'oublier un service (défaut actuel de `refuser`) et impossible de prévenir quand l'action est refusée, puisque l'exception part avant. Si chaque étape prévenait, l'appel serait recopié dans chaque transition et les étapes dépendraient des abonnés.
2. **Refus par défaut** : chaque étape n'écrit que ce qu'elle permet, et une étape nouvelle est sûre dès le départ. Des méthodes abstraites obligeraient à réfléchir à chaque case, mais 12 des 16 cases seraient le même refus recopié. Inconvénient du défaut : si on ajoute une action, le compilateur ne signale pas les étapes à revoir.

**Pièges.** Modifier le prix **avant** `passerA`, sinon les services reçoivent l'ancien. Les `if` sur le nom dans les abonnés sont acceptables : c'est leur propre filtre, pas le comportement de la réparation.

---

# Situation 4 — Adaptateur + Décorateur

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « en minutes et en centimes de dollar », « en jours et en euros » | interfaces incompatibles → Adaptateur |
| « leurs bibliothèques : on ne peut pas les changer » | code existant à faire collaborer → Adaptateur |
| « Je ne veux voir que des `Cours` » | une interface cible → Adaptateur |
| « s'ajouter à n'importe quel cours », « à un cours qui a déjà une option » | enveloppes empilables → Décorateur |
| « dans l'ordre où on le vend » | composition à l'exécution → Décorateur |

**Justification.** Un Adaptateur par fournisseur transforme ses données en `Cours`. Les options sont des Décorateurs de `Cours` : comme les adaptateurs parlent déjà `Cours`, une option marche avec tous les fournisseurs, présents et futurs.

**Patrons proches écartés**
- *Composite* : une option contient **un seul** cours et l'enrichit ; elle n'additionne pas des enfants.
- *Proxy* : il garde la même interface, mais pour contrôler l'accès, pas pour ajouter un prix et un titre.
- *Bridge* (hors programme exigé) : il se prévoit dès la conception, l'Adaptateur répare une incompatibilité existante.

```mermaid
classDiagram
    class Cours { <<interface>> +titre() String +heures() Int +prix() Int }
    class CoursOpenLearn { -source OnlineCourse }
    class CoursCampus { -source Module }
    class OptionCours { <<abstract>> #base Cours }
    class Certificat
    class Tutorat
    class TarifEtudiant
    Page --> Cours
    Cours <|.. CoursOpenLearn
    Cours <|.. CoursCampus
    CoursOpenLearn --> OnlineCourse : traduit
    CoursCampus --> Module : traduit
    Cours <|.. OptionCours
    OptionCours o--> "1" Cours : enveloppe
    OptionCours <|-- Certificat
    OptionCours <|-- Tutorat
    OptionCours <|-- TarifEtudiant
```

Rôles : `Cours` = Interface cible **et** Composant, `CoursOpenLearn`/`CoursCampus` = Adaptateurs **et** Composants concrets, `OnlineCourse`/`Module` = Services adaptés, `OptionCours` = Décorateur de base, les trois options = Décorateurs concrets, `Page` = Client.

```mermaid
sequenceDiagram
    participant P as Page
    participant E as TarifEtudiant
    participant C as Certificat
    participant A as CoursOpenLearn
    participant O as OnlineCourse
    P->>E: prix()
    E->>C: prix()
    C->>A: prix()
    A->>O: usdCents
    O-->>A: 10000
    A-->>C: 9000
    C-->>E: 13900
    E-->>P: 11120
```

Fichiers à supprimer : `situation-4/formation/cours/CoursHistorique.kt`

```kotlin
// fichier : situation-4/formation/cours/Fournisseurs.kt
package formation.cours

import campus.Module
import openlearn.OnlineCourse

class CoursOpenLearn(private val source: OnlineCourse) : Cours {
    override fun titre() = source.name
    override fun heures() = (source.durationMinutes + 59) / 60
    override fun prix() = source.usdCents * 90 / 100
}

class CoursCampus(private val source: Module) : Cours {
    override fun titre() = source.libelle
    override fun heures() = source.jours * 7
    override fun prix() = source.prixParJour * source.jours * 100
}
```

```kotlin
// fichier : situation-4/formation/cours/Options.kt
package formation.cours

abstract class OptionCours(protected val base: Cours) : Cours {
    override fun heures() = base.heures()
}

class Certificat(base: Cours) : OptionCours(base) {
    override fun titre() = base.titre() + " + certificat"
    override fun prix() = base.prix() + 4900
}

class Tutorat(base: Cours) : OptionCours(base) {
    override fun titre() = base.titre() + " + tutorat"
    override fun prix() = base.prix() + 500 * base.heures()
}

class TarifEtudiant(base: Cours) : OptionCours(base) {
    override fun titre() = base.titre() + " (étudiant)"
    override fun prix() = base.prix() * 80 / 100
}
```

```kotlin
// fichier : situation-4/formation/configuration/Configuration.kt
package formation.configuration

import campus.Module
import formation.cours.Certificat
import formation.cours.Cours
import formation.cours.CoursCampus
import formation.cours.CoursOpenLearn
import formation.cours.TarifEtudiant
import formation.cours.Tutorat
import openlearn.OnlineCourse

private val kotlin = OnlineCourse("Kotlin Basics", 610, 10000)
private val uml = Module("UML", 3, 300)

fun creerCatalogue(): Map<String, Cours> = mapOf(
    "KOTLIN" to CoursOpenLearn(kotlin),
    "KOTLIN-ETU" to TarifEtudiant(Certificat(CoursOpenLearn(kotlin))),
    "UML-SUIVI" to Tutorat(CoursCampus(uml)),
    "UML-ETU" to Certificat(TarifEtudiant(CoursCampus(uml)))
)
```

```kotlin
// test : situation-4/formation/CorrectionTest.kt
package formation

import formation.configuration.creerCatalogue
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class CorrectionTest {
    private val catalogue = creerCatalogue()

    private fun verifier(code: String, titre: String, heures: Int, prix: Int) {
        val cours = catalogue.getValue(code)
        assertEquals(titre, cours.titre())
        assertEquals(heures, cours.heures())
        assertEquals(prix, cours.prix())
    }

    @Test
    fun `un cours OpenLearn est traduit et arrondi au dessus`() = verifier("KOTLIN", "Kotlin Basics", 11, 9000)

    @Test
    fun `le tarif etudiant porte aussi sur le certificat ajoute avant`() =
        verifier("KOTLIN-ETU", "Kotlin Basics + certificat (étudiant)", 11, 11120)

    @Test
    fun `le tutorat depend des heures du module Campus`() = verifier("UML-SUIVI", "UML + tutorat", 21, 100500)

    @Test
    fun `le certificat ajoute apres garde son plein tarif`() =
        verifier("UML-ETU", "UML (étudiant) + certificat", 21, 76900)
}
```

Test attendu en plus, avec les noms de ce corrigé (à adapter aux tiens) :

```kotlin
// test : situation-4/formation/OptionsTest.kt
package formation

import formation.cours.Certificat
import formation.cours.Cours
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class OptionsTest {
    /** Un faux cours suffit pour tester une option, sans aucun fournisseur. */
    private class CoursTest : Cours {
        override fun titre() = "Test"
        override fun heures() = 1
        override fun prix() = 1000
    }

    @Test
    fun `une option peut etre ajoutee deux fois`() {
        val cours = Certificat(Certificat(CoursTest()))
        assertEquals("Test + certificat + certificat", cours.titre())
        assertEquals(10800, cours.prix())
    }
}
```

**b. Choix techniques**

1. Non. Les adaptateurs gardent un objet d'une interface **différente** et la **traduisent**, sans rien ajouter. Les options gardent un objet de la **même** interface et **ajoutent** un comportement ; c'est pour cela qu'elles s'empilent. Un adaptateur ne s'empile pas sur un autre.
2. Oui : pour Kotlin, 11 120 si le certificat vient avant, 7 200 + 4 900 = 12 100 s'il vient après. Dans cette solution, c'est celui qui assemble (`Configuration.kt`) qui garantit l'ordre. C'est souple, mais facile à rater. Si l'ordre devait toujours être le même, il vaudrait mieux l'enfermer dans une Factory ou un Builder qui empile les options correctement.

**Pièges.** `durationMinutes / 60` arrondit en dessous : 610 minutes font 11 heures, pas 10. Une option ne doit jamais dépendre d'un fournisseur.
