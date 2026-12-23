package enchere.vente

import enchere.comptes.AccesRefuse
import enchere.comptes.Comptes
import enchere.comptes.Journal

/** À refaire. */
class VenteHistorique(private val comptes: Comptes, private val journal: Journal) : Vente {
    private var prix = 0
    private var gagnant: String? = null
    private var dernierAppel = false
    private var close = false

    override fun encherir(nom: String, montant: Int) {
        if (close) throw VenteClose()
        if (montant <= prix) throw OffreRefusee(montant)
        prix = montant
        gagnant = nom
        if (montant > comptes.plafond(nom)) throw AccesRefuse(nom)
        journal.noter("$nom ENCHERIR $montant")
        dernierAppel = false
    }

    override fun sonner(nom: String) {
        journal.noter("$nom SONNER")
        if (dernierAppel) close = true
        dernierAppel = true
    }

    override fun prix(): Int = prix
    override fun gagnant(): String? = gagnant
    override fun moment(): String = if (close) "CLOSE" else if (dernierAppel) "DERNIER APPEL" else "OUVERTE"
}
