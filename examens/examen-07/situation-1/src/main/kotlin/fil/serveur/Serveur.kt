package fil.serveur

data class Message(val texte: String, val important: Boolean)

/** Serveur distant simulé. Non modifiable. */
class Serveur(private val pages: List<List<Message>>) {
    /** Nombre de demandes reçues, y compris celles qui rendent null. */
    var demandes = 0
        private set

    /** Première page : 0. Rend null s'il n'y a plus de page. */
    fun page(numero: Int): List<Message>? {
        demandes++
        return if (numero < pages.size) pages[numero] else null
    }
}
