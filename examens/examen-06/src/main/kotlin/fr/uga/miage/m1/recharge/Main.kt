package fr.uga.miage.m1.recharge

import fr.uga.miage.m1.recharge.borne.ActionRefusee
import fr.uga.miage.m1.recharge.borne.Borne
import fr.uga.miage.m1.recharge.compteur.CompteurElectrique
import fr.uga.miage.m1.recharge.configuration.creerBorne

private fun Borne.essayer(description: String, action: Borne.() -> Unit) {
    val issue = try {
        action()
        "fait"
    } catch (e: ActionRefusee) {
        "REFUSÉ"
    }
    println("%-32s %-8s [%s]".format(description, issue, afficheur()))
}

fun main() {
    val borne = creerBorne()
    val compteur = CompteurElectrique(borne, wattheuresParMinute = 120)

    borne.essayer("Badge sans véhicule (#52)") { badger("UGA-1") }
    borne.essayer("Branchement") { brancher() }
    borne.essayer("Badge UGA-1") { badger("UGA-1") }
    borne.essayer("Dix minutes de charge") { compteur.laisserCharger(10) }
    borne.essayer("Un collègue débranche (#41)") { debrancher() }
    borne.essayer("Panne pendant la charge (#47)") { signalerPanne() }
    borne.essayer("Réinitialisation") { reinitialiser() }
}
