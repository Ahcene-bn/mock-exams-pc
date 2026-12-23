package fil.lecture

import fil.serveur.Message

/** Non modifiable. */
interface Fil {
    /** TOUT ou IMPORTANT. */
    fun lecture(mode: String): Lecture
}

/** Ce que voient les écrans. Non modifiable. */
interface Lecture {
    /** Le message suivant, ou null à la fin. */
    fun suivant(): Message?
}
