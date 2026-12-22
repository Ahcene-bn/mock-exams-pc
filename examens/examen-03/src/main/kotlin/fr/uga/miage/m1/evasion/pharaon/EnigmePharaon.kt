package fr.uga.miage.m1.evasion.pharaon

import fr.uga.miage.m1.evasion.elements.Enigme

class EnigmePharaon : Enigme {
    override val enonce = "Quel animal garde les pyramides de Gizeh ?"
    override fun estJuste(reponse: String) = reponse.trim().lowercase() == "sphinx"
}
