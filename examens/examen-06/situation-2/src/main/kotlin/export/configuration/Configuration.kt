package export.configuration

import export.sortie.Disque
import export.sortie.Sortie
import export.sortie.SortieHistorique

/** [reglages] : REDUIRE, CHIFFRER, SIGNER, dans l'ordre où ils s'appliquent. */
fun creerSortie(disque: Disque, reglages: List<String>): Sortie =
    SortieHistorique(disque, "REDUIRE" in reglages, "CHIFFRER" in reglages, "SIGNER" in reglages)
