package photo.configuration

import photo.editeur.Editeur
import photo.editeur.EditeurHistorique
import photo.image.Photo

fun creerEditeur(photo: Photo): Editeur = EditeurHistorique(photo)
