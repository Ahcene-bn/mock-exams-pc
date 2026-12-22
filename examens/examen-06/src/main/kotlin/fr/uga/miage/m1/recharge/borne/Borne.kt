package fr.uga.miage.m1.recharge.borne

/** La borne vue de l'extérieur. */
interface Borne {
    fun brancher()
    fun badger(badge: String)

    /** Appelée par le compteur électrique à chaque quantité d'énergie fournie. */
    fun fournir(wh: Int)
    fun debrancher()
    fun signalerPanne()
    fun reinitialiser()
    fun afficheur(): String
}
