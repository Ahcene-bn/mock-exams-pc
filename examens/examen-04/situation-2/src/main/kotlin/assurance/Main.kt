package assurance

import assurance.configuration.creerPortefeuille

fun main() {
    val portefeuille = creerPortefeuille()
    println("Primes     : ${portefeuille.primes()}")
    println("Provisions : ${portefeuille.provisions()}")
    for (courrier in portefeuille.courriers()) println(courrier)
}
