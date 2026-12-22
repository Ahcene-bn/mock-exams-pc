# Corrigé — Examen blanc 02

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

## Patron attendu : Stratégie (Strategy)

## Partie A — Analyse (4 pts)

**1. Principes violés (0,5 pt chacun, maximum 1,5)**

- **Ouvert/fermé** : chaque nouveau mode oblige à modifier le panier (« Noël », « août »).
- **Responsabilité unique** : le panier gère les articles *et* tous les tarifs, donc on ne peut pas tester un tarif seul (« je dois construire un panier complet »).
- **Connaissance dispersée** : la définition d'un mode est répartie dans plusieurs `when`. L'oubli du vélo dans `delai()` tombe dans le `else -> 0`.

**2. Patron (1,5 pt)**

La Stratégie définit une famille d'algorithmes, place chacun dans sa classe et les rend interchangeables. L'algorithme est ici le chiffrage d'une livraison (frais, délai, restriction). Le panier est le contexte. Indice décisif : **le client choisit** le mode, et peut en changer à l'exécution.

**3. Patron écarté (1 pt)**

- **État** : même structure, mais les états s'enchaînent selon un cycle de vie. Ici `VELO` ne mène pas à `CAMION` : le choix vient de l'extérieur.
- **Méthode (Template Method)** : fait varier des étapes par héritage, de façon statique. Il faudrait un panier par mode.
- **Décorateur** : ajouterait des frais les uns sur les autres. Ici, un seul mode s'applique (« la peau contre les tripes », selon le cours).

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (4,5 pts)**

```mermaid
classDiagram
    class PanierClient {
        <<contexte>>
        -distanceKm : Int
        -articles : List~Article~
        +ajouter(a : Article)
        +choisirLivraison(code : String)
        +fraisCentimes() Int
        +delaiJours() Int
        +comparatif() Map
    }
    class ModeLivraison {
        <<interface>>
        +code : String
        +accepte(e : Envoi) Boolean
        +frais(e : Envoi) Int
        +delai(e : Envoi) Int
    }
    class Envoi {
        +poidsKg : Int
        +distanceKm : Int
    }
    PanierClient o--> "1" ModeLivraison : mode choisi
    PanierClient o--> "1..*" ModeLivraison : catalogue
    ModeLivraison <|.. PointRelais
    ModeLivraison <|.. CoursierVelo
    ModeLivraison <|.. Camion
    ModeLivraison ..> Envoi
    PanierClient ..> Envoi : crée
```

| Critère | Points |
|---------|--------|
| Interface commune avec frais, délai et restriction | 1,5 |
| Trois classes concrètes | 1 |
| Le contexte agrège l'interface et délègue | 1 |
| La stratégie dépend de `Envoi`, pas du panier | 0,5 |
| Rôles indiqués | 0,5 |

**5. Diagramme de séquence (3,5 pts)**

```mermaid
sequenceDiagram
    actor C as Client
    participant P as PanierClient
    participant V as CoursierVelo
    participant K as Camion
    C->>P: choisirLivraison("VELO")
    P->>P: mode = CoursierVelo
    C->>P: fraisCentimes()
    P->>V: accepte(envoi)
    V-->>P: true
    P->>V: frais(envoi)
    V-->>P: montant
    P-->>C: montant
    C->>P: ajouter(article lourd)
    C->>P: fraisCentimes()
    P->>V: accepte(nouvel envoi)
    V-->>P: false
    P--xC: LivraisonImpossible
    C->>P: choisirLivraison("CAMION")
    P->>P: mode = Camion
    C->>P: fraisCentimes()
    P->>K: accepte(envoi)
    K-->>P: true
    P->>K: frais(envoi)
    K-->>P: montant
    P-->>C: montant
```

Points : délégation (1), changement d'objet à l'exécution (1), envoi recalculé (0,5), refus (1).

## Partie C — Implémentation (6 pts)

Fichiers à supprimer : `panier/PanierHistorique.kt`.

```kotlin
// fichier: livraison/ModesLivraison.kt
package fr.uga.miage.m1.boutique.livraison

/** Rôle : stratégie. */
interface ModeLivraison {
    val code: String
    fun accepte(envoi: Envoi): Boolean = true
    fun frais(envoi: Envoi): Int
    fun delai(envoi: Envoi): Int
}

class PointRelais : ModeLivraison {
    override val code = "RELAIS"
    override fun frais(envoi: Envoi) = if (envoi.poidsKg <= 5) 350 else 600
    override fun delai(envoi: Envoi) = 4
}

class CoursierVelo : ModeLivraison {
    override val code = "VELO"
    override fun accepte(envoi: Envoi) = envoi.poidsKg <= 10 && envoi.distanceKm <= 15
    override fun frais(envoi: Envoi) = 400 + 50 * envoi.distanceKm
    override fun delai(envoi: Envoi) = 1
}

class Camion : ModeLivraison {
    override val code = "CAMION"
    override fun frais(envoi: Envoi) = 800 + 20 * envoi.distanceKm + 10 * envoi.poidsKg
    override fun delai(envoi: Envoi) = if (envoi.distanceKm > 200) 3 else 2
}
```

```kotlin
// fichier: panier/PanierClient.kt
package fr.uga.miage.m1.boutique.panier

import fr.uga.miage.m1.boutique.catalogue.Article
import fr.uga.miage.m1.boutique.livraison.Envoi
import fr.uga.miage.m1.boutique.livraison.LivraisonImpossible
import fr.uga.miage.m1.boutique.livraison.ModeInconnu
import fr.uga.miage.m1.boutique.livraison.ModeLivraison

/** Rôle : contexte. Le premier mode du catalogue est le mode par défaut. */
class PanierClient(
    private val distanceKm: Int,
    private val catalogue: List<ModeLivraison>,
) : Panier {
    private val articles = mutableListOf<Article>()
    private var mode = catalogue.first()

    // Recalculé à chaque lecture : les frais suivent toujours les articles (R5)
    private val envoi get() = Envoi(articles.sumOf { it.poidsKg }, distanceKm)

    override fun ajouter(article: Article) {
        articles += article
    }

    override fun choisirLivraison(code: String) {
        mode = catalogue.find { it.code == code } ?: throw ModeInconnu(code)
    }

    override fun fraisCentimes() = modeVerifie().frais(envoi)

    override fun delaiJours() = modeVerifie().delai(envoi)

    override fun comparatif() =
        catalogue.filter { it.accepte(envoi) }.associate { it.code to it.frais(envoi) }

    private fun modeVerifie(): ModeLivraison {
        if (!mode.accepte(envoi)) throw LivraisonImpossible("${mode.code} impossible pour $envoi")
        return mode
    }
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.boutique.configuration

import fr.uga.miage.m1.boutique.livraison.Camion
import fr.uga.miage.m1.boutique.livraison.CoursierVelo
import fr.uga.miage.m1.boutique.livraison.PointRelais
import fr.uga.miage.m1.boutique.panier.Panier
import fr.uga.miage.m1.boutique.panier.PanierClient

fun creerPanier(distanceKm: Int): Panier =
    PanierClient(distanceKm, listOf(PointRelais(), CoursierVelo(), Camion()))
```

Exemple de test sans panier, à placer dans `src/test/kotlin/fr/uga/miage/m1/boutique/livraison` :

```kotlin
// test: livraison/CamionTest.kt
package fr.uga.miage.m1.boutique.livraison

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class CamionTest {
    @Test
    fun `le tarif du camion se teste sans panier`() {
        assertEquals(3000, Camion().frais(Envoi(poidsKg = 20, distanceKm = 100)))
    }
}
```

Points : structure du patron (3), règles et tests verts (2), test unitaire d'un tarif (0,5), lisibilité (0,5).

## Partie D — Évolution (2 pts)

**7.** Créer la classe `Traineau : ModeLivraison` et son test. Modifier **une ligne** : la liste passée à `PanierClient` dans `creerPanier`. Retirer le mode après Noël revient à enlever cette ligne.

**8.** On y gagne en concision : une lambda suffit pour un seul calcul. Mais un mode regroupe ici quatre éléments liés (code, restriction, frais, délai). Avec des fonctions séparées, on risque d'en oublier une, c'est-à-dire l'incident du vélo. L'interface oblige à tout fournir.

## Erreurs fréquentes

- Passer le `Panier` entier à la stratégie : le tarif redevient impossible à tester seul.
- Mémoriser le poids au moment du choix : la règle R5 échoue.
- Changer `mode` avant d'avoir vérifié le code : la règle R3 échoue.
- Garder un `when (code)` dans le panier pour choisir la classe.

## À savoir de tête

- **Phrase** : plusieurs façons de faire la même chose, interchangeables à l'exécution, choisies de l'extérieur.
- **Signaux dans un énoncé** : « le client choisit », « plusieurs modes de calcul », un gros `when` sur un type.
- **Squelette** : `Contexte` agrège `1` `Strategie { executer }`, avec une classe concrète par algorithme.
