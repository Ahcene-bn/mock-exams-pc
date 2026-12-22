package fr.uga.miage.m1.assurance.configuration

import fr.uga.miage.m1.assurance.portefeuille.Portefeuille
import fr.uga.miage.m1.assurance.portefeuille.PortefeuilleHistorique

/** Gardez la signature, changez le corps. */
fun creerPortefeuille(): Portefeuille = PortefeuilleHistorique()
