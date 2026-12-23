package boutique.configuration

import boutique.panier.Panier
import boutique.panier.PanierHistorique

fun creerPanier(distanceKm: Int): Panier = PanierHistorique(distanceKm)
