package atelier.suivi

/** Non modifiable. */
interface Reparation {
    fun diagnostiquer(prix: Int)
    fun accepter()
    fun refuser()
    fun terminer()

    /** DEPOSE, DEVIS, EN REPARATION ou PRET. */
    fun etape(): String
}

class ActionInterdite(action: String, etape: String) : Exception("$action impossible à l'étape $etape")
