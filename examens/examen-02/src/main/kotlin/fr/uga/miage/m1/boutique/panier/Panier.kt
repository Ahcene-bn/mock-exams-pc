package fr.uga.miage.m1.boutique.panier

import fr.uga.miage.m1.boutique.catalogue.Article

/** Ce que voit la page de paiement. */
interface Panier {
    fun ajouter(article: Article)
    fun choisirLivraison(code: String)
    fun fraisCentimes(): Int
    fun delaiJours(): Int
    fun comparatif(): Map<String, Int>
}
