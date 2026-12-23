package recharge.borne

/** Non modifiable. */
interface Borne {
    fun badger(carte: String): String
    fun brancher(): String
    fun panne()
    fun reparer()
    fun affichage(): String
}
