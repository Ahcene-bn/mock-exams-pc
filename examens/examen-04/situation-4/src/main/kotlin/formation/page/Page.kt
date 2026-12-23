package formation.page

import formation.cours.Cours

/** Non modifiable. */
class Page {
    fun afficher(catalogue: Map<String, Cours>): String {
        var texte = ""
        for ((code, cours) in catalogue) {
            texte += "$code : ${cours.titre()}, ${cours.heures()} h, ${cours.prix()} centimes\n"
        }
        return texte
    }
}
