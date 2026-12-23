# Corrigé — Examen blanc 05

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

# Situation 1 — Factory

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « demander un badge par son type, et ne connaître que l'interface » | encapsuler les classes concrètes |
| « Préparer un badge demande des informations différentes selon le type » | créer avec une logique particulière |
| « C'est recopié à chaque guichet » | centraliser la création |
| un seul badge à la fois | Factory, et non Abstract Factory |

**Justification.** La Factory encapsule la création d'un type d'objet et cache les classes concrètes derrière une interface de création. Les guichets ne savent plus comment un badge se prépare.

**Patrons proches écartés**
- *Abstract Factory* : elle crée une **famille** d'objets assortis (badge + carte + autocollant, par exemple). Ici un seul objet.
- *Builder* : la préparation ne se fait pas en étapes choisies par l'appelant.
- *Prototype* : aucun badge existant n'est copié.

```mermaid
classDiagram
    class Badge { <<interface>> }
    class FabriqueBadge { <<interface>> +creer(nom) Badge }
    class FabriqueInvite
    class FabriqueEtudiant { -scolarite }
    class FabriquePersonnel { -coffre }
    class Badges { -fabriques Map +creer(type, nom) Badge }
    class Borne
    class Secretariat
    FabriqueBadge <|.. FabriqueInvite
    FabriqueBadge <|.. FabriqueEtudiant
    FabriqueBadge <|.. FabriquePersonnel
    Badges o--> "*" FabriqueBadge
    Borne --> Badges
    Secretariat --> Badges
    Badge <|.. BadgeInvite
    Badge <|.. BadgeEtudiant
    Badge <|.. BadgePersonnel
    FabriqueInvite ..> BadgeInvite : crée
    FabriqueEtudiant ..> BadgeEtudiant : crée
    FabriquePersonnel ..> BadgePersonnel : crée
```

Rôles : `Badge` = Produit, les trois badges = Produits concrets, `FabriqueBadge` = Créateur, ses trois classes = Créateurs concrets, `Badges` = choix du créateur d'après le type, `Borne`/`Secretariat` = Clients.

```mermaid
sequenceDiagram
    actor L as Léa
    participant B as Borne
    participant C as Badges
    participant F as FabriqueEtudiant
    participant S as Scolarite
    participant E as BadgeEtudiant
    L->>B: delivrer("ETUDIANT", "Léa")
    B->>C: creer("ETUDIANT", "Léa")
    C->>F: creer("Léa")
    F->>S: inscritEnChimie("Léa")
    S-->>F: true
    F->>E: new ("Léa", true)
    F-->>C: badge
    C-->>B: badge
    B-->>L: badge
```

```kotlin
// fichier : situation-1/campus/badge/Fabriques.kt
package campus.badge

import campus.services.Coffre
import campus.services.Scolarite

interface FabriqueBadge {
    fun creer(nom: String): Badge
}

class FabriqueInvite : FabriqueBadge {
    override fun creer(nom: String) = BadgeInvite(nom)
}

class FabriqueEtudiant(private val scolarite: Scolarite) : FabriqueBadge {
    override fun creer(nom: String) = BadgeEtudiant(nom, scolarite.inscritEnChimie(nom))
}

class FabriquePersonnel(private val coffre: Coffre) : FabriqueBadge {
    override fun creer(nom: String) = BadgePersonnel(nom, coffre.nouveauCode())
}

class Badges(private val fabriques: Map<String, FabriqueBadge>) {
    fun creer(type: String, nom: String): Badge {
        val fabrique = fabriques[type] ?: throw TypeInconnu(type)
        return fabrique.creer(nom)
    }
}
```

```kotlin
// fichier : situation-1/campus/guichet/Borne.kt
package campus.guichet

import campus.badge.Badge
import campus.badge.Badges

class Borne(private val badges: Badges) : Guichet {
    override fun delivrer(type: String, nom: String): Badge {
        val badge = badges.creer(type, nom)
        println("Borne : impression du badge de $nom")
        return badge
    }
}
```

```kotlin
// fichier : situation-1/campus/guichet/Secretariat.kt
package campus.guichet

import campus.badge.Badge
import campus.badge.Badges

class Secretariat(private val badges: Badges) : Guichet {
    override fun delivrer(type: String, nom: String): Badge {
        val badge = badges.creer(type, nom)
        println("Secrétariat : badge de $nom noté dans le registre")
        return badge
    }
}
```

```kotlin
// fichier : situation-1/campus/configuration/Configuration.kt
package campus.configuration

import campus.badge.Badges
import campus.badge.FabriqueEtudiant
import campus.badge.FabriqueInvite
import campus.badge.FabriquePersonnel
import campus.guichet.Borne
import campus.guichet.Guichet
import campus.guichet.Secretariat
import campus.services.Coffre
import campus.services.Scolarite

private fun badges(scolarite: Scolarite, coffre: Coffre) = Badges(
    mapOf(
        "INVITE" to FabriqueInvite(),
        "ETUDIANT" to FabriqueEtudiant(scolarite),
        "PERSONNEL" to FabriquePersonnel(coffre)
    )
)

fun creerBorne(scolarite: Scolarite, coffre: Coffre): Guichet = Borne(badges(scolarite, coffre))

fun creerSecretariat(scolarite: Scolarite, coffre: Coffre): Guichet = Secretariat(badges(scolarite, coffre))
```

```kotlin
// test : situation-1/campus/CorrectionTest.kt
package campus

import campus.badge.TypeInconnu
import campus.configuration.creerBorne
import campus.configuration.creerSecretariat
import campus.services.Coffre
import campus.services.Scolarite
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrectionTest {
    private val scolarite = Scolarite(setOf("Léa"))
    private val coffre = Coffre()
    private val guichets = listOf(creerBorne(scolarite, coffre), creerSecretariat(scolarite, coffre))

    @Test
    fun `les deux guichets appliquent les memes regles`() {
        for (g in guichets) {
            assertEquals(listOf("hall", "bibliothèque", "laboratoire"), g.delivrer("ETUDIANT", "Léa").zones())
            assertEquals(listOf("hall", "bibliothèque"), g.delivrer("ETUDIANT", "Tom").zones())
            assertEquals(1, g.delivrer("INVITE", "Zoé").jours())
        }
        assertEquals(0, coffre.codesDonnes)
    }

    @Test
    fun `chaque membre du personnel a son code`() {
        val textes = guichets.map { it.delivrer("PERSONNEL", "Anna").description() }
        assertNotEquals(textes[0], textes[1])
        assertEquals(2, coffre.codesDonnes)
    }

    @Test
    fun `un type inconnu est refuse sans prendre de code`() {
        for (g in guichets) assertThrows<TypeInconnu> { g.delivrer("ANCIEN", "Hugo") }
        assertEquals(0, coffre.codesDonnes)
    }
}
```

**b. Choix techniques**

1. **Une classe par type** : un nouveau type s'ajoute sans modifier de code existant, et chaque créateur ne reçoit que le service dont il a besoin. **Une classe avec un `when`** est plus courte, tout se lit d'un coup, et suffit si les types sont peu nombreux et stables ; mais elle dépend de tous les services et on la rouvre à chaque type. Ici un type et un guichet arrivent l'an prochain : la première est meilleure. La seconde est acceptée si elle est argumentée.
2. Un constructeur qui appelle un service rend le badge impossible à tester seul et le lie à `Scolarite` pour toujours. Il ne permet pas non plus de choisir la classe à partir d'un texte : le `when` resterait dans les guichets. La Factory sépare « ce qu'est un badge » de « comment on le prépare ».

**Pièges.** Le code du coffre ne se prend que pour le personnel, et après avoir vérifié le type.

---

# Situation 2 — Commande

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « annuler et rétablir », « dix fois de suite » | annuler les actions effectuées |
| « un nom, un réglage, une façon de la faire et de la défaire » | une action transformée en objet autonome, avec ses détails |
| « voir la liste de ce que j'ai fait » | garder les demandes dans un historique |
| « un bouton par opération » | paramétrer l'appelant avec une action |

**Justification.** La Commande prend une action avec tous ses détails et en fait un objet. L'éditeur peut alors la garder, l'annuler et la rejouer sans la connaître.

**Patrons proches écartés**
- *Mémento* (en plus dans le cours) : il sauvegarde l'état complet et le restaure. Il se combine bien avec la Commande, mais seul il ne donne ni le nom des opérations ni le moyen de les rejouer.
- *Stratégie* : plusieurs façons de faire **la même chose**. Ici les opérations sont différentes et on les garde dans un historique.

```mermaid
classDiagram
    class Editeur { <<interface>> }
    class EditeurOperations { -photo Photo -creations Map -faites List -annulees List }
    class Operation { <<interface>> +nom String +faire(photo) +defaire(photo) }
    class Eclaircir { -valeur Int -avant List }
    class Negatif
    class Miroir
    class Photo { +points List }
    Editeur <|.. EditeurOperations
    EditeurOperations o--> "*" Operation : historique
    Operation <|.. Eclaircir
    Operation <|.. Negatif
    Operation <|.. Miroir
    Operation ..> Photo : modifie
```

Rôles : `EditeurOperations` = Demandeur (invocateur), `Operation` = Commande, les trois opérations = Commandes concrètes, `Photo` = Récepteur, `Configuration` = Client.

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant E as EditeurOperations
    participant O as Eclaircir
    participant P as Photo
    U->>E: appliquer("ECLAIRCIR", 60)
    E->>O: new (60)
    E->>O: faire(photo)
    O->>P: points
    P-->>O: garde les anciens points
    O->>P: points = éclaircis
    E->>E: ajoute à faites, vide annulees
    U->>E: annuler()
    E->>O: defaire(photo)
    O->>P: points = anciens points
    E->>E: faites vers annulees
    U->>E: retablir()
    E->>O: faire(photo)
    O->>P: points = éclaircis
    E->>E: annulees vers faites
```

Fichiers à supprimer : `situation-2/photo/editeur/EditeurHistorique.kt`

```kotlin
// fichier : situation-2/photo/editeur/Operations.kt
package photo.editeur

import photo.image.Photo

interface Operation {
    val nom: String
    fun faire(photo: Photo)
    fun defaire(photo: Photo)
}

class Eclaircir(private val valeur: Int) : Operation {
    private var avant = listOf<Int>()
    override val nom = "ECLAIRCIR $valeur"

    override fun faire(photo: Photo) {
        avant = photo.points
        photo.points = photo.points.map { minOf(255, it + valeur) }
    }

    override fun defaire(photo: Photo) { photo.points = avant }
}

class Negatif : Operation {
    override val nom = "NEGATIF"
    override fun faire(photo: Photo) { photo.points = photo.points.map { 255 - it } }
    override fun defaire(photo: Photo) = faire(photo)
}

class Miroir : Operation {
    override val nom = "MIROIR"
    override fun faire(photo: Photo) { photo.points = photo.points.reversed() }
    override fun defaire(photo: Photo) = faire(photo)
}
```

```kotlin
// fichier : situation-2/photo/editeur/EditeurOperations.kt
package photo.editeur

import photo.image.Photo

class EditeurOperations(
    private val photo: Photo,
    private val creations: Map<String, (Int) -> Operation>
) : Editeur {
    private val faites = mutableListOf<Operation>()
    private val annulees = mutableListOf<Operation>()

    override fun appliquer(nom: String, valeur: Int) {
        val creation = creations[nom] ?: throw IllegalArgumentException("Opération inconnue : $nom")
        val operation = creation(valeur)
        operation.faire(photo)
        faites.add(operation)
        annulees.clear()
    }

    override fun annuler() {
        if (faites.isEmpty()) return
        val operation = faites.removeAt(faites.size - 1)
        operation.defaire(photo)
        annulees.add(operation)
    }

    override fun retablir() {
        if (annulees.isEmpty()) return
        val operation = annulees.removeAt(annulees.size - 1)
        operation.faire(photo)
        faites.add(operation)
    }

    override fun historique(): List<String> = faites.map { it.nom }
}
```

```kotlin
// fichier : situation-2/photo/configuration/Configuration.kt
package photo.configuration

import photo.editeur.Eclaircir
import photo.editeur.Editeur
import photo.editeur.EditeurOperations
import photo.editeur.Miroir
import photo.editeur.Negatif
import photo.image.Photo

fun creerEditeur(photo: Photo): Editeur = EditeurOperations(
    photo,
    mapOf("ECLAIRCIR" to { v -> Eclaircir(v) }, "NEGATIF" to { _ -> Negatif() }, "MIROIR" to { _ -> Miroir() })
)
```

```kotlin
// test : situation-2/photo/CorrectionTest.kt
package photo

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import photo.configuration.creerEditeur
import photo.image.Photo

class CorrectionTest {
    private val photo = Photo(listOf(10, 100, 220))
    private val editeur = creerEditeur(photo)

    @Test
    fun `annuler un eclaircissement remet les points exacts`() {
        editeur.appliquer("ECLAIRCIR", 60)
        assertEquals(listOf(70, 160, 255), photo.points)
        editeur.annuler()
        assertEquals(listOf(10, 100, 220), photo.points)
    }

    @Test
    fun `on annule et on retablit plusieurs operations`() {
        editeur.appliquer("ECLAIRCIR", 60)
        editeur.appliquer("MIROIR", 0)
        editeur.appliquer("NEGATIF", 0)
        assertEquals(listOf("ECLAIRCIR 60", "MIROIR", "NEGATIF"), editeur.historique())
        repeat(5) { editeur.annuler() }
        assertEquals(listOf(10, 100, 220), photo.points)
        assertEquals(listOf<String>(), editeur.historique())
        repeat(5) { editeur.retablir() }
        assertEquals(listOf(0, 95, 185), photo.points)
    }

    @Test
    fun `une nouvelle operation efface celles a retablir`() {
        editeur.appliquer("MIROIR", 0)
        editeur.annuler()
        editeur.appliquer("NEGATIF", 0)
        editeur.retablir()
        assertEquals(listOf("NEGATIF"), editeur.historique())
    }

    @Test
    fun `une operation inconnue est refusee`() {
        assertThrows<IllegalArgumentException> { editeur.appliquer("SEPIA", 0) }
        assertEquals(listOf<String>(), editeur.historique())
    }
}
```

**b. Choix techniques**

1. C'est faux à cause de la limite : 220 + 60 donne 255, et 255 − 60 donne 195. L'opération **perd de l'information**, il faut donc garder les anciens points. Pour le négatif et le miroir, l'inverse exact existe (refaire l'opération) : inutile de garder quoi que ce soit. Chaque commande choisit la méthode la moins coûteuse, c'est l'avantage de mettre la façon de défaire dans la commande.
2. **Deux piles** : très lisible, `annuler` déplace de l'une à l'autre, et vider la seconde suffit pour R3. **Une liste et une position** : une seule structure, pratique pour afficher aussi les opérations annulées en gris, mais il faut couper la fin de la liste à chaque nouvelle opération, avec un risque d'erreur d'un rang. Les deux sont bonnes.

**Pièges.** Ne pas oublier de vider les opérations annulées (R3). Une commande créée par appel : partager une seule instance d'`Eclaircir` écraserait `avant`.

---

# Situation 3 — Adaptateur + Proxy

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « répond par un tableau… Nos écrans attendent une `Position` » | interfaces incompatibles → Adaptateur |
| service américain, non modifiable | envelopper pour traduire → Adaptateur |
| « On paie cent fois la même question » | éviter l'appel réel → Proxy de cache |
| « on ne doit plus appeler du tout » | contrôler l'accès → Proxy de protection |
| « les écrans ne doivent rien remarquer » | même interface que l'objet réel → Proxy |
| « Les règles sur les appels resteront les mêmes » | deux responsabilités, donc deux classes |

**Justification.** L'Adaptateur transforme les réponses de WorldMap en `Position` et en exceptions. Le Proxy est un substitut du géocodeur, avec la même interface, qui décide s'il transmet l'appel.

**Patrons proches écartés**
- *Décorateur* : le proxy lui ressemble, mais il n'ajoute rien au résultat, et il peut **ne pas** transmettre l'appel.
- *Façade* : une seule classe est cachée, et l'interface attendue existe déjà.

```mermaid
classDiagram
    class Geocodeur { <<interface>> +position(adresse) Position }
    class GeocodeurLimite { -suivant Geocodeur -quota Int -appels Int -trouvees Map }
    class GeocodeurWorldMap { -client WorldMapClient }
    class WorldMapClient { +search(query) DoubleArray }
    Ecran --> Geocodeur
    Geocodeur <|.. GeocodeurLimite
    Geocodeur <|.. GeocodeurWorldMap
    GeocodeurLimite o--> "1" Geocodeur : objet réel
    GeocodeurWorldMap --> WorldMapClient : traduit
```

Rôles : `Geocodeur` = Interface cible **et** Interface du service, `GeocodeurWorldMap` = Adaptateur **et** Service réel du proxy, `WorldMapClient` = Service adapté, `GeocodeurLimite` = Proxy.

```mermaid
sequenceDiagram
    participant E as Ecran
    participant P as GeocodeurLimite
    participant A as GeocodeurWorldMap
    participant W as WorldMapClient
    Note over P: quota = 1
    E->>P: position("Gare")
    P->>A: position("gare")
    A->>W: search("gare")
    W-->>A: [5.714, 45.191]
    A-->>P: Position(45.191, 5.714)
    P->>P: retient la position
    P-->>E: Position
    E->>P: position("Gare")
    P-->>E: Position retenue, aucun appel
    E->>P: position("Mairie")
    P--xE: QuotaAtteint, aucun appel
```

Fichiers à supprimer : `situation-3/carte/recherche/GeocodeurHistorique.kt`

```kotlin
// fichier : situation-3/carte/recherche/GeocodeurWorldMap.kt
package carte.recherche

import worldmap.WorldMapClient

class GeocodeurWorldMap(private val client: WorldMapClient) : Geocodeur {
    override fun position(adresse: String): Position {
        val r = client.search(adresse) ?: throw AdresseInconnue(adresse)
        return Position(r[1], r[0])
    }
}
```

```kotlin
// fichier : situation-3/carte/recherche/GeocodeurLimite.kt
package carte.recherche

class GeocodeurLimite(private val suivant: Geocodeur, private val quota: Int) : Geocodeur {
    private val trouvees = mutableMapOf<String, Position>()
    private var appels = 0

    override fun position(adresse: String): Position {
        val cle = adresse.trim().lowercase()
        val connue = trouvees[cle]
        if (connue != null) return connue
        if (appels >= quota) throw QuotaAtteint()
        appels++
        val position = suivant.position(cle)
        trouvees[cle] = position
        return position
    }
}
```

```kotlin
// fichier : situation-3/carte/configuration/Configuration.kt
package carte.configuration

import carte.recherche.Geocodeur
import carte.recherche.GeocodeurLimite
import carte.recherche.GeocodeurWorldMap
import worldmap.WorldMapClient

fun creerGeocodeur(client: WorldMapClient, appelsParJour: Int): Geocodeur =
    GeocodeurLimite(GeocodeurWorldMap(client), appelsParJour)
```

```kotlin
// test : situation-3/carte/CorrectionTest.kt
package carte

import carte.configuration.creerGeocodeur
import carte.recherche.AdresseInconnue
import carte.recherche.Position
import carte.recherche.QuotaAtteint
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import worldmap.WorldMapClient

class CorrectionTest {
    private val client = WorldMapClient()
    private val geocodeur = creerGeocodeur(client, 2)
    private val gare = Position(45.191, 5.714)

    @Test
    fun `la latitude vient en premier`() {
        assertEquals(gare, geocodeur.position("gare"))
    }

    @Test
    fun `la meme adresse n est payee qu une fois`() {
        geocodeur.position("Gare")
        assertEquals(gare, geocodeur.position("  GARE "))
        assertEquals(1, client.calls)
    }

    @Test
    fun `le quota bloque les nouvelles adresses mais pas les anciennes`() {
        geocodeur.position("gare")
        geocodeur.position("campus")
        assertThrows<QuotaAtteint> { geocodeur.position("mairie") }
        assertEquals(gare, geocodeur.position("gare"))
        assertEquals(2, client.calls)
    }

    @Test
    fun `une adresse introuvable compte comme un appel`() {
        assertThrows<AdresseInconnue> { geocodeur.position("atlantide") }
        assertThrows<AdresseInconnue> { geocodeur.position("atlantide") }
        assertThrows<QuotaAtteint> { geocodeur.position("atlantide") }
        assertEquals(2, client.calls)
    }
}
```

Test attendu en plus : le proxy se teste avec un faux géocodeur, sans WorldMap.

```kotlin
// test : situation-3/carte/LimiteTest.kt
package carte

import carte.recherche.Geocodeur
import carte.recherche.GeocodeurLimite
import carte.recherche.Position
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class LimiteTest {
    private class FauxGeocodeur : Geocodeur {
        var appels = 0
        override fun position(adresse: String): Position {
            appels++
            return Position(1.0, 2.0)
        }
    }

    @Test
    fun `une adresse connue ne va pas jusqu au vrai geocodeur`() {
        val faux = FauxGeocodeur()
        val limite = GeocodeurLimite(faux, 10)
        repeat(3) { limite.position("ici") }
        assertEquals(1, faux.appels)
    }
}
```

**b. Choix techniques**

1. Écran → **proxy** → **adaptateur** → WorldMap. Le proxy est devant : il répond sans rien traduire, il retient des `Position` déjà propres, et il ne dépend que de `Geocodeur`. L'ordre inverse (l'adaptateur appelle un proxy de `WorldMapClient`) est possible, mais le proxy serait écrit pour l'interface de WorldMap et serait à refaire avec un autre fournisseur ; de plus, `WorldMapClient` est une classe finale, sans interface à partager.
2. Il gagne une classe et un code qui se lit d'une traite. Il perd la réutilisation : au changement de fournisseur, il faut démêler la traduction des règles d'appel, et retester les deux. « Trouver une adresse » cache en réalité deux raisons de changer : le format de WorldMap et la politique d'appels.

**Pièges.** La clé du cache doit être normalisée (R3). On compte l'appel **avant** de le faire, sinon une adresse introuvable ne compte pas.

---

# Situation 4 — Méthode (Template Method) + Stratégie

**Les mots-clés de l'énoncé**

| Indice | Ce qu'il veut dire |
|---|---|
| « cette procédure est certifiée », « ne touche pas à la procédure » | squelette fixe dans la classe mère → Méthode |
| « remplit ses propres étapes » | étapes redéfinies par les classes filles → Méthode |
| dossier : « rien à ouvrir ni à fermer » | étapes facultatives, vides par défaut → Méthode |
| « Je dois pouvoir changer entre deux lancements, sans recréer » | algorithme interchangeable à l'exécution → Stratégie |
| « Je ne veux pas douze classes » | séparer les deux variations → héritage **et** composition |

**Justification.** La Méthode donne la procédure dans une classe mère, et chaque source redéfinit ses étapes sans changer la structure. La Stratégie place chaque compression dans un objet interchangeable. Le cours résume la différence : par hiérarchie et statique, contre par composition et dynamique.

**Patrons proches écartés**
- *État* : la compression ne change pas toute seule, c'est l'administratrice qui la choisit.
- *Décorateur* : on remplace une compression par une autre, on ne les empile pas. (Si on voulait les cumuler, il deviendrait un bon candidat.)

```mermaid
classDiagram
    class Sauvegarde { <<interface>> +compression(nom) +lancer() String }
    class SauvegardeCertifiee { <<abstract>> -coffre -compressions Map -choisie Compression +lancer() String #ouvrir() #lire()* List #fermer() }
    class SauvegardeBase { -serveur }
    class SauvegardeDossier { -disque }
    class Compression { <<interface>> +compresser(texte) String }
    class Aucune
    class SansEspaces
    class Repetitions
    Sauvegarde <|.. SauvegardeCertifiee
    SauvegardeCertifiee <|-- SauvegardeBase
    SauvegardeCertifiee <|-- SauvegardeDossier
    SauvegardeCertifiee o--> "1" Compression : choisie
    Compression <|.. Aucune
    Compression <|.. SansEspaces
    Compression <|.. Repetitions
```

Rôles : `SauvegardeCertifiee` = Classe abstraite **et** Contexte, `lancer` = patron de méthode, `lire` = étape abstraite, `ouvrir`/`fermer` = étapes facultatives, `Compression` = Stratégie, les trois compressions = Stratégies concrètes.

```mermaid
sequenceDiagram
    actor A as Administratrice
    participant B as SauvegardeBase
    participant S as Serveur
    participant C as SansEspaces
    participant K as Coffre
    A->>B: compression("ESPACES")
    A->>B: lancer()
    B->>B: ouvrir()
    B->>S: connecter()
    B->>B: lire()
    B->>S: tables()
    S-->>B: tables
    B->>C: compresser(texte)
    C-->>B: texte compressé
    B->>K: deposer(texte)
    K--xB: coffre plein
    B->>B: fermer()
    B->>S: deconnecter()
    B--xA: coffre plein
```

Fichiers à supprimer : `situation-4/sauvegarde/plan/SauvegardesHistoriques.kt`

```kotlin
// fichier : situation-4/sauvegarde/plan/Compressions.kt
package sauvegarde.plan

import sauvegarde.materiel.repetitions
import sauvegarde.materiel.sansEspaces

interface Compression {
    fun compresser(texte: String): String
}

class Aucune : Compression {
    override fun compresser(texte: String) = texte
}

class SansEspaces : Compression {
    override fun compresser(texte: String) = sansEspaces(texte)
}

class Repetitions : Compression {
    override fun compresser(texte: String) = repetitions(texte)
}

val compressions: Map<String, Compression> =
    mapOf("AUCUNE" to Aucune(), "ESPACES" to SansEspaces(), "REPETITIONS" to Repetitions())
```

```kotlin
// fichier : situation-4/sauvegarde/plan/SauvegardeCertifiee.kt
package sauvegarde.plan

import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur

abstract class SauvegardeCertifiee(private val coffre: Coffre) : Sauvegarde {
    private var choisie: Compression = Aucune()

    override fun compression(nom: String) {
        choisie = compressions[nom] ?: throw IllegalArgumentException("Compression inconnue : $nom")
    }

    /** La procédure certifiée : `final` empêche une source de la redéfinir. */
    final override fun lancer(): String {
        ouvrir()
        try {
            val texte = choisie.compresser(lire().joinToString(";"))
            coffre.deposer(texte)
            return texte
        } finally {
            fermer()
        }
    }

    protected open fun ouvrir() {}
    protected abstract fun lire(): List<String>
    protected open fun fermer() {}
}

class SauvegardeBase(private val serveur: Serveur, coffre: Coffre) : SauvegardeCertifiee(coffre) {
    override fun ouvrir() = serveur.connecter()
    override fun lire() = serveur.tables().filter { !it.startsWith("tmp_") }
    override fun fermer() = serveur.deconnecter()
}

class SauvegardeDossier(private val disque: Disque, coffre: Coffre) : SauvegardeCertifiee(coffre) {
    override fun lire() = disque.fichiers
}
```

```kotlin
// fichier : situation-4/sauvegarde/configuration/Configuration.kt
package sauvegarde.configuration

import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur
import sauvegarde.plan.Sauvegarde
import sauvegarde.plan.SauvegardeBase
import sauvegarde.plan.SauvegardeDossier

fun sauvegardeBase(serveur: Serveur, coffre: Coffre): Sauvegarde = SauvegardeBase(serveur, coffre)

fun sauvegardeDossier(disque: Disque, coffre: Coffre): Sauvegarde = SauvegardeDossier(disque, coffre)
```

```kotlin
// test : situation-4/sauvegarde/CorrectionTest.kt
package sauvegarde

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import sauvegarde.configuration.sauvegardeBase
import sauvegarde.configuration.sauvegardeDossier
import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur

class CorrectionTest {
    private val serveur = Serveur(listOf("a b", "tmp_x", "cc"))
    private val coffre = Coffre()
    private val base = sauvegardeBase(serveur, coffre)

    @Test
    fun `la base ignore les tables temporaires et se referme`() {
        assertEquals("a b;cc", base.lancer())
        assertEquals(listOf("a b;cc"), coffre.depots)
        assertFalse(serveur.connecte)
    }

    @Test
    fun `la compression change entre deux lancements`() {
        base.lancer()
        base.compression("ESPACES")
        assertEquals("ab;cc", base.lancer())
        base.compression("REPETITIONS")
        assertEquals("1a1 1b1;2c", base.lancer())
        assertEquals(3, coffre.depots.size)
    }

    @Test
    fun `on ferme meme si le coffre est plein`() {
        coffre.plein = true
        assertThrows<IllegalStateException> { base.lancer() }
        assertFalse(serveur.connecte)
    }

    @Test
    fun `une compression inconnue garde l ancienne`() {
        base.compression("ESPACES")
        assertThrows<IllegalArgumentException> { base.compression("MAGIE") }
        assertEquals("ab;cc", base.lancer())
    }

    @Test
    fun `le dossier depose le texte compresse`() {
        val dossier = sauvegardeDossier(Disque(listOf("aaa", "b")), coffre)
        dossier.compression("REPETITIONS")
        assertEquals("3a1;1b", dossier.lancer())
        assertEquals(listOf("3a1;1b"), coffre.depots)
    }
}
```

**b. Choix techniques**

1. **Non.** La source est fixée à la création et doit respecter une procédure certifiée : l'héritage verrouille l'ordre (`final`) et chaque source remplit ses étapes. La compression change **sur un objet existant** : seule la composition le permet, car on ne peut pas changer la classe d'un objet. Tout faire par composition est possible aussi (un objet « source » avec trois méthodes) ; on perd alors un peu la garantie donnée par la classe mère.
2. 3 sources + 4 compressions = **7** classes, plus la classe mère et l'interface. Par héritage seul : 3 × 4 = **12**, et 16 dès qu'une source s'ajoute. Quand deux choses varient indépendamment, on les sépare : on additionne au lieu de multiplier.

**Pièges.** `ouvrir()` est placé avant le `try` : si l'ouverture échoue, il n'y a rien à fermer. Le dépôt doit recevoir le texte **compressé**.
