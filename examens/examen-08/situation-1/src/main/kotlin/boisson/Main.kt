package boisson

import boisson.configuration.creerRecette
import boisson.machine.Machine

fun main() {
    for (nom in listOf("THE", "CAFE", "CHOCOLAT")) {
        val machine = Machine(1000)
        creerRecette(nom).servir(machine, true)
        println("$nom : ${machine.journal}")
    }
    val presqueVide = Machine(100)
    try {
        creerRecette("THE").servir(presqueVide, false)
    } catch (e: Exception) {
        println(e.message)
    }
    println("Presque vide : ${presqueVide.journal}, reste ${presqueVide.eau} ml")
}
