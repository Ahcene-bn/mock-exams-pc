package parking.ticket

/** Non modifiable. */
class Ticket(val code: String, val minutes: Int)

/** Registre des cartes annuelles. Non modifiable. */
class Cartes(private val valides: Set<String>) {
    fun valide(code: String): Boolean = code in valides
}

class TicketIllisible(code: String) : Exception("Ticket illisible : $code")

/** Nombre de tranches de [duree] minutes commencées : tranches(61, 60) donne 2. Non modifiable. */
fun tranches(minutes: Int, duree: Int): Int = (minutes + duree - 1) / duree
