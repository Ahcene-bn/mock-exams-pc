package velo

import velo.accueil.Accueil
import velo.configuration.creerLocation

fun main() {
    val accueil = Accueil(::creerLocation)
    for (formule in listOf("FAMILLE", "SERENITE", "BALADE", "TANDEM")) {
        println(accueil.ticket(formule))
    }
}
