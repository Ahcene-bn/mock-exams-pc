package contrat.modele

class Clause(var texte: String)

/** Gardez les noms des propriétés. */
abstract class Contrat(var salaire: Int) {
    var salarie = ""
    val clauses = mutableListOf<Clause>()

    protected abstract fun titre(): String

    fun resume(): String = "$salarie : ${titre()}, $salaire euros, ${clauses.map { it.texte }}"
}

class Cdi(salaire: Int) : Contrat(salaire) {
    override fun titre() = "CDI"
}

class Cdd(salaire: Int, private val mois: Int) : Contrat(salaire) {
    override fun titre() = "CDD de $mois mois"
}

class Stage(salaire: Int, private val ecole: String) : Contrat(salaire) {
    override fun titre() = "Stage ($ecole)"
}
