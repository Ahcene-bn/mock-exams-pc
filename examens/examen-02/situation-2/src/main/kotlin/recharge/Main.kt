package recharge

import recharge.configuration.creerBorne

fun main() {
    val borne = creerBorne()
    println("Brancher     : ${borne.brancher()}")
    println("Carte A      : ${borne.badger("A")}")
    println("Brancher     : ${borne.brancher()}")
    println("Carte B      : ${borne.badger("B")}")
    borne.panne()
    println("Après panne  : ${borne.affichage()}")
    borne.reparer()
    println("Réparée      : ${borne.affichage()}")
    println("Carte B      : ${borne.badger("B")}")
}
