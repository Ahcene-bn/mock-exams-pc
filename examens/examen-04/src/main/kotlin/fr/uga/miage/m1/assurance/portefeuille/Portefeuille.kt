package fr.uga.miage.m1.assurance.portefeuille

import fr.uga.miage.m1.assurance.contrats.Contrat

/** Ce que voient les services de l'entreprise. */
interface Portefeuille {
    fun ajouter(contrat: Contrat)
    fun primeTotaleCentimes(): Int
    fun exporter(): String
    fun anomalies(): List<String>
}
