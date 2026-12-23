package sondage.configuration

import sondage.edition.Editeur
import sondage.edition.EditeurHistorique

fun creerEditeur(): Editeur = EditeurHistorique()
