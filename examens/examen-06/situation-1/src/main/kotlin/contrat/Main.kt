package contrat

import contrat.configuration.creerModeles

fun main() {
    val modeles = creerModeles()
    val lea = modeles.nouveau("CDD-VENDEUR")
    lea.salarie = "Léa"
    lea.clauses[0].texte = "35 heures, sauf le lundi"
    println(lea.resume())

    val karim = modeles.nouveau("CDD-VENDEUR")
    karim.salarie = "Karim"
    println(karim.resume())

    val tom = modeles.nouveau("STAGE")
    tom.salarie = "Tom"
    println(tom.resume())
}
