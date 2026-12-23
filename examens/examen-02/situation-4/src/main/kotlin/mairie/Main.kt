package mairie

import mairie.configuration.creerGuichet

fun main() {
    val matin = creerGuichet()
    println(matin.delivrer("FR", "Léa"))
    println()
    println(matin.delivrer("ES", "Hugo"))
    println()
    val renfort = creerGuichet()
    println(renfort.delivrer("DE", "Inès"))
}
