package campus.guichet

import campus.badge.Badge
import campus.badge.BadgeEtudiant
import campus.badge.BadgeInvite
import campus.badge.BadgePersonnel
import campus.services.Coffre

/** À refaire. */
class Secretariat(private val coffre: Coffre) : Guichet {
    override fun delivrer(type: String, nom: String): Badge {
        val code = coffre.nouveauCode()
        println("Secrétariat : badge de $nom noté dans le registre")
        return when (type) {
            "PERSONNEL" -> BadgePersonnel(nom, "C1000")
            "ETUDIANT" -> BadgeEtudiant(nom, false)
            else -> BadgeInvite(nom)
        }
    }
}
