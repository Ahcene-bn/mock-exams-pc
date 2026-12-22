package fr.uga.miage.m1.clinique.hebergeur

import fr.uga.miage.m1.clinique.dossiers.Dossier
import fr.uga.miage.m1.clinique.dossiers.Dossiers
import fr.uga.miage.m1.clinique.personnel.Employe

/** Bibliothèque certifiée de l'hébergeur : NE PAS MODIFIER. */
class DossiersDistants : Dossiers {
    /** Chaque appel est facturé. */
    var appelsFactures = 0
        private set

    private val base = mutableMapOf(
        12 to Dossier(12, "Mme Blanc", listOf("Allergie pénicilline")),
        13 to Dossier(13, "M. Noir", emptyList()),
    )

    init {
        println("(hébergeur) ouverture d'une connexion chiffrée")
    }

    override fun lire(id: Int, demandeur: Employe): Dossier {
        appelsFactures++
        return base.getValue(id)
    }

    override fun ajouterNote(id: Int, note: String, demandeur: Employe) {
        appelsFactures++
        val dossier = base.getValue(id)
        base[id] = dossier.copy(notes = dossier.notes + note)
    }
}
