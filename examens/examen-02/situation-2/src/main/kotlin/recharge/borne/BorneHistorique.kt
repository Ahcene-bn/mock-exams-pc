package recharge.borne

/** À refaire. */
class BorneHistorique : Borne {
    private var identifie = false
    private var enCharge = false
    private var horsService = false
    private var carte = ""

    override fun badger(carte: String): String {
        if (horsService) return "Borne hors service"
        if (enCharge) {
            if (carte == this.carte) {
                enCharge = false
                identifie = false
                return "Charge terminée"
            }
            return "Carte refusée"
        }
        if (identifie) return "Déjà identifié"
        this.carte = carte
        identifie = true
        return "Branchez le câble"
    }

    override fun brancher(): String {
        if (horsService) return "Borne hors service"
        if (enCharge) return "Câble déjà branché"
        if (!identifie) return "Badgez d'abord"
        enCharge = true
        return "Charge en cours"
    }

    override fun panne() {
        horsService = true
    }

    override fun reparer() {
        horsService = false
    }

    override fun affichage(): String =
        if (horsService) "HORS SERVICE"
        else if (enCharge) "EN CHARGE"
        else if (identifie) "IDENTIFIEE"
        else "LIBRE"
}
