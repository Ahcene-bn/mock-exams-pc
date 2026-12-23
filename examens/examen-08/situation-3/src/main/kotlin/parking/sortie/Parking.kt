package parking.sortie

import parking.ticket.Ticket

/** Non modifiable. */
interface Borne {
    fun aPayer(ticket: Ticket): Int

    /** Vrai au début d'un match, faux à la fin. */
    fun match(enCours: Boolean)
}

/** Non modifiable. */
interface Application {
    /** Le prix maintenant, puis le prix avec 60 minutes de plus. */
    fun prix(ticket: Ticket): List<Int>
}
