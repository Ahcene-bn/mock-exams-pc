package velo.location

/** Non modifiable. Les prix sont en centimes. */
interface Location {
    fun description(): String
    fun prix(): Int
}

class FormuleInconnue(nom: String) : Exception("Formule inconnue : $nom")
