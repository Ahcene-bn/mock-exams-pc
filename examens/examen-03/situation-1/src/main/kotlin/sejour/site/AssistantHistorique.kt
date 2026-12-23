package sejour.site

import sejour.modele.Sejour

/** À refaire. */
class AssistantHistorique : Assistant {
    private var destination = ""
    private var nuits = 0
    private var hotel: String? = null
    private var vol: String? = null
    private var petitDejeuner = false
    private val activites = mutableListOf<String>()

    override fun repondre(question: String, reponse: String) {
        when (question) {
            "destination" -> destination = reponse
            "nuits" -> nuits = reponse.toInt()
            "hotel" -> hotel = reponse
            "vol" -> vol = reponse
            "petitdej" -> petitDejeuner = reponse == "oui"
            "activite" -> activites.add(reponse)
        }
    }

    override fun terminer(): Sejour = Sejour(destination, nuits, vol, hotel, petitDejeuner, activites)
}
