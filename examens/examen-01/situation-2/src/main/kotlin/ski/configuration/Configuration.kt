package ski.configuration

import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours
import ski.regie.Regie
import ski.regie.RegieHistorique

/** Relie les services dans cet ordre : panneau, appli, secours. */
fun creerRegie(panneau: Panneau, appli: Appli, secours: Secours): Regie =
    RegieHistorique(panneau, appli, secours)
