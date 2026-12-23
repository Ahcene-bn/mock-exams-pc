package export.sortie

/** Non modifiable. */
class Disque : Sortie {
    val lignes = mutableListOf<String>()

    override fun ecrire(texte: String) {
        lignes.add(texte)
    }
}
