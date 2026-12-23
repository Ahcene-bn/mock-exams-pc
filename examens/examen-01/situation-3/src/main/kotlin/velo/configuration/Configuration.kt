package velo.configuration

import velo.location.Location
import velo.location.LocationHistorique

/** Rend la location qui correspond au nom de la formule. */
fun creerLocation(formule: String): Location =
    if (formule == "FAMILLE") LocationHistorique(false, true, true, false)
    else if (formule == "SERENITE") LocationHistorique(true, false, true, true)
    else LocationHistorique(false, false, true, true)
