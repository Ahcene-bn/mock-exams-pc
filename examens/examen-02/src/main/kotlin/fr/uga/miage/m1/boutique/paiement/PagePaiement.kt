package fr.uga.miage.m1.boutique.paiement

import fr.uga.miage.m1.boutique.livraison.LivraisonImpossible
import fr.uga.miage.m1.boutique.panier.Panier

/** Affichage en console de la page de paiement. À ne pas modifier. */
class PagePaiement(private val panier: Panier) {
    fun afficher() = try {
        println("Livraison : ${euros(panier.fraisCentimes())}, délai ${panier.delaiJours()} jour(s)")
    } catch (e: LivraisonImpossible) {
        println("Livraison impossible : ${e.message}")
    }

    fun afficherComparatif() =
        panier.comparatif().forEach { (code, frais) -> println("  $code : ${euros(frais)}") }

    private fun euros(centimes: Int) = "%d,%02d €".format(centimes / 100, centimes % 100)
}
