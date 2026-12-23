package sauvegarde

import sauvegarde.configuration.sauvegardeBase
import sauvegarde.configuration.sauvegardeDossier
import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur

fun main() {
    val serveur = Serveur(listOf("clients", "tmp_calcul", "ventes  2027"))
    val coffre = Coffre()
    val base = sauvegardeBase(serveur, coffre)
    println(base.lancer())
    base.compression("ESPACES")
    println(base.lancer())

    val dossier = sauvegardeDossier(Disque(listOf("aaa.txt", "b.txt")), coffre)
    dossier.compression("REPETITIONS")
    println(dossier.lancer())

    coffre.plein = true
    try {
        base.lancer()
    } catch (e: Exception) {
        println("Échec : ${e.message}")
    }
    println("Connexion encore ouverte ? ${serveur.connecte}")
}
