package devis.chiffrage

/** À refaire. */
class DevisHistorique : Devis {
    private val prixDesPostes = mutableMapOf<String, Int>()
    private val heuresDesPostes = mutableMapOf<String, Int>()
    private val remises = mutableMapOf<String, Int>()
    private val postes = mutableMapOf<String, MutableList<String>>()
    private val sousLots = mutableMapOf<String, MutableList<String>>()

    override fun lot(nom: String, remise: Int) {
        remises[nom] = remise
        postes[nom] = mutableListOf()
        sousLots[nom] = mutableListOf()
    }

    override fun poste(nom: String, quantite: Int, prix: Int, heures: Int) {
        prixDesPostes[nom] = quantite * prix
        heuresDesPostes[nom] = heures
    }

    override fun placer(nom: String, lot: String) {
        if (nom in prixDesPostes) postes.getValue(lot).add(nom) else sousLots.getValue(lot).add(nom)
    }

    override fun montant(nom: String): Int {
        if (nom in prixDesPostes) return prixDesPostes.getValue(nom)
        var total = 0
        for (p in postes.getValue(nom)) total += prixDesPostes.getValue(p)
        for (l in sousLots.getValue(nom)) {
            for (p in postes.getValue(l)) total += prixDesPostes.getValue(p)
        }
        return total * (100 - remises.getValue(nom)) / 100
    }

    // TODO les heures d'un lot
    override fun heures(nom: String): Int = heuresDesPostes[nom] ?: 0
}
