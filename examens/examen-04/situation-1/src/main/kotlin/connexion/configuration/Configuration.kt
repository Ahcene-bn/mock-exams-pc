package connexion.configuration

import connexion.gestion.Connexions
import connexion.gestion.ConnexionsHistorique

/** Appelée par tous les écrans, services et tâches. */
fun obtenirConnexions(): Connexions = ConnexionsHistorique()
