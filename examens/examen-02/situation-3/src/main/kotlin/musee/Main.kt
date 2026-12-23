package musee

import musee.configuration.creerMusee

fun main() {
    val musee = creerMusee()
    println("Durée : ${musee.duree()} minutes")

    val anna = musee.audioguide("PLAN")
    val karim = musee.audioguide("PLAN")
    println("Anna  : ${anna.suivante()}")
    println("Karim : ${karim.suivante()}")
    println("Anna  : ${anna.suivante()}")

    val express = musee.audioguide("EXPRESS")
    println("Express : ${express.suivante()}, ${express.suivante()}, ${express.suivante()}")
}
