package fr.uga.miage.m1.clinique.ecrans

import fr.uga.miage.m1.clinique.dossiers.AccesRefuse
import fr.uga.miage.m1.clinique.dossiers.Dossiers
import fr.uga.miage.m1.clinique.personnel.Employe

/** Un des quinze écrans : NE PAS MODIFIER. */
class EcranConsultation(private val dossiers: Dossiers) {
    fun ouvrir(id: Int, employe: Employe) = try {
        val dossier = dossiers.lire(id, employe)
        println("${employe.nom} voit ${dossier.patient} : ${dossier.notes}")
    } catch (e: AccesRefuse) {
        println("${employe.nom} : accès refusé")
    }
}
