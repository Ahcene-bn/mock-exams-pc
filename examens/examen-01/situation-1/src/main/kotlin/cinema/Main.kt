package cinema

import cinema.billetterie.Guichet
import cinema.configuration.creerPaiement
import nordpay.NordPay

fun main() {
    val terminal = NordPay()
    val guichet = Guichet(creerPaiement(terminal))
    println(guichet.vendre(2))
    println(guichet.vendre(40))
    terminal.online = false
    println(guichet.vendre(1))
    println("Reçu par NordPay : ${terminal.journal}")
}
