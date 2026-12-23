# Corrigé — Examen blanc 03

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

# Situation 1 — Builder

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « se compose petit à petit », « dans l'ordre qu'il veut » | construction par étapes |
| constructeur à six paramètres, `null`, inversion | constructeur « télescopique » |
| « vérifie que le séjour est cohérent avant » | contrôle final dans `construire()` |
| « une fois terminé il ne doit plus bouger » | produit immuable, séparé de celui qui le construit |

**Justification.** Le Builder connaît les étapes de composition de l'objet et ne le renvoie qu'à la fin, par `construire()`. L'assistant n'a pas à connaître les détails du séjour.

**Patrons proches écartés**
- *Factory* : elle rend un objet **en un seul appel**. Ici les informations arrivent une par une.
- *Abstract Factory* : elle crée une famille d'objets assortis tout de suite. Le cours dit que le Builder a le but inverse.
- *Prototype* : on ne part pas d'un séjour existant.

```mermaid
classDiagram
    class Assistant { <<interface>> +repondre(question, reponse) +terminer() Sejour }
    class AssistantSejour { -monteur MonteurSejour }
    class MonteurSejour { -destination -nuits -hotel -vol -petitDejeuner -activites +destination(d) +nuits(n) +hotel(h) +vol(v) +petitDejeuner(b) +activite(a) +construire() Sejour }
    class Sejour { +destination +nuits +hotel +vol +petitDejeuner +activites }
    Assistant <|.. AssistantSejour
    AssistantSejour --> MonteurSejour
    MonteurSejour ..> Sejour : construit
```

Rôles : `MonteurSejour` = Builder (monteur concret), `Sejour` = Produit, `AssistantSejour` = celui qui conduit les étapes. L'interface Builder et le Directeur du schéma complet sont inutiles ici : une seule façon de construire, et les étapes viennent du client.

```mermaid
sequenceDiagram
    actor C as Client
    participant A as AssistantSejour
    participant M as MonteurSejour
    participant S as Sejour
    C->>A: repondre("petitdej", "oui")
    A->>M: petitDejeuner(true)
    C->>A: repondre("destination", "Rome")
    A->>M: destination("Rome")
    C->>A: repondre("nuits", "3")
    A->>M: nuits(3)
    C->>A: terminer()
    A->>M: construire()
    M--xA: SejourInvalide("petit déjeuner sans hôtel")
    A--xC: SejourInvalide
    C->>A: repondre("hotel", "Forum")
    A->>M: hotel("Forum")
    C->>A: terminer()
    A->>M: construire()
    M->>S: new
    M-->>A: sejour
    A-->>C: sejour
```

Fichiers à supprimer : `situation-1/sejour/site/AssistantHistorique.kt`

```kotlin
// fichier : situation-1/sejour/modele/MonteurSejour.kt
package sejour.modele

class MonteurSejour {
    private var destination: String? = null
    private var nuits: Int? = null
    private var hotel: String? = null
    private var vol: String? = null
    private var petitDejeuner = false
    private val activites = mutableListOf<String>()

    fun destination(d: String): MonteurSejour { destination = d; return this }
    fun nuits(n: Int): MonteurSejour { nuits = n; return this }
    fun hotel(h: String): MonteurSejour { hotel = h; return this }
    fun vol(v: String): MonteurSejour { vol = v; return this }
    fun petitDejeuner(oui: Boolean): MonteurSejour { petitDejeuner = oui; return this }
    fun activite(a: String): MonteurSejour { activites.add(a); return this }

    fun construire(): Sejour {
        val d = destination ?: throw SejourInvalide("destination manquante")
        val n = nuits ?: throw SejourInvalide("nombre de nuits manquant")
        if (n < 1 || n > 30) throw SejourInvalide("nombre de nuits invalide : $n")
        if (petitDejeuner && hotel == null) throw SejourInvalide("petit déjeuner sans hôtel")
        return Sejour(d, n, hotel, vol, petitDejeuner, activites.toList())
    }
}
```

```kotlin
// fichier : situation-1/sejour/modele/Sejour.kt
package sejour.modele

class Sejour internal constructor(
    val destination: String,
    val nuits: Int,
    val hotel: String?,
    val vol: String?,
    val petitDejeuner: Boolean,
    val activites: List<String>
)

class SejourInvalide(raison: String) : Exception(raison)
```

```kotlin
// fichier : situation-1/sejour/site/AssistantSejour.kt
package sejour.site

import sejour.modele.MonteurSejour
import sejour.modele.Sejour

class AssistantSejour : Assistant {
    private val monteur = MonteurSejour()

    override fun repondre(question: String, reponse: String) {
        when (question) {
            "destination" -> monteur.destination(reponse)
            "nuits" -> monteur.nuits(reponse.toInt())
            "hotel" -> monteur.hotel(reponse)
            "vol" -> monteur.vol(reponse)
            "petitdej" -> monteur.petitDejeuner(reponse == "oui")
            "activite" -> monteur.activite(reponse)
            else -> throw IllegalArgumentException("Question inconnue : $question")
        }
    }

    override fun terminer(): Sejour = monteur.construire()
}
```

```kotlin
// fichier : situation-1/sejour/configuration/Configuration.kt
package sejour.configuration

import sejour.site.Assistant
import sejour.site.AssistantSejour

fun creerAssistant(): Assistant = AssistantSejour()
```

```kotlin
// test : situation-1/sejour/CorrectionTest.kt
package sejour

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import sejour.configuration.creerAssistant
import sejour.modele.SejourInvalide

class CorrectionTest {
    private val assistant = creerAssistant()

    @Test
    fun `l ordre des reponses est libre et les options facultatives`() {
        assistant.repondre("nuits", "3")
        assistant.repondre("vol", "AF1")
        assistant.repondre("destination", "Rome")
        val s = assistant.terminer()
        assertEquals("Rome", s.destination)
        assertEquals("AF1", s.vol)
        assertNull(s.hotel)
        assertEquals(false, s.petitDejeuner)
    }

    @Test
    fun `un sejour incomplet ou incoherent est refuse`() {
        assertThrows<SejourInvalide> { assistant.terminer() }
        assistant.repondre("destination", "Rome")
        assertThrows<SejourInvalide> { assistant.terminer() }
        assistant.repondre("nuits", "31")
        assertThrows<SejourInvalide> { assistant.terminer() }
        assistant.repondre("nuits", "30")
        assistant.repondre("petitdej", "oui")
        assertThrows<SejourInvalide> { assistant.terminer() }
        assistant.repondre("hotel", "Forum")
        assertEquals(30, assistant.terminer().nuits)
    }

    @Test
    fun `un sejour termine ne change plus`() {
        assistant.repondre("destination", "Rome")
        assistant.repondre("nuits", "2")
        assistant.repondre("activite", "Colisée")
        val premier = assistant.terminer()
        assistant.repondre("activite", "Vatican")
        assertEquals(listOf("Colisée"), premier.activites)
        assertEquals(listOf("Colisée", "Vatican"), assistant.terminer().activites)
    }

    @Test
    fun `une question inconnue est refusee`() {
        assertThrows<IllegalArgumentException> { assistant.repondre("couleur", "bleu") }
    }
}
```

**b. Choix techniques**

1. Les arguments nommés règlent l'inversion des paramètres, mais exigent **toutes les valeurs en même temps**. Ici elles arrivent une par une, dans un ordre libre, avec des `activite` répétées : il faut un objet qui garde le travail en cours. Le Builder apporte aussi un contrôle final séparé. Les arguments nommés suffisent quand toutes les valeurs sont connues au même endroit : dans ce cas, un Builder en Kotlin est du code en trop.
2. **À la fin**, dans `construire()`. À chaque réponse c'est impossible : `petitdej` peut arriver avant `hotel`. Dans le `init` de `Sejour`, c'est défendable et même plus sûr, car aucun séjour incohérent ne peut exister ; mais les réponses manquantes, elles, ne peuvent être vues que par le monteur.

**Pièges.** `activites.toList()` : sans copie, le premier séjour change avec le deuxième (R3).

---

# Situation 2 — Proxy

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « un contrôle avant chaque accès » | contrôler la demande **avant** l'objet réel → proxy de protection |
| « une trace de chaque tentative » | agir avant ou après l'appel → proxy de journalisation |
| « Le même dossier est chargé dix fois » | éviter l'appel réel → proxy de cache |
| « Ni l'archive ni les écrans ne changent » | un substitut avec **la même** interface |

**Justification.** Le Proxy est un substitut de l'objet original : même interface `Dossiers`, il contrôle, agit avant et après, et n'est pas obligé de transmettre l'appel.

**Patrons proches écartés**
- *Décorateur* : même structure, mais son but est d'**ajouter** des comportements que l'on combine librement, et il transmet toujours l'appel. Ici on **contrôle l'accès**, et on peut ne pas transmettre.
- *Adaptateur* : il change l'interface. Ici elle est identique des deux côtés.

```mermaid
classDiagram
    class Dossiers { <<interface>> +lire(agent, numero) String +ecrire(agent, numero, texte) }
    class ArchiveCentrale { +appels Int }
    class DossiersControles { -archive Dossiers -journal Journal -dejaLus Map -verifier(agent, action, numero, permis) }
    class Ecran
    Ecran --> Dossiers
    Dossiers <|.. ArchiveCentrale
    Dossiers <|.. DossiersControles
    DossiersControles o--> "1" Dossiers : objet réel
    DossiersControles --> Journal
```

Rôles : `Dossiers` = Interface du service, `ArchiveCentrale` = Service réel, `DossiersControles` = Proxy, `Ecran` = Client.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant P as DossiersControles
    participant J as Journal
    participant A as ArchiveCentrale
    E->>P: lire(roy, "CARDIO-12")
    P->>J: noter("Roy LIRE CARDIO-12 OK")
    alt dossier pas encore lu
        P->>A: lire(roy, "CARDIO-12")
        A-->>P: texte
        P->>P: garde le texte
    end
    P-->>E: texte
    E->>P: lire(roy, "CARDIO-12")
    P->>J: noter("Roy LIRE CARDIO-12 OK")
    P-->>E: texte gardé, sans appel à l'archive
    E->>P: lire(blanc, "CARDIO-12")
    P->>J: noter("Blanc LIRE CARDIO-12 REFUSE")
    P--xE: AccesRefuse
```

```kotlin
// fichier : situation-2/clinique/dossiers/DossiersControles.kt
package clinique.dossiers

class DossiersControles(private val archive: Dossiers, private val journal: Journal) : Dossiers {
    private val dejaLus = mutableMapOf<String, String>()

    override fun lire(agent: Agent, numero: String): String {
        verifier(agent, "LIRE", numero, memeService(agent, numero))
        val connu = dejaLus[numero]
        if (connu != null) return connu
        val texte = archive.lire(agent, numero)
        dejaLus[numero] = texte
        return texte
    }

    override fun ecrire(agent: Agent, numero: String, texte: String) {
        verifier(agent, "ECRIRE", numero, memeService(agent, numero) && agent.medecin)
        archive.ecrire(agent, numero, texte)
        dejaLus.remove(numero)
    }

    private fun memeService(agent: Agent, numero: String) = numero.substringBefore("-") == agent.service

    private fun verifier(agent: Agent, action: String, numero: String, permis: Boolean) {
        journal.noter("${agent.nom} $action $numero ${if (permis) "OK" else "REFUSE"}")
        if (!permis) throw AccesRefuse(agent.nom, numero)
    }
}
```

```kotlin
// fichier : situation-2/clinique/configuration/Configuration.kt
package clinique.configuration

import clinique.dossiers.ArchiveCentrale
import clinique.dossiers.Dossiers
import clinique.dossiers.DossiersControles
import clinique.dossiers.Journal

fun creerDossiers(archive: ArchiveCentrale, journal: Journal): Dossiers = DossiersControles(archive, journal)
```

```kotlin
// test : situation-2/clinique/CorrectionTest.kt
package clinique

import clinique.configuration.creerDossiers
import clinique.dossiers.AccesRefuse
import clinique.dossiers.Agent
import clinique.dossiers.ArchiveCentrale
import clinique.dossiers.Journal
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val archive = ArchiveCentrale()
    private val journal = Journal()
    private val dossiers = creerDossiers(archive, journal)
    private val roy = Agent("Roy", "CARDIO", true)
    private val lea = Agent("Lea", "CARDIO", false)
    private val blanc = Agent("Blanc", "PEDIATRIE", false)

    @Test
    fun `un dossier deja lu n est pas refacture mais reste trace`() {
        assertEquals("Mme Petit : arythmie", dossiers.lire(roy, "CARDIO-12"))
        assertEquals("Mme Petit : arythmie", dossiers.lire(lea, "CARDIO-12"))
        assertEquals(1, archive.appels)
        assertEquals(listOf("Roy LIRE CARDIO-12 OK", "Lea LIRE CARDIO-12 OK"), journal.lignes)
    }

    @Test
    fun `un autre service est refuse meme si le dossier est deja en memoire`() {
        dossiers.lire(roy, "CARDIO-12")
        assertThrows<AccesRefuse> { dossiers.lire(blanc, "CARDIO-12") }
        assertEquals(1, archive.appels)
        assertEquals("Blanc LIRE CARDIO-12 REFUSE", journal.lignes.last())
    }

    @Test
    fun `seul un medecin ecrit`() {
        assertThrows<AccesRefuse> { dossiers.ecrire(lea, "CARDIO-12", "guérie") }
        assertEquals(0, archive.appels)
        assertEquals(listOf("Lea ECRIRE CARDIO-12 REFUSE"), journal.lignes)
    }

    @Test
    fun `apres une ecriture on relit le nouveau texte`() {
        dossiers.lire(roy, "CARDIO-12")
        dossiers.ecrire(roy, "CARDIO-12", "guérie")
        assertEquals("guérie", dossiers.lire(roy, "CARDIO-12"))
        assertEquals(3, archive.appels)
    }
}
```

**b. Choix techniques**

1. **Une seule classe** : c'est court et l'ordre (tracer, contrôler, mémoire, archive) est lisible d'un coup d'œil. **Trois classes** en chaîne : chacune a une seule responsabilité, se teste seule et se retire facilement. En contrepartie, l'ordre devient important et invisible : si la mémoire passe avant le contrôle, un agent interdit lit un dossier déjà chargé. Les deux sont acceptés avec cet argument.
2. Le contrôle dans `Ecran` ne protège que ce qui passe par `Ecran` : un script, une API ou un nouvel écran l'oublierait. De plus, `Ecran` est indiqué non modifiable. Avec le proxy, tout accès à `Dossiers` est contrôlé, quel que soit l'appelant.

**Pièges.** Le contrôle passe **avant** la mémoire des dossiers lus. Il faut oublier le texte après une écriture.

---

# Situation 3 — Méthode (Template Method) + Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « suit toujours les mêmes étapes », « l'ordre est imposé » | squelette d'algorithme dans une classe mère → Méthode |
| « écrire seulement ce qui lui est propre » | étapes redéfinies par les classes filles → Méthode |
| « retirer le titre **s'il y en a un** » | étape facultative avec un corps par défaut → Méthode |
| « L'écran ne doit connaître aucune banque » | cacher les classes concrètes → Factory |
| « on lui trouve le bon import » | création avec une logique particulière → Factory |

**Justification.** La Méthode donne le squelette de l'algorithme dans la classe mère et laisse les filles redéfinir des étapes sans changer la structure. La Factory encapsule le choix et la création de la bonne classe fille.

**Patrons proches écartés**
- *Stratégie* : elle ferait varier l'algorithme par composition. Elle est défendable, voir la question b1, mais ce sont ici des **morceaux** d'un déroulé fixe qui varient.
- *Abstract Factory* : un seul objet est créé (l'import), pas une famille.

```mermaid
classDiagram
    class Importateur { <<interface>> +importer(fichier, lignes) Bilan }
    class ImportateurBanques { -fabrique FabriqueImports }
    class FabriqueImports { +creer(fichier) ImportReleve }
    class ImportReleve { <<abstract>> +executer(lignes) Bilan #sansTitre(lignes) List #convertir(ligne)* Operation -controler(operations) }
    class ImportAlpes { #sansTitre(lignes) List #convertir(ligne) Operation }
    class ImportNord { #convertir(ligne) Operation }
    Importateur <|.. ImportateurBanques
    ImportateurBanques --> FabriqueImports
    FabriqueImports ..> ImportReleve : crée
    ImportReleve <|-- ImportAlpes
    ImportReleve <|-- ImportNord
    ImportReleve --> Comptabilite
```

Rôles : `ImportReleve` = Classe abstraite, `executer` = patron de méthode, `convertir` = étape abstraite, `sansTitre` = étape facultative, `ImportAlpes`/`ImportNord` = Classes concrètes ; `FabriqueImports` = Factory, `ImportReleve` = Produit.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant I as ImportateurBanques
    participant F as FabriqueImports
    participant A as ImportAlpes
    participant C as Comptabilite
    E->>I: importer("alpes_janvier.csv", lignes)
    I->>F: creer("alpes_janvier.csv")
    F->>A: new
    F-->>I: importAlpes
    I->>A: executer(lignes)
    A->>A: retire les lignes vides
    A->>A: sansTitre(lignes)
    loop pour chaque ligne
        A->>A: convertir(ligne)
    end
    A->>A: controler(operations)
    A->>C: enregistrer(operations)
    A-->>I: Bilan(2, total)
    I-->>E: Bilan
```

Fichiers à supprimer : `situation-3/banque/importation/ImportateurHistorique.kt`

```kotlin
// fichier : situation-3/banque/importation/ImportReleve.kt
package banque.importation

import banque.compta.Comptabilite
import banque.compta.Operation

abstract class ImportReleve(private val compta: Comptabilite) {

    /** Les étapes imposées. En Kotlin, une méthode est finale par défaut : une banque ne peut pas la changer. */
    fun executer(lignes: List<String>): Bilan {
        val utiles = sansTitre(lignes.filter { it != "" })
        val operations = utiles.map { convertir(it) }
        controler(operations)
        compta.enregistrer(operations)
        return Bilan(operations.size, operations.sumOf { it.centimes })
    }

    protected open fun sansTitre(lignes: List<String>): List<String> = lignes

    protected abstract fun convertir(ligne: String): Operation

    private fun controler(operations: List<Operation>) {
        for (o in operations) {
            if (o.centimes == 0) throw ReleveInvalide("Montant nul : ${o.libelle}")
        }
    }
}

class ImportAlpes(compta: Comptabilite) : ImportReleve(compta) {
    override fun sansTitre(lignes: List<String>) = lignes.drop(1)

    override fun convertir(ligne: String): Operation {
        val m = ligne.split(";")
        return Operation(m[0], m[1], m[2].replace(",", "").toInt())
    }
}

class ImportNord(compta: Comptabilite) : ImportReleve(compta) {
    override fun convertir(ligne: String): Operation {
        val m = ligne.split("|")
        val d = m[0].split("/")
        return Operation("${d[2]}-${d[1]}-${d[0]}", m[2], m[1].toInt())
    }
}
```

```kotlin
// fichier : situation-3/banque/importation/ImportateurBanques.kt
package banque.importation

import banque.compta.Comptabilite

class FabriqueImports(private val compta: Comptabilite) {
    fun creer(fichier: String): ImportReleve =
        if (fichier.startsWith("alpes_")) ImportAlpes(compta)
        else if (fichier.startsWith("nord_")) ImportNord(compta)
        else throw FormatInconnu(fichier)
}

class ImportateurBanques(private val fabrique: FabriqueImports) : Importateur {
    override fun importer(fichier: String, lignes: List<String>): Bilan = fabrique.creer(fichier).executer(lignes)
}
```

```kotlin
// fichier : situation-3/banque/configuration/Configuration.kt
package banque.configuration

import banque.compta.Comptabilite
import banque.importation.FabriqueImports
import banque.importation.Importateur
import banque.importation.ImportateurBanques

fun creerImportateur(compta: Comptabilite): Importateur = ImportateurBanques(FabriqueImports(compta))
```

```kotlin
// test : situation-3/banque/CorrectionTest.kt
package banque

import banque.compta.Comptabilite
import banque.compta.Operation
import banque.configuration.creerImportateur
import banque.importation.Bilan
import banque.importation.FormatInconnu
import banque.importation.ReleveInvalide
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val compta = Comptabilite()
    private val importateur = creerImportateur(compta)

    @Test
    fun `le credit des alpes ignore le titre et les lignes vides`() {
        val lignes = listOf("", "date;libelle;montant", "2027-01-05;Loyer;-650,00", "", "2027-01-06;Salaire;2100,50")
        assertEquals(Bilan(2, 145050), importateur.importer("alpes_janvier.csv", lignes))
        assertEquals(Operation("2027-01-05", "Loyer", -65000), compta.operations[0])
    }

    @Test
    fun `la banque du nord convertit la date et n a pas de titre`() {
        assertEquals(Bilan(1, -4500), importateur.importer("nord_a.txt", listOf("05/01/2027|-4500|Internet")))
        assertEquals(listOf(Operation("2027-01-05", "Internet", -4500)), compta.operations)
    }

    @Test
    fun `une erreur a la derniere ligne n enregistre rien`() {
        val lignes = listOf("05/01/2027|-4500|Internet", "06/01/2027|0|Erreur")
        assertThrows<ReleveInvalide> { importateur.importer("nord_a.txt", lignes) }
        assertEquals(0, compta.operations.size)
    }

    @Test
    fun `un fichier inconnu est refuse`() {
        assertThrows<FormatInconnu> { importateur.importer("sud_a.txt", listOf("x")) }
    }
}
```

**b. Choix techniques**

1. **Héritage (Méthode)** : l'ordre est verrouillé dans la classe mère, chaque banque est une seule classe, on ne peut pas oublier un morceau grâce à `abstract`. **Composition (Stratégie)** : on peut changer de convertisseur à l'exécution et le tester seul. Ici la banque ne change pas pendant l'import et l'ordre est imposé par le commissaire : la Méthode est plus directe. Le cours résume : Méthode = hiérarchie, statique ; Stratégie = composition, dynamique.
2. Dans la factory, un seul endroit à modifier quand une banque arrive. Dans l'écran, le choix serait recopié à chaque endroit qui importe (écran, import de nuit, API), et l'écran dépendrait de toutes les classes concrètes.

**Pièges.** Il faut tout convertir et tout contrôler **avant** d'enregistrer. Retirer le titre après les lignes vides, sinon on supprime une ligne vide à la place du titre.

---

# Situation 4 — Commande + Composite

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « RETOUR », « retrouver exactement ce qu'il y avait avant » | annuler une action → Commande |
| « relancer le même effet », « se prépare la semaine d'avant » | rejouer, différer, mettre en liste → Commande |
| « La régie ne connaît ni la lumière, ni le son » | l'action est un objet autonome → Commande |
| « l'éclair, qui est lui-même un groupe » | arborescence → Composite |
| « ranger un groupe comme n'importe quel effet » | groupe et élément derrière la même interface → Composite |

**Justification.** La Commande transforme une action en objet autonome, avec ses paramètres, que l'on peut mettre en liste, lancer plus tard et annuler. Le Composite permet à un groupe d'effets d'être lui-même un effet ; ce mélange s'appelle souvent une « macro-commande ».

**Patrons proches écartés**
- *Mémento* : il sauvegarde l'état complet d'un objet. Voir la question b1.
- *Stratégie* : elle offre plusieurs façons de faire **la même chose**. Ici chaque effet fait une chose différente.
- *Itérateur* : la liste avance pas à pas, mais le vrai besoin est de lancer et de défaire.

```mermaid
classDiagram
    class Regie { <<interface>> +go() +retour() }
    class RegieEffets { -effets List -position Int }
    class Effet { <<interface>> +lancer() +defaire() }
    class Lumiere { -console -zone -niveau -avant }
    class Son { -console -nom -avant }
    class Groupe { -effets List }
    Regie <|.. RegieEffets
    RegieEffets o--> "*" Effet
    Effet <|.. Lumiere
    Effet <|.. Son
    Effet <|.. Groupe
    Groupe o--> "*" Effet
    Lumiere --> Console
    Son --> Console
```

Rôles : `RegieEffets` = Invocateur (demandeur), `Effet` = Commande **et** Composant, `Lumiere`/`Son` = Commandes concrètes **et** Feuilles, `Groupe` = Composite, `Console` = Récepteur, `Configuration` = Client.

```mermaid
sequenceDiagram
    actor R as Régisseur
    participant G as RegieEffets
    participant O as Groupe
    participant L as Lumiere
    participant S as Son
    participant C as Console
    R->>G: go()
    G->>O: lancer()
    O->>L: lancer()
    L->>C: niveau("scène")
    C-->>L: 80
    L->>C: regler("scène", 20)
    O->>S: lancer()
    S->>C: son
    C-->>S: "silence"
    S->>C: jouer("tonnerre")
    R->>G: retour()
    G->>O: defaire()
    Note over O: ordre inverse
    O->>S: defaire()
    S->>C: jouer("silence")
    O->>L: defaire()
    L->>C: regler("scène", 80)
```

Fichiers à supprimer : `situation-4/theatre/regie/RegieHistorique.kt`

```kotlin
// fichier : situation-4/theatre/regie/Effets.kt
package theatre.regie

import theatre.materiel.Console

interface Effet {
    fun lancer()
    fun defaire()
}

class Lumiere(private val console: Console, private val zone: String, private val niveau: Int) : Effet {
    private var avant = 0

    override fun lancer() {
        avant = console.niveau(zone)
        console.regler(zone, niveau)
    }

    override fun defaire() = console.regler(zone, avant)
}

class Son(private val console: Console, private val nom: String) : Effet {
    private var avant = "silence"

    override fun lancer() {
        avant = console.son
        console.jouer(nom)
    }

    override fun defaire() = console.jouer(avant)
}

class Groupe(private val effets: List<Effet>) : Effet {
    override fun lancer() { for (e in effets) e.lancer() }
    override fun defaire() { for (e in effets.reversed()) e.defaire() }
}
```

```kotlin
// fichier : situation-4/theatre/regie/RegieEffets.kt
package theatre.regie

class RegieEffets(private val effets: List<Effet>) : Regie {
    /** Nombre d'effets déjà lancés. */
    private var position = 0

    override fun go() {
        if (position == effets.size) return
        effets[position].lancer()
        position++
    }

    override fun retour() {
        if (position == 0) return
        position--
        effets[position].defaire()
    }
}
```

```kotlin
// fichier : situation-4/theatre/configuration/Configuration.kt
package theatre.configuration

import theatre.materiel.Console
import theatre.regie.Groupe
import theatre.regie.Lumiere
import theatre.regie.Regie
import theatre.regie.RegieEffets
import theatre.regie.Son

fun creerRegie(console: Console): Regie {
    val eclair = Groupe(listOf(Lumiere(console, "fond", 100), Lumiere(console, "scène", 60)))
    val orage = Groupe(listOf(Lumiere(console, "scène", 20), Son(console, "tonnerre"), eclair))
    return RegieEffets(listOf(Lumiere(console, "scène", 80), orage, Son(console, "silence")))
}
```

```kotlin
// test : situation-4/theatre/CorrectionTest.kt
package theatre

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import theatre.configuration.creerRegie
import theatre.materiel.Console

class CorrectionTest {
    private val console = Console()
    private val regie = creerRegie(console)

    @Test
    fun `un seul go lance tout le groupe`() {
        regie.go()
        regie.go()
        assertEquals("scène 60, fond 100, tonnerre", console.resume())
    }

    @Test
    fun `retour remet exactement les valeurs d avant dans l ordre inverse`() {
        regie.go()
        regie.go()
        console.journal.clear()
        regie.retour()
        assertEquals("scène 80, fond 0, silence", console.resume())
        assertEquals(listOf("scène=20", "fond=0", "son=silence", "scène=80"), console.journal)
    }

    @Test
    fun `un effet defait peut etre relance`() {
        regie.go()
        regie.go()
        regie.retour()
        regie.go()
        assertEquals("scène 60, fond 100, tonnerre", console.resume())
    }

    @Test
    fun `aux deux bouts de la liste rien ne se passe`() {
        regie.retour()
        assertEquals(0, console.journal.size)
        repeat(10) { regie.go() }
        assertEquals("scène 60, fond 100, silence", console.resume())
        regie.retour()
        assertEquals("scène 60, fond 100, tonnerre", console.resume())
    }
}
```

**b. Choix techniques**

1. **L'ancienne valeur dans chaque effet** : on ne garde que ce qui a changé, et la régie n'a pas besoin de connaître la console. Photographier la console (idée du Mémento) est plus sûr si un effet modifie beaucoup de choses ou si l'inverse est difficile à écrire, mais coûte plus de mémoire et oblige la console à offrir une sauvegarde, alors qu'elle n'est pas modifiable.
2. On gagne des classes en moins pour les effets très simples. On perd l'ancienne valeur, qu'il faudrait capturer dans une variable partagée entre les deux fonctions, le nom de l'effet (utile pour l'afficher ou l'enregistrer), et la garantie que les deux fonctions vont ensemble.

**Pièges.** L'ordre inverse est nécessaire : « scène » est réglée deux fois dans l'orage. L'ancienne valeur se lit **au moment de lancer**, pas dans le constructeur.
