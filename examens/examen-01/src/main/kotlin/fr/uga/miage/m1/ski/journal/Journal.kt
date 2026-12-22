package fr.uga.miage.m1.ski.journal

/** Trace de tout ce que fait le matériel. */
class Journal {
    val lignes = mutableListOf<String>()

    fun ecrire(ligne: String) {
        lignes += ligne
    }
}
