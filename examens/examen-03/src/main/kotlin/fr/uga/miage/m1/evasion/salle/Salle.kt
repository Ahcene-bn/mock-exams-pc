package fr.uga.miage.m1.evasion.salle

/** Une salle prête à jouer. */
interface Salle {
    fun ambiance(): String
    fun tenter(reponse: String): String
}
