package fr.uga.miage.m1.ski.materiel

import fr.uga.miage.m1.ski.journal.Journal

/** Fourni par un prestataire : NE PAS MODIFIER. */
class EcranCaisse(private val journal: Journal) {
    fun afficher(vent: Int, neige: Int, risque: String) =
        journal.ecrire("ECRAN vent=$vent neige=$neige risque=$risque")
}
