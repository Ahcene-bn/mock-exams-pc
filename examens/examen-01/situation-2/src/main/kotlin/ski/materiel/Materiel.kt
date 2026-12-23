package ski.materiel

/** Matériel des services. Non modifiable. */
class Panneau {
    var enPanne = false
    val lignes = mutableListOf<String>()

    fun afficher(texte: String) {
        check(!enPanne) { "panneau en panne" }
        lignes.add(texte)
    }
}

class Appli {
    val messages = mutableListOf<String>()

    fun pousser(titre: String, corps: String) {
        messages.add("$titre/$corps")
    }
}

class Secours {
    val evacuations = mutableListOf<String>()

    fun evacuer(piste: String) {
        evacuations.add(piste)
    }
}

/** Pas encore reliée à la régie. */
class Radio {
    val annonces = mutableListOf<String>()

    fun annoncer(texte: String) {
        annonces.add(texte)
    }
}
