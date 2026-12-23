package fil.lecture

import fil.serveur.Message
import fil.serveur.Serveur

/** À refaire. */
class FilHistorique(serveur: Serveur) : Fil, Lecture {
    private val messages = mutableListOf<Message>()
    private var position = 0

    init {
        var numero = 0
        var page = serveur.page(numero)
        while (page != null) {
            messages.addAll(page)
            numero++
            page = serveur.page(numero)
        }
    }

    // TODO le mode IMPORTANT
    override fun lecture(mode: String): Lecture = this

    override fun suivant(): Message? = if (position < messages.size) messages[position++] else null
}
