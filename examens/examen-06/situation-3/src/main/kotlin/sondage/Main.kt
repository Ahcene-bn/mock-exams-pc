package sondage

import sondage.configuration.creerEditeur

fun main() {
    val editeur = creerEditeur()
    editeur.question("Votre âge ?", true)
    editeur.section("Séjour")
    editeur.question("Qui vous a accueilli ?", false)
    editeur.section("Chambre")
    editeur.question("Était-elle propre ?", true)
    editeur.fin()
    editeur.fin()
    val sondage = editeur.publier()
    println(sondage.texte())
    println("${sondage.questions()} questions, ${sondage.minutes()} minutes")

    editeur.section("Oubliée")
    try {
        println(editeur.publier().texte())
    } catch (e: Exception) {
        println("Refus : ${e.message}")
    }
}
