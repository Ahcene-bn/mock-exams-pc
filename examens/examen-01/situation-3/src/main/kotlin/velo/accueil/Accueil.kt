package velo.accueil

import velo.location.FormuleInconnue
import velo.location.Location

/** Non modifiable. */
class Accueil(private val creer: (String) -> Location) {

    fun ticket(formule: String): String =
        try {
            val location = creer(formule)
            "$formule : ${location.description()} = ${location.prix()} centimes"
        } catch (e: FormuleInconnue) {
            "$formule : ${e.message}"
        }
}
