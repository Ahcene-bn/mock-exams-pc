package boisson.machine

/** Pilote de la machine. Non modifiable. */
class Machine(eau: Int) {
    /** Eau restante, en ml. Le rinçage utilise un autre réservoir. */
    var eau = eau
        private set
    val journal = mutableListOf<String>()

    fun rincer() {
        journal.add("rincer")
    }

    fun chauffer(degres: Int) {
        journal.add("chauffer $degres")
    }

    fun ajouter(ingredient: String) {
        journal.add("ajouter $ingredient")
    }

    fun attendre(secondes: Int) {
        journal.add("attendre $secondes")
    }

    fun verser(ml: Int) {
        eau -= ml
        journal.add("verser $ml")
    }
}
