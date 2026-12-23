package clinique.dossiers

/** Non modifiable. */
interface Dossiers {
    fun lire(agent: Agent, numero: String): String
    fun ecrire(agent: Agent, numero: String, texte: String)
}

data class Agent(val nom: String, val service: String, val medecin: Boolean)

class AccesRefuse(nom: String, numero: String) : Exception("$nom n'a pas accès à $numero")

class Journal {
    val lignes = mutableListOf<String>()

    fun noter(ligne: String) {
        lignes.add(ligne)
    }
}
