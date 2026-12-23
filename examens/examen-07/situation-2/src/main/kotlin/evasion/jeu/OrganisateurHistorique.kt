package evasion.jeu

/** À refaire. */
class OrganisateurHistorique : Organisateur {
    override fun preparer(theme: String): Partie = PartieHistorique(theme)
}

/** À refaire. */
class PartieHistorique(private val theme: String) : Partie {
    private var indices = 0

    override fun question(): String = when (theme) {
        "PHARAON" -> "Quel animal garde les pyramides ?"
        "STATION" -> "Distance Terre-Lune, en milliers de km ?"
        else -> throw ThemeInconnu(theme)
    }

    override fun repondre(reponse: String): Boolean = reponse.lowercase() == "sphinx"

    override fun indice(): String {
        indices++
        if (indices > 3) throw PlusDIndice()
        return "Papyrus $indices : corps de lion"
    }
}
