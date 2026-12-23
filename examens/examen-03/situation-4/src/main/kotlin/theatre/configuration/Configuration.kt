package theatre.configuration

import theatre.materiel.Console
import theatre.regie.Regie
import theatre.regie.RegieHistorique

/**
 * La liste des effets du spectacle, dans l'ordre :
 *
 * 1. lumière « scène » à 80
 * 2. groupe Orage
 *      lumière « scène » à 20
 *      son « tonnerre »
 *      groupe Éclair
 *        lumière « fond » à 100
 *        lumière « scène » à 60
 * 3. son « silence »
 */
fun creerRegie(console: Console): Regie = RegieHistorique(console)
