package sejour

import sejour.configuration.creerAssistant
import sejour.site.Assistant

fun main() {
    val assistant = creerAssistant()
    for (reponse in listOf("petitdej=oui", "destination=Rome", "nuits=3", "activite=Colisée")) {
        val (question, texte) = reponse.split("=")
        assistant.repondre(question, texte)
    }
    essayer(assistant)
    assistant.repondre("hotel", "Hôtel Forum")
    assistant.repondre("vol", "AF1204")
    essayer(assistant)
}

private fun essayer(assistant: Assistant) {
    try {
        val s = assistant.terminer()
        println("${s.destination}, ${s.nuits} nuits, hôtel ${s.hotel}, vol ${s.vol}, petit déjeuner ${s.petitDejeuner}, ${s.activites}")
    } catch (e: Exception) {
        println("Refus : ${e.message}")
    }
}
