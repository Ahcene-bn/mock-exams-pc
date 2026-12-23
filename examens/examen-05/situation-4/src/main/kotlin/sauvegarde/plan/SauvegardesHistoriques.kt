package sauvegarde.plan

import sauvegarde.materiel.Coffre
import sauvegarde.materiel.Disque
import sauvegarde.materiel.Serveur
import sauvegarde.materiel.repetitions
import sauvegarde.materiel.sansEspaces

/** À refaire. */
class SauvegardeBaseHistorique(private val serveur: Serveur, private val coffre: Coffre) : Sauvegarde {
    private var nom = "AUCUNE"

    override fun compression(nom: String) {
        this.nom = nom
    }

    override fun lancer(): String {
        serveur.connecter()
        var texte = serveur.tables().joinToString(";")
        when (nom) {
            "ESPACES" -> texte = sansEspaces(texte)
            "REPETITIONS" -> texte = repetitions(texte)
        }
        coffre.deposer(texte)
        serveur.deconnecter()
        return texte
    }
}

/** À refaire. */
class SauvegardeDossierHistorique(private val disque: Disque, private val coffre: Coffre) : Sauvegarde {
    private var nom = "AUCUNE"

    override fun compression(nom: String) {
        this.nom = nom
    }

    override fun lancer(): String {
        var texte = disque.fichiers.joinToString(";")
        coffre.deposer(texte)
        when (nom) {
            "ESPACES" -> texte = sansEspaces(texte)
            // TODO la compression REPETITIONS
        }
        return texte
    }
}
