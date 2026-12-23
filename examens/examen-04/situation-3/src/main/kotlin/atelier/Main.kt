package atelier

import atelier.configuration.creerReparation
import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau

fun main() {
    val sms = Sms()
    val facturation = Facturation()
    val tableau = Tableau()
    val reparation = creerReparation(sms, facturation, tableau)
    try {
        reparation.terminer()
    } catch (e: Exception) {
        println("Refus : ${e.message}")
    }
    println("Étape : ${reparation.etape()}, SMS : ${sms.envoyes}")
    try {
        reparation.diagnostiquer(80)
        reparation.accepter()
        reparation.terminer()
    } catch (e: Exception) {
        println("Refus : ${e.message}")
    }
    println("Étape : ${reparation.etape()}, SMS : ${sms.envoyes}")
    println("Facturé : ${facturation.montants}, tableau : ${tableau.etapes}")
}
