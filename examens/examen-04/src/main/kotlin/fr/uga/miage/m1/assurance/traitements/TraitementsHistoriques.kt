package fr.uga.miage.m1.assurance.traitements

import fr.uga.miage.m1.assurance.contrats.Contrat
import fr.uga.miage.m1.assurance.contrats.ContratAuto
import fr.uga.miage.m1.assurance.contrats.ContratHabitation

/** Code actuel : à refaire. */
class TraitementsHistoriques {
    fun prime(contrat: Contrat): Int {
        if (contrat is ContratAuto) {
            val base = 30000 + 2000 * contrat.chevauxFiscaux
            return if (contrat.jeuneConducteur) base * 3 / 2 else base
        } else if (contrat is ContratHabitation) {
            return 150 * contrat.surfaceM2 + if (contrat.piscine) 5000 else 0
        }
        return 0
    }

    fun exporter(contrat: Contrat): String {
        if (contrat is ContratAuto) {
            return "AUTO;${contrat.numero};${contrat.immatriculation};${contrat.chevauxFiscaux}"
        } else if (contrat is ContratHabitation) {
            return "HAB;${contrat.numero};${contrat.surfaceM2}"
        }
        return ""
    }
}
