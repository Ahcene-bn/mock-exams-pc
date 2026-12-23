package fil.configuration

import fil.lecture.Fil
import fil.lecture.FilHistorique
import fil.serveur.Serveur

fun creerFil(serveur: Serveur): Fil = FilHistorique(serveur)
