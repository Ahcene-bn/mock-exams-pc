package fr.uga.miage.m1.evasion

import fr.uga.miage.m1.evasion.configuration.creerOrganisateur
import fr.uga.miage.m1.evasion.partie.Partie
import fr.uga.miage.m1.evasion.salle.ThemeInconnu

fun main() {
    val organisateur = creerOrganisateur()
    val reservations = listOf(
        Triple("Les Marmottes", "PHARAON", listOf("chameau", "sphinx")),
        Triple("Les Bouquetins", "ESPACE", listOf("vénus", "mars")),
    )
    for ((equipe, theme, reponses) in reservations) {
        try {
            Partie(equipe, organisateur.preparer(theme)).jouer(reponses)
        } catch (e: ThemeInconnu) {
            println("[$equipe] partie annulée : ${e.message}")
        }
    }
}
