package contrat.rh

import contrat.modele.Contrat

/** Non modifiable. */
interface Modeles {
    fun nouveau(nom: String): Contrat
    fun enregistrer(nom: String, contrat: Contrat)
}

class ModeleInconnu(nom: String) : Exception("Contrat type inconnu : $nom")
