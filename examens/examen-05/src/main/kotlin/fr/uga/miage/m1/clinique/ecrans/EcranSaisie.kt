package fr.uga.miage.m1.clinique.ecrans

import fr.uga.miage.m1.clinique.dossiers.AccesRefuse
import fr.uga.miage.m1.clinique.dossiers.Dossiers
import fr.uga.miage.m1.clinique.personnel.Employe

/** Un des quinze écrans : NE PAS MODIFIER. */
class EcranSaisie(private val dossiers: Dossiers) {
    fun noter(id: Int, note: String, employe: Employe) = try {
        dossiers.ajouterNote(id, note, employe)
        println("${employe.nom} a ajouté : $note")
    } catch (e: AccesRefuse) {
        println("${employe.nom} : saisie refusée")
    }
}
