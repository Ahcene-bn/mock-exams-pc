package banque.compta

/** Non modifiable. */
data class Operation(val date: String, val libelle: String, val centimes: Int)

/** Non modifiable. */
class Comptabilite {
    val operations = mutableListOf<Operation>()

    fun enregistrer(nouvelles: List<Operation>) {
        operations.addAll(nouvelles)
    }
}
