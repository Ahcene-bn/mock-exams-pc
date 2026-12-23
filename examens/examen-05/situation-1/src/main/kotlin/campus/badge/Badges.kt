package campus.badge

/** Non modifiable. */
interface Badge {
    fun jours(): Int
    fun zones(): List<String>
    fun description(): String
}

class BadgeInvite(private val nom: String) : Badge {
    override fun jours() = 1
    override fun zones() = listOf("hall")
    override fun description() = "Invité $nom, ${jours()} jour, ${zones()}"
}

class BadgeEtudiant(private val nom: String, private val laboratoire: Boolean) : Badge {
    override fun jours() = 365
    override fun zones() = listOf("hall", "bibliothèque") + (if (laboratoire) listOf("laboratoire") else listOf())
    override fun description() = "Étudiant $nom, ${jours()} jours, ${zones()}"
}

class BadgePersonnel(private val nom: String, private val code: String) : Badge {
    override fun jours() = 1095
    override fun zones() = listOf("hall", "bibliothèque", "bureaux")
    override fun description() = "Personnel $nom, ${jours()} jours, ${zones()}, code $code"
}

class TypeInconnu(type: String) : Exception("Type de badge inconnu : $type")
