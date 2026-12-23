package boisson.recette

import boisson.machine.Machine

/** À refaire. */
class TheHistorique : Recette {
    override fun servir(machine: Machine, sucre: Boolean) {
        machine.rincer()
        machine.chauffer(80)
        machine.ajouter("feuilles")
        machine.attendre(180)
        machine.verser(250)
        if (sucre) machine.ajouter("sucre")
        machine.rincer()
    }
}

/** À refaire. */
class CafeHistorique : Recette {
    override fun servir(machine: Machine, sucre: Boolean) {
        machine.chauffer(92)
        machine.rincer()
        machine.ajouter("café moulu")
        machine.attendre(25)
        if (sucre) machine.ajouter("sucre")
        machine.verser(40)
        machine.rincer()
    }
}

/** À refaire. */
class ChocolatHistorique : Recette {
    override fun servir(machine: Machine, sucre: Boolean) {
        machine.rincer()
        machine.chauffer(70)
        machine.ajouter("cacao")
        machine.ajouter("lait en poudre")
        machine.verser(250)
        if (sucre) machine.ajouter("sucre")
    }
}
