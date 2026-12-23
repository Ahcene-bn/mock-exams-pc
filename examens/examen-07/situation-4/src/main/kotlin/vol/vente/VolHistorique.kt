package vol.vente

/** À refaire. */
class VolHistorique(private val trajet: Trajet) : Vol {
    private var mode = "DISTANCE"

    override fun calcul(mode: String) {
        this.mode = mode
    }

    override fun billet(options: List<String>): Billet {
        var prix = 0
        if (mode == "DISTANCE") {
            prix = 10 * trajet.km
            if ("ASSURANCE" in options) prix += prix * 5 / 100
            if ("BAGAGE" in options) prix += 3000
            if ("SIEGE" in options) prix += 1500
        } else if (mode == "REMPLISSAGE") {
            prix = 5000 + 100 * trajet.remplissage
            if ("BAGAGE" in options) prix += 3000
            if ("SIEGE" in options) prix += 1500
        } else {
            prix = 9900
        }
        return BilletHistorique("Vol " + options, prix)
    }
}

/** À refaire. */
class BilletHistorique(private val detail: String, private val prix: Int) : Billet {
    override fun detail() = detail
    override fun prix() = prix
}
