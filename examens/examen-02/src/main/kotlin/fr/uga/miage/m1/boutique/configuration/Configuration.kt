package fr.uga.miage.m1.boutique.configuration

import fr.uga.miage.m1.boutique.panier.Panier
import fr.uga.miage.m1.boutique.panier.PanierHistorique

/** Rend un panier vide dont le client habite à [distanceKm] km. Gardez la signature, changez le corps. */
fun creerPanier(distanceKm: Int): Panier = PanierHistorique(distanceKm)
