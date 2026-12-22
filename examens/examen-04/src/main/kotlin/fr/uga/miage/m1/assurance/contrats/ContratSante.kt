package fr.uga.miage.m1.assurance.contrats

class ContratSante(
    override val numero: String,
    val beneficiaires: List<String>,
) : Contrat
