# Corrigé — Examen blanc 05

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

## Patron attendu : Proxy (Procuration)

## Partie A — Analyse (4 pts)

**1. Point commun (1,5 pt)**

Les quatre problèmes portent sur **l'accès** aux dossiers, pas sur leur contenu : qui y accède, quand, avec quelle trace, à quel coût. Dans les écrans, il faudrait recopier les contrôles quinze fois, et un oubli serait une faille. Dans la bibliothèque, on perdrait l'agrément. Il faut donc intervenir entre les deux.

**2. Patron et variantes (1,5 pt)**

Le Proxy fournit un substitut d'un objet, avec la même interface, qui contrôle l'accès à l'original et agit avant ou après la demande. Il n'est pas obligé de transmettre l'appel. Variantes présentes :

- **protection** : les droits (conclusion 1) ;
- **journalisation** : la trace (conclusion 2) ;
- **cache** : la conservation locale (conclusion 3) ;
- **virtuel** : la connexion ouverte au premier besoin (conclusion 4).

**3. Patron proche (1 pt)**

Le **Décorateur** a presque le même diagramme. Il *ajoute* des comportements, que le client compose librement, et transmet normalement l'appel. Le Proxy *contrôle* : il peut refuser, répondre sans l'original et gérer lui-même sa création. Ici, l'écran ne doit rien savoir des contrôles, et l'appel n'est souvent pas transmis.

Réponse aussi acceptée : l'**Adaptateur**, qui change l'interface alors que le Proxy la conserve.

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (4 pts)**

```mermaid
classDiagram
    class Ecran {
        <<client>>
    }
    class Dossiers {
        <<interface>>
        +lire(id : Int, demandeur : Employe) Dossier
        +ajouterNote(id : Int, note : String, demandeur : Employe)
    }
    class DossiersDistants {
        <<sujet réel>>
    }
    class DossiersProteges {
        <<proxy>>
        -copies : Map
        -journal : Journal
        +lire(id : Int, demandeur : Employe) Dossier
        +ajouterNote(id : Int, note : String, demandeur : Employe)
        -controler(action : String, id : Int, demandeur : Employe, roles : Set)
    }
    Ecran --> Dossiers
    Dossiers <|.. DossiersDistants
    Dossiers <|.. DossiersProteges
    DossiersProteges o--> "0..1" Dossiers : réel, créé au besoin
    DossiersProteges --> Journal
```

| Critère | Points |
|---------|--------|
| Le proxy et le sujet réel réalisent la même interface | 1,5 |
| Le proxy référence le sujet réel | 1 |
| L'écran ne connaît que l'interface | 0,5 |
| Attributs utiles (copies, journal, création différée) | 0,5 |
| Rôles indiqués | 0,5 |

**5. Diagramme de séquence (4 pts)**

```mermaid
sequenceDiagram
    actor M as Médecin
    actor A as Administratif
    actor I as Infirmier
    participant P as DossiersProteges
    participant J as Journal
    participant D as DossiersDistants
    M->>P: lire(12)
    P->>J: ecrire("LECTURE ... OK")
    P->>P: copie valable ? non
    P->>D: «create» (ouverture de la connexion)
    P->>D: lire(12)
    D-->>P: dossier
    P->>P: garder la copie et l'heure
    P-->>M: dossier
    A->>P: lire(12)
    P->>J: ecrire("LECTURE ... REFUSE")
    P--xA: AccesRefuse
    I->>P: lire(12), une minute plus tard
    P->>J: ecrire("LECTURE ... OK")
    P->>P: copie valable ? oui
    P-->>I: dossier
```

Points : lecture complète avec création différée (1,5), refus sans appel au sujet réel (1), lecture servie localement (1), trace dans les trois cas (0,5).

## Partie C — Implémentation (6 pts)

```kotlin
// fichier: acces/DossiersProteges.kt
package fr.uga.miage.m1.clinique.acces

import fr.uga.miage.m1.clinique.audit.Journal
import fr.uga.miage.m1.clinique.dossiers.AccesRefuse
import fr.uga.miage.m1.clinique.dossiers.Dossier
import fr.uga.miage.m1.clinique.dossiers.Dossiers
import fr.uga.miage.m1.clinique.personnel.Employe
import fr.uga.miage.m1.clinique.personnel.Role

/** Rôle : proxy. Même interface que le sujet réel. */
class DossiersProteges(
    ouvrirConnexion: () -> Dossiers,
    private val journal: Journal,
    private val maintenant: () -> Long,
) : Dossiers {

    private class Copie(val dossier: Dossier, val luA: Long)

    // Proxy virtuel : la connexion n'est ouverte qu'au premier usage, une seule fois (R7)
    private val reel by lazy(ouvrirConnexion)
    private val copies = mutableMapOf<Int, Copie>()

    override fun lire(id: Int, demandeur: Employe): Dossier {
        controler("LECTURE", id, demandeur, LECTEURS)
        val copie = copies[id]
        if (copie != null && maintenant() - copie.luA < DUREE_VALIDITE_MS) return copie.dossier
        return reel.lire(id, demandeur).also { copies[id] = Copie(it, maintenant()) }
    }

    override fun ajouterNote(id: Int, note: String, demandeur: Employe) {
        controler("ECRITURE", id, demandeur, REDACTEURS)
        copies.remove(id)
        reel.ajouterNote(id, note, demandeur)
    }

    /** Trace la demande avant de l'exécuter (R6), puis la refuse si besoin (R1). */
    private fun controler(action: String, id: Int, demandeur: Employe, autorises: Set<Role>) {
        val autorise = demandeur.role in autorises
        val issue = if (autorise) "OK" else "REFUSE"
        journal.ecrire("$action dossier=$id par=${demandeur.nom} : $issue")
        if (!autorise) throw AccesRefuse("${demandeur.nom} : $action interdite sur le dossier $id")
    }

    private companion object {
        const val DUREE_VALIDITE_MS = 5 * 60 * 1000L
        val LECTEURS = setOf(Role.MEDECIN, Role.INFIRMIER)
        val REDACTEURS = setOf(Role.MEDECIN)
    }
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.clinique.configuration

import fr.uga.miage.m1.clinique.acces.DossiersProteges
import fr.uga.miage.m1.clinique.audit.Journal
import fr.uga.miage.m1.clinique.dossiers.Dossiers

fun creerDossiers(
    ouvrirConnexion: () -> Dossiers,
    journal: Journal,
    maintenant: () -> Long,
): Dossiers = DossiersProteges(ouvrirConnexion, journal, maintenant)
```

Points : même interface et délégation (2), droits et trace (1,5), copie locale et péremption (1,5), création différée (0,5), lisibilité (0,5).

## Partie D — Évolution (2 pts)

**7.** Une seule classe est défendable ici : elle est courte et l'ordre des contrôles, qui compte pour la sécurité, se lit d'un coup d'œil. Limite : trois raisons de changer. L'autre option est d'écrire un proxy par responsabilité, chacun recevant un `Dossiers` et l'enveloppant : plus facile à tester et à réutiliser, mais l'ordre d'assemblage devient critique. Les deux réponses sont acceptées si elles sont argumentées.

**8.** Ordre, de l'écran vers l'hébergeur : **traçabilité → droits → conservation locale → hébergeur**. La trace doit voir aussi les refus, et connaître leur issue. Si la conservation locale passait en premier, un administratif obtiendrait un dossier déjà lu par un médecin : **R4** (et R1) violée, et R6 aussi puisque cette lecture ne serait pas tracée.

## Erreurs fréquentes

- Recevoir un `Dossiers` déjà créé dans le constructeur : la connexion est ouverte trop tôt.
- Consulter la copie avant de vérifier les droits : faille de sécurité.
- Utiliser `<=` pour la durée : à 5 minutes exactement, le dossier est périmé.
- Vider toutes les copies après une note : R5 ne vise que le dossier concerné.

## À savoir de tête

- **Phrase** : un substitut de même interface qui contrôle l'accès à l'objet réel.
- **Signaux dans un énoncé** : « sans modifier l'original ni les clients », droits, cache, trace, création tardive.
- **Squelette** : `Proxy` et `SujetReel` réalisent `Sujet`, et le `Proxy` référence le `SujetReel`.
- **À ne pas confondre** : l'Adaptateur change l'interface, le Décorateur ajoute, le Proxy contrôle.
