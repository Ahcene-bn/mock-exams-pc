package fr.uga.miage.m1.ski.materiel

import fr.uga.miage.m1.ski.journal.Journal

class PasserelleIndisponible : RuntimeException("Opérateur SMS injoignable")

/** Fourni par un prestataire : NE PAS MODIFIER. */
class PasserelleSms(private val journal: Journal) {
    var enPanne = false

    fun envoyerAuxPisteurs(texte: String) {
        if (enPanne) throw PasserelleIndisponible()
        journal.ecrire("SMS $texte")
    }
}
