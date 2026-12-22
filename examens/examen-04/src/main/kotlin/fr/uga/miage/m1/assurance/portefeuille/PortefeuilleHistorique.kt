package fr.uga.miage.m1.assurance.portefeuille

import fr.uga.miage.m1.assurance.contrats.Contrat
import fr.uga.miage.m1.assurance.traitements.TraitementsHistoriques

/** Code actuel : à refaire. Le contrôle des anomalies n'a jamais été écrit. */
class PortefeuilleHistorique : Portefeuille {
    private val contrats = mutableListOf<Contrat>()
    private val traitements = TraitementsHistoriques()

    override fun ajouter(contrat: Contrat) {
        contrats += contrat
    }

    override fun primeTotaleCentimes() = contrats.sumOf { traitements.prime(it) }
    override fun exporter() = contrats.joinToString("\n") { traitements.exporter(it) }
    override fun anomalies(): List<String> = emptyList()
}
