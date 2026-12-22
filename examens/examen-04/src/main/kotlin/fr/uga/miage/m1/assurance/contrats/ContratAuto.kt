package fr.uga.miage.m1.assurance.contrats

class ContratAuto(
    override val numero: String,
    val immatriculation: String,
    val chevauxFiscaux: Int,
    val jeuneConducteur: Boolean,
) : Contrat
