package cinema.billetterie

/** Ce que le guichet attend d'un moyen de paiement. Non modifiable. */
interface Paiement {
    /** Encaisse un montant en euros ou lève [PaiementRefuse]. */
    fun encaisser(montant: Double): Recu
}

data class Recu(val numero: String, val montant: Double)

class PaiementRefuse(raison: String) : Exception(raison)
