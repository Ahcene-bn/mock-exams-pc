package photo

import photo.configuration.creerEditeur
import photo.image.Photo

fun main() {
    val photo = Photo(listOf(10, 100, 220))
    val editeur = creerEditeur(photo)
    println("Départ    : ${photo.points}")
    editeur.appliquer("ECLAIRCIR", 60)
    println("Éclaircie : ${photo.points}")
    editeur.appliquer("MIROIR", 0)
    println("Miroir    : ${photo.points} ${editeur.historique()}")
    editeur.annuler()
    editeur.annuler()
    println("Annulé    : ${photo.points} ${editeur.historique()}")
    editeur.retablir()
    println("Rétabli   : ${photo.points} ${editeur.historique()}")
}
