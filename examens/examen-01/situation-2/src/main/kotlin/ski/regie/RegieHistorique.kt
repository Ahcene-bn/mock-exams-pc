package ski.regie

import ski.materiel.Appli
import ski.materiel.Panneau
import ski.materiel.Secours

/** À refaire. */
class RegieHistorique(
    private val panneau: Panneau,
    private val appli: Appli,
    private val secours: Secours
) : Regie {
    private val statuts = mutableMapOf<String, Statut>()

    override fun statut(piste: String): Statut = statuts[piste] ?: Statut.FERMEE

    override fun changer(piste: String, nouveau: Statut) {
        statuts[piste] = nouveau
        panneau.afficher("$piste : $nouveau")
        appli.pousser(piste, "$nouveau")
        if (nouveau == Statut.FERMEE) {
            secours.evacuer(piste)
        }
    }
}
