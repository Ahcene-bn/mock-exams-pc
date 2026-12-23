package assurance.configuration

import assurance.bureau.Portefeuille
import assurance.bureau.PortefeuilleHistorique
import assurance.contrats.demonstration

/** Rend le portefeuille de démonstration. */
fun creerPortefeuille(): Portefeuille = PortefeuilleHistorique(demonstration)
