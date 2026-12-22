package fr.uga.miage.m1.clinique.audit

/** Trace d'audit. */
class Journal {
    val lignes = mutableListOf<String>()

    fun ecrire(ligne: String) {
        lignes += ligne
    }
}
