package sauvegarde.configuration

import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur
import sauvegarde.plan.Sauvegarde
import sauvegarde.plan.SauvegardeBaseHistorique
import sauvegarde.plan.SauvegardeDossierHistorique

fun sauvegardeBase(serveur: Serveur, coffre: Coffre): Sauvegarde = SauvegardeBaseHistorique(serveur, coffre)

fun sauvegardeDossier(disque: Disque, coffre: Coffre): Sauvegarde = SauvegardeDossierHistorique(disque, coffre)
