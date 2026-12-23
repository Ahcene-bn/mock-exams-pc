package connexion.gestion

/** Non modifiable. */
interface Connexions {
    fun prendre(): Int
    fun rendre(numero: Int)
    fun libres(): Int
}

class PlusDeConnexion : Exception("Plus de connexion disponible")
