package musee.accueil

import musee.plan.Aile

/** À refaire. */
class MuseeHistorique(private val ailes: List<Aile>) : Musee, Audioguide {
    private var a = 0
    private var s = 0
    private var o = 0

    override fun duree(): Int {
        var total = 0
        for (aile in ailes) {
            total += 2
            for (salle in aile.salles) {
                total += 1
                for (oeuvre in salle.oeuvres) total += oeuvre.minutes
            }
        }
        return total
    }

    // TODO le parcours EXPRESS
    override fun audioguide(parcours: String): Audioguide = this

    override fun suivante(): String? {
        while (a < ailes.size) {
            val salles = ailes[a].salles
            if (s < salles.size) {
                if (o < salles[s].oeuvres.size) return salles[s].oeuvres[o++].titre
                o = 0
                s++
            } else {
                s = 0
                a++
            }
        }
        return null
    }
}
