package vol.configuration

import vol.vente.Trajet
import vol.vente.Vol
import vol.vente.VolHistorique

fun creerVol(trajet: Trajet): Vol = VolHistorique(trajet)
