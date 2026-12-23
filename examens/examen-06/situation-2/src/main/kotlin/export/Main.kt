package export

import export.configuration.creerSortie
import export.sortie.Disque

fun main() {
    val disque = Disque()
    creerSortie(disque, listOf()).ecrire("paie de mai")
    creerSortie(disque, listOf("REDUIRE", "CHIFFRER")).ecrire("paie de mai")
    creerSortie(disque, listOf("CHIFFRER", "SIGNER", "SIGNER")).ecrire("paie de mai")
    for (ligne in disque.lignes) println(ligne)
}
