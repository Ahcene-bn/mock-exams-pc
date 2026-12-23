package parking

import parking.configuration.creerApplication
import parking.configuration.creerBorne
import parking.ticket.Cartes
import parking.ticket.Ticket

fun main() {
    val cartes = Cartes(setOf("C-1"))
    val borne = creerBorne(cartes)
    val application = creerApplication(cartes)
    val tickets = listOf(
        Ticket("H-1", 20), Ticket("H-2", 130), Ticket("C-1", 660),
        Ticket("C-7", 90), Ticket("R-1", 1000), Ticket("X-1", 10)
    )
    for (ticket in tickets) {
        try {
            println("${ticket.code}, ${ticket.minutes} min : borne ${borne.aPayer(ticket)}, application ${application.prix(ticket)}")
        } catch (e: Exception) {
            println(e.message)
        }
    }
    borne.match(true)
    println("Soir de match : ${borne.aPayer(Ticket("H-1", 20))}")
    borne.match(false)
    println("Après le match : ${borne.aPayer(Ticket("H-1", 20))}")
}
