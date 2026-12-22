package fr.uga.miage.m1.boutique

import fr.uga.miage.m1.boutique.catalogue.Catalogue
import fr.uga.miage.m1.boutique.configuration.creerPanier
import fr.uga.miage.m1.boutique.paiement.PagePaiement

fun main() {
    val catalogue = Catalogue()
    val panier = creerPanier(distanceKm = 8)
    val page = PagePaiement(panier)

    panier.ajouter(catalogue.trouver("Noix de Grenoble"))
    page.afficher()
    panier.choisirLivraison("VELO")
    page.afficher()
    println("Le client ajoute une caisse de pommes")
    panier.ajouter(catalogue.trouver("Caisse de pommes"))
    page.afficher()
    println("Comparatif :")
    page.afficherComparatif()
    println("Après le comparatif, le choix doit toujours être VELO :")
    page.afficher()
}
