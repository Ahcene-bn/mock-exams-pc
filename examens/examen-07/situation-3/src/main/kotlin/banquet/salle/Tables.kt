package banquet.salle

abstract class Table(val places: Int) {
    val invites = mutableListOf<String>()

    open fun vider() {
        invites.clear()
    }

    abstract fun texte(): String
}

class Ronde(places: Int) : Table(places) {
    override fun texte() = "ronde $invites"
}

/** Le président occupe toujours la première place. */
class Honneur(places: Int, private val president: String) : Table(places) {
    init {
        invites.add(president)
    }

    override fun vider() {
        invites.clear()
        invites.add(president)
    }

    override fun texte() = "honneur $invites, présidée par $president"
}
