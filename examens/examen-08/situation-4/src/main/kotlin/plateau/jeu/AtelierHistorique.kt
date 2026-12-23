package plateau.jeu

/** À refaire. */
class AtelierHistorique : Atelier {
    private val plateaux = mutableMapOf<String, PlateauHistorique>()

    override fun preparer(nom: String, univers: String): Plateau {
        val plateau = PlateauHistorique(univers)
        plateaux[nom] = plateau
        return plateau
    }

    override fun lancer(nom: String): Plateau {
        val prepare = plateaux.getValue(nom)
        val partie = PlateauHistorique("MEDIEVAL")
        partie.pions.addAll(prepare.pions)
        partie.pieges.addAll(prepare.pieges)
        return partie
    }
}

/** À refaire. */
class PionHistorique(val nom: String, val sorte: String) {
    var case = 0
    var carburant = 2
}

/** À refaire. */
class PlateauHistorique(private val univers: String) : Plateau {
    val pions = mutableListOf<PionHistorique>()
    val pieges = mutableListOf<Int>()

    override fun pion(nom: String) {
        pions.add(PionHistorique(nom, if (univers == "ESPACE") "vaisseau" else "chevalier"))
    }

    override fun piege(case: Int) {
        pieges.add(case)
    }

    override fun jouer(nom: String, de: Int) {
        val pion = pions.first { it.nom == nom }
        if (pion.sorte == "vaisseau") {
            pion.case += 2 * de
            pion.carburant--
        } else {
            pion.case += de
        }
        if (pion.case in pieges) {
            if (univers == "ESPACE") pion.case = 0 else pion.case -= 2
        }
    }

    override fun texte(): String {
        val nomPiege = if (univers == "ESPACE") "trou noir" else "marais"
        val textes = pions.map {
            if (it.sorte == "vaisseau") "vaisseau ${it.nom} en ${it.case} (carburant ${it.carburant})"
            else "chevalier ${it.nom} en ${it.case}"
        }
        return (textes + pieges.map { "$nomPiege en $it" }).joinToString(", ")
    }
}
