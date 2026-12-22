package fr.uga.miage.m1.assurance

import fr.uga.miage.m1.assurance.configuration.creerPortefeuille
import fr.uga.miage.m1.assurance.lecture.LecteurContrats

fun main() {
    val portefeuille = creerPortefeuille()
    LecteurContrats("contrats.csv").lire().forEach(portefeuille::ajouter)

    println("Prime totale : ${portefeuille.primeTotaleCentimes() / 100} €")
    println("Export :\n${portefeuille.exporter()}")
    println("Anomalies : ${portefeuille.anomalies()}")
}
