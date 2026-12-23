package boisson.recette

import boisson.machine.Machine

/** Non modifiable. */
interface Recette {
    fun servir(machine: Machine, sucre: Boolean)
}

class ReservoirVide : Exception("Pas assez d'eau")
