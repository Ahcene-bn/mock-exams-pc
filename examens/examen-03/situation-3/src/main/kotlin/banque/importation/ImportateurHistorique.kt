package banque.importation

import banque.compta.Comptabilite
import banque.compta.Operation

/** À refaire. */
class ImportateurHistorique(private val compta: Comptabilite) : Importateur {

    override fun importer(fichier: String, lignes: List<String>): Bilan {
        var nombre = 0
        var total = 0
        if (fichier.startsWith("alpes_")) {
            for (ligne in lignes.drop(1)) {
                if (ligne == "") continue
                val m = ligne.split(";")
                val centimes = m[2].replace(",", "").toInt()
                if (centimes == 0) throw ReleveInvalide("Montant nul : $ligne")
                compta.enregistrer(listOf(Operation(m[0], m[1], centimes)))
                nombre++
                total += centimes
            }
        } else {
            for (ligne in lignes) {
                if (ligne == "") continue
                val m = ligne.split("|")
                val centimes = m[1].toInt()
                // TODO le contrôle du montant nul
                compta.enregistrer(listOf(Operation(m[0], m[2], centimes)))
                nombre++
                total += centimes
            }
        }
        return Bilan(nombre, total)
    }
}
