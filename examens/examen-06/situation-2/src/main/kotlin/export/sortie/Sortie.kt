package export.sortie

/** Tout ce que connaît le reste du logiciel. Non modifiable. */
interface Sortie {
    fun ecrire(texte: String)
}
