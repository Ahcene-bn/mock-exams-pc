package fr.uga.miage.m1.assurance.lecture

import fr.uga.miage.m1.assurance.contrats.Contrat
import fr.uga.miage.m1.assurance.contrats.ContratAuto
import fr.uga.miage.m1.assurance.contrats.ContratHabitation
import fr.uga.miage.m1.assurance.contrats.ContratSante

/** Lit des contrats dans les ressources. À ne pas modifier. */
class LecteurContrats(private val fichier: String) {
    fun lire(): List<Contrat> =
        checkNotNull(javaClass.getResource("/$fichier")) { "Fichier introuvable : $fichier" }
            .readText()
            .lines()
            .filter { it.isNotBlank() }
            .map { creer(it.trim().split(";")) }

    private fun creer(champs: List<String>): Contrat = when (champs[0]) {
        "AUTO" -> ContratAuto(champs[1], champs[2], champs[3].toInt(), champs[4].toBoolean())
        "HAB" -> ContratHabitation(champs[1], champs[2].toInt(), champs[3].toBoolean())
        "SANTE" -> ContratSante(champs[1], champs[2].split(",").filter { it.isNotBlank() })
        else -> error("Ligne illisible : $champs")
    }
}
