package banque.importation

/** Appelé par l'écran d'import. Non modifiable. */
interface Importateur {
    fun importer(fichier: String, lignes: List<String>): Bilan
}

data class Bilan(val operations: Int, val total: Int)

class ReleveInvalide(raison: String) : Exception(raison)

class FormatInconnu(fichier: String) : Exception("Format inconnu : $fichier")
