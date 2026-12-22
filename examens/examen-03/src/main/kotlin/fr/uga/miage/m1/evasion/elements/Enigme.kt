package fr.uga.miage.m1.evasion.elements

interface Enigme {
    val enonce: String
    fun estJuste(reponse: String): Boolean
}
