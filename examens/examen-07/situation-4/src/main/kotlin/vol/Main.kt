package vol

import vol.configuration.creerVol
import vol.vente.Trajet

fun main() {
    val vol = creerVol(Trajet(800, 60))
    val simple = vol.billet(listOf())
    val charge = vol.billet(listOf("BAGAGE", "BAGAGE", "ASSURANCE"))
    for (mode in listOf("DISTANCE", "REMPLISSAGE", "FORFAIT")) {
        vol.calcul(mode)
        println("$mode : ${simple.detail()} = ${simple.prix()}, ${charge.detail()} = ${charge.prix()}")
    }
}
