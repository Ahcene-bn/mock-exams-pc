package mairie.guichet

/** À refaire. */
class GuichetHistorique : Guichet {
    private var numero = 0

    override fun delivrer(pays: String, nom: String): String {
        numero++
        val entete = when (pays) {
            "FR" -> "RÉPUBLIQUE FRANÇAISE"
            "DE" -> "BUNDESREPUBLIK DEUTSCHLAND"
            "ES" -> "REINO DE ESPAÑA"
            else -> throw PaysInconnu(pays)
        }
        val corps = when (pays) {
            "DE" -> "Hiermit wird bescheinigt: $nom wohnt hier."
            "ES" -> "Certifico que $nom reside aquí."
            else -> "Je certifie que $nom réside ici."
        }
        val cachet = when (pays) {
            "DE" -> "Siegel Nr. $numero"
            else -> "Cachet n° $numero"
        }
        return "$entete\n$corps\n$cachet"
    }
}
