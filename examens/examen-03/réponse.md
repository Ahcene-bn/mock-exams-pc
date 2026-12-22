# Corrigé — Examen blanc 03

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

## Patron attendu : Fabrique abstraite (Abstract Factory)

## Partie A — Analyse (4 pts)

**1. Origine de l'incident (1,5 pt)**

Le choix du thème est répété dans trois méthodes indépendantes. La troisième compare avec `"PHARAONS"` (avec un S), donc le thème Pharaon reçoit la serrure par défaut, celle de l'Espace. Corriger la faute de frappe ne suffit pas : rien dans la conception ne relie les trois éléments. Chaque nouveau thème ajoute trois tests à garder synchronisés.

**2. Patron (1,5 pt)**

La Fabrique abstraite crée des **familles** d'objets qui vont ensemble, sans que le client connaisse leurs classes concrètes. Une famille est un thème ; les produits sont le décor, l'énigme et la serrure. Indice décisif : « un thème, c'est un lot complet, jamais une pièce prise au hasard ».

**3. Patron écarté (1 pt)**

- **Fabrique** : crée **un** produit à la fois. Trois fabriques séparées permettraient encore de les mélanger.
- **Builder** : construit un objet complexe étape par étape, sans garantir que les pièces soient de la même famille.
- **Prototype** : clonerait une salle modèle, mais ne règle pas la cohérence du modèle lui-même.

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (5 pts)**

```mermaid
classDiagram
    class FabriqueTheme {
        <<interface>>
        +creerDecor() Decor
        +creerEnigme() Enigme
        +creerSerrure() Serrure
    }
    class Decor {
        <<interface>>
    }
    class Enigme {
        <<interface>>
    }
    class Serrure {
        <<interface>>
    }
    class SalleThematique {
        <<client>>
        +ambiance() String
        +tenter(reponse : String) String
    }
    class OrganisateurSalles {
        +preparer(theme : String) Salle
    }
    FabriqueTheme <|.. FabriquePharaon
    FabriqueTheme <|.. FabriqueEspace
    Decor <|.. DecorPharaon
    Decor <|.. DecorEspace
    Enigme <|.. EnigmePharaon
    Enigme <|.. EnigmeEspace
    Serrure <|.. SerrurePharaon
    Serrure <|.. SerrureEspace
    FabriquePharaon ..> DecorPharaon : crée
    FabriquePharaon ..> EnigmePharaon : crée
    FabriquePharaon ..> SerrurePharaon : crée
    FabriqueEspace ..> DecorEspace : crée
    FabriqueEspace ..> EnigmeEspace : crée
    FabriqueEspace ..> SerrureEspace : crée
    SalleThematique ..> FabriqueTheme : utilise
    SalleThematique --> Decor
    SalleThematique --> Enigme
    SalleThematique --> Serrure
    OrganisateurSalles o--> "1..*" FabriqueTheme
    OrganisateurSalles ..> SalleThematique : crée
```

| Critère | Points |
|---------|--------|
| Fabrique abstraite avec une méthode par produit | 1 |
| Une fabrique concrète par thème | 1 |
| Trois interfaces de produits et six produits concrets | 1 |
| Dépendances de création, en pointillés | 0,5 |
| La salle ne dépend que d'interfaces | 1 |
| Rôles indiqués | 0,5 |

**5. Diagramme de séquence (3 pts)**

```mermaid
sequenceDiagram
    actor G as Gérant
    participant O as OrganisateurSalles
    participant S as SalleThematique
    participant F as FabriqueEspace
    participant E as EnigmeEspace
    participant V as SerrureEspace
    G->>O: preparer("ESPACE")
    O->>O: chercher la fabrique du thème
    O->>S: «create» (fabrique)
    S->>F: creerDecor()
    F-->>S: DecorEspace
    S->>F: creerEnigme()
    F-->>S: EnigmeEspace
    S->>F: creerSerrure()
    F-->>S: SerrureEspace
    O-->>G: salle
    G->>S: tenter("venus")
    S->>E: estJuste("venus")
    E-->>S: false
    S-->>G: "Mauvaise réponse"
    G->>S: tenter("mars")
    S->>E: estJuste("mars")
    E-->>S: true
    S->>V: ouvrir()
    V-->>S: message
    S-->>G: message
```

Points : une seule fabrique sollicitée trois fois (1,5), produits manipulés par leur interface (0,5), les deux tentatives (1).

## Partie C — Implémentation (6 pts)

Fichiers à supprimer : `salle/PreparateurHistorique.kt`.

```kotlin
// fichier: espace/ThemeEspace.kt
package fr.uga.miage.m1.evasion.espace

import fr.uga.miage.m1.evasion.elements.Decor
import fr.uga.miage.m1.evasion.elements.Enigme
import fr.uga.miage.m1.evasion.elements.Serrure

class DecorEspace : Decor {
    override val description = "Une station orbitale silencieuse"
}

class EnigmeEspace : Enigme {
    override val enonce = "Quelle planète est surnommée la planète rouge ?"
    override fun estJuste(reponse: String) = reponse.trim().lowercase() == "mars"
}

class SerrureEspace : Serrure {
    override fun ouvrir() = "Le sas se dépressurise et s'ouvre"
}
```

```kotlin
// fichier: themes/Fabriques.kt
package fr.uga.miage.m1.evasion.themes

import fr.uga.miage.m1.evasion.elements.Decor
import fr.uga.miage.m1.evasion.elements.Enigme
import fr.uga.miage.m1.evasion.elements.Serrure
import fr.uga.miage.m1.evasion.espace.DecorEspace
import fr.uga.miage.m1.evasion.espace.EnigmeEspace
import fr.uga.miage.m1.evasion.espace.SerrureEspace
import fr.uga.miage.m1.evasion.pharaon.DecorPharaon
import fr.uga.miage.m1.evasion.pharaon.EnigmePharaon
import fr.uga.miage.m1.evasion.pharaon.SerrurePharaon

/** Rôle : fabrique abstraite. Une implémentation = un thème complet. */
interface FabriqueTheme {
    fun creerDecor(): Decor
    fun creerEnigme(): Enigme
    fun creerSerrure(): Serrure
}

// "object" : une fabrique sans état n'a besoin que d'un exemplaire (question 8)
object FabriquePharaon : FabriqueTheme {
    override fun creerDecor(): Decor = DecorPharaon()
    override fun creerEnigme(): Enigme = EnigmePharaon()
    override fun creerSerrure(): Serrure = SerrurePharaon()
}

object FabriqueEspace : FabriqueTheme {
    override fun creerDecor(): Decor = DecorEspace()
    override fun creerEnigme(): Enigme = EnigmeEspace()
    override fun creerSerrure(): Serrure = SerrureEspace()
}
```

```kotlin
// fichier: salle/SalleThematique.kt
package fr.uga.miage.m1.evasion.salle

import fr.uga.miage.m1.evasion.themes.FabriqueTheme

/** Rôle : client. Reçoit une fabrique et non trois pièces : pas de mélange possible ici (R1). */
class SalleThematique(fabrique: FabriqueTheme) : Salle {
    private val decor = fabrique.creerDecor()
    private val enigme = fabrique.creerEnigme()
    private val serrure = fabrique.creerSerrure()

    override fun ambiance() = "${decor.description} — ${enigme.enonce}"

    override fun tenter(reponse: String) =
        if (enigme.estJuste(reponse)) serrure.ouvrir() else "Mauvaise réponse"
}
```

```kotlin
// fichier: salle/OrganisateurSalles.kt
package fr.uga.miage.m1.evasion.salle

import fr.uga.miage.m1.evasion.themes.FabriqueTheme

/** Le seul endroit où le nom du thème est interprété. */
class OrganisateurSalles(private val themes: Map<String, FabriqueTheme>) : Organisateur {
    override fun preparer(theme: String): Salle =
        SalleThematique(themes[theme] ?: throw ThemeInconnu(theme))
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.evasion.configuration

import fr.uga.miage.m1.evasion.salle.Organisateur
import fr.uga.miage.m1.evasion.salle.OrganisateurSalles
import fr.uga.miage.m1.evasion.themes.FabriqueEspace
import fr.uga.miage.m1.evasion.themes.FabriquePharaon

fun creerOrganisateur(): Organisateur =
    OrganisateurSalles(mapOf("PHARAON" to FabriquePharaon, "ESPACE" to FabriqueEspace))
```

Points : fabrique abstraite et concrètes (2,5), client sans classe concrète (1), choix du thème à un seul endroit (1), tests verts (1), lisibilité (0,5).

## Partie D — Évolution (2 pts)

**7. (1,5 pt)**

- **Thème Pirates** : trois produits et une fabrique à créer, une ligne à ajouter dans la table des thèmes.
- **Bande-son** : une interface `BandeSon`, une méthode de plus dans `FabriqueTheme`, donc **toutes** les fabriques à modifier, plus un produit par thème et la salle.

La bande-son est la plus chère. C'est la limite connue du patron : ajouter une famille est facile, ajouter un type de produit ne l'est pas. Point positif : le compilateur signale chaque fabrique incomplète.

**8. (0,5 pt)** Un seul exemplaire par fabrique suffit, car elles n'ont pas d'état : c'est le **Singleton**, écrit `object` en Kotlin.

## Erreurs fréquentes

- Faire une méthode `creer(type: String)` : on perd les types et la garantie de cohérence.
- Donner à la salle trois paramètres `Decor, Enigme, Serrure` venant de n'importe où : le mélange redevient possible.
- Répéter le `when (theme)` dans chaque méthode de création : c'est le défaut de départ.

## À savoir de tête

- **Phrase** : créer des familles d'objets cohérents, sans nommer leurs classes concrètes.
- **Signaux dans un énoncé** : « lot complet », « même marque », « même thème », « ne pas mélanger ».
- **Squelette** : `FabriqueAbstraite { creerA, creerB }`, une fabrique concrète par famille, une interface par produit.
- **À ne pas confondre** : la Fabrique crée *un* produit, la Fabrique abstraite crée *une famille*.
