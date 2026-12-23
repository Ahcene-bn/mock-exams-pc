package contrat.rh

import contrat.modele.Cdd
import contrat.modele.Cdi
import contrat.modele.Contrat

/** À refaire. */
class ModelesHistorique : Modeles {
    private val types = mutableMapOf<String, Contrat>()

    override fun enregistrer(nom: String, contrat: Contrat) {
        types[nom] = contrat
    }

    override fun nouveau(nom: String): Contrat {
        val type = types[nom] ?: throw ModeleInconnu(nom)
        val contrat = if (type is Cdd) Cdd(type.salaire, 6) else Cdi(type.salaire)
        contrat.clauses.addAll(type.clauses)
        return contrat
    }
}
