package atelier.services

/** Les services de l'atelier. Non modifiable. */
class Sms {
    val envoyes = mutableListOf<String>()

    fun envoyer(texte: String) {
        envoyes.add(texte)
    }
}

class Facturation {
    val montants = mutableListOf<Int>()

    fun facturer(montant: Int) {
        montants.add(montant)
    }
}

class Tableau {
    val etapes = mutableListOf<String>()

    fun noter(etape: String) {
        etapes.add(etape)
    }
}
