package devis.configuration

import devis.chiffrage.Devis
import devis.chiffrage.DevisHistorique

fun creerDevis(): Devis = DevisHistorique()
