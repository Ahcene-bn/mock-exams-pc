package fr.uga.miage.m1.recharge.borne

/** Code actuel : à refaire. */
class BorneHistorique : Borne {
    private var branchee = false
    private var badgee = false
    private var terminee = false
    private var enPanne = false
    private var energie = 0

    override fun brancher() {
        branchee = true
    }

    override fun badger(badge: String) {
        if (badge.startsWith("UGA-")) {
            if (badgee) terminee = true else badgee = true
        }
    }

    override fun fournir(wh: Int) {
        if (badgee && !terminee) energie += wh
    }

    override fun debrancher() {
        if (badgee && !terminee) return
        branchee = false
        terminee = false
    }

    override fun signalerPanne() {
        enPanne = true
    }

    override fun reinitialiser() {
        enPanne = false
    }

    override fun afficheur(): String = when {
        terminee -> "Terminé : $energie Wh, débranchez"
        badgee -> "Charge en cours : $energie Wh"
        enPanne -> "Hors service"
        branchee -> "Présentez votre badge"
        else -> "Branchez votre véhicule"
    }
}
