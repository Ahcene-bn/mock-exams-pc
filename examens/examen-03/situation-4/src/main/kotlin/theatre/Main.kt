package theatre

import theatre.configuration.creerRegie
import theatre.materiel.Console

fun main() {
    val console = Console()
    val regie = creerRegie(console)
    regie.go()
    println("Ouverture : ${console.resume()}")
    regie.go()
    println("Orage     : ${console.resume()}")
    regie.retour()
    println("Retour    : ${console.resume()}")
    regie.go()
    println("Orage     : ${console.resume()}")
    regie.go()
    regie.go()
    println("Fin       : ${console.resume()}")
}
