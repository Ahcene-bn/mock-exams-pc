package campus.guichet

import campus.badge.Badge

/** Non modifiable. */
interface Guichet {
    fun delivrer(type: String, nom: String): Badge
}
