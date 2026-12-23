package mairie.guichet

/** Non modifiable. */
interface Guichet {
    /** Rend le certificat complet : trois lignes. */
    fun delivrer(pays: String, nom: String): String
}

class PaysInconnu(pays: String) : Exception("Pays inconnu : $pays")
