package fr.uga.miage.m1.ski.meteo

data class ReleveHoraire(val heure: String, val releve: Releve)

/** Lit les relevés d'une journée dans les ressources (format : heure;vent;neige). */
class LecteurReleves(private val fichier: String) {
    fun lire(): List<ReleveHoraire> =
        checkNotNull(javaClass.getResource("/$fichier")) { "Fichier introuvable : $fichier" }
            .readText()
            .lines()
            .filter { it.isNotBlank() }
            .map { ligne ->
                val (heure, vent, neige) = ligne.trim().split(";")
                ReleveHoraire(heure, Releve(vent.toInt(), neige.toInt()))
            }
}
