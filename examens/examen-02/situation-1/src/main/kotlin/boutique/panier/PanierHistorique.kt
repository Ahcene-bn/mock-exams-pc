package boutique.panier

/** À refaire. */
class PanierHistorique(private val distanceKm: Int) : Panier {
    private var poidsKg = 0
    private var code = "RELAIS"

    override fun ajouter(poidsKg: Int) {
        this.poidsKg += poidsKg
    }

    override fun choisir(code: String) {
        this.code = code
    }

    override fun frais(): Int = when (code) {
        "RELAIS" -> if (poidsKg <= 5) 350 else 600
        "VELO" -> 400 + 50 * distanceKm
        "CAMION" -> 800 + 20 * distanceKm + 10 * poidsKg
        else -> 0
    }

    override fun comparer(): Map<String, Int> {
        val resultat = mutableMapOf<String, Int>()
        for (c in listOf("RELAIS", "VELO", "CAMION")) {
            code = c
            resultat[c] = frais()
        }
        return resultat
    }
}
