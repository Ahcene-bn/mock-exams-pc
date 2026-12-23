package formation.configuration

import campus.Module
import formation.cours.Cours
import formation.cours.CoursHistorique
import openlearn.OnlineCourse

private val kotlin = OnlineCourse("Kotlin Basics", 610, 10000)
private val uml = Module("UML", 3, 300)

/**
 * Le catalogue à rendre, options dans l'ordre :
 * - KOTLIN        : le cours OpenLearn, seul
 * - KOTLIN-ETU    : le cours OpenLearn, certificat, tarif étudiant
 * - UML-SUIVI     : le module Campus, tutorat
 * - UML-ETU       : le module Campus, tarif étudiant, certificat
 */
fun creerCatalogue(): Map<String, Cours> = mapOf(
    "KOTLIN" to CoursHistorique(kotlin, false, false, false),
    "KOTLIN-ETU" to CoursHistorique(kotlin, true, false, true),
    "UML-SUIVI" to CoursHistorique(uml, false, true, false),
    "UML-ETU" to CoursHistorique(uml, true, false, true)
)
