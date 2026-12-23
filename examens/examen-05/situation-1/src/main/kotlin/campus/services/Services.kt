package campus.services

/** Non modifiable. */
class Scolarite(private val chimistes: Set<String>) {
    fun inscritEnChimie(nom: String): Boolean = nom in chimistes
}

/** Non modifiable. */
class Coffre {
    var codesDonnes = 0
        private set

    fun nouveauCode(): String {
        codesDonnes++
        return "C" + (1000 + codesDonnes)
    }
}
