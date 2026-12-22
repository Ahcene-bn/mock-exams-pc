package fr.uga.miage.m1.ski.materiel

import fr.uga.miage.m1.ski.journal.Journal

/** Fourni par un prestataire : NE PAS MODIFIER. */
class Sirene(private val journal: Journal) {
    fun declencher() = journal.ecrire("SIRENE ON")
    fun arreter() = journal.ecrire("SIRENE OFF")
}
