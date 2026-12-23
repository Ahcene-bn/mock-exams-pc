package sauvegarde.plan

/** Non modifiable. */
interface Sauvegarde {
    /** AUCUNE, ESPACES ou REPETITIONS. */
    fun compression(nom: String)

    /** Rend le texte déposé dans le coffre. */
    fun lancer(): String
}
