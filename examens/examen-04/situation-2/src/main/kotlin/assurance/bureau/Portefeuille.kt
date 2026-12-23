package assurance.bureau

/** Les calculs demandés aujourd'hui. Non modifiable. */
interface Portefeuille {
    fun primes(): Int
    fun provisions(): Int
    fun courriers(): List<String>
}
