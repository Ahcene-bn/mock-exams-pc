package ski

import ski.configuration.creerRegie
import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours
import ski.regie.Statut

fun main() {
    val panneau = Panneau()
    val appli = Appli()
    val secours = Secours()
    val regie = creerRegie(panneau, appli, secours)

    regie.changer("Casserousse", Statut.OUVERTE)
    regie.changer("Casserousse", Statut.OUVERTE)
    panneau.enPanne = true
    try {
        regie.changer("Casserousse", Statut.FERMEE)
    } catch (e: Exception) {
        println("La régie a planté : ${e.message}")
    }
    println("Panneau : ${panneau.lignes}")
    println("Appli   : ${appli.messages}")
    println("Secours : ${secours.evacuations}")
}
