package boisson.configuration

import boisson.recette.CafeHistorique
import boisson.recette.ChocolatHistorique
import boisson.recette.Recette
import boisson.recette.TheHistorique

/** [nom] : THE, CAFE ou CHOCOLAT. */
fun creerRecette(nom: String): Recette = when (nom) {
    "THE" -> TheHistorique()
    "CAFE" -> CafeHistorique()
    "CHOCOLAT" -> ChocolatHistorique()
    else -> throw IllegalArgumentException("Boisson inconnue : $nom")
}
