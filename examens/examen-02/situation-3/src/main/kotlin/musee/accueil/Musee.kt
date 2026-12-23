package musee.accueil

/** Non modifiable. */
interface Musee {
    /** Durée totale en minutes. */
    fun duree(): Int
    fun audioguide(parcours: String): Audioguide
}

/** Non modifiable. */
interface Audioguide {
    /** Titre de l'œuvre suivante, ou null quand il n'y en a plus. */
    fun suivante(): String?
}
