package fil

import fil.configuration.creerFil
import fil.serveur.Message
import fil.serveur.Serveur

fun main() {
    val serveur = Serveur(
        listOf(
            listOf(Message("Bonjour", false), Message("Panne réseau", true)),
            listOf(),
            listOf(Message("Pause café", false), Message("Examen lundi", true))
        )
    )
    val fil = creerFil(serveur)
    println("Pages demandées au démarrage : ${serveur.demandes}")
    val ecran = fil.lecture("TOUT")
    val widget = fil.lecture("IMPORTANT")
    println("Écran  : ${ecran.suivant()?.texte}")
    println("Widget : ${widget.suivant()?.texte}")
    println("Écran  : ${ecran.suivant()?.texte}")
    println("Widget : ${widget.suivant()?.texte}, ${widget.suivant()?.texte}")
}
