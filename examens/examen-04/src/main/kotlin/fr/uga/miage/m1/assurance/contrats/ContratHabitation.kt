package fr.uga.miage.m1.assurance.contrats

class ContratHabitation(
    override val numero: String,
    val surfaceM2: Int,
    val piscine: Boolean,
) : Contrat
