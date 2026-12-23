package enchere

import enchere.comptes.Comptes
import enchere.comptes.Journal
import enchere.configuration.creerVente
import enchere.vente.Vente

fun main() {
    val journal = Journal()
    val vente = creerVente(Comptes(mapOf("Léa" to 1000, "Max" to 5000)), journal)
    essayer(vente) { vente.encherir("Zoé", 300) }
    essayer(vente) { vente.encherir("Léa", 500) }
    essayer(vente) { vente.sonner("Max") }
    essayer(vente) { vente.sonner("commissaire") }
    essayer(vente) { vente.encherir("Max", 550) }
    essayer(vente) { vente.encherir("Max", 600) }
    essayer(vente) { vente.encherir("Léa", 1500) }
    essayer(vente) { vente.sonner("commissaire") }
    essayer(vente) { vente.sonner("commissaire") }
    essayer(vente) { vente.encherir("Léa", 900) }
    println("Journal : ${journal.lignes}")
}

private fun essayer(vente: Vente, action: () -> Unit) {
    val resultat = try {
        action()
        "accepté"
    } catch (e: Exception) {
        "refusé (${e.message})"
    }
    println("$resultat -> ${vente.moment()}, ${vente.prix()} euros, ${vente.gagnant()}")
}
