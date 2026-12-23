package connexion.gestion

import connexion.serveur.ouvrirSession

/** À refaire. */
class ConnexionsHistorique : Connexions {
    private val prises = mutableSetOf<Int>()

    init {
        ouvrirSession()
    }

    override fun prendre(): Int {
        for (numero in 1..3) {
            if (numero !in prises) {
                prises.add(numero)
                return numero
            }
        }
        throw PlusDeConnexion()
    }

    override fun rendre(numero: Int) {
        prises.remove(numero)
    }

    override fun libres(): Int = 3 - prises.size
}
