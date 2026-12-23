package sejour.site

import sejour.modele.Sejour

/** Appelé par le site à chaque réponse du client. Non modifiable. */
interface Assistant {
    fun repondre(question: String, reponse: String)

    /** Rend le séjour, ou lève SejourInvalide. */
    fun terminer(): Sejour
}
