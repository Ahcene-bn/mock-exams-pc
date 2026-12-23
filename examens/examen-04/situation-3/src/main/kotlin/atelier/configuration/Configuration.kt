package atelier.configuration

import atelier.services.Facturation
import atelier.services.Sms
import atelier.services.Tableau
import atelier.suivi.Reparation
import atelier.suivi.ReparationHistorique

/** Rend la réparation d'un appareil qui vient d'être déposé. */
fun creerReparation(sms: Sms, facturation: Facturation, tableau: Tableau): Reparation =
    ReparationHistorique(sms, facturation, tableau)
