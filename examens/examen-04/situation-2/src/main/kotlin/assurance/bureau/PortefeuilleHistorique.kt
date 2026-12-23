package assurance.bureau

import assurance.contrats.Auto
import assurance.contrats.Contrat
import assurance.contrats.Habitation

/** À refaire. */
class PortefeuilleHistorique(private val contrats: List<Contrat>) : Portefeuille {

    override fun primes(): Int = contrats.sumOf { c ->
        when (c) {
            is Auto -> c.valeur * 4 / 100 + (if (c.jeune) 200 else 0)
            is Habitation -> c.surface * 3 * (if (c.inondable) 2 else 1)
            else -> 40
        }
    }

    override fun provisions(): Int = contrats.sumOf { c ->
        when (c) {
            is Auto -> c.valeur * 10 / 100
            is Habitation -> c.surface * 50
            else -> 0
        }
    }

    override fun courriers(): List<String> = contrats.map { c ->
        when (c) {
            is Auto -> "${c.plaque} : contrôle technique à envoyer"
            is Habitation -> "${c.adresse} : attestation jointe"
            else -> "?"
        }
    }
}
