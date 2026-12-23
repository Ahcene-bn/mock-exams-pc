package clinique.ecran

import clinique.dossiers.AccesRefuse
import clinique.dossiers.Agent
import clinique.dossiers.Dossiers

/** L'un des trente écrans. Non modifiable. */
class Ecran(private val dossiers: Dossiers, private val agent: Agent) {

    fun ouvrir(numero: String): String =
        try {
            "[${agent.nom}] ${dossiers.lire(agent, numero)}"
        } catch (e: AccesRefuse) {
            "[${agent.nom}] ${e.message}"
        }
}
