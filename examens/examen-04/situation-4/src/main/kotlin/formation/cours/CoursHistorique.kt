package formation.cours

import campus.Module
import openlearn.OnlineCourse

/** À refaire. */
class CoursHistorique(
    private val source: Any,
    private val certificat: Boolean,
    private val tutorat: Boolean,
    private val etudiant: Boolean
) : Cours {

    override fun titre(): String {
        var titre = if (source is OnlineCourse) source.name else if (source is Module) source.libelle else "?"
        if (certificat) titre += " + certificat"
        if (tutorat) titre += " + tutorat"
        if (etudiant) titre += " (étudiant)"
        return titre
    }

    override fun heures(): Int =
        if (source is OnlineCourse) source.durationMinutes / 60 else if (source is Module) source.jours * 7 else 0

    override fun prix(): Int {
        var prix = if (source is OnlineCourse) source.usdCents else if (source is Module) source.prixParJour * source.jours else 0
        if (etudiant) prix = prix * 80 / 100
        if (certificat) prix += 4900
        if (tutorat) prix += 500 * heures()
        return prix
    }
}
