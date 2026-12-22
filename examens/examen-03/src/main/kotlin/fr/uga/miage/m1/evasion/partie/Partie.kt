package fr.uga.miage.m1.evasion.partie

import fr.uga.miage.m1.evasion.salle.Salle

/** Déroule une partie en console. À ne pas modifier. */
class Partie(private val equipe: String, private val salle: Salle) {
    fun jouer(reponses: List<String>) {
        println("[$equipe] ${salle.ambiance()}")
        for (reponse in reponses) {
            println("[$equipe] « $reponse » -> ${salle.tenter(reponse)}")
        }
    }
}
