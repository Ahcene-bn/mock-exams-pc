package musee.configuration

import musee.accueil.Musee
import musee.accueil.MuseeHistorique
import musee.plan.ailesDuMusee

/** Rend le musée décrit dans Donnees.kt. */
fun creerMusee(): Musee = MuseeHistorique(ailesDuMusee())
