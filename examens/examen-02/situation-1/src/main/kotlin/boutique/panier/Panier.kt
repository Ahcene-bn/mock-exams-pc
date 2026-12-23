package boutique.panier

/** Non modifiable. */
interface Panier {
    fun ajouter(poidsKg: Int)
    fun choisir(code: String)

    /** Frais du mode choisi, en centimes. */
    fun frais(): Int

    /** Frais de chaque mode possible, par code. */
    fun comparer(): Map<String, Int>
}
