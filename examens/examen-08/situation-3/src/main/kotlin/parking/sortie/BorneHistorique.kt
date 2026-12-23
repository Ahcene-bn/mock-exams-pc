package parking.sortie

import parking.ticket.Ticket
import parking.ticket.tranches

/** À refaire. */
class BorneHistorique : Borne {
    private var match = false

    override fun match(enCours: Boolean) {
        // TODO comment revenir à la normale ?
        match = true
    }

    override fun aPayer(ticket: Ticket): Int {
        if (match) return 1000
        return when (ticket.code[0]) {
            'C' -> if (ticket.minutes <= 600) 0 else 100 * tranches(ticket.minutes - 600, 60)
            'R' -> minOf(800, 50 * tranches(ticket.minutes, 30))
            else -> 200 * tranches(ticket.minutes, 60)
        }
    }
}
