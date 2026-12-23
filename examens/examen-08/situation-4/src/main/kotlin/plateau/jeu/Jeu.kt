package plateau.jeu

/** Non modifiable. */
interface Atelier {
    /** Crée un plateau vide, le garde sous ce nom et le rend au concepteur, qui le remplit. */
    fun preparer(nom: String, univers: String): Plateau

    /** Rend une nouvelle partie à partir du plateau préparé. */
    fun lancer(nom: String): Plateau
}

/** Les écrans ne donnent que des noms de pions déjà posés, et au plus un piège par case. Non modifiable. */
interface Plateau {
    /** Pose un nouveau pion sur la case 0. */
    fun pion(nom: String)
    fun piege(case: Int)
    fun jouer(nom: String, de: Int)
    fun texte(): String
}

class Inconnu(nom: String) : Exception("Inconnu : $nom")
