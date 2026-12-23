package campus

import campus.configuration.creerBorne
import campus.configuration.creerSecretariat
import campus.services.Coffre
import campus.services.Scolarite

fun main() {
    val scolarite = Scolarite(setOf("Léa", "Inès"))
    val coffre = Coffre()
    val borne = creerBorne(scolarite, coffre)
    val secretariat = creerSecretariat(scolarite, coffre)
    println(borne.delivrer("ETUDIANT", "Léa").description())
    println(secretariat.delivrer("ETUDIANT", "Inès").description())
    println(borne.delivrer("PERSONNEL", "Karim").description())
    println(secretariat.delivrer("PERSONNEL", "Anna").description())
    try {
        println(secretariat.delivrer("ANCIEN", "Hugo").description())
    } catch (e: Exception) {
        println(e.message)
    }
}
