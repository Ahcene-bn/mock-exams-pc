package photo.editeur

import photo.image.Photo

/** À refaire. */
class EditeurHistorique(private val photo: Photo) : Editeur {
    private var dernierNom = ""
    private var derniereValeur = 0

    override fun appliquer(nom: String, valeur: Int) {
        when (nom) {
            "ECLAIRCIR" -> photo.points = photo.points.map { minOf(255, it + valeur) }
            "NEGATIF" -> photo.points = photo.points.map { 255 - it }
            "MIROIR" -> photo.points = photo.points.reversed()
        }
        dernierNom = nom
        derniereValeur = valeur
    }

    override fun annuler() {
        when (dernierNom) {
            "ECLAIRCIR" -> photo.points = photo.points.map { it - derniereValeur }
            "NEGATIF" -> photo.points = photo.points.map { 255 - it }
            "MIROIR" -> photo.points = photo.points.reversed()
        }
    }

    override fun retablir() = appliquer(dernierNom, derniereValeur)

    override fun historique(): List<String> = listOf(dernierNom)
}
