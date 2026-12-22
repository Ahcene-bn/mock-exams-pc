package fr.uga.miage.m1.evasion.salle

class ThemeInconnu(theme: String) : RuntimeException("Thème inconnu : $theme")

/** Prépare les salles. Thèmes attendus : "PHARAON" et "ESPACE". */
interface Organisateur {
    fun preparer(theme: String): Salle
}
