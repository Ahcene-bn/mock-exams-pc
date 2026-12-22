package fr.uga.miage.m1.clinique.dossiers

import fr.uga.miage.m1.clinique.personnel.Employe

class AccesRefuse(message: String) : RuntimeException(message)

/** Utilisée par quinze écrans : NE PAS MODIFIER. */
interface Dossiers {
    fun lire(id: Int, demandeur: Employe): Dossier
    fun ajouterNote(id: Int, note: String, demandeur: Employe)
}
