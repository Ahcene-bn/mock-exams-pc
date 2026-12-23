package evasion.jeu

/** Non modifiable. */
interface Organisateur {
    fun preparer(theme: String): Partie
}

/** Non modifiable. */
interface Partie {
    fun question(): String

    /** Vrai si la porte s'ouvre. */
    fun repondre(reponse: String): Boolean
    fun indice(): String
}

class ThemeInconnu(theme: String) : Exception("Thème inconnu : $theme")

class PlusDIndice : Exception("Plus d'indice")
