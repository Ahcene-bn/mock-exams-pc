package parking.sortie

import parking.ticket.Cartes
import parking.ticket.Ticket
import parking.ticket.tranches

/** À refaire. */
class ApplicationHistorique(private val cartes: Cartes) : Application {
    override fun prix(ticket: Ticket): List<Int> = listOf(calculer(ticket, 0), calculer(ticket, 60))

    private fun calculer(ticket: Ticket, enPlus: Int): Int {
        val minutes = ticket.minutes + enPlus
        if (ticket.code[0] == 'C' && cartes.valide(ticket.code)) return 0
        if (ticket.code[0] == 'R') return 50 * tranches(minutes, 30)
        return if (minutes <= 30) 0 else 200 * (minutes / 60)
    }
}
