package photo.editeur

/** Les boutons du logiciel. Non modifiable. */
interface Editeur {
    /** [valeur] ne sert qu'à certaines opérations. */
    fun appliquer(nom: String, valeur: Int)
    fun annuler()
    fun retablir()
    fun historique(): List<String>
}
