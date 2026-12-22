package fr.uga.miage.m1.ski.configuration

import fr.uga.miage.m1.ski.exploitation.Regie
import fr.uga.miage.m1.ski.exploitation.RegieProvisoire
import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene
import fr.uga.miage.m1.ski.meteo.StationMeteo

/** Relie les objets de l'application. Gardez la signature, changez le corps. */
fun creerRegie(ecran: EcranCaisse, sms: PasserelleSms, sirene: Sirene): Regie =
    RegieProvisoire(StationMeteo(ecran, sms, sirene))
