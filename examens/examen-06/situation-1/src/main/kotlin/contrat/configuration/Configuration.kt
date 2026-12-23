package contrat.configuration

import contrat.modele.Cdd
import contrat.modele.Cdi
import contrat.modele.Clause
import contrat.modele.Stage
import contrat.rh.Modeles
import contrat.rh.ModelesHistorique

/** Rend le service avec trois contrats types : gardez les mêmes. */
fun creerModeles(): Modeles {
    val cdi = Cdi(3000)
    cdi.clauses.add(Clause("Forfait jours"))
    val cdd = Cdd(1900, 8)
    cdd.clauses.add(Clause("35 heures"))
    cdd.clauses.add(Clause("Travail le samedi"))
    val stage = Stage(700, "MIAGE Grenoble")
    stage.clauses.add(Clause("Un tuteur"))

    val modeles = ModelesHistorique()
    modeles.enregistrer("CDI-INGENIEUR", cdi)
    modeles.enregistrer("CDD-VENDEUR", cdd)
    modeles.enregistrer("STAGE", stage)
    return modeles
}
