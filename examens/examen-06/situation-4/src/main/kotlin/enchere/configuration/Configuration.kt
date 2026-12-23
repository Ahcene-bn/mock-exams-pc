package enchere.configuration

import enchere.comptes.Comptes
import enchere.comptes.Journal
import enchere.vente.Vente
import enchere.vente.VenteHistorique

/** Rend une vente ouverte, au prix de départ de 0 euro. */
fun creerVente(comptes: Comptes, journal: Journal): Vente = VenteHistorique(comptes, journal)
