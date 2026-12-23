package banque

import banque.compta.Comptabilite
import banque.configuration.creerImportateur

fun main() {
    val compta = Comptabilite()
    val importateur = creerImportateur(compta)
    val releves = mapOf(
        "alpes_janvier.csv" to listOf("date;libelle;montant", "2027-01-05;Loyer;-650,00", "", "2027-01-06;Salaire;2100,50"),
        "nord_janvier.txt" to listOf("05/01/2027|-4500|Internet", "", "06/01/2027|0|Erreur"),
        "sud_janvier.txt" to listOf("???")
    )
    for ((fichier, lignes) in releves) {
        try {
            println("$fichier : ${importateur.importer(fichier, lignes)}")
        } catch (e: Exception) {
            println("$fichier : refusé (${e.message})")
        }
    }
    println("Enregistré : ${compta.operations}")
}
