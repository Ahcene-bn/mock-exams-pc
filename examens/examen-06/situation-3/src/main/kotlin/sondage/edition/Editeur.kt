package sondage.edition

/** Appelé par l'écran à chaque clic. Non modifiable. */
interface Editeur {
    fun section(titre: String)
    fun question(texte: String, obligatoire: Boolean)
    fun fin()
    fun publier(): Sondage
}

/** Non modifiable. */
interface Sondage {
    fun texte(): String
    fun questions(): Int
    fun minutes(): Int
}

class SondageInvalide(raison: String) : Exception(raison)
