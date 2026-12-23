package evasion

import evasion.configuration.creerOrganisateur

fun main() {
    val organisateur = creerOrganisateur()
    for ((theme, reponses) in mapOf("PHARAON" to listOf("lion", "Sphinx"), "STATION" to listOf("beaucoup", "384"))) {
        val partie = organisateur.preparer(theme)
        println("$theme : ${partie.question()}")
        println("  ${partie.indice()}")
        for (r in reponses) println("  « $r » ouvre la porte ? ${partie.repondre(r)}")
    }
}
