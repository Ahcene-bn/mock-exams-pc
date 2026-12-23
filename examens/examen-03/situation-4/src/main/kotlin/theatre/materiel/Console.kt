package theatre.materiel

/** Pilote le matériel de la salle. Non modifiable. */
class Console {
    private val niveaux = mutableMapOf("scène" to 0, "fond" to 0)

    /** Son en cours, « silence » s'il n'y en a pas. */
    var son = "silence"

    /** Tous les ordres reçus, dans l'ordre. */
    val journal = mutableListOf<String>()

    fun niveau(zone: String): Int = niveaux[zone] ?: 0

    fun regler(zone: String, niveau: Int) {
        niveaux[zone] = niveau
        journal.add("$zone=$niveau")
    }

    fun jouer(nouveau: String) {
        son = nouveau
        journal.add("son=$nouveau")
    }

    fun resume(): String = "scène ${niveau("scène")}, fond ${niveau("fond")}, $son"
}
