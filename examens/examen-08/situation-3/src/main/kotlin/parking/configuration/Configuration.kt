package parking.configuration

import parking.sortie.Application
import parking.sortie.ApplicationHistorique
import parking.sortie.Borne
import parking.sortie.BorneHistorique
import parking.ticket.Cartes

fun creerBorne(cartes: Cartes): Borne = BorneHistorique()

fun creerApplication(cartes: Cartes): Application = ApplicationHistorique(cartes)
