# Corrigé — Examen blanc 01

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

## Patron attendu : Observateur (Observer)

## Partie A — Analyse (4 pts)

**1. Défauts (0,5 pt chacun, maximum 1,5)**

- La station connaît chaque classe d'équipement : impossible d'en retirer un sans redémarrer (« l'écran de la caisse sud »).
- Les appels s'enchaînent sans isolation : une exception de la passerelle SMS empêche la sirène de sonner (« la sirène n'a pas sonné »).
- Toute nouveauté oblige à modifier `StationMeteo` : principe ouvert/fermé violé (« à chaque demande, je modifie »).
- La station décide aussi *quand* envoyer un SMS ou sonner : trop de responsabilités.

**2. Patron (1,5 pt)**

L'Observateur met en place un mécanisme de souscription : plusieurs objets sont prévenus quand l'état d'un autre change, sans que celui-ci les connaisse. L'objet observé est la station, les abonnés sont les équipements. Les mots du sujet qui y mènent : « mis en service ou retiré pendant que le logiciel tourne », « ne plus connaître aucun type d'équipement ».

**3. Patron écarté (1 pt, une seule réponse argumentée suffit)**

- **Médiateur** : il centralise des échanges dans plusieurs sens entre collègues. Ici, l'information va dans un seul sens.
- **Chaîne de responsabilité** : la demande circule de maillon en maillon et peut s'arrêter en route. Ici, tous doivent recevoir le relevé, même si l'un échoue.
- **Commande** : utile pour mettre en file ou annuler une action, ce que personne ne demande.

L'**Adaptateur** est présent mais secondaire : chaque abonné traduit le relevé vers l'API d'un prestataire. Le mentionner est un plus.

## Partie B — Modélisation (8 pts)

**4. Diagramme de classes (4,5 pts)**

```mermaid
classDiagram
    class StationMeteo {
        <<sujet>>
        -abonnes : MutableSet~ObservateurReleve~
        -dernier : Releve?
        +abonner(o : ObservateurReleve)
        +desabonner(o : ObservateurReleve)
        +enregistrer(r : Releve)
    }
    class ObservateurReleve {
        <<interface>>
        +surReleve(r : Releve)
    }
    class AlarmeSonore {
        -sonne : Boolean
    }
    StationMeteo o--> "0..*" ObservateurReleve
    ObservateurReleve <|.. AffichageCaisse
    ObservateurReleve <|.. AlertePisteurs
    ObservateurReleve <|.. AlarmeSonore
    AffichageCaisse --> EcranCaisse
    AlertePisteurs --> PasserelleSms
    AlarmeSonore --> Sirene
```

| Critère | Points |
|---------|--------|
| Interface d'abonné, avec sa méthode | 1 |
| Station avec abonnement, désabonnement et notification | 1 |
| Agrégation `0..*` vers l'**interface**, pas vers les classes concrètes | 1 |
| Trois abonnés concrets reliés au matériel non modifié | 1 |
| Rôles indiqués | 0,5 |

**5. Diagramme de séquence (3,5 pts)**

```mermaid
sequenceDiagram
    actor E as Exploitant
    participant S as StationMeteo
    participant A as AffichageCaisse
    participant P as AlertePisteurs
    participant G as PasserelleSms
    participant L as AlarmeSonore
    participant M as Sirene
    E->>S: enregistrer(releve FORT)
    S->>S: releve différent du dernier ?
    Note over S,M: boucle "pour chaque abonné", dépliée ici
    S->>A: surReleve(releve)
    A-->>S: écran mis à jour
    S->>P: surReleve(releve)
    P->>G: envoyerAuxPisteurs(texte)
    G--xP: PasserelleIndisponible
    P--xS: PasserelleIndisponible
    Note over S: exception capturée, la boucle continue
    S->>L: surReleve(releve)
    L->>M: declencher()
```

Points : boucle, en fragment `loop` ou dépliée (1), appels passant par l'interface commune (1), exception capturée **dans** la boucle (1), sirène atteinte (0,5).

## Partie C — Implémentation (6 pts)

Fichiers à supprimer : `exploitation/RegieProvisoire.kt`.

```kotlin
// fichier: meteo/StationMeteo.kt
package fr.uga.miage.m1.ski.meteo

/** Rôle : observateur. */
fun interface ObservateurReleve {
    fun surReleve(releve: Releve)
}

/** Rôle : sujet. Ne connaît que l'interface. */
class StationMeteo {
    // LinkedHashSet : pas de doublon (R2) et ordre d'insertion conservé (R7)
    private val abonnes = linkedSetOf<ObservateurReleve>()
    private var dernier: Releve? = null

    fun abonner(observateur: ObservateurReleve) {
        abonnes += observateur
    }

    fun desabonner(observateur: ObservateurReleve) {
        abonnes -= observateur
    }

    fun enregistrer(releve: Releve) {
        if (releve == dernier) return
        dernier = releve
        // toList() : copie, pour qu'un abonné puisse se retirer pendant la boucle
        for (abonne in abonnes.toList()) {
            try {
                abonne.surReleve(releve)
            } catch (e: RuntimeException) {
                System.err.println("Équipement en échec : ${e.message}")
            }
        }
    }
}
```

```kotlin
// fichier: exploitation/Equipements.kt
package fr.uga.miage.m1.ski.exploitation

import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene
import fr.uga.miage.m1.ski.meteo.ObservateurReleve
import fr.uga.miage.m1.ski.meteo.Releve
import fr.uga.miage.m1.ski.meteo.Risque

class AffichageCaisse(private val ecran: EcranCaisse) : ObservateurReleve {
    override fun surReleve(releve: Releve) =
        ecran.afficher(releve.ventKmH, releve.neigeCm, releve.risque.name)
}

class AlertePisteurs(private val passerelle: PasserelleSms) : ObservateurReleve {
    override fun surReleve(releve: Releve) {
        if (releve.risque == Risque.FORT) {
            passerelle.envoyerAuxPisteurs("Risque FORT : fermeture des pistes")
        }
    }
}

class AlarmeSonore(private val sirene: Sirene) : ObservateurReleve {
    private var sonne = false

    override fun surReleve(releve: Releve) {
        val doitSonner = releve.risque == Risque.FORT
        if (doitSonner == sonne) return
        if (doitSonner) sirene.declencher() else sirene.arreter()
        sonne = doitSonner
    }
}
```

```kotlin
// fichier: exploitation/RegieStation.kt
package fr.uga.miage.m1.ski.exploitation

import fr.uga.miage.m1.ski.meteo.ObservateurReleve
import fr.uga.miage.m1.ski.meteo.Releve
import fr.uga.miage.m1.ski.meteo.StationMeteo

class RegieStation(
    private val station: StationMeteo,
    private val observateurs: Map<Equipement, ObservateurReleve>,
) : Regie {
    override fun mettreEnService(equipement: Equipement) =
        station.abonner(observateurs.getValue(equipement))

    override fun retirer(equipement: Equipement) =
        station.desabonner(observateurs.getValue(equipement))

    override fun nouveauReleve(releve: Releve) = station.enregistrer(releve)
}
```

```kotlin
// fichier: configuration/Configuration.kt
package fr.uga.miage.m1.ski.configuration

import fr.uga.miage.m1.ski.exploitation.AffichageCaisse
import fr.uga.miage.m1.ski.exploitation.AlarmeSonore
import fr.uga.miage.m1.ski.exploitation.AlertePisteurs
import fr.uga.miage.m1.ski.exploitation.Equipement
import fr.uga.miage.m1.ski.exploitation.Regie
import fr.uga.miage.m1.ski.exploitation.RegieStation
import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene
import fr.uga.miage.m1.ski.meteo.StationMeteo

fun creerRegie(ecran: EcranCaisse, sms: PasserelleSms, sirene: Sirene): Regie = RegieStation(
    StationMeteo(),
    mapOf(
        Equipement.ECRAN to AffichageCaisse(ecran),
        Equipement.SMS to AlertePisteurs(sms),
        Equipement.SIRENE to AlarmeSonore(sirene),
    ),
)
```

Points : structure du patron (3), règles R1 à R7 et tests verts (2), lisibilité et découplage (1).

## Partie D — Évolution (2 pts)

**7.** Modifier la collection pendant qu'on la parcourt lève en général une `ConcurrentModificationException`. La boucle parcourt donc une copie (`abonnes.toList()`). Conséquence : un abonné retiré par un autre pendant la boucle reçoit encore ce relevé.

**8.** *Pousser* le relevé : l'abonné n'a pas besoin de connaître la station, mais reçoit tout, même ce qu'il n'utilise pas. *Tirer* : l'abonné lit ce qu'il veut, mais dépend de la station. Ici le relevé est petit et immuable : pousser est préférable.

## Erreurs fréquentes

- Placer le `try/catch` autour de toute la boucle : la règle R4 n'est pas respectée.
- Laisser la station tester `risque == FORT` : c'est à chaque équipement de décider.
- Créer un nouvel abonné à chaque `retirer` : le désabonnement ne trouve rien.

## À savoir de tête

- **Phrase** : un sujet prévient ses abonnés de ses changements, sans connaître leur type.
- **Signaux dans un énoncé** : « prévenir », « plusieurs destinataires », « s'ajoute ou se retire en cours de route ».
- **Squelette** : `Sujet { abonner, desabonner, notifier }` avec une agrégation `0..*` vers `Observateur { mettreAJour }`.
