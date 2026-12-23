package plateau

import plateau.configuration.creerAtelier

fun main() {
    val atelier = creerAtelier()
    val orion = atelier.preparer("Orion", "ESPACE")
    orion.pion("Max")
    orion.piege(8)
    println("Préparé  : ${orion.texte()}")

    val partie1 = atelier.lancer("Orion")
    partie1.jouer("Max", 3)
    partie1.pion("Zoé")
    println("Partie 1 : ${partie1.texte()}")
    partie1.jouer("Max", 1)
    println("Partie 1 : ${partie1.texte()}")

    val partie2 = atelier.lancer("Orion")
    println("Partie 2 : ${partie2.texte()}")
    println("Préparé  : ${orion.texte()}")
}
