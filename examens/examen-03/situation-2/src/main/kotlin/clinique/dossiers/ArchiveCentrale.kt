package clinique.dossiers

/** Archive du prestataire : lente et facturée à l'appel. Non modifiable. */
class ArchiveCentrale : Dossiers {
    /** Nombre d'appels facturés. */
    var appels = 0
    private val textes = mutableMapOf("CARDIO-12" to "Mme Petit : arythmie", "PEDIATRIE-3" to "Tom : otite")

    override fun lire(agent: Agent, numero: String): String {
        appels++
        return textes[numero] ?: "vide"
    }

    override fun ecrire(agent: Agent, numero: String, texte: String) {
        appels++
        textes[numero] = texte
    }
}
