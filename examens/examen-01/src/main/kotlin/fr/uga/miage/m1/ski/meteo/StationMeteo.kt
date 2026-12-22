package fr.uga.miage.m1.ski.meteo

import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene

/** Code actuel : à refaire. */
class StationMeteo(
    private val ecran: EcranCaisse,
    private val sms: PasserelleSms,
    private val sirene: Sirene,
) {
    fun enregistrer(releve: Releve) {
        ecran.afficher(releve.ventKmH, releve.neigeCm, releve.risque.name)
        if (releve.risque == Risque.FORT) {
            sms.envoyerAuxPisteurs("Risque FORT : fermeture des pistes")
            sirene.declencher()
        } else {
            sirene.arreter()
        }
    }
}
