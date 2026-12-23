package banquet

import banquet.configuration.creerEditeur

fun main() {
    val editeur = creerEditeur()
    editeur.asseoir("Ali", 1)
    editeur.asseoir("Zoé", 2)
    println("Plan     : ${editeur.plan()}")
    editeur.vider(2)
    println("Vidée    : ${editeur.plan()}")
    editeur.annuler()
    println("Annulé   : ${editeur.plan()}")

    val variante = editeur.variante()
    variante.asseoir("Tom", 1)
    println("Original : ${editeur.plan()}")
    println("Variante : ${variante.plan()}")
}
