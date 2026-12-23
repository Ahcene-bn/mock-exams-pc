package campus.guichet

import campus.badge.Badge
import campus.badge.BadgeEtudiant
import campus.badge.BadgeInvite
import campus.badge.BadgePersonnel
import campus.badge.TypeInconnu
import campus.services.Coffre
import campus.services.Scolarite

/** À refaire. */
class Borne(private val scolarite: Scolarite, private val coffre: Coffre) : Guichet {
    override fun delivrer(type: String, nom: String): Badge {
        println("Borne : impression du badge de $nom")
        return when (type) {
            "INVITE" -> BadgeInvite(nom)
            "ETUDIANT" -> BadgeEtudiant(nom, scolarite.inscritEnChimie(nom))
            "PERSONNEL" -> BadgePersonnel(nom, coffre.nouveauCode())
            else -> throw TypeInconnu(type)
        }
    }
}
