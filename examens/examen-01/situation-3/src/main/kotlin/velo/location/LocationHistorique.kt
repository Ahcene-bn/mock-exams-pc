package velo.location

/** À refaire. */
class LocationHistorique(
    private val electrique: Boolean,
    private val siege: Boolean,
    private val antivol: Boolean,
    private val assurance: Boolean
) : Location {

    override fun description(): String {
        var texte = if (electrique) "Vélo électrique" else "Vélo de ville"
        if (siege) texte += " + siège enfant"
        if (antivol) texte += " + antivol"
        if (assurance) texte += " + assurance"
        return texte
    }

    override fun prix(): Int {
        var total = if (electrique) 2500 else 1200
        if (siege) total += 300
        if (assurance) total += total * 10 / 100
        if (antivol) total += 150
        return total
    }
}
