package connexion

import connexion.configuration.obtenirConnexions
import connexion.gestion.PlusDeConnexion
import connexion.serveur.ouvertures

fun main() {
    println("Sessions ouvertes au démarrage : $ouvertures")
    for (service in listOf("Écran client", "Écran stock", "Tâche de nuit", "Export")) {
        try {
            println("$service : connexion ${obtenirConnexions().prendre()}")
        } catch (e: PlusDeConnexion) {
            println("$service : ${e.message}")
        }
    }
    println("Sessions ouvertes à la fin : $ouvertures")
}
