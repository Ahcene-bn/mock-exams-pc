package vol.vente

/** Non modifiable. */
class Trajet(val km: Int, val remplissage: Int)

/** Non modifiable. */
interface Vol {
    /** DISTANCE, REMPLISSAGE ou FORFAIT. */
    fun calcul(mode: String)

    /** Options : BAGAGE, SIEGE, ASSURANCE. */
    fun billet(options: List<String>): Billet
}

/** Non modifiable. */
interface Billet {
    fun detail(): String

    /** En centimes. */
    fun prix(): Int
}
