package boutique

import boutique.configuration.creerPanier

fun main() {
    val panier = creerPanier(20)
    panier.ajouter(4)
    println("Par défaut : ${panier.frais()}")
    println("Comparatif : ${panier.comparer()}")
    println("Toujours le même mode ? ${panier.frais()}")
    try {
        panier.choisir("VELO")
        println("Vélo à 20 km : ${panier.frais()}")
    } catch (e: Exception) {
        println("Refus : ${e.message}")
    }
}
