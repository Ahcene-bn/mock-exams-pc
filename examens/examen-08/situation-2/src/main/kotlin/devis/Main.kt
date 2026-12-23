package devis

import devis.configuration.creerDevis

fun main() {
    val devis = creerDevis()
    devis.lot("Maison", 5)
    devis.lot("Étage", 0)
    devis.lot("Salle de bain", 10)
    devis.poste("Peinture", 4, 5000, 6)
    devis.poste("Carrelage", 10, 3000, 8)
    devis.poste("Lavabo", 1, 20000, 2)
    devis.placer("Peinture", "Maison")
    devis.placer("Étage", "Maison")
    devis.placer("Salle de bain", "Étage")
    devis.placer("Carrelage", "Salle de bain")
    devis.placer("Lavabo", "Salle de bain")

    for (nom in listOf("Carrelage", "Salle de bain", "Étage", "Maison")) {
        println("$nom : ${devis.montant(nom)} centimes, ${devis.heures(nom)} heures")
    }
    try {
        devis.placer("Maison", "Salle de bain")
        println("La maison est dans la salle de bain !")
    } catch (e: Exception) {
        println(e.message)
    }
}
