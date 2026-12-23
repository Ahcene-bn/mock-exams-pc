package sauvegarde.materiel

/** Non modifiable. */
class Serveur(private val noms: List<String>) {
    var connecte = false
        private set

    fun connecter() {
        connecte = true
    }

    fun tables(): List<String> {
        check(connecte) { "serveur non connecté" }
        return noms
    }

    fun deconnecter() {
        connecte = false
    }
}

/** Non modifiable. */
class Disque(val fichiers: List<String>)

/** Non modifiable. */
class Coffre {
    var plein = false
    val depots = mutableListOf<String>()

    fun deposer(texte: String) {
        check(!plein) { "coffre plein" }
        depots.add(texte)
    }
}
