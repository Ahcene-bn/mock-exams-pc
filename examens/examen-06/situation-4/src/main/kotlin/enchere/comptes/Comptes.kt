package enchere.comptes

/** Comptes vérifiés et leur plafond en euros. Non modifiable. */
class Comptes(private val plafonds: Map<String, Int>) {
    fun verifie(nom: String): Boolean = nom in plafonds

    /** Zéro pour un compte non vérifié. */
    fun plafond(nom: String): Int = plafonds[nom] ?: 0
}

class Journal {
    val lignes = mutableListOf<String>()

    fun noter(ligne: String) {
        lignes.add(ligne)
    }
}

class AccesRefuse(nom: String) : Exception("accès refusé à $nom")
