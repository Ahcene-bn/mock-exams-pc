package atelier.suivi

import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau

/** À refaire. */
class ReparationHistorique(
    private val sms: Sms,
    private val facturation: Facturation,
    private val tableau: Tableau
) : Reparation {
    private var etape = "DEPOSE"
    private var prix = 0

    override fun etape(): String = etape

    override fun diagnostiquer(prix: Int) {
        if (etape == "PRET") throw ActionInterdite("diagnostiquer", etape)
        this.prix = prix
        etape = "DEVIS"
        sms.envoyer("Devis : $prix euros")
        tableau.noter(etape)
    }

    override fun accepter() {
        if (etape != "DEVIS") throw ActionInterdite("accepter", etape)
        etape = "EN REPARATION"
        tableau.noter(etape)
    }

    override fun refuser() {
        if (etape != "DEVIS") throw ActionInterdite("refuser", etape)
        prix = 20
        etape = "PRET"
        sms.envoyer("Appareil prêt, à payer : $prix euros")
        facturation.facturer(prix)
        // TODO le tableau a été oublié
    }

    override fun terminer() {
        sms.envoyer("Appareil prêt, à payer : $prix euros")
        if (etape == "PRET") throw ActionInterdite("terminer", etape)
        etape = "PRET"
        facturation.facturer(prix)
        tableau.noter(etape)
    }
}
